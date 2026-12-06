
package mx.edu.utez.proyectointegrador.data.network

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
            Result.failure(Exception(leerError(respuesta.errorBody()?.string(), respuesta.code())))
        }
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor"))
    } catch (e: Exception) {
        Result.failure(Exception("Ocurrio un error inesperado"))
    }
}

private fun leerError(cuerpo: String?, codigo: Int): String {
    return try {
        Gson().fromJson(cuerpo, ErrorApi::class.java)?.mensaje ?: "Error ($codigo)"
    } catch (e: Exception) {
        "Error ($codigo)"
    }
}