package com.example.ui.screens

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
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerWalletScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val wallet by viewModel.ownerWallet.collectAsState()
    val allPaymentsList by viewModel.allPayments.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "REGISTRATION", "COMMISSION"

    // Deposit state
    var showDepositDialog by remember { mutableStateOf(false) }
    var inputAmount by remember { mutableStateOf("") }

    // Withdrawal State
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var withdrawAmountInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldAccent)
                }
                Text(
                    text = "Owner Wallet Ledger",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Live Balance Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("NET WALLET BALANCE", color = SoftGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${wallet?.balance ?: 138000.0}",
                        color = GoldAccent,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Registration Fees", color = SoftGray, fontSize = 11.sp)
                            Text("₹${wallet?.registrationFees ?: 120000.0}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Commission Pool (2%)", color = SoftGray, fontSize = 11.sp)
                            Text("₹${wallet?.commission ?: 18000.0}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showWithdrawDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WithDraw", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showDepositDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueDeep),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Credit", color = Color.White)
                        }
                    }
                }
            }
        }

        // Search & Filter Box
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search transaction reference...", color = SoftGray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = GoldAccent,
                        unfocusedIndicatorColor = SoftGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Chips Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("ALL", "Cash", "UPI", "KNET")
                    for (f in filters) {
                        val isSel = selectedFilter == f
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSel) GoldAccent else RoyalBlueLight,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedFilter = f }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = f,
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "TRANSACTION LEDGER HISTORY",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }

        // Seeded/Real actions listing
        val filterList = allPaymentsList.filter { pay ->
            (searchQuery.isEmpty() || pay.memberId.contains(searchQuery, true) || pay.gateway.contains(searchQuery, true)) &&
            (selectedFilter == "ALL" || pay.method.equals(selectedFilter, ignoreCase = true))
        }

        if (filterList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No transaction records found matching filter constraints.",
                        color = SoftGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filterList) { item ->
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(RoyalBlueDeep, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.amount > 20000) Icons.Default.Savings else Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = GoldAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Member: ${item.memberId.substringBefore("_")}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "TXN: ${item.transactionId} • ${item.country}",
                                    color = SoftGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+₹${item.amount}",
                                color = Color.Green,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.method,
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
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

    // Dialogs
    if (showDepositDialog) {
        AlertDialog(
            onDismissRequest = { showDepositDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val dVal = inputAmount.toDoubleOrNull() ?: 0.0
                        if (dVal > 0) {
                            viewModel.depositManualOwner(dVal)
                        }
                        showDepositDialog = false
                        inputAmount = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Deposit", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            title = { Text("Deposit Manual Credits", color = GoldAccent) },
            text = {
                Column {
                    Text("Add cash or manual reserves to the central Nidhi vault:", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("Amount (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            },
            containerColor = RoyalBlueLight
        )
    }

    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val wVal = withdrawAmountInput.toDoubleOrNull() ?: 0.0
                        if (wVal > 0) {
                            viewModel.withdrawOwnerEarnings(wVal)
                        }
                        showWithdrawDialog = false
                        withdrawAmountInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Approve Payout", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            title = { Text("Bank Transfer Release", color = GoldAccent) },
            text = {
                Column {
                    Text("Withdraw commissions directly to linked corporate bank account:", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = withdrawAmountInput,
                        onValueChange = { withdrawAmountInput = it },
                        label = { Text("Amount (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            },
            containerColor = RoyalBlueLight
        )
    }
}

@Composable
fun GroupWalletScreen(
    viewModel: NidhiViewModel,
    onBack: () -> Unit
) {
    val activeGroupG by viewModel.activeGroupWallet.collectAsState()
    val groupPayments by viewModel.activeGroupPayments.collectAsState()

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
                    text = "Group Wallet Balance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        // Live Balance View (Read Only)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("CURRENT NET SAVINGS BALANCE", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${activeGroupG?.balance ?: 5940.0}",
                        color = Color.Green,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Collections", color = SoftGray, fontSize = 11.sp)
                            Text("₹${activeGroupG?.collections ?: 72000.0}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Pending Collection Pool", color = SoftGray, fontSize = 11.sp)
                            Text("₹${activeGroupG?.pending ?: 3500.0}", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalBlueDeep, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "ℹ️ Note: This wallet represents collective monthly funds. Winner releases and commission transfers are fully managed on the Owner dashboard.",
                            color = SoftGray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "GROUP PAYMENT HISTORY",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }

        if (groupPayments.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No payments parsed for this group yet.",
                        color = SoftGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(groupPayments) { pay ->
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
                                text = "Paid via: ${pay.gateway}",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Method: ${pay.method} • ID: ${pay.transactionId}",
                                color = SoftGray,
                                fontSize = 11.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${pay.amount}",
                                color = Color.Green,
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
