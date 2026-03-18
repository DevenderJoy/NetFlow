package com.netflow.bandwidth.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.netflow.bandwidth.ui.theme.*
import com.netflow.bandwidth.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(vm: AppViewModel, onDone: () -> Unit) {
    val pages = vm.onboardPages
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
            val page = pages[index]
            val gradStart = Color(page.gradientStart)
            val gradEnd   = Color(page.gradientEnd)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(gradStart.copy(0.3f), Color.Transparent))),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(gradStart, gradEnd))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = iconFor(page.iconName),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(40.dp))
                Text(page.title, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center, color = TextPrimary)
                Spacer(Modifier.height(16.dp))
                Text(page.description, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = TextSecondary)
            }
        }

        // Dots
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(pages.size) { i ->
                val selected = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(if (selected) 24.dp else 8.dp, 8.dp)
                        .background(if (selected) PrimaryGreen else TextMuted),
                )
            }
        }

        // Buttons
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        vm.completeOnboarding()
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (pagerState.currentPage < pages.size - 1) "Continue" else "Get Started",
                     style = MaterialTheme.typography.titleMedium, color = BackgroundDark)
            }
            if (pagerState.currentPage < pages.size - 1) {
                TextButton(
                    onClick = { vm.completeOnboarding(); onDone() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Skip", color = TextSecondary)
                }
            }
        }
    }
}

private fun iconFor(name: String): ImageVector = when (name) {
    "wifi"              -> Icons.Default.Wifi
    "currency_rupee"    -> Icons.Default.CurrencyRupee
    "people"            -> Icons.Default.People
    else                -> Icons.Default.Star
}
