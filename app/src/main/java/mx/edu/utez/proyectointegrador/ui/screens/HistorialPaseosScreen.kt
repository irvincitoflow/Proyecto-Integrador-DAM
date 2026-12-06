package mx.edu.utez.proyectointegrador.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.edu.utez.proyectointegrador.data.model.Paseo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialPaseosScreen(
    paseos: List<Paseo>,
    onEliminar: (Paseo) -> Unit,
    onVolver: () -> Unit
) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    var paseoAEliminar by remember { mutableStateOf<Paseo?>(null) }

    paseoAEliminar?.let { paseo ->
        AlertDialog(
            onDismissRequest = { paseoAEliminar = null },
            title = { Text("Eliminar paseo") },
            text = { Text("¿Seguro que quieres eliminar este paseo? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar(paseo)
                    paseoAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { paseoAEliminar = null }) { Text("Cancelar") } // solo cierra
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de paseos") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (paseos.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Todavía no hay paseos registrados")
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(paseos, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Mascota: ${p.nombreMascota.ifBlank { "Sin nombre" }}",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(formato.format(Date(p.fecha)), style = MaterialTheme.typography.titleMedium)
                                Text("Distancia: %.0f m".format(p.distanciaMetros), style = MaterialTheme.typography.bodyLarge)
                                Text("Duración: ${formatoDuracion(p.duracionSegundos)}")
                            }
                            IconButton(onClick = { paseoAEliminar = p }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Icono de eliminar"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}