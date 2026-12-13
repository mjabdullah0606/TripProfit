package com.tripprofit.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.tripprofit.app.data.accessibility.AccessibilityTreeReader
import com.tripprofit.app.data.accessibility.ScreenContentPublisher
import com.tripprofit.app.data.accessibility.recycleCompat
import com.tripprofit.app.domain.model.ObservedPackagePolicy
import com.tripprofit.app.domain.model.ScreenEventType
import com.tripprofit.app.domain.model.ScreenSnapshot
import com.tripprofit.app.domain.model.ServiceConnectionState
import com.tripprofit.app.domain.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Strictly read-only accessibility service. It observes window events from the apps the user
 * turned on in Settings, copies the visible UI tree and publishes it through
 * [ScreenContentPublisher]. It never clicks, scrolls, types, dispatches gestures, performs global
 * actions or captures screenshots, and its XML configuration declares none of those capabilities.
 *
 * Packages are filtered by [ObservedPackagePolicy] and every app outside the resulting set is
 * ignored at four independent points:
 * 1. the system is told to deliver events only for those packages ([applySystemPackageFilter]),
 *    and until settings load it is told to deliver nothing useful (fail closed);
 * 2. [onAccessibilityEvent] drops events from any other package;
 * 3. [readScreen] re-checks the package of the active window before touching its nodes;
 * 4. [AccessibilityTreeReader] drops any node that does not belong to that package.
 *
 * Threading: framework callbacks arrive on the main thread and only do a set lookup and a
 * non-blocking hand-off. Tree reads run on [Dispatchers.Default]. State shared between the two,
 * the allowed packages and the published snapshot, is only changed while holding [stateLock], so a
 * read that finishes after a package was removed or the service disconnected can never publish.
 *
 * Load: reads are coalesced to the newest request, spaced by at least
 * [MIN_READ_INTERVAL_MILLIS], and by [DUTY_CYCLE_FACTOR] times the duration of the previous read,
 * which caps the service at roughly a quarter of one core while an app is changing constantly.
 */
@AndroidEntryPoint
class TripProfitAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var publisher: ScreenContentPublisher

    @Inject
    lateinit var treeReader: AccessibilityTreeReader

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val coalescer = ReadRequestCoalescer()

    /** Guards [observedPackages] together with every publish and clear of the snapshot. */
    private val stateLock = Any()

    /** Main thread only: created on connect, cancelled on unbind or destroy. */
    private var serviceScope: CoroutineScope? = null

    /** Packages that may be read. Empty means nothing is read. Written under [stateLock]. */
    @Volatile
    private var observedPackages: Set<String> = emptySet()

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope?.cancel()
        coalescer.clear()
        synchronized(stateLock) { observedPackages = emptySet() }
        applySystemPackageFilter(emptySet())
        publisher.updateConnection(ServiceConnectionState.CONNECTED)

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        serviceScope = scope
        scope.launch { observePackageSettings() }
        scope.launch { runReadLoop() }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val accessibilityEvent = event ?: return
        val eventType = when (accessibilityEvent.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> ScreenEventType.WINDOW_STATE_CHANGED
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> ScreenEventType.WINDOW_CONTENT_CHANGED
            else -> return
        }
        val eventPackage = accessibilityEvent.packageName?.toString() ?: return
        if (eventPackage !in observedPackages) return

        coalescer.submit(ReadRequest(packageName = eventPackage, eventType = eventType))
    }

    /** Required by the framework. The service produces no feedback, so there is nothing to stop. */
    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        releaseResources()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        releaseResources()
        super.onDestroy()
    }

    /** Applies every change of the user's package list until the service scope is cancelled. */
    private suspend fun observePackageSettings() {
        settingsRepository.settings
            .map { settings -> settings.observedPackages }
            .distinctUntilChanged()
            .collect { configured -> applyObservedPackages(configured) }
    }

    /**
     * Applies the user's list immediately, so adding or removing an app needs no restart. The
     * previous snapshot and any pending request are dropped because they may belong to an app that
     * is no longer allowed.
     */
    private suspend fun applyObservedPackages(configured: Set<String>) {
        val effective = ObservedPackagePolicy.effectivePackages(configured, ownPackage = packageName)
        synchronized(stateLock) {
            observedPackages = effective
            publisher.clearSnapshot()
        }
        coalescer.clear()
        withContext(Dispatchers.Main.immediate) { applySystemPackageFilter(effective) }
    }

    /**
     * Tells the system which packages should produce events for this service.
     *
     * An empty or null list means "every app" to the system, so it is never passed. With nothing
     * to observe the filter falls back to this app's own package, whose events are discarded.
     */
    private fun applySystemPackageFilter(packages: Set<String>) {
        val info = serviceInfo ?: return
        info.packageNames = if (packages.isEmpty()) arrayOf(packageName) else packages.toTypedArray()
        serviceInfo = info
    }

    /**
     * Consumes read requests one at a time. While a snapshot is held, silence for longer than
     * [SNAPSHOT_RETENTION_MILLIS] clears it, so screen content never lingers in memory after the
     * user has moved on.
     */
    private suspend fun CoroutineScope.runReadLoop() {
        var holdsSnapshot = false
        while (isActive) {
            val request = if (holdsSnapshot) {
                coalescer.nextOrNull(SNAPSHOT_RETENTION_MILLIS)
            } else {
                coalescer.next()
            }
            if (request == null) {
                synchronized(stateLock) { publisher.clearSnapshot() }
                holdsSnapshot = false
                continue
            }

            val startedAt = SystemClock.elapsedRealtime()
            if (readScreenSafely(request) { isActive }) holdsSnapshot = true
            val readMillis = SystemClock.elapsedRealtime() - startedAt
            delay(maxOf(MIN_READ_INTERVAL_MILLIS, readMillis * DUTY_CYCLE_FACTOR))
        }
    }

    private fun readScreenSafely(request: ReadRequest, shouldContinue: () -> Boolean): Boolean =
        try {
            readScreen(request, shouldContinue)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(TAG, "Screen read failed", error)
            false
        }

    /** Reads the active window and publishes it. Returns true when a snapshot was published. */
    private fun readScreen(request: ReadRequest, shouldContinue: () -> Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            val rootPackage = root.packageName?.toString() ?: return false
            if (rootPackage != request.packageName || rootPackage !in observedPackages) return false

            val snapshot = treeReader.read(
                root = root,
                packageName = rootPackage,
                eventType = request.eventType,
                capturedAtMillis = System.currentTimeMillis(),
                shouldContinue = shouldContinue,
            ) ?: return false
            return publishIfStillAllowed(snapshot)
        } finally {
            root.recycleCompat()
        }
    }

    /**
     * Publishes [snapshot] only if its package is still allowed. The check and the publish happen
     * under one lock, which closes the window in which a slow read could outlive a settings change
     * or a disconnect.
     */
    private fun publishIfStillAllowed(snapshot: ScreenSnapshot): Boolean =
        synchronized(stateLock) {
            if (snapshot.packageName in observedPackages) {
                publisher.publish(snapshot)
                true
            } else {
                false
            }
        }

    private fun releaseResources() {
        serviceScope?.cancel()
        serviceScope = null
        coalescer.clear()
        synchronized(stateLock) {
            observedPackages = emptySet()
            publisher.clearSnapshot()
        }
        publisher.updateConnection(ServiceConnectionState.DISCONNECTED)
    }

    private companion object {
        const val TAG = "TripProfitA11y"
        const val MIN_READ_INTERVAL_MILLIS = 250L
        const val DUTY_CYCLE_FACTOR = 3L
        const val SNAPSHOT_RETENTION_MILLIS = 60_000L
    }
}
