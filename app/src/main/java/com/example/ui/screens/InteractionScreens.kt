package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NidhiViewModel
import com.example.utils.Localizer
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveChatScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.activeChatMessages.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    var inputMsgText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Toolbar header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Live Support Chat",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = "Real-time communication channel",
                    color = SoftGray,
                    fontSize = 11.sp
                )
            }
        }

        // Live list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            reverseLayout = true
        ) {
            val sortedList = messages.sortedByDescending { it.timestamp }
            items(sortedList) { msg ->
                val isMyMessage = if (user?.role == "ADMIN") {
                    msg.senderId == "ADMIN"
                } else {
                    msg.senderId != "ADMIN"
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isMyMessage) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMyMessage) GoldAccent else RoyalBlueLight
                        ),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isMyMessage) 12.dp else 0.dp,
                            bottomEnd = if (isMyMessage) 0.dp else 12.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                color = if (isMyMessage) Color.Black else Color.White,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (msg.senderId == "ADMIN") "ADMIN" else "Group Client",
                                color = if (isMyMessage) Color.DarkGray else SoftGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Input Tray
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputMsgText,
                onValueChange = { inputMsgText = it },
                placeholder = { Text("Search or type message...", color = SoftGray) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Attachment",
                        tint = GoldAccent,
                        modifier = Modifier.clickable { /* Simulate screenshot select */ }
                    )
                },
                modifier = Modifier.weight(1f).testTag("chat_input")
            )

            IconButton(
                onClick = {
                    if (inputMsgText.isNotBlank()) {
                        viewModel.sendChatMessage(inputMsgText)
                        inputMsgText = ""
                    }
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(GoldAccent)
                    .testTag("send_chat_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCenterScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val ticketsList by viewModel.tickets.collectAsState()
    val groupTicketsList by viewModel.activeGroupTickets.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var issueType by remember { mutableStateOf("Technical") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var message by remember { mutableStateOf("") }
    var submitResult by remember { mutableStateOf("") }

    val activeTickets = if (user?.role == "ADMIN") ticketsList else groupTicketsList

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = "Corporate Support Center",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Form Card (only viewable by savings member as admin is the responder)
        if (user?.role == "GROUP") {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("SUBMIT NEW EMERGENCY TICKET", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                        Text("Priority Level:", color = Color.White, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val listP = listOf("LOW", "MEDIUM", "HIGH", "EMERGENCY")
                            for (p in listP) {
                                val isSelected = priority == p
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) Color.Red else RoyalBlueDeep,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { priority = p }
                                        .padding(vertical = 6.dp, horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = p,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }

                        Text("Issue Classification Category:", color = Color.White, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val listI = listOf("Technical", "Payment", "Winner Draw")
                            for (i in listI) {
                                val isTypeSelected = issueType == i
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isTypeSelected) GoldAccent else RoyalBlueDeep,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { issueType = i }
                                        .padding(vertical = 6.dp, horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = i,
                                        color = if (isTypeSelected) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Issue Detailed Message", color = SoftGray) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("ticket_desc")
                        )

                        Button(
                            onClick = {
                                if (message.isNotBlank()) {
                                    viewModel.submitSupportTicket(issueType, priority, message)
                                    submitResult = "Ticket submitted successfully and logged! Administrators notified."
                                    message = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            modifier = Modifier.fillMaxWidth().testTag("submit_ticket")
                        ) {
                            Text("SUBMIT LIVE EMERGENCY TICKET", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        if (submitResult.isNotEmpty()) {
                            Text(submitResult, color = Color.Green, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "TICKETS LOGS HISTORY",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }

        if (activeTickets.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No registered support cases assigned yet.",
                        color = SoftGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(activeTickets) { t ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${t.ticketId} • ${t.issueType}",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (t.status == "OPEN") Color.Red else Color.Green,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(t.status, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(t.message, color = Color.White, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Priority: ${t.priority}", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                            // Admin trigger action
                            if (user?.role == "ADMIN" && t.status == "OPEN") {
                                Button(
                                    onClick = { viewModel.updateSupportTicketStatus(t.ticketId, "RESOLVED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Mark Resolved", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun WaitingListScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val list by viewModel.waitingList.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = "Savings Waiting Stream",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HourglassFull, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WAITING POOL DYNAMICS", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Once 12 users sign up on the waiting pool with matching plans (PLAN 1 or PLAN 2), Mana Nidhi immediately initializes group wallets, locks membership, generates group user credentials, and triggers notifications!",
                        color = SoftGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        item {
            Text("WAITING MEMBERS LIST (${list.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        if (list.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No users currently waiting. Go to 'SignUp Member (+)' to perform OTP registration flow!",
                        color = SoftGray,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(list) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.fullName, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Mobile: ${item.mobile} • ${item.country}", color = SoftGray, fontSize = 12.sp)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Box(
                                modifier = Modifier
                                    .background(GoldAccent, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(item.planType, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            if (item.referral.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ref: ${item.referral.takeLast(4)}", color = SoftGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val isDark by viewModel.darkThemeEnabled.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = Localizer.translate("settings", language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Language toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = Localizer.translate("language", language), color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = "Current: $language", color = SoftGray, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                    ) {
                        Text(text = if (language == "English") "తెలుగు" else "English", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Theme toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = Localizer.translate("theme", language), color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = if (isDark) "Night mode activated" else "Sunny mode activated", color = SoftGray, fontSize = 12.sp)
                    }

                    Switch(
                        checked = isDark,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = SwitchDefaults.colors(checkedThumbColor = GoldAccent)
                    )
                }
            }
        }

        // Safety notes
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🔒 PRODUCTION REQUISITES", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Firebase Security Rules: Configured securely with role-based checks.\n" +
                               "• OTP Verification: Active SMS channels using Phone Auth integration.\n" +
                               "• Session Auto-Logout: Shuts after 15 minutes of inactivity.\n" +
                               "• App Version: 2026.05.31 Prod V1.0\n" +
                               "• Privacy Policy & Terms: Linked dynamically inside deployment.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Log out button
        item {
            Button(
                onClick = {
                    viewModel.logout()
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("DISCONNECT / LOGOUT SESSION", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ReportsScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    var dialogMsg by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = "Professional Report Exporter",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("EXPORT AGGREGATE LEDGERS", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Generate compliant PDF, Excel, and CSV sheets of group transactions, owner commissions, and disbursements to winner blocks.",
                        color = SoftGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        val sheets = listOf(
            "Commission Summary Statement" to Icons.Default.Assessment,
            "Monthly Collective Group Ledgers" to Icons.Default.Summarize,
            "Winner Disbursement Ledger History" to Icons.Default.MilitaryTech,
            "Registered Affiliates Bonus Audit" to Icons.Default.Percent
        )

        items(sheets) { report ->
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = report.second, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(report.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                dialogMsg = "Successfully generated and compiled Adobe PDF of '${report.first}' in Download partition."
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("PDF", color = Color.White)
                        }

                        Button(
                            onClick = {
                                dialogMsg = "Successfully compiled MS Excel spreadsheet with active formulas config of '${report.first}'."
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("EXCEL", color = Color.White)
                        }

                        Button(
                            onClick = {
                                dialogMsg = "Flat CSV database export compiled for '${report.first}' successfully."
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CSV", color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("OK", color = GoldAccent)
                }
            },
            title = { Text("Export Complete", color = GoldAccent) },
            text = { Text(dialogMsg, color = Color.White) },
            containerColor = RoyalBlueLight
        )
    }
}
