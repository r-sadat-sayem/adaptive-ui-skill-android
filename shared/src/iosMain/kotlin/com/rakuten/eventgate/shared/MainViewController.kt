package com.rakuten.eventgate.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.rakuten.eventgate.shared.player.SharedMusicPlayerScreen

fun MainViewController() = ComposeUIViewController {
    SharedMusicPlayerScreen(isWear = false)
}
