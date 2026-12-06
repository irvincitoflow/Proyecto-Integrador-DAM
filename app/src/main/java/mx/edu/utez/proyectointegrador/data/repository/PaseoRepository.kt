package mx.edu.utez.proyectointegrador.data.repository

import mx.edu.utez.proyectointegrador.data.model.Paseo
import mx.edu.utez.proyectointegrador.data.network.ApiService
import mx.edu.utez.proyectointegrador.data.network.PaseoRequest
import mx.edu.utez.proyectointegrador.data.network.RetrofitClient
import mx.edu.utez.proyectointegrador.data.network.ejecutar

class PaseoRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun listar(uid: Long) = ejecutar { api.listarPaseos(uid) }

    suspend fun guardar(uid: Long, pedido: PaseoRequest) =
        ejecutar { api.guardarPaseo(uid, pedido) }

    suspend fun eliminar(uid: Long, p: Paseo) =
        ejecutar { api.eliminarPaseo(uid, p.id.toLong()) }
}