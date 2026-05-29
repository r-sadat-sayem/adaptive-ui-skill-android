package com.rakuten.eventgate.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.rakuten.eventgate.shared.player.SharedMusicPlayerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp()
        }
    }
}

@Composable
private fun WearApp() {
    SharedMusicPlayerScreen(
        modifier = Modifier.fillMaxSize(),
        isWear = true
    )
}

@Preview
@Composable
private fun WearAppPreview() {
    WearApp()
}
