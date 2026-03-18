package com.netflow.bandwidth.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.netflow.bandwidth.data.models.*
import com.netflow.bandwidth.data.repository.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class AppUiState(
    val isLoggedIn: Boolean        = false,
    val isOnboardingDone: Boolean  = false,
    val isLoading: Boolean         = true,
    val user: User?                = null,
    val isSharingActive: Boolean   = false,
    val currentSpeed: Double       = 0.0,
    val notificationsEnabled: Boolean = true,
    val autoStart: Boolean         = false,
    val wifiOnly: Boolean          = true,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    val transactions  = repo.getTransactions()
    val leaderboard   = repo.getLeaderboard()
    val referrals     = repo.getReferrals()
    val onboardPages  = repo.getOnboardingPages()

    init {
        viewModelScope.launch {
            combine(
                repo.isLoggedIn,
                repo.isOnboardingDone,
                repo.currentUser,
                repo.sharingActive,
                repo.notificationsEnabled,
                repo.autoStart,
                repo.wifiOnly,
            ) { values ->
                val isLoggedIn   = values[0] as Boolean
                val onboardDone  = values[1] as Boolean
                val user         = values[2] as User?
                val sharing      = values[3] as Boolean
                val notifs       = values[4] as Boolean
                val auto         = values[5] as Boolean
                val wifi         = values[6] as Boolean
                AppUiState(
                    isLoggedIn       = isLoggedIn,
                    isOnboardingDone = onboardDone,
                    isLoading        = false,
                    user             = user,
                    isSharingActive  = sharing,
                    notificationsEnabled = notifs,
                    autoStart        = auto,
                    wifiOnly         = wifi,
                )
            }.collect { state ->
                _uiState.update { state }
            }
        }

        viewModelScope.launch {
            while (true) {
                delay(2000)
                if (_uiState.value.isSharingActive) {
                    _uiState.update { it.copy(currentSpeed = Random.nextDouble(4.0, 24.0)) }
                } else {
                    _uiState.update { it.copy(currentSpeed = 0.0) }
                }
            }
        }
    }

    fun login(phone: String, name: String) {
        viewModelScope.launch { repo.saveLogin(phone, name) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repo.completeOnboarding() }
    }

    fun toggleSharing() {
        viewModelScope.launch {
            repo.setSharingActive(!_uiState.value.isSharingActive)
        }
    }

    fun setNotifications(v: Boolean) {
        viewModelScope.launch { repo.setNotifications(v) }
    }

    fun setAutoStart(v: Boolean) {
        viewModelScope.launch { repo.setAutoStart(v) }
    }

    fun setWifiOnly(v: Boolean) {
        viewModelScope.launch { repo.setWifiOnly(v) }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }

    fun tierColor(tier: String) = when (tier) {
        "Silver"   -> 0xFFC0C0C0
        "Gold"     -> 0xFFFFD700
        "Platinum" -> 0xFF4F9FFF
        "Diamond"  -> 0xFFB9F2FF
        else       -> 0xFFCD7F32
    }

    fun tierProgress(tier: String): Float = when (tier) {
        "Bronze"   -> 0.35f
        "Silver"   -> 0.60f
        "Gold"     -> 0.72f
        "Platinum" -> 0.88f
        "Diamond"  -> 1.0f
        else       -> 0.0f
    }

    fun nextTier(tier: String) = when (tier) {
        "Bronze"   -> "Silver"
        "Silver"   -> "Gold"
        "Gold"     -> "Platinum"
        "Platinum" -> "Diamond"
        else       -> "Diamond"
    }
}
