package com.netflow.bandwidth.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.netflow.bandwidth.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.abs

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "netflow_prefs")

class AppRepository(private val context: Context) {

    companion object {
        val KEY_IS_LOGGED_IN     = booleanPreferencesKey("is_logged_in")
        val KEY_ONBOARDING_DONE  = booleanPreferencesKey("onboarding_done")
        val KEY_USER_NAME        = stringPreferencesKey("user_name")
        val KEY_USER_PHONE       = stringPreferencesKey("user_phone")
        val KEY_USER_ID          = stringPreferencesKey("user_id")
        val KEY_REFERRAL_CODE    = stringPreferencesKey("referral_code")
        val KEY_SHARING_ACTIVE   = booleanPreferencesKey("sharing_active")
        val KEY_NOTIFICATIONS    = booleanPreferencesKey("notifications")
        val KEY_AUTO_START       = booleanPreferencesKey("auto_start")
        val KEY_WIFI_ONLY        = booleanPreferencesKey("wifi_only")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_LOGGED_IN] ?: false }
    val isOnboardingDone: Flow<Boolean> = context.dataStore.data.map { it[KEY_ONBOARDING_DONE] ?: false }
    val sharingActive: Flow<Boolean> = context.dataStore.data.map { it[KEY_SHARING_ACTIVE] ?: false }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_NOTIFICATIONS] ?: true }
    val autoStart: Flow<Boolean> = context.dataStore.data.map { it[KEY_AUTO_START] ?: false }
    val wifiOnly: Flow<Boolean> = context.dataStore.data.map { it[KEY_WIFI_ONLY] ?: true }

    val currentUser: Flow<User?> = context.dataStore.data.map { prefs ->
        val phone = prefs[KEY_USER_PHONE] ?: return@map null
        val name  = prefs[KEY_USER_NAME]  ?: return@map null
        User(
            id           = prefs[KEY_USER_ID] ?: "",
            name         = name,
            phone        = phone,
            referralCode = prefs[KEY_REFERRAL_CODE] ?: "",
            tier         = "Gold",
            rank         = 11,
            totalEarnings       = 6840.50,
            monthEarnings       = 1240.00,
            pendingBalance      = 340.50,
            totalReferrals      = 12,
            activeDevices       = 1,
            totalDataShared     = 248.5,
            uptimeHours         = 18,
        )
    }

    suspend fun saveLogin(phone: String, name: String) {
        val userId = UUID.randomUUID().toString()
        val code = "NF" + abs(phone.hashCode()).toString().take(6)
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN]    = true
            prefs[KEY_USER_PHONE]      = phone
            prefs[KEY_USER_NAME]       = name
            prefs[KEY_USER_ID]         = userId
            prefs[KEY_REFERRAL_CODE]   = code
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { it[KEY_ONBOARDING_DONE] = true }
    }

    suspend fun setSharingActive(active: Boolean) {
        context.dataStore.edit { it[KEY_SHARING_ACTIVE] = active }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    suspend fun setAutoStart(enabled: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_START] = enabled }
    }

    suspend fun setWifiOnly(enabled: Boolean) {
        context.dataStore.edit { it[KEY_WIFI_ONLY] = enabled }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN]  = false
            prefs[KEY_SHARING_ACTIVE] = false
        }
    }

    // --- Mock data ---

    fun getTransactions(): List<Transaction> = listOf(
        Transaction("t1",  TransactionType.BANDWIDTH, 45.20,  "Bandwidth sharing reward",   "Today, 10:00 AM"),
        Transaction("t2",  TransactionType.REFERRAL,  25.00,  "Referral bonus - Priya K.",  "Today, 08:30 AM"),
        Transaction("t3",  TransactionType.BONUS,     100.00, "Weekly performance bonus",   "Yesterday"),
        Transaction("t4",  TransactionType.BANDWIDTH, 38.50,  "Bandwidth sharing reward",   "Yesterday"),
        Transaction("t5",  TransactionType.BANDWIDTH, 42.10,  "Bandwidth sharing reward",   "Dec 14"),
        Transaction("t6",  TransactionType.REFERRAL,  25.00,  "Referral bonus - Rahul S.",  "Dec 13"),
        Transaction("t7",  TransactionType.BANDWIDTH, 39.80,  "Bandwidth sharing reward",   "Dec 12"),
        Transaction("t8",  TransactionType.WITHDRAWAL,-500.00,"Withdrawal to UPI",          "Dec 10", TransactionStatus.PAID),
        Transaction("t9",  TransactionType.BANDWIDTH, 44.60,  "Bandwidth sharing reward",   "Dec 09"),
        Transaction("t10", TransactionType.BANDWIDTH, 41.30,  "Bandwidth sharing reward",   "Dec 08"),
    )

    fun getLeaderboard(): List<LeaderboardEntry> = listOf(
        LeaderboardEntry(1,  "Rahul S.",     "Diamond",  12480.00, 84),
        LeaderboardEntry(2,  "Priya M.",     "Diamond",  11200.50, 76),
        LeaderboardEntry(3,  "Vikram P.",    "Platinum", 9840.00,  63),
        LeaderboardEntry(4,  "Anjali R.",    "Platinum", 8650.00,  55),
        LeaderboardEntry(5,  "Deepak K.",    "Gold",     7200.00,  42),
        LeaderboardEntry(6,  "Sunita B.",    "Gold",     6100.00,  38),
        LeaderboardEntry(7,  "Arun M.",      "Gold",     5800.00,  34),
        LeaderboardEntry(8,  "Kavya S.",     "Silver",   4900.00,  29),
        LeaderboardEntry(9,  "Manish T.",    "Silver",   4200.00,  25),
        LeaderboardEntry(10, "Pooja L.",     "Silver",   3800.00,  22),
        LeaderboardEntry(11, "You",          "Gold",     3600.00,  18, isMe = true),
        LeaderboardEntry(12, "Ravi C.",      "Bronze",   2100.00,  12),
        LeaderboardEntry(13, "Sneha D.",     "Bronze",   1800.00,  10),
        LeaderboardEntry(14, "Kiran G.",     "Bronze",   1200.00,  7),
        LeaderboardEntry(15, "Neha P.",      "Bronze",   900.00,   5),
    )

    fun getReferrals(): List<Referral> = listOf(
        Referral("r1", "Priya Kumari",   "+91 98765 43210", "Dec 10, 2024", "Active",   125.50),
        Referral("r2", "Rahul Singh",    "+91 87654 32109", "Dec 08, 2024", "Active",   98.20),
        Referral("r3", "Anjali Patel",   "+91 76543 21098", "Dec 05, 2024", "Active",   76.80),
        Referral("r4", "Deepak Kumar",   "+91 65432 10987", "Nov 28, 2024", "Active",   52.30),
        Referral("r5", "Sunita Sharma",  "+91 54321 09876", "Nov 20, 2024", "Inactive", 15.00),
    )

    fun getOnboardingPages(): List<OnboardingPage> = listOf(
        OnboardingPage(
            "Share Your Bandwidth",
            "Turn your unused internet into money. Share bandwidth securely while you sleep, work, or play.",
            "wifi",
            0xFF00D084, 0xFF4F9FFF,
        ),
        OnboardingPage(
            "Earn Passive Income",
            "Get paid daily for every MB you share. Withdraw your earnings anytime via UPI, Bank or Crypto.",
            "currency_rupee",
            0xFF4F9FFF, 0xFF9C27B0,
        ),
        OnboardingPage(
            "Grow with Referrals",
            "Invite friends and earn 10% of their earnings forever. Build your network and multiply your income.",
            "people",
            0xFF9C27B0, 0xFFFF6B35,
        ),
    )
}
