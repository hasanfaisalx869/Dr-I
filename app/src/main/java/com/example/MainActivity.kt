package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ui.MainViewModel
import com.example.ui.components.CarePulseBottomBar
import com.example.ui.components.CarePulseTopBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DoctorProfileScreen
import com.example.ui.screens.EmergencySOSScreen
import com.example.ui.screens.HealthRecordsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SymptomCheckerScreen
import com.example.ui.theme.CarePulseTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by mainViewModel.themeMode.collectAsState()
            CarePulseTheme(themeMode = themeMode) {
                CarePulseApp(viewModel = mainViewModel)
            }
        }
    }
}

@Composable
fun CarePulseApp(viewModel: MainViewModel) {
    var currentRoute by remember { mutableStateOf("splash") }
    var selectedBottomTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    SurfaceContent(
        currentRoute = currentRoute,
        selectedBottomTab = selectedBottomTab,
        onNavigateTo = { route -> currentRoute = route },
        onSelectBottomTab = { tab ->
            selectedBottomTab = tab
            currentRoute = "main"
        },
        viewModel = viewModel
    )
}

@Composable
fun SurfaceContent(
    currentRoute: String,
    selectedBottomTab: Int,
    onNavigateTo: (String) -> Unit,
    onSelectBottomTab: (Int) -> Unit,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = currentRoute,
            animationSpec = tween(300),
            label = "screen_transition"
        ) { route ->
            when (route) {
                "splash" -> {
                    SplashScreen(
                        onSplashFinished = { onNavigateTo("onboarding") }
                    )
                }

                "onboarding" -> {
                    OnboardingScreen(
                        onGetStartedClick = { onNavigateTo("login") },
                        onSignInClick = { onNavigateTo("login") }
                    )
                }

                "login" -> {
                    LoginScreen(
                        onLoginSuccess = { onNavigateTo("main") },
                        onBackToOnboarding = { onNavigateTo("onboarding") }
                    )
                }

                "doctor_profile" -> {
                    DoctorProfileScreen(
                        viewModel = viewModel,
                        doctor = viewModel.selectedDoctor.value,
                        onBack = { onNavigateTo("main") }
                    )
                }

                "notifications" -> {
                    NotificationsScreen(
                        viewModel = viewModel,
                        onBack = { onNavigateTo("main") }
                    )
                }

                "emergency_sos" -> {
                    EmergencySOSScreen(
                        onBack = { onNavigateTo("main") }
                    )
                }

                "main" -> {
                    Scaffold(
                        topBar = {
                            CarePulseTopBar(
                                unreadNotificationCount = 2,
                                themeMode = themeMode,
                                onThemeToggle = { viewModel.cycleThemeMode() },
                                onNotificationClick = { onNavigateTo("notifications") },
                                onProfileClick = { onSelectBottomTab(4) }
                            )
                        },
                        bottomBar = {
                            CarePulseBottomBar(
                                selectedTab = selectedBottomTab,
                                onTabSelected = { tab -> onSelectBottomTab(tab) }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (selectedBottomTab) {
                                0 -> DashboardScreen(
                                    onNavigateToSos = { onNavigateTo("emergency_sos") },
                                    onNavigateToAssistant = { onSelectBottomTab(1) },
                                    onNavigateToSchedule = { onSelectBottomTab(2) },
                                    onNavigateToDoctor = { onSelectBottomTab(2) },
                                    onOpenWellnessArticle = {
                                        Toast.makeText(context, "Opening Wellness Guide...", Toast.LENGTH_SHORT).show()
                                    }
                                )

                                1 -> SymptomCheckerScreen(
                                    viewModel = viewModel,
                                    onNavigateToDoctor = { onSelectBottomTab(2) },
                                    onBack = { onSelectBottomTab(0) }
                                )

                                2 -> ScheduleScreen(
                                    viewModel = viewModel,
                                    onDoctorSelected = { doc ->
                                        viewModel.selectDoctor(doc)
                                        onNavigateTo("doctor_profile")
                                    }
                                )

                                3 -> HealthRecordsScreen(
                                    viewModel = viewModel
                                )

                                4 -> ProfileScreen(
                                    themeMode = themeMode,
                                    onThemeModeSelected = { mode -> viewModel.setThemeMode(mode) },
                                    onSignOut = { onNavigateTo("login") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
