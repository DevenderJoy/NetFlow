package com.netflow.bandwidth.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.data.models.Referral
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel

@Composable
fun ReferralScreen(vm: AppViewModel) {
    val state = vm.uiState.collectAsState().value
    val referrals = vm.referrals
    val context = LocalContext.current
    val code = state.user?.referralCode ?: "NF000000"

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundDark)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 16.dp),
    ) {
        Text("Referral", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Invite friends & earn together", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        // Referral code card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CardGiftcard, null, tint = PrimaryGreen, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(12.dp))
                Text("Your Referral Code", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark).padding(horizontal = 32.dp, vertical = 14.dp),
                ) {
                    Text(code, style = MaterialTheme.typography.headlineMedium, color = PrimaryGreen, fontWeight = FontWeight.Bold, letterSpacing = androidx.compose.ui.unit.TextUnit(4f, androidx.compose.ui.unit.TextUnitType.Sp))
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Referral Code", code))
                            Toast.makeText(context, "Code copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.ContentCopy, null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", color = PrimaryGreen)
                    }
                    Button(
                        onClick = {
                            val shareText = "Join NetFlow and earn passive income from your unused bandwidth!\nUse my code: $code\nDownload: https://netflow.app"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share via"))
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Share, null, tint = BackgroundDark, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share", color = BackgroundDark)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Stats
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                Triple("Total Referrals",   "${state.user?.totalReferrals ?: 0}",    PrimaryGreen),
                Triple("Commission",         "10%",                                   SecondaryBlue),
                Triple("Active Today",       "${(state.user?.totalReferrals ?: 0) - 2}", TierGold),
            ).forEachIndexed { _, (label, value, color) ->
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(value, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(label, color = TextSecondary, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // How it works
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("How It Works", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                listOf(
                    "Share your referral code with friends",
                    "They sign up and start sharing bandwidth",
                    "You earn 10% of their earnings forever",
                    "No limit on referrals — grow your network!",
                ).forEachIndexed { i, text ->
                    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(24.dp).clip(CircleShape)
                                .background(PrimaryGreen.copy(0.2f)),
                            contentAlignment = Alignment.Center,
                        ) { Text("${i+1}", color = PrimaryGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(12.dp))
                        Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Referrals list
        Text("Your Referrals (${referrals.size})", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        referrals.forEach { ref ->
            ReferralRow(ref)
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
        }
    }
}

@Composable
private fun ReferralRow(ref: Referral) {
    val isActive = ref.status == "Active"
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryGreen.copy(0.3f), SecondaryBlue.copy(0.3f)))),
            contentAlignment = Alignment.Center,
        ) { Text(ref.name.take(1), color = PrimaryGreen, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(ref.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text("Joined ${ref.joinDate}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Badge(containerColor = if (isActive) PrimaryGreen.copy(0.2f) else TextMuted.copy(0.2f)) {
                Text(ref.status, color = if (isActive) PrimaryGreen else TextMuted, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(4.dp))
            Text("+₹${String.format("%.2f", ref.earnings)}", color = PrimaryGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
