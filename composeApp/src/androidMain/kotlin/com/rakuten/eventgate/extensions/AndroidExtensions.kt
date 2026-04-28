package com.rakuten.eventgate.extensions

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat


/**
 * Enables edge-to-edge display for the given Activity.
 * This function configures the window to fit system windows and adjusts insets for status and navigation bars.
 */
fun Activity.handleEdgeToEdge() {
    WindowCompat.setDecorFitsSystemWindows(window, false)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        window.isNavigationBarContrastEnforced = false
    }
    val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
    windowInsetsController.isAppearanceLightStatusBars =
        true // when 'true' -> To make status bar readable (toggle for dark theme)
    windowInsetsController.isAppearanceLightNavigationBars = true
}

/**
 * Applies system window insets (status bar, navigation bar) as padding to the View.
 * This function is useful for handling edge-to-edge display.
 *
 * Note: This function might not work as expected with bottom navigation views
 * as it applies padding, which could conflict with how bottom navigation handles insets.
 * For bottom navigation, consider using [applyBottomNavigationInsets].
 *
 * @param applyTop If true, applies the top system inset (status bar height) as top padding.
 * @param applyBottom If true, applies the bottom system inset (navigation bar height) as bottom padding.
 * @param applyLeft If true, applies the left system inset as left padding.
 * @param applyRight If true, applies the right system inset as right padding.
 */
fun View.applySystemWindowInsets(
    applyTop: Boolean = false,
    applyBottom: Boolean = false,
    applyLeft: Boolean = false,
    applyRight: Boolean = false
) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

        val paddingLeft = if (applyLeft) insets.left else view.paddingLeft
        val paddingTop = if (applyTop) insets.top else view.paddingTop
        val paddingRight = if (applyRight) insets.right else view.paddingRight
        val paddingBottom = if (applyBottom) insets.bottom else view.paddingBottom
        view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom)
        windowInsets
    }
}

/**
 * Applies navigation bar insets as bottom margin to the View.
 * This function is particularly useful for bottom navigation views to avoid overlap with the navigation bar.
 */
fun View.applyBottomNavigationInsets() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val navigationInsets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars())
        val layoutParams = view.layoutParams as ViewGroup.MarginLayoutParams
        layoutParams.bottomMargin = navigationInsets.bottom
        view.layoutParams = layoutParams
        windowInsets
    }
}