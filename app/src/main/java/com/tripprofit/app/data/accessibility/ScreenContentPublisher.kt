package com.tripprofit.app.data.accessibility

import com.tripprofit.app.domain.model.ScreenSnapshot
import com.tripprofit.app.domain.model.ServiceConnectionState

/**
 * Write side of the screen-content pipeline. Only the accessibility service uses it; the rest of
 * the app sees the read-only [com.tripprofit.app.domain.repository.ScreenContentRepository].
 */
interface ScreenContentPublisher {

    /** Records whether the system has the accessibility service bound. */
    fun updateConnection(state: ServiceConnectionState)

    /** Makes [snapshot] the latest one and emits it to snapshot collectors. */
    fun publish(snapshot: ScreenSnapshot)

    /** Drops the latest snapshot so no stale screen content stays in memory. */
    fun clearSnapshot()
}
