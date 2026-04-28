package com.rakuten.eventgate.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FloatingSearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            hint = "検索...",
        )
        // TODO: HeroSection — auto-sliding image carousel with text overlay
        // HeroSection(
        //     items = emptyList(),
        //     modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).offset(y = (-16).dp),
        // )

        // TODO: NoticeRow — info icon + ellipsized text + arrow, tappable
        // TODO: Section label "おすすめのイベント"
        // TODO: Horizontal-scrollable EventCard row (image, title, date, location)
    }
}
