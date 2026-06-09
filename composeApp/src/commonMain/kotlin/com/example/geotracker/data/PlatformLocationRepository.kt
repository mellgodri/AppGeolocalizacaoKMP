package com.example.geotracker.data

import androidx.compose.runtime.Composable
import com.example.geotracker.domain.repository.LocationRepository

@Composable
expect fun rememberLocationRepository(): LocationRepository
