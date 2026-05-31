package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val userId: String,
    val role: String, // "ADMIN" or "GROUP"
    val isOwner: Boolean,
    val groupName: String = "",
    val mobile: String,
    val username: String,
    val passwordHash: String,
    val otpVerified: Boolean,
    val createdAt: Long,
    val lastLogin: Long
)

@Entity(tableName = "groups")
data class Group(
    @PrimaryKey val groupId: String,
    val groupName: String,
    val planType: String, // "PLAN1" (3000) or "PLAN2" (6000)
    val monthlyAmount: Double,
    val registrationFee: Double,
    val maxMembers: Int = 12,
    val currentMembers: Int,
    val groupStatus: String, // "ACTIVE", "LOCKED", "CLOSED"
    val walletId: String,
    val createdDate: Long,
    val loginUsername: String,
    val loginPassword:  String,
    val loginMobile: String
)

@Entity(tableName = "members")
data class Member(
    @PrimaryKey val memberId: String,
    val groupId: String,
    val fullName: String,
    val mobile: String,
    val alternateMobile: String,
    val address: String,
    val aadhaar: String,
    val familyNumbers: String,
    val securityReference: String,
    val photoUrl: String,
    val planType: String,
    val country: String,
    val referralId: String,
    val winnerStatus: Boolean = false,
    val paymentStatus: String = "PENDING", // "PAID", "PENDING"
    val createdAt: Long,
    val paidMonths: Int = 0
)

@Entity(tableName = "waiting_list")
data class WaitingList(
    @PrimaryKey val waitingId: String,
    val fullName: String,
    val mobile: String,
    val planType: String,
    val country: String,
    val referral: String,
    val createdDate: Long
)

@Entity(tableName = "owner_wallet")
data class OwnerWallet(
    @PrimaryKey val walletId: String,
    val balance: Double,
    val registrationFees: Double,
    val commission: Double,
    val manualDeposits: Double,
    val transfers: Double
)

@Entity(tableName = "group_wallets")
data class GroupWallet(
    @PrimaryKey val walletId: String,
    val groupId: String,
    val collections: Double,
    val releases: Double,
    val pending: Double,
    val balance: Double,
    val updatedAt: Long
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey val paymentId: String,
    val memberId: String,
    val groupId: String,
    val country: String,
    val gateway: String,
    val method: String,
    val currency: String,
    val amount: Double,
    val transactionId: String,
    val status: String, // "SUCCESS", "FAILED"
    val createdAt: Long
)

@Entity(tableName = "winners")
data class Winner(
    @PrimaryKey val winnerId: String,
    val groupId: String,
    val memberId: String,
    val month: Int,
    val amountReleased: Double,
    val commission: Double,
    val winnerReceived: Double,
    val timestamp: Long
)

@Entity(tableName = "referrals")
data class Referral(
    @PrimaryKey val referralId: String,
    val referrer: String, // mobile of sponsor
    val referredMember: String, // name or mobile of referred
    val reward: Double = 100.0,
    val status: String, // "PENDING", "COMPLETED"
    val timestamp: Long
)

@Entity(tableName = "support_tickets")
data class SupportTicket(
    @PrimaryKey val ticketId: String,
    val user: String,       // ADMIN or member name
    val groupId: String,
    val issueType: String,  // "Technical", "Payment", "Winner Draw", "Other"
    val priority: String,   // "LOW", "MEDIUM", "HIGH", "EMERGENCY"
    val message: String,
    val attachmentUrl: String = "",
    val status: String,     // "OPEN", "IN-PROGRESS", "RESOLVED"
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey val notificationId: String,
    val title: String,
    val message: String,
    val userId: String, // "ADMIN" or group name
    val readStatus: Boolean = false,
    val timestamp: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val messageId: String,
    val senderId: String, // "ADMIN" or "GROUP_<id>"
    val receiverId: String,
    val text: String,
    val fileUrl: String = "",
    val timestamp: Long,
    val readStatus: Boolean = false
)
