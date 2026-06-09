package com.example.geotracker.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.geotracker.domain.model.Coordinates
import com.example.geotracker.domain.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Composable
actual fun rememberLocationRepository(): LocationRepository {
    val context = LocalContext.current.applicationContext
    val controller = remember {
        AndroidLocationRepository(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        controller.onPermissionResult(granted)
    }

    controller.setPermissionRequestAction {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.stopTracking()
        }
    }

    return controller
}

private class AndroidLocationRepository(
    private val context: Context
) : LocationRepository {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _coordinates = MutableStateFlow<Coordinates?>(null)
    override val coordinates: StateFlow<Coordinates?> = _coordinates.asStateFlow()

    private val _hasPermission = MutableStateFlow(checkLocationPermission())
    override val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    override val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var requestPermissionAction: (() -> Unit)? = null

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            updateCoordinates(location)
        }

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) {
            _errorMessage.value = "O provedor de localizacao $provider foi desativado."
        }

        @Deprecated("Deprecated in Android SDK")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

    fun setPermissionRequestAction(action: () -> Unit) {
        requestPermissionAction = action
    }

    override fun requestPermission() {
        if (checkLocationPermission()) {
            onPermissionResult(granted = true)
            return
        }

        requestPermissionAction?.invoke()
            ?: run {
                _errorMessage.value = "Nao foi possivel abrir o dialogo de permissao."
            }
    }

    fun onPermissionResult(granted: Boolean) {
        _hasPermission.value = granted
        _errorMessage.value = if (granted) null else "Permissao de localizacao negada."

        if (granted) {
            startTracking()
        }
    }

    @SuppressLint("MissingPermission")
    override fun startTracking() {
        if (!checkLocationPermission()) {
            _hasPermission.value = false
            _errorMessage.value = "Permissao de localizacao ainda nao concedida."
            return
        }

        val enabledProviders = getEnabledProviders()
        if (enabledProviders.isEmpty()) {
            _errorMessage.value = "Nenhum provedor de localizacao esta ativo. Ative o GPS ou a localizacao por rede."
            _isTracking.value = false
            return
        }

        _hasPermission.value = true
        _errorMessage.value = null
        _isTracking.value = true

        val lastKnownLocation = enabledProviders
            .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
            .maxByOrNull { location -> location.time }

        lastKnownLocation?.let(::updateCoordinates)

        enabledProviders.forEach { provider ->
            locationManager.requestLocationUpdates(
                provider,
                LOCATION_UPDATE_INTERVAL_MS,
                LOCATION_UPDATE_MIN_DISTANCE_METERS,
                listener
            )
        }
    }

    override fun stopTracking() {
        locationManager.removeUpdates(listener)
        _isTracking.value = false
    }

    private fun updateCoordinates(location: Location) {
        _coordinates.value = Coordinates(
            latitude = location.latitude,
            longitude = location.longitude
        )
    }

    private fun checkLocationPermission(): Boolean {
        val fineLocation = context.checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = context.checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocation || coarseLocation
    }

    private fun getEnabledProviders(): List<String> {
        return listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER
        ).filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    private companion object {
        const val LOCATION_UPDATE_INTERVAL_MS = 1_500L
        const val LOCATION_UPDATE_MIN_DISTANCE_METERS = 1f
    }
}
