package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Group
import com.example.ui.viewmodel.NidhiViewModel
import com.example.utils.Localizer
import com.example.ui.theme.*

@Composable
fun DashboardHub(
    viewModel: NidhiViewModel,
    onNavigateToSection: (String) -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()

    if (user?.role == "ADMIN") {
        OwnerDashboard(viewModel, onNavigateToSection)
    } else {
        GroupDashboard(viewModel, onNavigateToSection)
    }
}

@Composable
fun OwnerDashboard(
    viewModel: NidhiViewModel,
    onNavigate: (String) -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val groupsList by viewModel.groups.collectAsState()
    val waitingList by viewModel.waitingList.collectAsState()
    val wallet by viewModel.ownerWallet.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "మననిధి",
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            fontSize = 24.sp
                        )
                        Text(
                            text = Localizer.translate("admin_dashboard", language),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = GoldAccent,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        // Wallet Balance Quick View
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("OwnerWallet") }
                    .testTag("owner_wallet_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL OWNER WALLET", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("CLICK FOR WORKFLOW", color = GoldAccent, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "₹${wallet?.balance ?: 138000.0}",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Registration Fees", color = SoftGray, fontSize = 11.sp)
                            Text("₹${wallet?.registrationFees ?: 120000.0}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Total Commissions (2%)", color = SoftGray, fontSize = 11.sp)
                            Text("₹${wallet?.commission ?: 18000.0}", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Metrics Quick Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricGridCard(
                    title = "Total Groups",
                    value = groupsList.size.toString(),
                    icon = Icons.Default.Groups,
                    modifier = Modifier.weight(1f).clickable { onNavigate("GroupsList") }
                )
                MetricGridCard(
                    title = "Waiting List",
                    value = waitingList.size.toString(),
                    icon = Icons.Default.HourglassEmpty,
                    modifier = Modifier.weight(1f).clickable { onNavigate("WaitingList") }
                )
            }
        }

        // Action Links Grid
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("MANAGEMENT SUITE", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ActionIconBtn(Icons.Default.Casino, "Winner Draw") { onNavigate("WinnersControl") }
                        ActionIconBtn(Icons.Default.Insights, "Ledgers") { onNavigate("ChitPlans") }
                        ActionIconBtn(Icons.Default.SupportAgent, "Live Chat") { onNavigate("ChatScreen") }
                        ActionIconBtn(Icons.Default.Assessment, "Reports") { onNavigate("Reports") }
                    }
                }
            }
        }

        // Current Active Groups ListHeader
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE GROUPS (${groupsList.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray
                )
                Text(
                    text = "Unlock/Lock Status",
                    color = SoftGray,
                    fontSize = 11.sp
                )
            }
        }

        // Groups implementation list
        if (groupsList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No groups formed yet. Standard 12-member registrations auto-triggers group creation!",
                        color = SoftGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(groupsList) { group ->
                GroupListItem(group = group, onSelect = {
                    viewModel.selectGroup(group.groupId)
                    onNavigate("GroupDetail")
                }, onLockChanged = { isLocked ->
                    viewModel.toggleGroupLockManual(group.groupId, isLocked)
                })
            }
        }

        // Spacer
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun GroupDashboard(
    viewModel: NidhiViewModel,
    onNavigate: (String) -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val activeGroupG by viewModel.activeGroupWallet.collectAsState()
    val activeGroupDetails by viewModel.groups.collectAsState()
    val currGroup = activeGroupDetails.find { it.groupId == viewModel.activeGroupId.value }
    val membersList by viewModel.activeGroupMembers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currGroup?.groupName ?: "Savings Member Access",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Group Status: ${currGroup?.groupStatus ?: "ACTIVE"}",
                            color = if (currGroup?.groupStatus == "LOCKED") GoldAccent else Color.Green,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Verified",
                        tint = GoldAccent,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Group Wallet Highlights
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.clickable { onNavigate("GroupWallet") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("GROUP BUDGET WALLET", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "₹${activeGroupG?.balance ?: 5940.0}",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Collections", color = SoftGray, fontSize = 10.sp)
                            Text("₹${activeGroupG?.collections ?: 72000.0}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Pending Amt", color = SoftGray, fontSize = 10.sp)
                            Text("₹${activeGroupG?.pending ?: 3500.0}", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Disbursed to Winner", color = SoftGray, fontSize = 10.sp)
                            Text("₹${activeGroupG?.releases ?: 70560.0}", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Shortcuts
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("GroupPayments") }
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Payment, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pay Monthly", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("GroupSupport") }
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LiveHelp, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Get Support", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("GroupChat") }
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Live Chat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Members list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GROUP MEMBERS (${membersList.size}/12)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (currGroup?.groupStatus == "ACTIVE") {
                    Text(
                        "ADD MEMBER BEFORE LOCK (+)",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigate("AddMember") }
                    )
                } else {
                    Text(
                        "🔒 LOCKED",
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(membersList) { m ->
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m.fullName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            if (m.winnerStatus) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(GoldAccent, CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("WINNER", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(m.mobile, color = SoftGray, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (m.paymentStatus == "PAID") Color(0xFF15803D) else Color(0xFF991B1B),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = m.paymentStatus,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Paid: ${m.paidMonths} Months", color = SoftGray, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// Support components
@Composable
fun MetricGridCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = SoftGray, fontSize = 12.sp)
        }
    }
}

@Composable
fun ActionIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClicked: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClicked() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(RoyalBlueDeep, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = GoldAccent, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun GroupListItem(
    group: Group,
    onSelect: () -> Unit,
    onLockChanged: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalBlueLight),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.groupName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Plan: ${if (group.planType == "PLAN1") "₹3000" else "₹6000"}", color = SoftGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Members: ${group.currentMembers}/12", color = SoftGray, fontSize = 12.sp)
                }
            }

            // Lock toggle
            Row(verticalAlignment = Alignment.CenterVertically) {
                val isLocked = group.groupStatus == "LOCKED"
                Switch(
                    checked = isLocked,
                    onCheckedChange = { onLockChanged(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GoldAccent,
                        checkedTrackColor = RoyalBlueDeep,
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = RoyalBlueDeep
                    )
                )
            }
        }
    }
}
