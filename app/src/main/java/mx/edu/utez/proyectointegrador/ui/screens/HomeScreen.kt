package mx.edu.utez.proyectointegrador.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import mx.edu.utez.proyectointegrador.R
import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.ui.components.MascotaCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    mascotas: List<Mascota>,
    onAgregar: () -> Unit,
    onEditar: (Mascota) -> Unit,
    onPaseo: () -> Unit,
    onHistorial: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                        Text("Mis mascotas")
                        Spacer(Modifier.width(8.dp))
                },
                actions = {
                    TextButton(onClick = onHistorial) { Text("Historial") }
                    TextButton(onClick = onLogout) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregar) {
                Icon(Icons.Default.Add, contentDescription = "Agregar mascota")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Button(onClick = onPaseo, modifier = Modifier.fillMaxWidth()) {
                Text("Salir a pasear")
            }
            Spacer(Modifier.height(12.dp))

            if (mascotas.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aún no tienes mascotas. Agrega una con el botón +")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mascotas, key = { it.id }) { m ->
                        MascotaCard(m, onClick = { onEditar(m) })
                    }
                }
            }
        }
    }
}