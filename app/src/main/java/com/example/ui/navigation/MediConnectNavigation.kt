package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.UserProfile
import com.example.data.repository.MediConnectRepository
import com.example.data.repository.MediConnectRepositoryImpl
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.booking.BookingScreen
import com.example.ui.booking.BookingViewModel
import com.example.ui.discovery.DoctorDiscoveryScreen
import com.example.ui.discovery.DoctorDiscoveryViewModel
import com.example.ui.history.MedicalHistoryScreen
import com.example.ui.history.MedicalHistoryViewModel
import com.example.ui.symptom.SymptomCheckerScreen
import com.example.ui.symptom.SymptomCheckerViewModel
import kotlinx.coroutines.launch

sealed interface NavigationDest {
    object Authenticate : NavigationDest
    object MainDashboard : NavigationDest
    data class AppointmentBooking(val doctor: Doctor) : NavigationDest
}

enum class DashboardTab {
    DASHBOARD,
    DISCOVER,
    SYMPTOM_CHECKER,
    VAULT
}

@Composable
fun MediConnectNavigation(
    authViewModel: AuthViewModel,
    discoveryViewModel: DoctorDiscoveryViewModel,
    bookingViewModel: BookingViewModel,
    symptomViewModel: SymptomCheckerViewModel,
    historyViewModel: MedicalHistoryViewModel,
    repository: MediConnectRepository = MediConnectRepositoryImpl()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    var currentDest by remember { mutableStateOf<NavigationDest>(NavigationDest.Authenticate) }

    // Redirect to Authenticate if user is null, otherwise navigate to Dashboard
    LaunchedEffect(currentUser) {
        currentDest = if (currentUser == null) {
            NavigationDest.Authenticate
        } else {
            NavigationDest.MainDashboard
        }
    }

    when (val dest = currentDest) {
        is NavigationDest.Authenticate -> {
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = { profile ->
                    currentDest = NavigationDest.MainDashboard
                },
                modifier = Modifier.testTag("auth_screen_gate")
            )
        }
        is NavigationDest.MainDashboard -> {
            val user = currentUser ?: return
            MainDashboardScreen(
                currentUser = user,
                discoveryViewModel = discoveryViewModel,
                symptomViewModel = symptomViewModel,
                historyViewModel = historyViewModel,
                onSignOut = {
                    authViewModel.signOut()
                },
                onNavigateToBooking = { doctor ->
                    currentDest = NavigationDest.AppointmentBooking(doctor)
                },
                repository = repository,
                modifier = Modifier.testTag("dashboard_screen_gate")
            )
        }
        is NavigationDest.AppointmentBooking -> {
            val user = currentUser ?: return
            bookingViewModel.setDoctor(dest.doctor)
            BookingScreen(
                viewModel = bookingViewModel,
                currentUser = user,
                onBack = { currentDest = NavigationDest.MainDashboard },
                onBookingSuccess = { currentDest = NavigationDest.MainDashboard },
                modifier = Modifier.testTag("booking_screen_gate")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(
    currentUser: UserProfile,
    discoveryViewModel: DoctorDiscoveryViewModel,
    symptomViewModel: SymptomCheckerViewModel,
    historyViewModel: MedicalHistoryViewModel,
    onSignOut: () -> Unit,
    onNavigateToBooking: (Doctor) -> Unit,
    repository: MediConnectRepository,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(DashboardTab.DASHBOARD) }
    
    // Track local appointments real-time
    var upcomingAppointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
    val scope = rememberCoroutineScope()

    // Query appointments when focused on home dashboard
    LaunchedEffect(selectedTab, currentUser) {
        if (selectedTab == DashboardTab.DASHBOARD) {
            scope.launch {
                val list = repository.getPatientAppointments(currentUser.uid)
                upcomingAppointments = list.sortedBy { it.date }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MediConnect",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == DashboardTab.DASHBOARD,
                    onClick = { selectedTab = DashboardTab.DASHBOARD },
                    label = { Text("Home", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    modifier = Modifier.testTag("nav_home_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == DashboardTab.DISCOVER,
                    onClick = { selectedTab = DashboardTab.DISCOVER },
                    label = { Text("Discover", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.PersonSearch, contentDescription = "Discover Specialists") },
                    modifier = Modifier.testTag("nav_discover_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == DashboardTab.SYMPTOM_CHECKER,
                    onClick = { selectedTab = DashboardTab.SYMPTOM_CHECKER },
                    label = { Text("AI Symptoms", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Symptoms") },
                    modifier = Modifier.testTag("nav_symptom_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == DashboardTab.VAULT,
                    onClick = { selectedTab = DashboardTab.VAULT },
                    label = { Text("Secure Vault", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.FolderSpecial, contentDescription = "Folder Crypt") },
                    modifier = Modifier.testTag("nav_vault_tab")
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                DashboardTab.DASHBOARD -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        // Profile Banner Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Welcome Back,",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = currentUser.name,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.testTag("home_user_name")
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Role: ${currentUser.role}  •  ${currentUser.phoneNumber}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // Upcoming Reservations Headline
                        Text(
                            text = "Your Scheduled Tickets",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (upcomingAppointments.isEmpty()) {
                            // Empty display
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EventNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No upcoming reservations scheduled.",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Head over to 'Discover' to secure a slot with our specialist group.",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.outline,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp).padding(top = 4.dp)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_appointments_list"),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(upcomingAppointments) { appt ->
                                    AppointmentItemCard(appointment = appt)
                                }
                            }
                        }
                    }
                }
                DashboardTab.DISCOVER -> {
                    DoctorDiscoveryScreen(
                        viewModel = discoveryViewModel,
                        onDoctorSelected = onNavigateToBooking
                    )
                }
                DashboardTab.SYMPTOM_CHECKER -> {
                    SymptomCheckerScreen(
                        viewModel = symptomViewModel,
                        onNavigateToDiscovery = { recommendedSpecialty ->
                            // Update filter inside discoveryViewModel and switch tab instantly!
                            discoveryViewModel.onSearchChanged(recommendedSpecialty, "")
                            selectedTab = DashboardTab.DISCOVER
                        }
                    )
                }
                DashboardTab.VAULT -> {
                    MedicalHistoryScreen(
                        viewModel = historyViewModel,
                        currentUser = currentUser
                    )
                }
            }
        }
    }
}

@Composable
fun AppointmentItemCard(
    appointment: Appointment
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appt_card_${appointment.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = appointment.doctorName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = appointment.doctorSpecialty,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Confirmed",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, size = 14.dp, tint = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = appointment.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.width(16.dp))

                Icon(Icons.Default.AccessTime, contentDescription = null, size = 14.dp, tint = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = appointment.slot,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}

private fun Modifier.height(d: androidx.compose.ui.unit.Dp): Modifier {
    return this.then(Modifier.preferredHeight(d))
}

private fun Modifier.preferredHeight(height: androidx.compose.ui.unit.Dp): Modifier {
    return this.heightIn(min = height, max = height)
}
