package mx.edu.utez.proyectointegrador.data.repository

import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.network.ApiService
import mx.edu.utez.proyectointegrador.data.network.MascotaRequest
import mx.edu.utez.proyectointegrador.data.network.RetrofitClient
import mx.edu.utez.proyectointegrador.data.network.ejecutar

class MascotaRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun listar(uid: Long) = ejecutar { api.listarMascotas(uid) }

    suspend fun crear(uid: Long, m: Mascota) = ejecutar { api.crearMascota(uid, pedido(m)) }

    suspend fun editar(uid: Long, m: Mascota) =
        ejecutar { api.editarMascota(uid, m.id.toLong(), pedido(m)) }

    suspend fun eliminar(uid: Long, m: Mascota) =
        ejecutar { api.eliminarMascota(uid, m.id.toLong()) }

    private fun pedido(m: Mascota) = MascotaRequest(m.nombre, m.especie, m.raza, m.edad, m.peso)
}