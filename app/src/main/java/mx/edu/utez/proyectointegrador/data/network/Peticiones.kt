package mx.edu.utez.proyectointegrador.data.network
import mx.edu.utez.proyectointegrador.data.model.PuntoGps

data class RegistroRequest(
    val nombre: String,
    val telefono: String,
    val correo: String,
    val password: String
)

data class LoginRequest(
    val correo: String,
    val password: String
)

data class MascotaRequest(
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: Int,
    val peso: Double
)

data class PaseoRequest(
    val mascotaId: Long,
    val distanciaMetros: Double,
    val duracionSegundos: Long,
    val fecha: Long,
    val ruta: List<PuntoGps>
)