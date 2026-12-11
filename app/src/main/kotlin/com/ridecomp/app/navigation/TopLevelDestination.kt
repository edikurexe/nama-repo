package com.ridecomp.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.ridecomp.app.R
import com.ridecomp.ui.R as UiR

/**
 * The bottom-navigation destinations (13-UI-SCREENS §2–3, redesigned T16.5): `HOME` ("Ride") is the center
 * FAB, not a regular tab — [RideCompBottomBar][com.ridecomp.app.RideCompBottomBar] draws it apart from the
 * other four. Sensors is reached from Home and the pre-ride flow, so it is no longer a bottom-bar tab.
 */
enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    HOME(route = "home", labelRes = R.string.nav_home, iconRes = UiR.drawable.ic_play),
    HISTORY(route = "history", labelRes = R.string.nav_history, iconRes = UiR.drawable.ic_nav_history),
    TRAINING(route = "training", labelRes = R.string.nav_training, iconRes = UiR.drawable.ic_nav_training),
    ROUTES(route = "routes", labelRes = R.string.nav_routes, iconRes = UiR.drawable.ic_nav_routes),
    SETTINGS(route = "settings", labelRes = R.string.nav_settings, iconRes = UiR.drawable.ic_nav_settings),
    ;

    companion object {
        val START: TopLevelDestination = HOME

        /** The four regular tabs, in display order (HOME is the center FAB, drawn separately). */
        val TABS: List<TopLevelDestination> = listOf(HISTORY, TRAINING, ROUTES, SETTINGS)

        fun fromRoute(route: String?): TopLevelDestination? = entries.firstOrNull { it.route == route }
    }
}
