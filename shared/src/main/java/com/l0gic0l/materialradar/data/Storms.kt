package com.l0gic0l.materialradar.data

import com.l0gic0l.materialradar.core.LatLon
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.serialization.Serializable

/** The steps in which the Storm Prediction Center says how likely severe storms are. [code] is its own name for each. */
enum class StormRisk(val code: String, val label: String, val says: String) {
    THUNDER("TSTM", "General thunderstorms", "No severe storms expected"), MARGINAL("MRGL", "Marginal risk", "Isolated severe storms possible"), SLIGHT("SLGT", "Slight risk", "Scattered severe storms possible"),
    ENHANCED("ENH", "Enhanced risk", "Numerous severe storms possible"), MODERATE("MDT", "Moderate risk", "Widespread severe storms likely"), HIGH("HIGH", "High risk", "Widespread severe storms expected");

    /** 1 to 5, or 0 for ordinary thunderstorms. */
    val step: Int get() = ordinal
    val title: String get() = if (this == THUNDER) label else "$label ($step of 5)"

    /** For a sentence: "Slight risk of severe storms". */
    val ofStorms: String get() = "$label of severe storms"

    companion object { fun of(code: String) = entries.firstOrNull { it.code == code } }
}

/** What the outlook for one day says about one place. The days change over at 12:00 UTC, early in the American morning. */
@Serializable
data class StormDay(val until: Long, val risk: StormRisk? = null) {
    /** The day it is about: the evening before it ends, when most storms come. */
    fun date(zone: ZoneId): LocalDate = Instant.ofEpochSecond(until - 12 * 3600).atZone(zone).toLocalDate()
}

/** The severe weather outlook of the Storm Prediction Center for today and the two days after. */
object Spc {
    const val DAYS = 3
    fun url(day: Int) = "https://www.spc.noaa.gov/products/outlook/day${day}otlk_cat.nolyr.geojson"

    /** The outlook knows the 48 states next to each other only. */
    fun covers(at: LatLon) = at.lat in 24.0..50.0 && at.lon in -125.5..-66.5

    /** The days that are not over. While a new day is being issued, two outlooks can be about the same one: the earlier in the list is the newer. */
    fun ahead(days: List<StormDay>, now: Instant): List<StormDay> = days.filter { it.until > now.epochSecond }.distinctBy { it.until }.sortedBy { it.until }

    /** Whether there is something to tell people about. */
    fun worthShowing(days: List<StormDay>) = days.any { (it.risk?.step ?: 0) > 0 }
}
