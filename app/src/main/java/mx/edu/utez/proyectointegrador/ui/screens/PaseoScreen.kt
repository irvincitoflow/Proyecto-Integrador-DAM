package mx.edu.utez.proyectointegrador.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import mx.edu.utez.proyectointegrador.data.model.Mascota

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaseoScreen(
    mascotas: List<Mascota>,
    enCurso: Boolean,
    activo: Boolean,
    distanciaMetros: Double,
    duracionSegundos: Long,
    ruta: List<LatLng>,
    onUbicacion: (LatLng) -> Unit,
    onIniciar: (Mascota) -> Unit,
    onPausar: () -> Unit,
    onContinuar: () -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {
    var seleccionada by remember { mutableStateOf<Mascota?>(null) }
    var concedido by remember { mutableStateOf(false) }
    var posicion by remember { mutableStateOf<LatLng?>(null) }  // última ubicación conocida
    val contexto = LocalContext.current
    val colorRuta = MaterialTheme.colorScheme.primary

    val activoActual by rememberUpdatedState(activo)
    val onUbicacionActual by rememberUpdatedState(onUbicacion)

    val cameraPosition = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(18.850615851650794, -99.20072591315098), 17f
        )
    }

    val locationManager = remember {
        contexto.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    val locationListener = remember {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val punto = LatLng(location.latitude, location.longitude)
                posicion = punto
                if (activoActual) onUbicacionActual(punto)
            }
        }
    }

    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            concedido = true
        }
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) concedido = true else permissionLauncher.launch(permissions)
    }

    DisposableEffect(concedido) {
        val fine = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (concedido && (fine || coarse)) {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                1f,
                locationListener
            )
        }
        onDispose { locationManager.removeUpdates(locationListener) }
    }

    LaunchedEffect(posicion) {
        posicion?.let { cameraPosition.animate(CameraUpdateFactory.newLatLng(it)) }
    }

    LaunchedEffect(enCurso) {
        if (enCurso) posicion?.let { onUbicacionActual(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseo") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            if (!enCurso) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("¿Quién sale a pasear?", style = MaterialTheme.typography.titleMedium)
                    mascotas.forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { seleccionada = m },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = seleccionada?.id == m.id, onClick = { seleccionada = m })
                            Text(m.nombre)
                        }
                    }
                }
            }

            GoogleMap(
                modifier = Modifier.weight(1f),
                cameraPositionState = cameraPosition,
                uiSettings = MapUiSettings(zoomControlsEnabled = true),
                properties = MapProperties(isMyLocationEnabled = concedido)
            ) {
                if (ruta.size >= 2) {
                    Polyline(
                        points = ruta.toList(),
                        color = colorRuta,
                        width = 12f
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(formatoDuracion(duracionSegundos), style = MaterialTheme.typography.displayMedium)
                Text("%.0f m recorridos".format(distanciaMetros), style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = {
                        when {
                            !enCurso -> seleccionada?.let(onIniciar)
                            activo -> onPausar()
                            else -> onContinuar()
                        }
                    },
                    enabled = enCurso || seleccionada != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            !enCurso -> "Iniciar paseo"
                            activo -> "Pausar paseo"
                            else -> "Continuar paseo"
                        }
                    )
                }

                Button(
                    onClick = onGuardar,
                    enabled = enCurso,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar paseo") }
            }
        }
    }
}

fun formatoDuracion(seg: Long): String = "%02d:%02d".format(seg / 60, seg % 60)