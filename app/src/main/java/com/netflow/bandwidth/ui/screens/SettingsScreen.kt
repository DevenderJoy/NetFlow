package com.netflow.bandwidth.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel

@Composable
fun SettingsScreen(vm: AppViewModel, onLogout: () -> Unit) {
    val state = vm.uiState.collectAsState().value
    val user = state.user
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundDark)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 32.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        // Profile card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(20.dp),
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(60.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PrimaryGreen, SecondaryBlue))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        (user?.name?.firstOrNull() ?: 'U').toString(),
                        color = BackgroundDark,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(user?.name ?: "User", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("+91 ${user?.phone}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Color(vm.tierColor(user?.tier ?: "Bronze")), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(user?.tier ?: "Bronze", color = Color(vm.tierColor(user?.tier ?: "Bronze")), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(12.dp))
                        Text("Rank #${user?.rank ?: 0}", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Edit, null, tint = TextSecondary)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // App settings section
        SettingsSection(title = "App Settings") {
            SettingsToggleRow(
                icon = Icons.Default.Notifications, label = "Push Notifications",
                subtitle = "Earnings & payout alerts",
                checked = state.notificationsEnabled, onToggle = { vm.setNotifications(it) },
            )
            HorizontalDivider(color = DividerColor)
            SettingsToggleRow(
                icon = Icons.Default.PlayArrow, label = "Auto-Start Sharing",
                subtitle = "Start on phone boot",
                checked = state.autoStart, onToggle = { vm.setAutoStart(it) },
            )
            HorizontalDivider(color = DividerColor)
            SettingsToggleRow(
                icon = Icons.Default.Wifi, label = "Wi-Fi Only",
                subtitle = "Don't use mobile data",
                checked = state.wifiOnly, onToggle = { vm.setWifiOnly(it) },
            )
        }

        Spacer(Modifier.height(16.dp))

        SettingsSection(title = "Account") {
            SettingsNavRow(Icons.Default.Security, "KYC Verification", "Complete to withdraw more", tint = SecondaryBlue) {}
            HorizontalDivider(color = DividerColor)
            SettingsNavRow(Icons.Default.AccountBalanceWallet, "Payout Methods", "UPI, Bank, Crypto") {}
            HorizontalDivider(color = DividerColor)
            SettingsNavRow(Icons.Default.History, "Transaction History", "All past transactions") {}
        }

        Spacer(Modifier.height(16.dp))

        SettingsSection(title = "Support") {
            SettingsNavRow(Icons.Default.HelpOutline, "Help & FAQ", "Common questions answered") {}
            HorizontalDivider(color = DividerColor)
            SettingsNavRow(Icons.Default.ChatBubbleOutline, "Contact Support", "Chat with us") {}
            HorizontalDivider(color = DividerColor)
            SettingsNavRow(Icons.Default.Star, "Rate the App", "Love NetFlow? Rate us!") {}
        }

        Spacer(Modifier.height(16.dp))

        SettingsSection(title = "Legal") {
            SettingsNavRow(Icons.Default.PrivacyTip, "Privacy Policy", null) {}
            HorizontalDivider(color = DividerColor)
            SettingsNavRow(Icons.Default.Description, "Terms of Service", null) {}
        }

        Spacer(Modifier.height(24.dp))

        // App version
        Text("NetFlow v1.0.0", color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(16.dp))

        // Logout
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Default.Logout, null, tint = ErrorRed)
            Spacer(Modifier.width(8.dp))
            Text("Logout", color = ErrorRed, style = MaterialTheme.typography.titleMedium)
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout?", color = TextPrimary) },
            text  = { Text("Are you sure you want to logout?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = { vm.logout(); showLogoutDialog = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                ) { Text("Logout") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
            containerColor = SurfaceDark,
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, color = TextSecondary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsToggleRow(icon: ImageVector, label: String, subtitle: String, checked: Boolean, tint: Color = PrimaryGreen, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(0.15f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = BackgroundDark, checkedTrackColor = PrimaryGreen, uncheckedTrackColor = SurfaceDark),
        )
    }
}

@Composable
private fun SettingsNavRow(icon: ImageVector, label: String, subtitle: String?, tint: Color = PrimaryGreen, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(0.15f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(18.dp))
    }
}
