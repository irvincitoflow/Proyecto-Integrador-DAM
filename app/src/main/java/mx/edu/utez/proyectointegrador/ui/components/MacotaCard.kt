package mx.edu.utez.proyectointegrador.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.edu.utez.proyectointegrador.data.model.Mascota

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaCard(mascota: Mascota, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(mascota.nombre, style = MaterialTheme.typography.titleLarge)
            Text("${mascota.especie} · ${mascota.raza}")
            Text("${mascota.edad} años · ${mascota.peso} kg")
        }
    }
}