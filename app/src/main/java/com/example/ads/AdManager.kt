package com.example.ads

import java.util.Collections

object AdConfig {
    const val AD_URL = "https://asiafilm.org/4/60497e9f96d142334c56f9aa8b8ea220"
    const val AD_ZONE_ID = "32841069"
    const val AD_SHOW_RATIO_PERCENT = 30

    fun requestHeaders(): Map<String, String> = mapOf(
        "X-Ad-Zone-Id" to AD_ZONE_ID,
        "X-Publisher-Zone" to AD_ZONE_ID
    )
}

/**
 * Balanced 30% ad-impression scheduler.
 * Guarantees 3 out of every 10 eligible screen visits show an ad (30%) when online,
 * and 0% when offline.
 */
object AdFrequencyController {

    private val deck = mutableListOf<Boolean>()
    private val lock = Any()

    private fun refillDeckLocked() {
        deck.clear()
        repeat(3) { deck.add(true) }
        repeat(7) { deck.add(false) }
        Collections.shuffle(deck)
    }

    fun drawForVisit(isOnline: Boolean): Boolean {
        if (!isOnline) return false
        synchronized(lock) {
            if (deck.isEmpty()) {
                refillDeckLocked()
            }
            return deck.removeAt(0)
        }
    }
}
