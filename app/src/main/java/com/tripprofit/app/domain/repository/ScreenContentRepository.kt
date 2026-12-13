package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.ScreenSnapshot
import com.tripprofit.app.domain.model.ServiceConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Read-only access to what the accessibility service sees. Consumers never touch Android
 * accessibility types; they receive immutable [ScreenSnapshot] values.
 */
interface ScreenContentRepository {

    /**
     * Every snapshot as it is read. Hot stream: collectors only receive snapshots published after
     * they start collecting, and a slow collector skips to the newest snapshot.
     */
    val snapshots: Flow<ScreenSnapshot>

    /**
     * The most recent snapshot, or null before the first read and after the service disconnects.
     * It is the last thing read, not necessarily what is on screen now, so check
     * [ScreenSnapshot.capturedAtMillis] before trusting it.
     */
    val latestSnapshot: StateFlow<ScreenSnapshot?>

    /** Whether the accessibility service is currently bound by the system. */
    val connectionState: StateFlow<ServiceConnectionState>
}
