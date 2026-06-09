package com.example.geotracker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.geotracker.data.rememberLocationRepository
import com.example.geotracker.presentation.LocationScreen

@Composable
fun App() {
    MaterialTheme {
        val locationRepository = rememberLocationRepository()
        LocationScreen(locationRepository = locationRepository)
    }
}
