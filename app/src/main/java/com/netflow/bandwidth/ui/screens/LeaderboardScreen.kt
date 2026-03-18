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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.netflow.bandwidth.data.models.LeaderboardEntry
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel

@Composable
fun LeaderboardScreen(vm: AppViewModel) {
    val entries = vm.leaderboard
    val top3 = entries.take(3)
    val rest  = entries.drop(3)

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundDark)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 16.dp),
    ) {
        Text("Leaderboard", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Top earners this month", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        // Podium (rank 2, 1, 3)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            if (top3.size >= 2) PodiumItem(top3[1], podiumHeight = 80.dp)
            if (top3.size >= 1) PodiumItem(top3[0], podiumHeight = 100.dp)
            if (top3.size >= 3) PodiumItem(top3[2], podiumHeight = 60.dp)
        }

        Spacer(Modifier.height(24.dp))

        rest.forEach { entry ->
            LeaderboardRow(entry, vm)
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
        }
    }
}

@Composable
private fun PodiumItem(entry: LeaderboardEntry, podiumHeight: androidx.compose.ui.unit.Dp) {
    val tierColor = Color(
        when (entry.tier) {
            "Diamond" -> 0xFFB9F2FF; "Platinum" -> 0xFF4F9FFF; "Gold" -> 0xFFFFD700
            "Silver" -> 0xFFC0C0C0; else -> 0xFFCD7F32
        }
    )
    val crownColor = when (entry.rank) { 1 -> TierGold; 2 -> TierSilver; else -> TierBronze }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(90.dp)) {
        if (entry.rank == 1) Icon(Icons.Default.EmojiEvents, null, tint = TierGold, modifier = Modifier.size(28.dp))
        else Spacer(Modifier.height(28.dp))

        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(tierColor.copy(0.4f), tierColor.copy(0.2f)))),
            contentAlignment = Alignment.Center,
        ) {
            Text(entry.name.take(1), color = tierColor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(entry.name.take(8), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        Text("₹${String.format("%.0f", entry.totalEarnings)}", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(podiumHeight).clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(when (entry.rank) { 1 -> TierGold.copy(0.25f); 2 -> TierSilver.copy(0.2f); else -> TierBronze.copy(0.2f) }),
            contentAlignment = Alignment.Center,
        ) {
            Text("#${entry.rank}", color = crownColor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LeaderboardRow(entry: LeaderboardEntry, vm: AppViewModel) {
    val tierColor = Color(vm.tierColor(entry.tier).toLong())
    val bg = if (entry.isMe) PrimaryGreen.copy(alpha = 0.08f) else Color.Transparent

    Row(
        modifier = Modifier.fillMaxWidth().background(bg).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "#${entry.rank}",
            modifier = Modifier.width(36.dp),
            color = TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(tierColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) { Text(entry.name.take(1), color = tierColor, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                if (entry.isMe) {
                    Spacer(Modifier.width(6.dp))
                    Badge(containerColor = PrimaryGreen) { Text("You", color = BackgroundDark, fontSize = 10.sp) }
                }
            }
            Text(entry.tier, color = tierColor, style = MaterialTheme.typography.labelSmall)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("₹${String.format("%.0f", entry.totalEarnings)}", color = PrimaryGreen, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text("${entry.referrals} refs", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
        }
    }
}
