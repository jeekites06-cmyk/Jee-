package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.NidhiDatabase
import com.example.data.models.*
import com.example.data.repository.NidhiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class LedgerRow(
    val month: Int,
    val totalChit: Double,
    val commission: Double,
    val splitDiscount: Double,
    val cumulativeDiscount: Double,
    val memberPayment: Double,
    val winnerReceives: Double
)

class NidhiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        NidhiDatabase::class.java, "mana_nidhi_db"
    ).build()

    private val dao = db.nidhiDao()
    private val repository = NidhiRepository(dao)

    // Logged in User state
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Application state streams
    val groups = repository.getGroups().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val waitingList = repository.getWaitingList().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val ownerWallet = repository.getOwnerWallet().stateIn(viewModelScope, SharingStarted.Lazily, null)
    val allPayments = repository.getAllPayments().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allWinners = repository.getAllWinners().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val referrals = repository.getReferrals().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val tickets = repository.getTickets().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val notifications = repository.getNotifications().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Settings State
    private val _currentLanguage = MutableStateFlow("English") // English or Telugu
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _darkThemeEnabled = MutableStateFlow(false)
    val darkThemeEnabled: StateFlow<Boolean> = _darkThemeEnabled.asStateFlow()

    // Payment state & GCC/India Country Selection
    private val _selectedCountry = MutableStateFlow("India") // GCC: Kuwait, UAE, Saudi Arabia, Qatar, Bahrain, Oman
    val selectedCountry: StateFlow<String> = _selectedCountry.asStateFlow()

    // Dynamic state trackers
    private val _activeGroupId = MutableStateFlow("")
    val activeGroupId: StateFlow<String> = _activeGroupId.asStateFlow()

    val activeGroupMembers = _activeGroupId.flatMapLatest { id ->
        if (id.isEmpty()) flowOf(emptyList()) else repository.getMembers(id)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val activeGroupWallet = _activeGroupId.flatMapLatest { id ->
        if (id.isEmpty()) flowOf(null) else repository.getGroupWallet(id)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    val activeGroupPayments = _activeGroupId.flatMapLatest { id ->
        if (id.isEmpty()) flowOf(emptyList()) else repository.getPayments(id)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val activeGroupTickets = _activeGroupId.flatMapLatest { id ->
        if (id.isEmpty()) flowOf(emptyList()) else repository.getGroupTickets(id)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val activeChatMessages = _activeGroupId.flatMapLatest { id ->
        repository.getChatMessages("ADMIN", id.ifEmpty { "CUSTOMER_SUPPORT" })
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            repository.seedDatabase()
            // Try to auto-detect country based on System locale (simulated)
            _selectedCountry.value = "India"
        }
    }

    // Language Toggle
    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == "English") "Telugu" else "English"
    }

    // Theme Toggle
    fun toggleTheme() {
        _darkThemeEnabled.value = !_darkThemeEnabled.value
    }

    // Country manual selection
    fun setCountry(country: String) {
        _selectedCountry.value = country
    }

    // Set Group context for dashboard/chat views
    fun selectGroup(groupId: String) {
        _activeGroupId.value = groupId
    }

    // Admin Credentials login
    fun loginAsAdmin(usernameInput: String, passwordInput: String): Boolean {
        var success = false
        _loginError.value = null
        if (usernameInput == "mananidhi_admin" && passwordInput == "Mana@Nidhi2026") {
            _currentUser.value = User(
                userId = "ADMIN_UID",
                role = "ADMIN",
                isOwner = true,
                mobile = "9988776655",
                username = "mananidhi_admin",
                passwordHash = "Mana@Nidhi2026",
                otpVerified = true,
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            success = true
        } else {
            _loginError.value = "Invalid Admin Username or Password!"
        }
        return success
    }

    // Admin Mobile OTP login emulation
    fun loginAsAdminWithOtp(mobile: String, code: String): Boolean {
        _loginError.value = null
        if (mobile == "9988776655" && code == "123456") {
            _currentUser.value = User(
                userId = "ADMIN_UID",
                role = "ADMIN",
                isOwner = true,
                mobile = "9988776655",
                username = "mananidhi_admin",
                passwordHash = "Mana@Nidhi2026",
                otpVerified = true,
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            return true
        } else {
            _loginError.value = "Incorrect OTP code matched for Admin!"
            return false
        }
    }

    // Group Credential login
    fun loginAsGroup(usernameInput: String, passwordInput: String): Boolean {
        _loginError.value = null
        val groupsList = groups.value
        val matchedGroup = groupsList.find { it.loginUsername == usernameInput && it.loginPassword == passwordInput }
        if (matchedGroup != null) {
            _currentUser.value = User(
                userId = "GROUP_${matchedGroup.groupId}",
                role = "GROUP",
                isOwner = false,
                groupName = matchedGroup.groupName,
                mobile = matchedGroup.loginMobile,
                username = matchedGroup.loginUsername,
                passwordHash = matchedGroup.loginPassword,
                otpVerified = true,
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            selectGroup(matchedGroup.groupId)
            return true
        } else {
            _loginError.value = "Invalid Group Credentials!"
            return false
        }
    }

    // Group Mobile OTP login emulation
    fun loginAsGroupWithOtp(mobile: String, code: String): Boolean {
        _loginError.value = null
        val groupsList = groups.value
        val matchedGroup = groupsList.find { it.loginMobile == mobile && code == "123456" }
        if (matchedGroup != null) {
            _currentUser.value = User(
                userId = "GROUP_${matchedGroup.groupId}",
                role = "GROUP",
                isOwner = false,
                groupName = matchedGroup.groupName,
                mobile = matchedGroup.loginMobile,
                username = matchedGroup.loginUsername,
                passwordHash = matchedGroup.loginPassword,
                otpVerified = true,
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            selectGroup(matchedGroup.groupId)
            return true
        } else {
            _loginError.value = "Incorrect OTP code matched for Group Mobile!"
            return false
        }
    }

    // Logout
    fun logout() {
        _currentUser.value = null
        _activeGroupId.value = ""
    }

    // Waiting list registration
    fun submitWaitingRegistration(
        name: String,
        mobile: String,
        plan: String,
        country: String,
        referralCode: String
    ) {
        viewModelScope.launch {
            repository.registerWaitingMember(name, mobile, plan, country, referralCode)
        }
    }

    // Group Lock toggles
    fun toggleGroupLockManual(groupId: String, isLocked: Boolean) {
        viewModelScope.launch {
            repository.updateGroupLock(groupId, isLocked)
        }
    }

    // Support ticket logic
    fun submitSupportTicket(type: String, priority: String, messageStr: String) {
        viewModelScope.launch {
            val userTitle = _currentUser.value?.groupName ?: "Guest"
            val grpId = _activeGroupId.value.ifEmpty { "ADMIN" }
            val ticket = SupportTicket(
                ticketId = "TKT_" + System.currentTimeMillis().toString().takeLast(6),
                user = userTitle,
                groupId = grpId,
                issueType = type,
                priority = priority,
                message = messageStr,
                status = "OPEN",
                createdAt = System.currentTimeMillis()
            )
            repository.submitTicket(ticket)
        }
    }

    fun updateSupportTicketStatus(ticketId: String, nextStatus: String) {
        viewModelScope.launch {
            val tList = tickets.value
            val target = tList.find { it.ticketId == ticketId }
            if (target != null) {
                dao.insertTicket(target.copy(status = nextStatus))
                repository.addNotification(
                    title = "Support Ticket Update",
                    message = "Ticket #$ticketId has been marked as $nextStatus.",
                    userId = target.groupId
                )
            }
        }
    }

    // Live real-time Chat messages
    fun sendChatMessage(msgText: String) {
        viewModelScope.launch {
            val activeG = _activeGroupId.value
            val sender = if (_currentUser.value?.role == "ADMIN") "ADMIN" else activeG
            val receiver = if (sender == "ADMIN") activeG else "ADMIN"

            val chatMsg = ChatMessage(
                messageId = "MSG_" + UUID.randomUUID().toString().take(8),
                senderId = sender,
                receiverId = receiver,
                text = msgText,
                timestamp = System.currentTimeMillis(),
                readStatus = false
            )
            repository.addChatMessage(chatMsg)
        }
    }

    // Payments Logic
    fun processMemberPaymentSimulated(memberId: String, planSelected: String, gatewayName: String, methodName: String) {
        viewModelScope.launch {
            val activeG = _activeGroupId.value
            val amount = if (planSelected == "PLAN1") 3000.0 else 6000.0
            val currency = when (_selectedCountry.value) {
                "Kuwait" -> "KWD"
                "UAE" -> "AED"
                "Saudi Arabia" -> "SAR"
                "Qatar" -> "QAR"
                "Bahrain" -> "BHD"
                "Oman" -> "OMR"
                else -> "INR"
            }
            repository.processPayment(
                memberId = memberId,
                groupId = activeG,
                amount = amount,
                country = _selectedCountry.value,
                gateway = gatewayName,
                method = methodName,
                currency = currency
            )
        }
    }

    // Manual Owner Wallet transfer
    fun withdrawOwnerEarnings(amount: Double) {
        viewModelScope.launch {
            val ow = ownerWallet.value
            if (ow != null && ow.balance >= amount) {
                repository.saveOwnerWallet(
                    ow.copy(
                        balance = ow.balance - amount,
                        transfers = ow.transfers + amount
                    )
                )
                repository.addNotification(
                    title = "Transferred Funds",
                    message = "Successfully initiated bank release for ₹$amount.",
                    userId = "ADMIN_UID"
                )
            }
        }
    }

    // Manual deposits
    fun depositManualOwner(amount: Double) {
        viewModelScope.launch {
            val ow = ownerWallet.value
            if (ow != null) {
                repository.saveOwnerWallet(
                    ow.copy(
                        balance = ow.balance + amount,
                        manualDeposits = ow.manualDeposits + amount
                    )
                )
            }
        }
    }

    // Trigger explicit winner selector
    fun approveManualWinnerDraw(groupId: String, month: Int) {
        viewModelScope.launch {
            repository.runWinnerAutomation(groupId, month)
        }
    }

    // Exact Cumulative Reduction Engine Calculation Service helper
    fun calculateLedger(planType: String): List<LedgerRow> {
        val baseContrib = if (planType == "PLAN1") 3000.0 else 6000.0
        val totalChit = baseContrib * 12.0
        val commission = totalChit * 0.02 // 720 for Plan 1, 1440 for Plan 2
        val winnerReceives = totalChit - commission

        // The exact custom split discounts defined in request:
        // Plan 2 Split discounts: M1: 131, M2: 144, M3: 160, M4: 180, M5: 206
        // For Plan 1 (which has half the commission), we split proportionately:
        // M1: 131/2 = 65, M2: 144/2 = 72, M3: 160/2 = 80, M4: 180/2 = 90, M5: 206/2 = 103
        val splitList = if (planType == "PLAN2") {
            listOf(131.0, 144.0, 160.0, 180.0, 206.0, 220.0, 250.0, 280.0, 310.0, 350.0, 400.0, 0.0)
        } else {
            listOf(65.0, 72.0, 80.0, 90.0, 103.0, 110.0, 125.0, 140.0, 155.0, 175.0, 200.0, 0.0)
        }

        val rows = mutableListOf<LedgerRow>()
        var runningCumulative = 0.0
        for (month in 1..12) {
            val currentSplit = splitList[month - 1]
            runningCumulative += currentSplit
            // Cumulative reduction rule: Member payment = base contribution - running cumulative sum
            val memberPay = maxOf(0.0, baseContrib - runningCumulative)
            rows.add(
                LedgerRow(
                    month = month,
                    totalChit = totalChit,
                    commission = commission,
                    splitDiscount = currentSplit,
                    cumulativeDiscount = runningCumulative,
                    memberPayment = memberPay,
                    winnerReceives = winnerReceives
                )
            )
        }
        return rows
    }
}
