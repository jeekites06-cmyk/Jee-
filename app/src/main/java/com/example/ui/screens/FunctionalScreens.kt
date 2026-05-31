package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NidhiViewModel
import com.example.ui.viewmodel.LedgerRow
import com.example.utils.Localizer
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChitPlansScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    var selectedPlanType by remember { mutableStateOf("PLAN2") } // "PLAN1" (3000) or "PLAN2" (6000)
    val ledgerRows = viewModel.calculateLedger(selectedPlanType)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top ToolBar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = "Chit Calculation Engine",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Plan Selector Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedPlanType == "PLAN1") RoyalBlueLight else RoyalBlueLight.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedPlanType = "PLAN1" }
                        .testTag("select_plan1")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PLAN 1 (SILVER)", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹3,000 /Mo", color = if (selectedPlanType == "PLAN1") GoldAccent else Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("12 Months • Reg: ₹6,000", color = SoftGray, fontSize = 11.sp)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedPlanType == "PLAN2") RoyalBlueLight else RoyalBlueLight.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedPlanType = "PLAN2" }
                        .testTag("select_plan2")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PLAN 2 (GOLD MASTER)", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹6,000 /Mo", color = if (selectedPlanType == "PLAN2") GoldAccent else Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("12 Months • Reg: ₹6,000", color = SoftGray, fontSize = 11.sp)
                    }
                }
            }
        }

        // Formula Math explanation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📐 BUSINESS CALCULATION POLICIES", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• 2% Owner Commission: Deducted from total chit value prior to disbursing winner dividend.\n" +
                               "• Custom Split logic: Total commission amount split across remaining months.\n" +
                               "• Cumulative Reduction rule: Member's monthly payment reduces cumulatively based on running sum of splitting discounts.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Ledger Matrix Headers
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalBlueLight, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Month", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.5f))
                Text("Discount", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(2f))
                Text("Cumul. Disc", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(2.5f))
                Text("Contrib.", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(2f), textAlign = TextAlign.End)
                Text("Winner Receives", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(3f), textAlign = TextAlign.End)
            }
        }

        // Ledger values
        items(ledgerRows) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (row.month % 2 == 0) RoyalBlueLight.copy(alpha = 0.5f) else Color.Transparent)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("M-${row.month}", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                Text("₹${row.splitDiscount.toInt()}", color = SoftGray, fontSize = 12.sp, modifier = Modifier.weight(2f))
                Text("₹${row.cumulativeDiscount.toInt()}", color = SoftGray, fontSize = 12.sp, modifier = Modifier.weight(2.5f))
                Text("₹${row.memberPayment.toInt()}", color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(2f), textAlign = TextAlign.End)
                Text("₹${row.winnerReceives.toInt()}", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(3f), textAlign = TextAlign.End)
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinnerControlScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val groupsList by viewModel.groups.collectAsState()
    val winnersList by viewModel.allWinners.collectAsState()

    var selectedGroupId by remember { mutableStateOf("") }
    var currentMonthInput by remember { mutableStateOf("1") }
    var releaseResultMsg by remember { mutableStateOf("") }

    if (selectedGroupId.isEmpty() && groupsList.isNotEmpty()) {
        selectedGroupId = groupsList.first().groupId
    }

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
                    text = "Winner Drawer Panel",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Draw selection Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TRIGGER MONTHLY AUTOMATION DRAW", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Select Target Group:", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))

                    if (groupsList.isEmpty()) {
                        Text("No active locked groups are currently eligible.", color = SoftGray, fontSize = 12.sp)
                    } else {
                        // Simulating a custom selection dropdown via inline chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (g in groupsList) {
                                val isSelected = selectedGroupId == g.groupId
                                Column(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) GoldAccent else RoyalBlueDeep,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedGroupId = g.groupId }
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = g.groupName.take(15) + "...",
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = currentMonthInput,
                        onValueChange = { currentMonthInput = it },
                        label = { Text("Chit Cycle Month (1-12)", color = SoftGray) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val targetM = currentMonthInput.toIntOrNull() ?: 1
                            if (selectedGroupId.isNotEmpty()) {
                                viewModel.approveManualWinnerDraw(selectedGroupId, targetM)
                                releaseResultMsg = "Automation Draw Completed! Winner selected fairly. Check updated histories below."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("trigger_winner_draw")
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AUTO DRAW & DISBURSE FUNDS", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    if (releaseResultMsg.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(releaseResultMsg, color = Color.Green, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        item {
            Text(
                text = "HISTORICAL WINNER LOGS",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }

        if (winnersList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No winners generated yet.",
                        color = SoftGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(winnersList) { win ->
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
                            Text(
                                text = "Month ${win.month} Winner Selected",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Disbursed dividend: ₹${win.winnerReceived}",
                                color = SoftGray,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(GoldAccent, RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("COMMISSION ₹${win.commission.toInt()}", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberSignUpScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val countries = listOf("India", "Kuwait", "UAE", "Saudi Arabia", "Qatar", "Bahrain", "Oman")

    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var referCode by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf("PLAN2") }
    var selectedCountry by remember { mutableStateOf("India") }

    // OTP security flow verification step
    var isOtpRequested by remember { mutableStateOf(false) }
    var verificationOtpCode by remember { mutableStateOf("") }
    var registerSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    text = "Member Registration",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Auto creation note
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(Localizer.translate("auto_group_title", language), fontWeight = FontWeight.Bold, color = GoldAccent, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Localizer.translate("auto_group_desc", language),
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        if (registerSuccess) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Green, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("REGISTRATION SUCCESS!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "OTP verified. Member is listed on waiting stream. If 12 registrations compile, a locked savings group auto deploys!",
                            color = SoftGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                registerSuccess = false
                                isOtpRequested = false
                                name = ""
                                mobile = ""
                                address = ""
                                referCode = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                        ) {
                            Text("Add Another Member", color = Color.Black)
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                        if (!isOtpRequested) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name", color = SoftGray) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = mobile,
                                onValueChange = { mobile = it },
                                label = { Text("Mobile Number", color = SoftGray) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Physical Address", color = SoftGray) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = referCode,
                                onValueChange = { referCode = it },
                                label = { Text("Sponsor referral mobile (Optional)", color = SoftGray) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Plan Selector
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Desired Plan Type:", color = Color.White, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { selectedPlan = "PLAN1" },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (selectedPlan == "PLAN1") GoldAccent else RoyalBlueDeep)
                                ) {
                                    Text("Plan 1 (3000)", color = if (selectedPlan == "PLAN1") Color.Black else Color.White)
                                }
                                Button(
                                    onClick = { selectedPlan = "PLAN2" },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (selectedPlan == "PLAN2") GoldAccent else RoyalBlueDeep)
                                ) {
                                    Text("Plan 2 (6000)", color = if (selectedPlan == "PLAN2") Color.Black else Color.White)
                                }
                            }

                            // Country Selector Row
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Operating Country:", color = Color.White, fontSize = 12.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val cGrid = countries.take(4) // display key ones
                                for (c in cGrid) {
                                    val isCSelected = selectedCountry == c
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isCSelected) GoldAccent else RoyalBlueDeep,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedCountry = c }
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = cIndexLabel(c),
                                            color = if (isCSelected) Color.Black else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (name.isNotEmpty() && mobile.isNotEmpty()) {
                                        isOtpRequested = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_reg_request")
                            ) {
                                Text("Send Verification OTP SMS", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            // SMS verification code inputs
                            Text("🔐 Firebase OTP verification screen:", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("OTP message sent to $mobile. Use demo verify code: 123456", color = SoftGray, fontSize = 11.sp)

                            OutlinedTextField(
                                value = verificationOtpCode,
                                onValueChange = { verificationOtpCode = it },
                                label = { Text("Verification OTP Code", color = SoftGray) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("otp_verify_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (verificationOtpCode == "123456") {
                                        viewModel.submitWaitingRegistration(name, mobile, selectedPlan, selectedCountry, referCode)
                                        registerSuccess = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verify_otp_button")
                            ) {
                                Text("COMPLETE & SIGNUP", color = Color.Black, fontWeight = FontWeight.Bold)
                            }

                            TextButton(onClick = { isOtpRequested = false }) {
                                Text("< Change Details", color = GoldAccent)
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

private fun cIndexLabel(fullname: String): String {
    return when (fullname) {
        "Kuwait" -> "KWT 🇰🇼"
        "UAE" -> "UAE 🇦🇪"
        "Saudi Arabia" -> "KSA 🇸🇦"
        "Qatar" -> "QTR 🇶🇦"
        "Bahrain" -> "BHR 🇧🇭"
        "Oman" -> "OMN 🇴🇲"
        else -> "IND 🇮🇳"
    }
}
