package com.netflow.bandwidth.data.models

data class User(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val referralCode: String = "",
    val tier: String = "Bronze",
    val rank: Int = 0,
    val totalEarnings: Double = 0.0,
    val monthEarnings: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val totalReferrals: Int = 0,
    val activeDevices: Int = 1,
    val totalDataShared: Double = 0.0,
    val uptimeHours: Int = 0,
)

data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: Double,
    val description: String,
    val date: String,
    val status: TransactionStatus = TransactionStatus.CONFIRMED,
)

enum class TransactionType { BANDWIDTH, REFERRAL, BONUS, WITHDRAWAL }
enum class TransactionStatus { PENDING, CONFIRMED, PAID, FAILED }

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val tier: String,
    val totalEarnings: Double,
    val referrals: Int,
    val isMe: Boolean = false,
)

data class Referral(
    val id: String,
    val name: String,
    val phone: String,
    val joinDate: String,
    val status: String,
    val earnings: Double,
)

data class OnboardingPage(
    val title: String,
    val description: String,
    val iconName: String,
    val gradientStart: Long,
    val gradientEnd: Long,
)
