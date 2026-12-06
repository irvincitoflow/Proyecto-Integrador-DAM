package mx.edu.utez.proyectointegrador.data.repository

import mx.edu.utez.proyectointegrador.data.network.ApiService
import mx.edu.utez.proyectointegrador.data.network.LoginRequest
import mx.edu.utez.proyectointegrador.data.network.RegistroRequest
import mx.edu.utez.proyectointegrador.data.network.RetrofitClient
import mx.edu.utez.proyectointegrador.data.network.ejecutar

class AuthRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun login(correo: String, password: String) =
        ejecutar { api.login(LoginRequest(correo, password)) }

    suspend fun registrar(nombre: String, telefono: String, correo: String, password: String) =
        ejecutar { api.registro(RegistroRequest(nombre, telefono, correo, password)) }
}