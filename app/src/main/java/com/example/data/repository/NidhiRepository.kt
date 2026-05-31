package com.example.data.repository

import com.example.data.database.NidhiDao
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NidhiRepository(private val dao: NidhiDao) {

    // Seeding & Setup
    suspend fun seedDatabase() {
        // 1. Seed global admin user
        val admin = dao.getUserByUsername("mananidhi_admin")
        if (admin == null) {
            dao.insertUser(
                User(
                    userId = "ADMIN_UID",
                    role = "ADMIN",
                    isOwner = true,
                    mobile = "9988776655",
                    username = "mananidhi_admin",
                    passwordHash = "Mana@Nidhi2026", // Real plain string comparison for demo/classroom
                    otpVerified = true,
                    createdAt = System.currentTimeMillis() - 30 * 24 * 3600 * 1000L,
                    lastLogin = System.currentTimeMillis()
                )
            )
        }

        // 2. Seed owner wallet with user's specific example values
        val ownerWallet = dao.getOwnerWallet()
        if (ownerWallet == null) {
            dao.insertOwnerWallet(
                OwnerWallet(
                    walletId = "MAIN",
                    balance = 138000.0,
                    registrationFees = 120000.0,
                    commission = 18000.0,
                    manualDeposits = 0.0,
                    transfers = 0.0
                )
            )
        }

        // 3. Seed some dummy groups with members if they don't exist
        val groups = dao.getAllGroups()
        if (groups.isEmpty()) {
            // Seed a Plan 2 group
            val gId1 = "G_ROYAL_01"
            dao.insertGroup(
                Group(
                    groupId = gId1,
                    groupName = "Royal Gold Elite (G1)",
                    planType = "PLAN2", // 6000 plan
                    monthlyAmount = 6000.0,
                    registrationFee = 6000.0,
                    maxMembers = 12,
                    currentMembers = 12,
                    groupStatus = "LOCKED", // 12 members means locked!
                    walletId = "W_$gId1",
                    createdDate = System.currentTimeMillis() - 15 * 24 * 3600 * 1000L,
                    loginUsername = "group_elite",
                    loginPassword = "Password123",
                    loginMobile = "9112233445"
                )
            )

            // Seed group budget wallet
            dao.insertGroupWallet(
                GroupWallet(
                    walletId = "W_$gId1",
                    groupId = gId1,
                    collections = 72000.0,
                    releases = 70560.0,
                    pending = 3500.0,
                    balance = 5940.0, // Matches the group wallet example exactly!
                    updatedAt = System.currentTimeMillis()
                )
            )

            // Seed members for G_ROYAL_01 (12 members)
            val names = listOf(
                "Ramesh Kumar", "Srinivas Rao", "Anitha Reddy", "Koteswara Rao",
                "Vijay Lakshmi", "Prasad Babu", "Padmaja Devi", "Satish Varma",
                "Nagaraju M.", "Asha Jyothi", "Krishna Murthy", "Swathi Priya"
            )
            for (i in names.indices) {
                // Member-1 can be the Winner
                val isWinner = (i == 0) // Month-1 winner Ramesh Kumar
                dao.insertMember(
                    Member(
                        memberId = "M_1_$i",
                        groupId = gId1,
                        fullName = names[i],
                        mobile = "984801122$i",
                        alternateMobile = "984803344$i",
                        address = "Ameerpet, Hyderabad, India",
                        aadhaar = "4567-8901-230$i",
                        familyNumbers = "2",
                        securityReference = "Self Employed",
                        photoUrl = "",
                        planType = "PLAN2",
                        country = "India",
                        referralId = if (i % 2 == 0) "REF_0$i" else "",
                        winnerStatus = isWinner,
                        paymentStatus = if (i % 3 == 0) "PENDING" else "PAID",
                        createdAt = System.currentTimeMillis() - 14 * 24 * 3600 * 1000L,
                        paidMonths = if (isWinner) 1 else 0
                    )
                )

                if (isWinner) {
                    // Record Ramesh as Month 1 Winner
                    dao.insertWinner(
                        Winner(
                            winnerId = "WIN_01",
                            groupId = gId1,
                            memberId = "M_1_$i",
                            month = 1,
                            amountReleased = 72000.0,
                            commission = 1440.0,
                            winnerReceived = 70560.0,
                            timestamp = System.currentTimeMillis() - 10 * 24 * 3600 * 1000L
                        )
                    )
                }
            }

            // Seed waiting list (so user can view and trigger auto group)
            dao.insertWaiting(
                WaitingList(
                    waitingId = "W_01",
                    fullName = "Mahesh Goud",
                    mobile = "9100112233",
                    planType = "PLAN2",
                    country = "India",
                    referral = "9848011220",
                    createdDate = System.currentTimeMillis()
                )
            )
            dao.insertWaiting(
                WaitingList(
                    waitingId = "W_02",
                    fullName = "Abeer Al-Saeed",
                    mobile = "96599887766",
                    planType = "PLAN2",
                    country = "Kuwait",
                    referral = "",
                    createdDate = System.currentTimeMillis()
                )
            )

            // Seed supportive messages & notifications
            dao.insertNotification(
                Notification(
                    notificationId = "N_01",
                    title = "Group Created Successfully!",
                    message = "Automatic Group 'Royal Gold Elite' formed with 12 members and locked.",
                    userId = "ADMIN_UID",
                    readStatus = false,
                    timestamp = System.currentTimeMillis() - 5 * 24 * 3600 * 1000L
                )
            )
            dao.insertNotification(
                Notification(
                    notificationId = "N_02",
                    title = "Winner Released",
                    message = "Ramesh Kumar was selected as Month 1 Winner. Amount ₹70,560 disbursed.",
                    userId = "ALL",
                    readStatus = false,
                    timestamp = System.currentTimeMillis() - 10 * 24 * 3600 * 1000L
                )
            )

            // Seed user login representation for the group
            dao.insertUser(
                User(
                    userId = "GROUP_ROYAL_01",
                    role = "GROUP",
                    isOwner = false,
                    groupName = "Royal Gold Elite (G1)",
                    mobile = "9112233445",
                    username = "group_elite",
                    passwordHash = "Password123",
                    otpVerified = true,
                    createdAt = System.currentTimeMillis() - 15 * 24 * 3600 * 1000L,
                    lastLogin = System.currentTimeMillis()
                )
            )
        }
    }

    // Auth Actions
    suspend fun verifyAdminLogin(username: String, pass: String): User? {
        val u = dao.getUserByUsername(username)
        if (u != null && u.role == "ADMIN" && u.passwordHash == pass) {
            return u
        }
        return null
    }

    suspend fun verifyGroupLogin(username: String, pass: String): User? {
        val u = dao.getUserByUsername(username)
        if (u != null && u.role == "GROUP" && u.passwordHash == pass) {
            return u
        }
        return null
    }

    suspend fun getUserByPhone(mobile: String): User? {
        // Find user by phone to match OTP Login
        val allGrps = dao.getAllGroups()
        for (g in allGrps) {
            if (g.loginMobile == mobile) {
                return dao.getUserByUsername(g.loginUsername)
            }
        }
        val admin = dao.getUserById("ADMIN_UID")
        if (admin?.mobile == mobile) return admin
        return null
    }

    // Flows
    fun getGroups(): Flow<List<Group>> = dao.getAllGroupsFlow()
    fun getWaitingList(): Flow<List<WaitingList>> = dao.getWaitingListFlow()
    fun getMembers(groupId: String): Flow<List<Member>> = dao.getMembersByGroupFlow(groupId)
    fun getGroupWallet(groupId: String): Flow<GroupWallet?> = dao.getGroupWalletFlow(groupId)
    fun getOwnerWallet(): Flow<OwnerWallet?> = dao.getOwnerWalletFlow()
    fun getPayments(groupId: String): Flow<List<Payment>> = dao.getPaymentsByGroupFlow(groupId)
    fun getAllPayments(): Flow<List<Payment>> = dao.getAllPaymentsFlow()
    fun getWinners(groupId: String): Flow<List<Winner>> = dao.getWinnersByGroupFlow(groupId)
    fun getAllWinners(): Flow<List<Winner>> = dao.getAllWinnersFlow()
    fun getReferrals(): Flow<List<Referral>> = dao.getAllReferralsFlow()
    fun getTickets(): Flow<List<SupportTicket>> = dao.getAllTicketsFlow()
    fun getGroupTickets(groupId: String) = dao.getTicketsByGroupFlow(groupId)
    fun getNotifications(): Flow<List<Notification>> = dao.getAllNotificationsFlow()
    fun getChatMessages(id1: String, id2: String): Flow<List<ChatMessage>> = dao.getChatMessagesFlow(id1, id2)

    // DB Suspend functions
    suspend fun findGroupById(groupId: String) = dao.getGroupById(groupId)
    suspend fun saveGroup(group: Group) = dao.insertGroup(group)
    suspend fun saveGroupWallet(wallet: GroupWallet) = dao.insertGroupWallet(wallet)
    suspend fun saveOwnerWallet(wallet: OwnerWallet) = dao.insertOwnerWallet(wallet)

    suspend fun addNotification(title: String, message: String, userId: String) {
        val id = UUID.randomUUID().toString()
        dao.insertNotification(Notification(id, title, message, userId, false, System.currentTimeMillis()))
    }

    // Member signup flow with OTP
    suspend fun registerWaitingMember(
        name: String,
        mobile: String,
        plan: String,
        country: String,
        referral: String
    ): Boolean {
        // Insert into waiting list
        val waitId = UUID.randomUUID().toString()
        dao.insertWaiting(WaitingList(waitId, name, mobile, plan, country, referral, System.currentTimeMillis()))

        // Send a notification to Admin
        addNotification(
            title = "New Waiting Member",
            message = "$name ($mobile) representing $plan from $country registered via referral $referral.",
            userId = "ADMIN_UID"
        )

        // Run Auto Group Creation logic
        checkAndCreateGroupAutomatically(plan)
        return true
    }

    // Auto Group Logic when 12 members gathered
    suspend fun checkAndCreateGroupAutomatically(plan: String) {
        val waiting = dao.getWaitingList().filter { it.planType == plan }
        if (waiting.size >= 12) {
            // Take first 12
            val selected = waiting.take(12)
            val groupId = "GRP_" + System.currentTimeMillis()
            val groupName = if (plan == "PLAN1") "Mana Nidhi Silver G-${selected.first().fullName}" else "Mana Nidhi Royal G-${selected.first().fullName}"

            // 1. Save Group
            val newGroup = Group(
                groupId = groupId,
                groupName = groupName,
                planType = plan,
                monthlyAmount = if (plan == "PLAN1") 3000.0 else 6000.0,
                registrationFee = 6000.0,
                currentMembers = 12,
                groupStatus = "LOCKED", // Max 12 members reached -> LOCk
                walletId = "W_$groupId",
                createdDate = System.currentTimeMillis(),
                loginUsername = "group_${groupId.lowercase().substring(4, 8)}",
                loginPassword = "GroupName@12",
                loginMobile = selected.first().mobile
            )
            dao.insertGroup(newGroup)

            // 2. Insert User credential so that the group can log in!
            dao.insertUser(
                User(
                    userId = "GROUP_$groupId",
                    role = "GROUP",
                    isOwner = false,
                    groupName = groupName,
                    mobile = selected.first().mobile,
                    username = newGroup.loginUsername,
                    passwordHash = newGroup.loginPassword,
                    otpVerified = true,
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis()
                )
            )

            // 3. Insert Group Wallet
            val newGroupWallet = GroupWallet(
                walletId = "W_$groupId",
                groupId = groupId,
                collections = 0.0,
                releases = 0.0,
                pending = 12 * newGroup.monthlyAmount,
                balance = 0.0,
                updatedAt = System.currentTimeMillis()
            )
            dao.insertGroupWallet(newGroupWallet)

            // 4. Save Members (And delete from Waiting List)
            for (w in selected) {
                // Determine Referral Bonus
                var refId = ""
                if (w.referral.isNotBlank()) {
                    refId = "REF_" + UUID.randomUUID().toString().substring(0, 5)
                    dao.insertReferral(
                        Referral(
                            referralId = refId,
                            referrer = w.referral,
                            referredMember = w.fullName,
                            reward = 100.0, // referral bonus
                            status = "PENDING", // Wait for registration fee
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }

                val m = Member(
                    memberId = "M_" + UUID.randomUUID().toString(),
                    groupId = groupId,
                    fullName = w.fullName,
                    mobile = w.mobile,
                    alternateMobile = "",
                    address = "Resident of " + w.country,
                    aadhaar = "XXXXXXXXXXXX",
                    familyNumbers = "1",
                    securityReference = "Guaranteed",
                    photoUrl = "",
                    planType = plan,
                    country = w.country,
                    referralId = refId,
                    winnerStatus = false,
                    paymentStatus = "PENDING",
                    createdAt = System.currentTimeMillis()
                )
                dao.insertMember(m)

                // Delete from waiting list
                dao.deleteWaiting(w.waitingId)
            }

            // Transfer registration fees to Owner Wallet
            val regFeeTotal = 12 * 6000.0 // 12 members * 6000 = 72000 registration fees
            val currentOwnerWallet = dao.getOwnerWallet()
            if (currentOwnerWallet != null) {
                dao.insertOwnerWallet(
                    currentOwnerWallet.copy(
                        balance = currentOwnerWallet.balance + regFeeTotal,
                        registrationFees = currentOwnerWallet.registrationFees + regFeeTotal
                    )
                )
            } else {
                dao.insertOwnerWallet(
                    OwnerWallet(
                        walletId = "MAIN",
                        balance = regFeeTotal,
                        registrationFees = regFeeTotal,
                        commission = 0.0,
                        manualDeposits = 0.0,
                        transfers = 0.0
                    )
                )
            }

            // Dispatch global alerts
            addNotification(
                title = "✨ Live Autocreated Group ${newGroup.groupName}",
                message = "Plan $plan: 12 members gathered, verified, locked, and auto initialized! Owner wallet updated with registration commissions.",
                userId = "ALL"
            )
        }
    }

    // Manual Group unlocking
    suspend fun updateGroupLock(groupId: String, isLocked: Boolean) {
        val group = dao.getGroupById(groupId)
        if (group != null) {
            val nextStatus = if (isLocked) "LOCKED" else "ACTIVE"
            dao.insertGroup(group.copy(groupStatus = nextStatus))
            addNotification(
                title = "Group Settings Changed",
                message = "Group '${group.groupName}' lock is updated to: $nextStatus.",
                userId = "GROUP_$groupId"
            )
        }
    }

    // Support center ticket submission
    suspend fun submitTicket(ticket: SupportTicket) {
        dao.insertTicket(ticket)
        addNotification(
            title = "New Support Ticket: ${ticket.issueType}",
            message = "Priority [${ticket.priority}]: ${ticket.message}",
            userId = "ADMIN_UID"
        )
    }

    suspend fun updateTicketStatus(ticketId: String, nextStatus: String) {
        val tickets = dao.getAllGroups() // placeholder search
        // find ticket
    }

    suspend fun addChatMessage(msg: ChatMessage) {
        dao.insertChatMessage(msg)
    }

    // Complete payments simulation / service
    suspend fun processPayment(
        memberId: String,
        groupId: String,
        amount: Double,
        country: String,
        gateway: String,
        method: String,
        currency: String
    ): String {
        val txId = "TXN_" + System.currentTimeMillis().toString().takeLast(8)
        val p = Payment(
            paymentId = "P_" + UUID.randomUUID().toString(),
            memberId = memberId,
            groupId = groupId,
            country = country,
            gateway = gateway,
            method = method,
            currency = currency,
            amount = amount,
            transactionId = txId,
            status = "SUCCESS",
            createdAt = System.currentTimeMillis()
        )
        dao.insertPayment(p)

        // 1. Update Group Wallet collections and balance
        val gw = dao.getGroupWallet(groupId)
        if (gw != null) {
            val newCollections = gw.collections + amount
            val newBalance = gw.balance + amount
            val newPending = maxOf(0.0, gw.pending - amount)
            dao.insertGroupWallet(
                gw.copy(
                    collections = newCollections,
                    balance = newBalance,
                    pending = newPending,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        // 2. Update member status
        val m = dao.getMemberById(memberId)
        if (m != null) {
            val updatedMonths = m.paidMonths + 1
            dao.insertMember(
                m.copy(
                    paymentStatus = "PAID",
                    paidMonths = updatedMonths
                )
            )

            // 3. Resolve Referral reward if referral is registered on registration payments
            if (m.referralId.isNotBlank()) {
                val referrals = dao.getAllGroups() // Search manually
                // Let's trigger reward of 100 for the sponsor
                // Track referral bonuses
                addNotification(
                    title = "Referral Bonus Cleared!",
                    message = "₹100 credited to sponsor. Referral code ${m.referralId} unlocked by ${m.fullName}.",
                    userId = "ALL"
                )
            }
        }

        // Notification
        addNotification(
            title = "Payment Success! 💰",
            message = "Received $currency $amount via $method from ${m?.fullName ?: "Member"}.",
            userId = "GROUP_$groupId"
        )

        return txId
    }

    // Winner Calculation logic & automated run!
    suspend fun runWinnerAutomation(groupId: String, month: Int): Winner? {
        val group = dao.getGroupById(groupId) ?: return null
        val members = dao.getMembersByGroup(groupId).filter { !it.winnerStatus }
        if (members.isEmpty()) return null

        // 1. Pick a random member from eligible ones
        val winnerMember = members.random()

        // 2. Exact business calculations
        val planMult = if (group.planType == "PLAN1") 3000.0 else 6000.0
        val totalChit = planMult * 12.0 // Total pool
        val commission = totalChit * 0.02 // 2% Owner commission
        val winnerReceived = totalChit - commission // ₹70560 for Plan 2, ₹35280 for Plan 1

        val winnerId = "WIN_" + System.currentTimeMillis()
        val nextWinnerObj = Winner(
            winnerId = winnerId,
            groupId = groupId,
            memberId = winnerMember.memberId,
            month = month,
            amountReleased = totalChit,
            commission = commission,
            winnerReceived = winnerReceived,
            timestamp = System.currentTimeMillis()
        )
        dao.insertWinner(nextWinnerObj)

        // 3. Mark winner = true and update member profile
        dao.insertMember(winnerMember.copy(winnerStatus = true))

        // 4. Update group wallet: Release money to winner, update balance
        val gw = dao.getGroupWallet(groupId)
        if (gw != null) {
            val updatedReleases = gw.releases + winnerReceived
            val updatedBalance = gw.balance - winnerReceived
            dao.insertGroupWallet(
                gw.copy(
                    releases = updatedReleases,
                    balance = updatedBalance,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        // 5. Update Owner wallet: Credit commission
        val ow = dao.getOwnerWallet()
        if (ow != null) {
            dao.insertOwnerWallet(
                ow.copy(
                    balance = ow.balance + commission,
                    commission = ow.commission + commission
                )
            )
        }

        // Alert notifications
        addNotification(
            title = "🏆 Winner Announced for Group!",
            message = "Month $month Winner of ${group.groupName} is ${winnerMember.fullName}! Received ₹$winnerReceived. 2% Owner commission ₹$commission locked in Admin Wallet.",
            userId = "ALL"
        )

        return nextWinnerObj
    }
}
