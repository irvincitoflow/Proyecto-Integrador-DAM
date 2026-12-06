package mx.edu.utez.proyectointegrador.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import mx.edu.utez.proyectointegrador.data.model.Mascota

private val AzulOscuroLogo = Color(0xFF185868)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaCard(mascota: Mascota, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(mascota.nombre, style = MaterialTheme.typography.titleLarge)
                Text("${mascota.especie} · ${mascota.raza}")
                Text("${mascota.edad} años · ${mascota.peso} kg")
            }
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editar mascota"
            )
        }
    }
}