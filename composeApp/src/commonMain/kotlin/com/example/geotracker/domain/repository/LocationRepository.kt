package com.example.geotracker.domain.repository

import com.example.geotracker.domain.model.Coordinates
import kotlinx.coroutines.flow.StateFlow

interface LocationRepository {
    val coordinates: StateFlow<Coordinates?>
    val hasPermission: StateFlow<Boolean>
    val isTracking: StateFlow<Boolean>
    val errorMessage: StateFlow<String?>

    fun requestPermission()
    fun startTracking()
    fun stopTracking()
}
