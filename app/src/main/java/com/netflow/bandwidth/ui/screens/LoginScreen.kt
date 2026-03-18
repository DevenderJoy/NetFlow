package com.netflow.bandwidth.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(vm: AppViewModel, onLoggedIn: () -> Unit) {
    var step by remember { mutableStateOf(0) } // 0=phone, 1=otp, 2=name
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Logo
            Box(
                modifier = Modifier.size(80.dp).background(
                    Brush.linearGradient(listOf(PrimaryGreen, SecondaryBlue)),
                    shape = RoundedCornerShape(24.dp)
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Wifi, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("NetFlow", style = MaterialTheme.typography.displayMedium, color = PrimaryGreen)
            Text("Earn from your bandwidth", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(48.dp))

            // Step header
            Text(
                when (step) {
                    0 -> "Enter Mobile Number"
                    1 -> "Verify OTP"
                    else -> "Your Name"
                },
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                when (step) {
                    0 -> "We'll send an OTP to verify your number"
                    1 -> "Enter the 6-digit code sent to +91 $phone"
                    else -> "How should we call you?"
                },
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            when (step) {
                0 -> OutlinedTextField(
                    value = phone, onValueChange = { if (it.length <= 10) phone = it },
                    label = { Text("Mobile Number") },
                    leadingIcon = { Text("+91 ", color = TextSecondary, style = MaterialTheme.typography.bodyLarge) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors(),
                    singleLine = true,
                )
                1 -> OutlinedTextField(
                    value = otp, onValueChange = { if (it.length <= 6) otp = it },
                    label = { Text("6-digit OTP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors(),
                    singleLine = true,
                )
                2 -> OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors(),
                    singleLine = true,
                )
            }

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    errorMsg = ""
                    when (step) {
                        0 -> {
                            if (phone.length != 10) { errorMsg = "Enter a valid 10-digit number"; return@Button }
                            isLoading = true
                            scope.launch { delay(1000); isLoading = false; step = 1 }
                        }
                        1 -> {
                            if (otp.length != 6) { errorMsg = "Enter the 6-digit OTP"; return@Button }
                            isLoading = true
                            scope.launch { delay(1000); isLoading = false; step = 2 }
                        }
                        2 -> {
                            if (name.length < 2) { errorMsg = "Enter your name"; return@Button }
                            isLoading = true
                            scope.launch { delay(500); vm.login(phone, name); isLoading = false; onLoggedIn() }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(16.dp),
            ) {
                if (isLoading) CircularProgressIndicator(color = BackgroundDark, modifier = Modifier.size(24.dp))
                else Text(when (step) { 0 -> "Send OTP"; 1 -> "Verify OTP"; else -> "Create Account" },
                          color = BackgroundDark, style = MaterialTheme.typography.titleMedium)
            }

            if (step > 0) {
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { step--; errorMsg = "" }) {
                    Text("← Go Back", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = PrimaryGreen,
    unfocusedBorderColor = DividerColor,
    focusedLabelColor    = PrimaryGreen,
    unfocusedLabelColor  = TextSecondary,
    cursorColor          = PrimaryGreen,
    focusedTextColor     = TextPrimary,
    unfocusedTextColor   = TextPrimary,
    focusedContainerColor   = CardDark,
    unfocusedContainerColor = CardDark,
)
