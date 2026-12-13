package com.tripprofit.app.service

import com.tripprofit.app.domain.model.ScreenEventType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicReference

/** A request to read the screen of [packageName], triggered by an event of type [eventType]. */
internal data class ReadRequest(
    val packageName: String,
    val eventType: ScreenEventType,
)

/**
 * Turns a flood of accessibility events into at most one pending [ReadRequest].
 *
 * Producers call [submit] from any thread and never block. The single consumer calls [next], so
 * the newest request always wins. A pending [ScreenEventType.WINDOW_STATE_CHANGED] is not
 * downgraded by later content changes of the same app, because "a new screen appeared" is the
 * information consumers care about most.
 */
internal class ReadRequestCoalescer {

    private val pending = AtomicReference<ReadRequest?>(null)
    private val signal = Channel<Unit>(Channel.CONFLATED)

    /** Records [request] and wakes the consumer. Safe to call from any thread. */
    fun submit(request: ReadRequest) {
        pending.updateAndGet { previous -> merge(previous, request) }
        signal.trySend(Unit)
    }

    /** Suspends until a request is pending, then takes it. */
    suspend fun next(): ReadRequest {
        while (true) {
            signal.receive()
            val request = pending.getAndSet(null)
            if (request != null) return request
        }
    }

    /** Like [next], but returns null when nothing arrives within [timeoutMillis]. */
    suspend fun nextOrNull(timeoutMillis: Long): ReadRequest? =
        withTimeoutOrNull(timeoutMillis) { next() }

    /** Drops any pending request, for example when the allowed packages change. */
    fun clear() {
        pending.set(null)
    }

    private fun merge(previous: ReadRequest?, incoming: ReadRequest): ReadRequest {
        val keepStateChange = previous != null &&
            previous.packageName == incoming.packageName &&
            previous.eventType == ScreenEventType.WINDOW_STATE_CHANGED
        return if (keepStateChange) {
            incoming.copy(eventType = ScreenEventType.WINDOW_STATE_CHANGED)
        } else {
            incoming
        }
    }
}
