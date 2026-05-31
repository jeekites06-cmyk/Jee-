package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.NidhiViewModel
import com.example.utils.Localizer

class MainActivity : ComponentActivity() {
  private val viewModel: NidhiViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val isDarkTheme by viewModel.darkThemeEnabled.collectAsState()
      val userSession by viewModel.currentUser.collectAsState()
      val language by viewModel.currentLanguage.collectAsState()

      MyApplicationTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()

        Scaffold(
          bottomBar = {
            // Display quick contextual bottom bar if user is authenticated
            if (userSession != null) {
              NavigationBar(
                containerColor = RoyalBlueDeep,
                contentColor = Color.White
              ) {
                NavigationBarItem(
                  selected = true,
                  onClick = { navController.navigate("DashboardHub") },
                  icon = { Icon(Icons.Default.Dashboard, contentDescription = null, tint = GoldAccent) },
                  label = { Text("Home", color = Color.White, fontSize = 11.sp) }
                )
                NavigationBarItem(
                  selected = false,
                  onClick = { navController.navigate("ChitPlans") },
                  icon = { Icon(Icons.Default.Calculate, contentDescription = null, tint = SoftGray) },
                  label = { Text("Ledgers", color = SoftGray, fontSize = 11.sp) }
                )
                NavigationBarItem(
                  selected = false,
                  onClick = { navController.navigate("AddMember") },
                  icon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = SoftGray) },
                  label = { Text("SignUp", color = SoftGray, fontSize = 11.sp) }
                )
                NavigationBarItem(
                  selected = false,
                  onClick = { navController.navigate("Settings") },
                  icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = SoftGray) },
                  label = { Text("Settings", color = SoftGray, fontSize = 11.sp) }
                )
              }
            }
          }
        ) { innerPadding ->
          Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
              navController = navController,
              startDestination = "Auth"
            ) {
              composable("Auth") {
                MainAuthScreen(
                  viewModel = viewModel,
                  onLoginSuccess = {
                    navController.navigate("DashboardHub") {
                      popUpTo("Auth") { inclusive = true }
                    }
                  }
                )
              }

              composable("DashboardHub") {
                DashboardHub(
                  viewModel = viewModel,
                  onNavigateToSection = { section ->
                    navController.navigate(section)
                  }
                )
              }

              composable("OwnerWallet") {
                OwnerWalletScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("GroupWallet") {
                GroupWalletScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("WaitingList") {
                WaitingListScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("WinnersControl") {
                WinnerControlScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("ChitPlans") {
                ChitPlansScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("AddMember") {
                MemberSignUpScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("GroupPayments") {
                PaymentsHubScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("GroupSupport") {
                SupportCenterScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("GroupChat") {
                LiveChatScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("ChatScreen") {
                LiveChatScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("Reports") {
                ReportsScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }

              composable("Settings") {
                SettingsScreen(
                  viewModel = viewModel,
                  onBack = { navController.popBackStack() }
                )
              }
            }
          }
        }
      }
    }
  }
}
