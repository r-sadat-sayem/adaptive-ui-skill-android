@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.rakuten.eventgate

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rakuten.eventgate.presentation.help.HelpScreen
import com.rakuten.eventgate.presentation.home.HomeScreen
import com.rakuten.eventgate.presentation.notifications.NotificationsScreen
import com.rakuten.eventgate.presentation.purchasehistory.PurchaseHistoryScreen
import com.rakuten.eventgate.presentation.tickets.TicketsScreen
import eventgaterevamp.composeapp.generated.resources.Res
import eventgaterevamp.composeapp.generated.resources.app_bar_logo
import eventgaterevamp.composeapp.generated.resources.ic_help
import eventgaterevamp.composeapp.generated.resources.ic_home
import eventgaterevamp.composeapp.generated.resources.ic_notifications
import eventgaterevamp.composeapp.generated.resources.ic_purchase_history
import eventgaterevamp.composeapp.generated.resources.ic_tickets
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private data class NavItem(val label: String, val icon: DrawableResource)

private val NAV_ITEMS = listOf(
    NavItem("ホーム",   Res.drawable.ic_home),
    NavItem("購入履歴", Res.drawable.ic_purchase_history),
    NavItem("電チケ",   Res.drawable.ic_tickets),
    NavItem("お知らせ", Res.drawable.ic_notifications),
    NavItem("ヘルプ",   Res.drawable.ic_help),
)

// currentWindowAdaptiveInfo() called once here — not re-called inside child composables.
// NavigationSuiteScaffold reads layoutType to switch automatically:
//   Compact  → NavigationBar  (bottom)
//   Medium   → NavigationRail (side)
//   Expanded → NavigationDrawer (permanent side)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveApp() {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val navType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)

    var selectedIndex by rememberSaveable { mutableStateOf(0) }
    val navIcons = remember { NAV_ITEMS.map { it.icon } }

    MaterialTheme {
        NavigationSuiteScaffold(
            layoutType = navType,
            navigationSuiteItems = {
                NAV_ITEMS.forEachIndexed { index, item ->
                    item(
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                painter = painterResource(navIcons[index]),
                                contentDescription = item.label,
                            )
                        },
                        label = { Text(item.label) },
                    )
                }
            },
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                            )
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
                        title = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    modifier = Modifier.height(46.dp).width(155.dp),
                                    painter = painterResource(Res.drawable.app_bar_logo),
                                    contentDescription = "app_logo",
                                )
                            }
                        },
                    )
                },
            ) { paddingValues ->
                when (selectedIndex) {
                    0 -> HomeScreen(modifier = Modifier.padding(paddingValues))
                    1 -> PurchaseHistoryScreen(modifier = Modifier.padding(paddingValues))
                    2 -> TicketsScreen(modifier = Modifier.padding(paddingValues))
                    3 -> NotificationsScreen(modifier = Modifier.padding(paddingValues))
                    4 -> HelpScreen(modifier = Modifier.padding(paddingValues))
                }
            }
        }
    }
}

@Preview(name = "Compact — 360dp", widthDp = 360, heightDp = 800)
@Composable
private fun AdaptiveAppCompactPreview() {
    AdaptiveApp()
}

@Preview(name = "Medium — 700dp", widthDp = 700, heightDp = 1000)
@Composable
private fun AdaptiveAppMediumPreview() {
    AdaptiveApp()
}

@Preview(name = "Expanded — 1200dp", widthDp = 1200, heightDp = 900)
@Composable
private fun AdaptiveAppExpandedPreview() {
    AdaptiveApp()
}
