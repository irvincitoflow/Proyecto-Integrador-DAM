package mx.edu.utez.proyectointegrador.data

import android.content.Context
import mx.edu.utez.proyectointegrador.data.model.Usuario

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(usuario: Usuario) {
        prefs.edit()
            .putLong("id", usuario.id.toLongOrNull() ?: -1L)
            .apply()
    }

    fun usuarioId(): Long? {
        val id = prefs.getLong("id", -1L)
        return if (id == -1L) null else id
    }

    fun cerrar() {
        prefs.edit().clear().apply()
    }
}