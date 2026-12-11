package com.ridecomp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme

/** Tone of a [Badge] pill (Fase 18 redesign — shares the design system's status colors). */
enum class BadgeTone { ACCENT, OK, WARN, DANGER, NEUTRAL, TRACK }

private val badgeCornerRadius = 10.dp

/**
 * Small status pill (PR, export status, distance/elevation tag) used on redesigned cards
 * (Riwayat T18.1, reused by Latihan/Rute/Setelan). Solid background, dark text for contrast on the
 * brand colors, light text on the neutral tone.
 */
@Composable
fun Badge(text: String, modifier: Modifier = Modifier, tone: BadgeTone = BadgeTone.ACCENT) {
    val colors = RideCompTheme.colors
    val (background, textColor) = when (tone) {
        BadgeTone.ACCENT -> colors.accent to colors.bg
        BadgeTone.OK -> colors.ok to colors.bg
        BadgeTone.WARN -> colors.warn to colors.bg
        BadgeTone.DANGER -> colors.danger to colors.textPrimary
        BadgeTone.NEUTRAL -> colors.surfaceRaised to colors.textSecondary
        BadgeTone.TRACK -> colors.track to colors.bg
    }
    Text(
        text = text,
        style = RideCompTheme.typography.caption,
        color = textColor,
        modifier = modifier
            .clip(RoundedCornerShape(badgeCornerRadius))
            .background(background)
            .padding(horizontal = RideCompDimens.spacingSm, vertical = RideCompDimens.spacingXs),
    )
}
