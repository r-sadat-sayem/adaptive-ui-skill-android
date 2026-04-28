package com.rakuten.eventgate.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import eventgaterevamp.composeapp.generated.resources.Res
import eventgaterevamp.composeapp.generated.resources.ic_help
import eventgaterevamp.composeapp.generated.resources.ic_home
import eventgaterevamp.composeapp.generated.resources.ic_notifications
import eventgaterevamp.composeapp.generated.resources.ic_purchase_history
import eventgaterevamp.composeapp.generated.resources.ic_tickets
import org.jetbrains.compose.resources.painterResource

@Composable
fun BottomNavigation(
    modifier: Modifier
){
    // Global navigation bar at bottom with 5 icons and text, with selection highlight support (JP)
    var selectedIndex by remember { mutableStateOf(0) }
    val navItems = listOf("ホーム", "購入履歴", "電チケ", "お知らせ", "ヘルプ")
    val navIcons = listOf(
        painterResource(Res.drawable.ic_home),
        painterResource(Res.drawable.ic_purchase_history),
        painterResource(Res.drawable.ic_tickets),
        painterResource(Res.drawable.ic_notifications),
        painterResource(Res.drawable.ic_help)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEachIndexed { index, label ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (selectedIndex == index) MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.1f
                        )
                        else MaterialTheme.colorScheme.surface
                    )
                    .clickable { selectedIndex = index } // Add click handling
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = navIcons[index],
                    contentDescription = label,
                    tint = if (selectedIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    color = if (selectedIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Preview
@Composable
fun BottomNavigationPreview() {
    BottomNavigation(modifier = Modifier)
}