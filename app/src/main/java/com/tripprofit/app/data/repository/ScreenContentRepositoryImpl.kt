package com.tripprofit.app.data.repository

import com.tripprofit.app.data.accessibility.ScreenContentPublisher
import com.tripprofit.app.domain.model.ScreenSnapshot
import com.tripprofit.app.domain.model.ServiceConnectionState
import com.tripprofit.app.domain.repository.ScreenContentRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory bridge between the accessibility service and the rest of the app.
 *
 * One singleton implements both the read-only [ScreenContentRepository] and the write-only
 * [ScreenContentPublisher], so the service and its consumers share state without sharing an API.
 * Nothing is persisted: snapshots live in memory and are dropped when the service disconnects.
 */
@Singleton
class ScreenContentRepositoryImpl @Inject constructor() :
    ScreenContentRepository,
    ScreenContentPublisher {

    private val snapshotEvents = MutableSharedFlow<ScreenSnapshot>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    private val latest = MutableStateFlow<ScreenSnapshot?>(null)
    private val connection = MutableStateFlow(ServiceConnectionState.DISCONNECTED)

    override val snapshots: Flow<ScreenSnapshot> = snapshotEvents.asSharedFlow()

    override val latestSnapshot: StateFlow<ScreenSnapshot?> = latest.asStateFlow()

    override val connectionState: StateFlow<ServiceConnectionState> = connection.asStateFlow()

    override fun updateConnection(state: ServiceConnectionState) {
        connection.value = state
        if (state == ServiceConnectionState.DISCONNECTED) {
            latest.value = null
        }
    }

    override fun publish(snapshot: ScreenSnapshot) {
        latest.value = snapshot
        snapshotEvents.tryEmit(snapshot)
    }

    override fun clearSnapshot() {
        latest.value = null
    }
}
