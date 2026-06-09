package com.example.geotracker.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.example.geotracker.domain.model.Coordinates
import com.example.geotracker.domain.repository.LocationRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.Foundation.NSError
import platform.darwin.NSObject

@Composable
actual fun rememberLocationRepository(): LocationRepository {
    val controller = remember {
        IosLocationRepository()
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.stopTracking()
        }
    }

    return controller
}

@OptIn(ExperimentalForeignApi::class)
private class IosLocationRepository : NSObject(), LocationRepository, CLLocationManagerDelegateProtocol {

    private val manager = CLLocationManager().apply {
        delegate = this@IosLocationRepository
        desiredAccuracy = kCLLocationAccuracyBest
    }

    private val _coordinates = MutableStateFlow<Coordinates?>(null)
    override val coordinates: StateFlow<Coordinates?> = _coordinates.asStateFlow()

    private val _hasPermission = MutableStateFlow(isLocationAuthorized())
    override val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    override val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    override fun requestPermission() {
        when (CLLocationManager.authorizationStatus()) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> {
                _hasPermission.value = true
                _errorMessage.value = null
                startTracking()
            }

            kCLAuthorizationStatusDenied,
            kCLAuthorizationStatusRestricted -> {
                _hasPermission.value = false
                _errorMessage.value = "Permissao negada. Ative a localizacao nos ajustes do iOS."
            }

            kCLAuthorizationStatusNotDetermined -> {
                manager.requestWhenInUseAuthorization()
            }

            else -> {
                manager.requestWhenInUseAuthorization()
            }
        }
    }

    override fun startTracking() {
        if (!CLLocationManager.locationServicesEnabled()) {
            _errorMessage.value = "O servico de localizacao esta desativado no dispositivo."
            _isTracking.value = false
            return
        }

        if (!isLocationAuthorized()) {
            _hasPermission.value = false
            _errorMessage.value = "Permissao de localizacao ainda nao concedida."
            requestPermission()
            return
        }

        _hasPermission.value = true
        _errorMessage.value = null
        _isTracking.value = true
        manager.startUpdatingLocation()
    }

    override fun stopTracking() {
        manager.stopUpdatingLocation()
        _isTracking.value = false
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        val authorized = isLocationAuthorized()
        _hasPermission.value = authorized

        if (authorized) {
            _errorMessage.value = null
            startTracking()
        }
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
        _coordinates.value = location.coordinate.useContents {
            Coordinates(
                latitude = latitude,
                longitude = longitude
            )
        }
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        _errorMessage.value = didFailWithError.localizedDescription
        _isTracking.value = false
    }

    private fun isLocationAuthorized(): Boolean {
        return when (CLLocationManager.authorizationStatus()) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> true
            else -> false
        }
    }
}
