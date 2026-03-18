package com.netflow.bandwidth.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Wifi, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("NetFlow", style = MaterialTheme.typography.displayMedium, color = PrimaryGreen)
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(color = PrimaryGreen, modifier = Modifier.size(24.dp))
        }
    }
}
