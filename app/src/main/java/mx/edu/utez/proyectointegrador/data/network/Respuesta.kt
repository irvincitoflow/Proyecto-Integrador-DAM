package mx.edu.utez.proyectointegrador.data.network

import android.util.Log
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

data class ErrorApi(val mensaje: String? = null)

suspend fun <T> ejecutar(llamada: suspend () -> Response<T>): Result<T> {
    return try {
        val respuesta = llamada()
        if (respuesta.isSuccessful) {
            @Suppress("UNCHECKED_CAST")
            Result.success(respuesta.body() as T)
        } else {
            val cuerpo = respuesta.errorBody()?.string()
            val peticion = respuesta.raw().request()
            Log.e("API", "${peticion.method()} ${peticion.url()} -> ${respuesta.code()} $cuerpo")
            Result.failure(Exception(leerError(cuerpo, respuesta.code())))
        }
    } catch (e: IOException) {
        Log.e("API", "Sin conexion", e)
        Result.failure(Exception("No se pudo conectar con el servidor"))
    } catch (e: Exception) {
        Log.e("API", "Error inesperado", e)
        Result.failure(Exception("Ocurrio un error inesperado"))
    }
}

private fun leerError(cuerpo: String?, codigo: Int): String {
    val mensaje = try {
        Gson().fromJson(cuerpo, ErrorApi::class.java)?.mensaje
    } catch (e: Exception) {
        null
    }
    return mensaje ?: when (codigo) {
        400 -> "Los datos enviados no son validos"
        401 -> "Correo o contrasena incorrectos"
        404 -> "El servidor no encontro lo solicitado"
        409 -> "Ese registro ya existe"
        500 -> "Error interno del servidor"
        else -> "Error ($codigo)"
    }
}