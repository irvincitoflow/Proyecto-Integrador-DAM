package mx.edu.utez.proyectointegrador.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.edu.utez.proyectointegrador.data.model.Mascota

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaseoScreen(
    mascotas: List<Mascota>,
    activo: Boolean,
    distanciaMetros: Double,
    duracionSegundos: Long,
    onIniciar: (Mascota) -> Unit,
    onDetener: () -> Unit,
    onVolver: () -> Unit
) {
    var seleccionada by remember { mutableStateOf<Mascota?>(null) }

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
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!activo) {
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

            Spacer(Modifier.weight(1f))
            Text(formatoDuracion(duracionSegundos), style = MaterialTheme.typography.displayMedium)
            Text("%.0f m recorridos".format(distanciaMetros), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))

            Button(
                onClick = { if (activo) onDetener() else seleccionada?.let(onIniciar) },
                enabled = activo || seleccionada != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (activo) "Detener paseo" else "Iniciar paseo") }
        }
    }
}

fun formatoDuracion(seg: Long): String = "%02d:%02d".format(seg / 60, seg % 60)