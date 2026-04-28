package com.rakuten.eventgate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rakuten.eventgate.presentation.home.BottomNavigation
import com.rakuten.eventgate.presentation.home.FloatingSearchBar
import org.jetbrains.compose.resources.painterResource
import eventgaterevamp.composeapp.generated.resources.Res
import eventgaterevamp.composeapp.generated.resources.app_bar_logo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .safeContentPadding()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Appbar with center aligned icon
                TopAppBar(
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
                    title = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Image(
                                modifier = Modifier.height(46.dp).width(155.dp),
                                painter = painterResource(Res.drawable.app_bar_logo),
                                contentDescription = "app_logo"
                            )
                        }
                    }
                )
                // searchbar full width below appbar (prefer floating searchbar)
                FloatingSearchBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-24).dp),
                    hint = "検索..."
                )
                // Hero block with auto sliding (viewpager) with image and text overlay
//                HeroSection(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(horizontal = 16.dp)
//                        .offset(y = (-16).dp)
//                )
                // notice with info icon, text (ellipsis if long) and arrow icon, tappable to open notice details
                // separator textview "osusumenoebento"
                // 3 horizontal scrollable event cards with image, title, date, location (multiple cards in a row)

            }
            // Global navigation bar at bottom with 5 icons and text, with selection highlight support (JP)
            BottomNavigation(modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}