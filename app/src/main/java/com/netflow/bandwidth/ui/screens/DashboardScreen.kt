package com.netflow.bandwidth.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(vm: AppViewModel) {
    val state by vm.uiState.collectAsState()
    val user = state.user
    val speed = state.currentSpeed

    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Good Morning,", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Text(user?.name ?: "User", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(PrimaryGreen, SecondaryBlue))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (user?.name?.firstOrNull() ?: 'U').toString(),
                    color = BackgroundDark,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Bandwidth Meter Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Bandwidth Sharing", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Spacer(Modifier.height(24.dp))

                // Circular gauge
                Box(contentAlignment = Alignment.Center) {
                    val ringColor = if (state.isSharingActive) PrimaryGreen else TextMuted
                    Box(
                        modifier = Modifier.size((120 * pulseScale).dp).clip(CircleShape)
                            .background(ringColor.copy(alpha = if (state.isSharingActive) 0.15f else 0.05f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier.size(90.dp).clip(CircleShape)
                                .background(if (state.isSharingActive)
                                    Brush.radialGradient(listOf(PrimaryGreen.copy(0.4f), CardDark))
                                else
                                    Brush.radialGradient(listOf(TextMuted.copy(0.1f), CardDark))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    if (state.isSharingActive) String.format("%.1f", speed) else "0.0",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = if (state.isSharingActive) PrimaryGreen else TextMuted,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text("Mbps", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Toggle button
                Button(
                    onClick = { vm.toggleSharing() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isSharingActive) ErrorRed else PrimaryGreen,
                    ),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        if (state.isSharingActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                        null, tint = Color.White,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (state.isSharingActive) "Stop Sharing" else "Start Sharing",
                        color = if (state.isSharingActive) Color.White else BackgroundDark,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                if (state.isSharingActive) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PrimaryGreen))
                        Spacer(Modifier.width(6.dp))
                        Text("Active • Earning", color = PrimaryGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Stats Grid
        val stats = listOf(
            Triple("Today",       "₹${String.format("%.2f", user?.monthEarnings?.div(30) ?: 0.0)}", PrimaryGreen),
            Triple("This Month",  "₹${formatCurrency(user?.monthEarnings ?: 0.0)}",                  SecondaryBlue),
            Triple("Data Shared", "${String.format("%.1f", user?.totalDataShared ?: 0.0)} GB",        TierGold),
            Triple("Uptime",      "${user?.uptimeHours ?: 0}h",                                       TierSilver),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            stats.take(2).forEach { (label, value, color) ->
                StatCard(label, value, color, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            stats.drop(2).forEach { (label, value, color) ->
                StatCard(label, value, color, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(20.dp))

        // Tier Progress
        user?.let {
            TierProgressCard(vm, it.tier)
        }

        Spacer(Modifier.height(20.dp))

        // Quick stats row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                QuickStat("Referrals", "${user?.totalReferrals ?: 0}", Icons.Default.People)
                VerticalDivider(modifier = Modifier.height(40.dp), color = DividerColor)
                QuickStat("Rank", "#${user?.rank ?: 0}", Icons.Default.Leaderboard)
                VerticalDivider(modifier = Modifier.height(40.dp), color = DividerColor)
                QuickStat("Devices", "${user?.activeDevices ?: 1}", Icons.Default.Devices)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(value, color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TierProgressCard(vm: AppViewModel, tier: String) {
    val progress = vm.tierProgress(tier)
    val nextTier = vm.nextTier(tier)
    val tierColor = Color(vm.tierColor(tier))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = tierColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tier, color = tierColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("${(progress * 100).toInt()}% to $nextTier", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = tierColor,
                trackColor = SurfaceDark,
            )
        }
    }
}

@Composable
private fun QuickStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

private fun formatCurrency(amount: Double): String =
    NumberFormat.getNumberInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }.format(amount)
