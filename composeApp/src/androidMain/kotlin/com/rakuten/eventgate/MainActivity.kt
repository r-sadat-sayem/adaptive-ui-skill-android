package com.rakuten.eventgate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        //enableEdgeToEdge()
//        handleEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AdaptiveApp()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}