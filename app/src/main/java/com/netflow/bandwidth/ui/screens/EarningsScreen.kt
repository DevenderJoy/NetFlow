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
import com.netflow.bandwidth.data.models.*
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel

@Composable
fun EarningsScreen(vm: AppViewModel) {
    val state = vm.uiState.collectAsState().value
    val transactions = vm.transactions
    var showWithdraw by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundDark)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 16.dp),
    ) {
        Text("Earnings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))

        // Balance card
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0D2137), Color(0xFF0A3D1F)))),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Pending Balance", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "₹${String.format("%.2f", state.user?.pendingBalance ?: 0.0)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    EarningStatChip("This Month", "₹${String.format("%.0f", state.user?.monthEarnings ?: 0.0)}", SecondaryBlue, Modifier.weight(1f))
                    EarningStatChip("Lifetime", "₹${String.format("%.0f", state.user?.totalEarnings ?: 0.0)}", TierGold, Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { showWithdraw = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = BackgroundDark)
                    Spacer(Modifier.width(8.dp))
                    Text("Withdraw", color = BackgroundDark, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Filter chips
        Text("Transactions", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Bandwidth", "Referral", "Bonus").forEach { f ->
                FilterChip(
                    selected = filter == f, onClick = { filter = f }, label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGreen,
                        selectedLabelColor     = BackgroundDark,
                        containerColor         = CardDark,
                        labelColor             = TextSecondary,
                    ),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        val filtered = transactions.filter {
            filter == "All" ||
            (filter == "Bandwidth" && it.type == TransactionType.BANDWIDTH) ||
            (filter == "Referral"  && it.type == TransactionType.REFERRAL) ||
            (filter == "Bonus"     && it.type == TransactionType.BONUS)
        }

        filtered.forEach { tx ->
            TransactionRow(tx)
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
        }
    }

    if (showWithdraw) {
        WithdrawDialog(vm, onDismiss = { showWithdraw = false })
    }
}

@Composable
private fun EarningStatChip(label: String, value: String, color: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(4.dp))
            Text(value, color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TransactionRow(tx: Transaction) {
    val (icon, color) = when (tx.type) {
        TransactionType.BANDWIDTH  -> Icons.Default.Wifi to PrimaryGreen
        TransactionType.REFERRAL   -> Icons.Default.People to SecondaryBlue
        TransactionType.BONUS      -> Icons.Default.Star to TierGold
        TransactionType.WITHDRAWAL -> Icons.Default.AccountBalanceWallet to ErrorRed
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = color, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tx.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Spacer(Modifier.height(2.dp))
            Text(tx.date, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Text(
            if (tx.amount >= 0) "+₹${String.format("%.2f", tx.amount)}" else "-₹${String.format("%.2f", -tx.amount)}",
            color = if (tx.amount >= 0) PrimaryGreen else ErrorRed,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WithdrawDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("UPI") }
    var upiId by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceDark) {
        Column(modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            Text("Withdraw Earnings", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = amount, onValueChange = { amount = it },
                label = { Text("Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen, unfocusedBorderColor = DividerColor,
                    focusedLabelColor = PrimaryGreen, unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryGreen, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    focusedContainerColor = CardDark, unfocusedContainerColor = CardDark,
                ),
            )

            Spacer(Modifier.height(16.dp))
            Text("Payment Method", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("UPI", "Bank", "USDT", "Bitcoin").forEach { method ->
                    FilterChip(
                        selected = selectedMethod == method, onClick = { selectedMethod = method },
                        label = { Text(method) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryGreen, selectedLabelColor = BackgroundDark,
                            containerColor = CardDark, labelColor = TextSecondary,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = upiId, onValueChange = { upiId = it },
                label = { Text(when (selectedMethod) { "UPI" -> "UPI ID"; "Bank" -> "Account Number"; else -> "Wallet Address" }) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen, unfocusedBorderColor = DividerColor,
                    focusedLabelColor = PrimaryGreen, unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryGreen, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                    focusedContainerColor = CardDark, unfocusedContainerColor = CardDark,
                ),
            )

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp),
                    border = BorderStroke(1.dp, DividerColor), shape = RoundedCornerShape(14.dp),
                ) { Text("Cancel", color = TextSecondary) }
                Button(
                    onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Withdraw", color = BackgroundDark, style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}
