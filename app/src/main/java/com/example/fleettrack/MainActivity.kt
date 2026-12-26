package com.example.fleettrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fleettrack.ui.navigation.FleetTrackNavHost
import com.example.fleettrack.ui.theme.FleetTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FleetTrackTheme {
                FleetTrackNavHost()
            }
        }
    }
}
