package com.netflow.bandwidth.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel

data class TabItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

@Composable
fun HomeScreen(vm: AppViewModel, onLogout: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        TabItem("Dashboard",  Icons.Outlined.Home,         Icons.Filled.Home),
        TabItem("Earnings",   Icons.Outlined.AccountBalance, Icons.Filled.AccountBalance),
        TabItem("Leaderboard",Icons.Outlined.Leaderboard,  Icons.Filled.Leaderboard),
        TabItem("Referral",   Icons.Outlined.People,       Icons.Filled.People),
        TabItem("Settings",   Icons.Outlined.Settings,     Icons.Filled.Settings),
    )

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, tonalElevation = 0.dp) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        icon = {
                            Icon(
                                if (selectedTab == index) tab.selectedIcon else tab.icon,
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = PrimaryGreen,
                            selectedTextColor   = PrimaryGreen,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = CardDark,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> DashboardScreen(vm)
                1 -> EarningsScreen(vm)
                2 -> LeaderboardScreen(vm)
                3 -> ReferralScreen(vm)
                4 -> SettingsScreen(vm, onLogout)
            }
        }
    }
}
