package com.example.data.database

import androidx.room.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NidhiDao {
    // Users
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // Groups
    @Query("SELECT * FROM groups")
    fun getAllGroupsFlow(): Flow<List<Group>>

    @Query("SELECT * FROM groups")
    suspend fun getAllGroups(): List<Group>

    @Query("SELECT * FROM groups WHERE groupId = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: String): Group?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: Group)

    @Update
    suspend fun updateGroup(group: Group)

    // Members
    @Query("SELECT * FROM members WHERE groupId = :groupId")
    fun getMembersByGroupFlow(groupId: String): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE groupId = :groupId")
    suspend fun getMembersByGroup(groupId: String): List<Member>

    @Query("SELECT * FROM members")
    suspend fun getAllMembers(): List<Member>

    @Query("SELECT * FROM members WHERE memberId = :memberId LIMIT 1")
    suspend fun getMemberById(memberId: String): Member?

    @Query("SELECT * FROM members WHERE mobile = :mobile LIMIT 1")
    suspend fun getMemberByMobile(mobile: String): Member?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    // Waiting List
    @Query("SELECT * FROM waiting_list ORDER BY createdDate ASC")
    fun getWaitingListFlow(): Flow<List<WaitingList>>

    @Query("SELECT * FROM waiting_list ORDER BY createdDate ASC")
    suspend fun getWaitingList(): List<WaitingList>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaiting(waiting: WaitingList)

    @Query("DELETE FROM waiting_list WHERE waitingId = :waitingId")
    suspend fun deleteWaiting(waitingId: String)

    // Owner Wallet
    @Query("SELECT * FROM owner_wallet WHERE walletId = 'MAIN' LIMIT 1")
    fun getOwnerWalletFlow(): Flow<OwnerWallet?>

    @Query("SELECT * FROM owner_wallet WHERE walletId = 'MAIN' LIMIT 1")
    suspend fun getOwnerWallet(): OwnerWallet?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwnerWallet(ownerWallet: OwnerWallet)

    // Group Wallet
    @Query("SELECT * FROM group_wallets WHERE groupId = :groupId LIMIT 1")
    fun getGroupWalletFlow(groupId: String): Flow<GroupWallet?>

    @Query("SELECT * FROM group_wallets WHERE groupId = :groupId LIMIT 1")
    suspend fun getGroupWallet(groupId: String): GroupWallet?

    @Query("SELECT * FROM group_wallets")
    fun getAllGroupWalletsFlow(): Flow<List<GroupWallet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupWallet(groupWallet: GroupWallet)

    // Payments
    @Query("SELECT * FROM payments WHERE groupId = :groupId")
    fun getPaymentsByGroupFlow(groupId: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE memberId = :memberId")
    fun getPaymentsByMemberFlow(memberId: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun getAllPaymentsFlow(): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    // Winners
    @Query("SELECT * FROM winners WHERE groupId = :groupId")
    fun getWinnersByGroupFlow(groupId: String): Flow<List<Winner>>

    @Query("SELECT * FROM winners WHERE groupId = :groupId AND memberId = :memberId LIMIT 1")
    suspend fun getWinnerForMember(groupId: String, memberId: String): Winner?

    @Query("SELECT * FROM winners ORDER BY timestamp DESC")
    fun getAllWinnersFlow(): Flow<List<Winner>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWinner(winner: Winner)

    // Referrals
    @Query("SELECT * FROM referrals")
    fun getAllReferralsFlow(): Flow<List<Referral>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: Referral)

    @Update
    suspend fun updateReferral(referral: Referral)

    // Support Tickets
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun getAllTicketsFlow(): Flow<List<SupportTicket>>

    @Query("SELECT * FROM support_tickets WHERE groupId = :groupId ORDER BY createdAt DESC")
    fun getTicketsByGroupFlow(groupId: String): Flow<List<SupportTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicket)

    @Update
    suspend fun updateTicket(ticket: SupportTicket)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<Notification>>

    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = 'ALL' ORDER BY timestamp DESC")
    fun getNotificationsForUserFlow(userId: String): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("UPDATE notifications SET readStatus = 1 WHERE notificationId = :nId")
    suspend fun markNotificationRead(nId: String)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE (senderId = :id1 AND receiverId = :id2) OR (senderId = :id2 AND receiverId = :id1) ORDER BY timestamp ASC")
    fun getChatMessagesFlow(id1: String, id2: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessage)
}

@Database(
    entities = [
        User::class, Group::class, Member::class, WaitingList::class,
        OwnerWallet::class, GroupWallet::class, Payment::class, Winner::class,
        Referral::class, SupportTicket::class, Notification::class, ChatMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NidhiDatabase : RoomDatabase() {
    abstract fun nidhiDao(): NidhiDao
}
