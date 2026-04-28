package com.rakuten.eventgate.presentation.home

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import eventgaterevamp.composeapp.generated.resources.Res
import eventgaterevamp.composeapp.generated.resources.ic_help
import eventgaterevamp.composeapp.generated.resources.ic_home
import eventgaterevamp.composeapp.generated.resources.ic_notifications
import eventgaterevamp.composeapp.generated.resources.ic_purchase_history
import eventgaterevamp.composeapp.generated.resources.ic_tickets
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val NAV_LABELS = listOf("ホーム", "購入履歴", "電チケ", "お知らせ", "ヘルプ")

@Composable
fun BottomNavigation(modifier: Modifier = Modifier) {
    var selectedIndex by remember { mutableStateOf(0) }
    val navIcons: List<DrawableResource> = remember {
        listOf(
            Res.drawable.ic_home,
            Res.drawable.ic_purchase_history,
            Res.drawable.ic_tickets,
            Res.drawable.ic_notifications,
            Res.drawable.ic_help,
        )
    }

    NavigationBar(modifier = modifier) {
        NAV_LABELS.forEachIndexed { index, label ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = { selectedIndex = index },
                icon = {
                    Icon(
                        painter = painterResource(navIcons[index]),
                        contentDescription = label,
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            )
        }
    }
}

@Preview
@Composable
fun BottomNavigationPreview() {
    BottomNavigation()
}
