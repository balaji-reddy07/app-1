package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ui.auth.AuthViewModel
import com.example.ui.booking.BookingViewModel
import com.example.ui.discovery.DoctorDiscoveryViewModel
import com.example.ui.history.MedicalHistoryViewModel
import com.example.ui.navigation.MediConnectNavigation
import com.example.ui.symptom.SymptomCheckerViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    // Instantiate ViewModels cleanly using Kotlin delegation
    private val authViewModel: AuthViewModel by viewModels()
    private val discoveryViewModel: DoctorDiscoveryViewModel by viewModels()
    private val bookingViewModel: BookingViewModel by viewModels()
    private val symptomViewModel: SymptomCheckerViewModel by viewModels()
    private val historyViewModel: MedicalHistoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full Edge-to-Edge display (mandatory Material 3 directive)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        MediConnectNavigation(
                            authViewModel = authViewModel,
                            discoveryViewModel = discoveryViewModel,
                            bookingViewModel = bookingViewModel,
                            symptomViewModel = symptomViewModel,
                            historyViewModel = historyViewModel
                        )
                    }
                }
            }
        }
    }
}
