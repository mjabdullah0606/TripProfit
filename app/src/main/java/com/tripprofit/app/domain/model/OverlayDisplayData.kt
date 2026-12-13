package com.tripprofit.app.domain.model

/**
 * Everything the overlay card can show, supplied as ready-to-display text by whichever module owns
 * the information. A null field means "no value yet" and the overlay shows a dash for it. The
 * overlay never computes, parses or formats any of these values itself.
 */
data class OverlayDisplayData(
    val fare: String? = null,
    val pickupDistance: String? = null,
    val tripDistance: String? = null,
    val profit: String? = null,
    val status: String? = null,
) {
    companion object {
        /** No module has published anything yet. */
        val Empty = OverlayDisplayData()
    }
}
