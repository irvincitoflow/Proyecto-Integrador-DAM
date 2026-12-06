package mx.edu.utez.proyectointegrador.data.model

import com.google.gson.annotations.SerializedName

data class PuntoGps(
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

data class Paseo(
    val id: String = "",
    @SerializedName("mascotaId") val idMascota: String = "",
    val nombreMascota: String = "",
    val distanciaMetros: Double = 0.0,
    val duracionSegundos: Long = 0,
    val fecha: Long = 0,
    val ruta: List<PuntoGps> = emptyList()
)