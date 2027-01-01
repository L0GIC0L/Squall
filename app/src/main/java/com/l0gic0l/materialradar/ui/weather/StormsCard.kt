package com.l0gic0l.materialradar.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.l0gic0l.materialradar.data.StormDay
import com.l0gic0l.materialradar.data.StormRisk
import com.l0gic0l.materialradar.ui.theme.LocalDark
import com.l0gic0l.materialradar.ui.theme.tint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

private val StormRisk.grade: Grade
    get() = when (this) {
        StormRisk.THUNDER, StormRisk.MARGINAL -> Grade.GOOD; StormRisk.SLIGHT -> Grade.FAIR; StormRisk.ENHANCED -> Grade.HIGH; StormRisk.MODERATE -> Grade.BAD; StormRisk.HIGH -> Grade.WORSE
    }

/** "Today", "Tomorrow" or the weekday. After midnight the storms of the evening before are still "Tonight". */
internal fun stormDayName(date: LocalDate, today: LocalDate): String = when {
    date < today -> "Tonight"; date == today -> "Today"; date == today.plusDays(1) -> "Tomorrow"; else -> date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.US)
}

/** How likely severe storms are here on the next [days], the worst of them first of all. [onMap] shows that day on the map, unless it is [shown] there already. */
@Composable
internal fun StormsCard(days: List<StormDay>, zone: ZoneId, now: Instant, modifier: Modifier = Modifier, shown: Int? = null, onMap: (Int) -> Unit) {
    val worst = days.filter { it.risk != null }.maxByOrNull { it.risk!!.step } ?: return
    val risk = worst.risk!!
    val today = now.atZone(zone).toLocalDate()
    val dark = LocalDark.current
    val scheme = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    WeatherCard("Storm risk", Icons.Rounded.Thunderstorm, modifier, tint = tint(60f).strong) {
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Bottom) {
                Text(risk.label, style = type.headlineSmall, fontWeight = FontWeight.Bold, color = risk.grade.color(dark))
                Spacer(Modifier.weight(1f))
                Text("${risk.step} of 5", style = type.labelMedium, color = scheme.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
            }
            Text("${stormDayName(worst.date(zone), today)}: ${risk.says.replaceFirstChar(Char::lowercase)}", style = type.bodyMedium, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))
        }
        Scale(StormRisk.entries.drop(1).map { it.grade to 1f }, (risk.step - 0.5f) / 5)
        if (days.size > 1) Row(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (day in days) Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                val it = day.risk
                Text(stormDayName(day.date(zone), today), style = type.labelMedium, color = scheme.onSurfaceVariant)
                Text(if (it == null || it == StormRisk.THUNDER) "None" else it.label.removeSuffix(" risk"), style = type.titleSmall, color = if (it == null || it.step == 0) scheme.onSurface else it.grade.color(dark))
            }
        }
        val day = days.indexOf(worst) + 1
        if (shown != day) FilledTonalButton({ onMap(day) }, Modifier.padding(top = 12.dp).fillMaxWidth()) { Text("Show on the map") }
    }
}
