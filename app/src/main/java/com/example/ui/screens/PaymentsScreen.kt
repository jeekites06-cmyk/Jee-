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
fun PaymentsHubScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val country by viewModel.selectedCountry.collectAsState()
    val membersList by viewModel.activeGroupMembers.collectAsState()

    var selectedMemberId by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("") }
    var gatewayName by remember { mutableStateOf("") }

    var paymentExecutedMsg by remember { mutableStateOf("") }
    var showSuccessCard by remember { mutableStateOf(false) }

    val countriesList = listOf("India", "Kuwait", "UAE", "Saudi Arabia", "Qatar", "Bahrain", "Oman")

    // Automatic selections depending on Country selection
    val availableMethods = when (country) {
        "India" -> listOf("UPI (GooglePay/PhonePe)", "Paytm Wallet", "Bank Transfer", "Cash Entry")
        "Kuwait" -> listOf("KNET Debit Card", "Visa Debit", "Mastercard")
        "UAE" -> listOf("Apple Pay", "Google Pay", "Visa Card", "Mastercard")
        "Saudi Arabia" -> listOf("Mada Debit Card", "Apple Pay", "Visa Card", "Mastercard")
        "Qatar" -> listOf("QPay Payment", "Debit Card", "Visa / Mastercard")
        "Bahrain" -> listOf("BenefitPay", "Debit Card", "Mastercard")
        "Oman" -> listOf("OmanNet Portal", "Debit Card", "Visa Card")
        else -> listOf("UPI QR Code", "Debit Card")
    }

    val suggestedGateway = when (country) {
        "India" -> "Razorpay SDK Core API"
        "Kuwait", "Qatar", "Oman" -> "MyFatoorah Multi-GCC Gateway"
        "UAE", "Saudi Arabia", "Bahrain" -> "Tap Payments Integration"
        else -> "Razorpay Gateway Layer"
    }

    if (selectedMemberId.isEmpty() && membersList.isNotEmpty()) {
        selectedMemberId = membersList.first().memberId
    }

    if (paymentMethod.isEmpty() && availableMethods.isNotEmpty()) {
        paymentMethod = availableMethods.first()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ToolBar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = Localizer.translate("payments", language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Country Selection block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MULTI-COUNTRY SMART LAYER",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Auto configures localized checkouts, currency equivalents, and compliance gateways.",
                        color = SoftGray,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Detect/Select country manually:", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Display some of countries
                        val displayCountries = countriesList.take(4)
                        for (c in displayCountries) {
                            val isSel = country == c
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSel) GoldAccent else RoyalBlueDeep,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        viewModel.setCountry(c)
                                        paymentMethod = "" // Reset
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = c,
                                    color = if (isSel) Color.Black else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showSuccessCard) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PriceCheck, contentDescription = null, tint = Color.Green, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("PAYMENT RECONCILED!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(paymentExecutedMsg, color = Color.LightGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showSuccessCard = false },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                        ) {
                            Text("Make Another Payment", color = Color.Black)
                        }
                    }
                }
            }
        } else {
            // Main Checkout form
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "SECURE GLOBAL CHECKOUT GATEWAY",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        // Member Selector
                        Text("Select Payer Member:", color = Color.White, fontSize = 12.sp)
                        if (membersList.isEmpty()) {
                            Text("No members gathered in this group yet.", color = SoftGray, fontSize = 12.sp)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (m in membersList.take(3)) {
                                    val isSelected = selectedMemberId == m.memberId
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isSelected) GoldAccent else RoyalBlueDeep,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedMemberId = m.memberId }
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = m.fullName.take(12),
                                            color = if (isSelected) Color.Black else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Gateway abstraction layer info
                        Text("Abstracted Gateway Routing:", color = Color.White, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalBlueDeep, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(suggestedGateway, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Full PCI-DSS Compliance Shielded", color = SoftGray, fontSize = 10.sp)
                                }
                            }
                        }

                        // Localized methods selector
                        Text("Choose Localized Method:", color = Color.White, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (mth in availableMethods.take(3)) {
                                val isMthSelected = paymentMethod == mth
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isMthSelected) GoldAccent else RoyalBlueDeep,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { paymentMethod = mth }
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = mth,
                                        color = if (isMthSelected) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Charge Button
                        Button(
                            onClick = {
                                if (selectedMemberId.isNotEmpty() && paymentMethod.isNotEmpty()) {
                                    val checkedMem = membersList.find { it.memberId == selectedMemberId }
                                    viewModel.processMemberPaymentSimulated(
                                        memberId = selectedMemberId,
                                        planSelected = checkedMem?.planType ?: "PLAN2",
                                        gatewayName = suggestedGateway,
                                        methodName = paymentMethod
                                    )
                                    paymentExecutedMsg = "Credit successfully posted to Group Wallet. Registration commissions, referral credits (₹100), and transaction logs auto synchronized with secure databases."
                                    showSuccessCard = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("process_payment_button")
                        ) {
                            Text(
                                text = "AUTHORIZE SECURE PAYMENT",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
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
