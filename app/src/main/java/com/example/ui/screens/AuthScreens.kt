package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.ui.viewmodel.NidhiViewModel
import com.example.utils.Localizer
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAuthScreen(
    viewModel: NidhiViewModel,
    onLoginSuccess: () -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val errorMessage by viewModel.loginError.collectAsState()

    var isOwnerLogin by remember { mutableStateOf(true) }
    var useOtpMode by remember { mutableStateOf(false) }

    // Inputs
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mobileNum by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalBlueDeep, RoyalBlueLight)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Logo Setup
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1D4ED8))
                        )
                    )
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Logo",
                    tint = GoldAccent,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = Localizer.translate("app_name", language),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent,
                textAlign = TextAlign.Center
            )
            Text(
                text = Localizer.translate("tagline", language),
                fontSize = 14.sp,
                color = SoftGray,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Role Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalBlueDeep.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        isOwnerLogin = true
                        otpSent = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwnerLogin) GoldAccent else Color.Transparent,
                        contentColor = if (isOwnerLogin) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("select_owner_tab")
                ) {
                    Text(Localizer.translate("owner_login", language), fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        isOwnerLogin = false
                        otpSent = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isOwnerLogin) GoldAccent else Color.Transparent,
                        contentColor = if (!isOwnerLogin) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("select_group_tab")
                ) {
                    Text(Localizer.translate("group_login", language), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Card Form Container
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueLight.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isOwnerLogin) "OWNER PORTAL" else "SAVINGS GROUP ACCESS",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!useOtpMode) {
                        // Username/Password Fields
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text(Localizer.translate("username", language), color = SoftGray) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = GoldAccent) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = GoldAccent,
                                unfocusedIndicatorColor = SoftGray
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("username_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(Localizer.translate("password", language), color = SoftGray) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = GoldAccent,
                                unfocusedIndicatorColor = SoftGray
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("password_input")
                        )
                    } else {
                        // OTP fields
                        OutlinedTextField(
                            value = mobileNum,
                            onValueChange = { mobileNum = it },
                            label = { Text(Localizer.translate("phone", language), color = SoftGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = GoldAccent) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = GoldAccent,
                                unfocusedIndicatorColor = SoftGray
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("mobile_input")
                        )

                        if (otpSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it },
                                label = { Text(Localizer.translate("otp", language), color = SoftGray) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = GoldAccent) },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = GoldAccent,
                                    unfocusedIndicatorColor = SoftGray
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("otp_input")
                            )
                        }
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Main Action button
                    Button(
                        onClick = {
                            if (!useOtpMode) {
                                val ok = if (isOwnerLogin) {
                                    viewModel.loginAsAdmin(username, password)
                                } else {
                                    viewModel.loginAsGroup(username, password)
                                }
                                if (ok) onLoginSuccess()
                            } else {
                                if (!otpSent) {
                                    // Emulate OTP send
                                    otpSent = true
                                } else {
                                    // Emulate Verification
                                    val ok = if (isOwnerLogin) {
                                        viewModel.loginAsAdminWithOtp(mobileNum, otpCode)
                                    } else {
                                        viewModel.loginAsGroupWithOtp(mobileNum, otpCode)
                                    }
                                    if (ok) onLoginSuccess()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_login")
                    ) {
                        val btnLabel = if (!useOtpMode) {
                            Localizer.translate("login", language)
                        } else {
                            if (!otpSent) "Request Phone OTP" else "Verify Code & LogIn"
                        }
                        Text(btnLabel, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Alternate mode trigger
                    Text(
                        text = if (!useOtpMode) {
                            Localizer.translate("otp_login_desc", language)
                        } else {
                            Localizer.translate("use_credential", language)
                        },
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable {
                                useOtpMode = !useOtpMode
                                otpSent = false
                            }
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Demo Credentials helper to make app highly-testable instantly
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueDeep.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💡 Demo Master Logins:", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Owner Admin: mananidhi_admin / Mana@Nidhi2026\nOTP Logic phone: 9988776655, code: 123456\nGroup: group_elite / Password123\nOTP Logic phone: 9112233445, code: 123456",
                        color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center, lineHeight = 14.sp)
                }
            }
        }
    }
}
