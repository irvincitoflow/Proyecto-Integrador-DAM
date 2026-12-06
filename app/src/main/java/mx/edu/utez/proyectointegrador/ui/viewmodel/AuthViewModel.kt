package mx.edu.utez.proyectointegrador.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utez.proyectointegrador.data.SessionManager
import mx.edu.utez.proyectointegrador.data.model.Usuario
import mx.edu.utez.proyectointegrador.data.repository.AuthRepository

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val sesion = SessionManager(app)
    private val repo = AuthRepository()

    private val _usuarioId = MutableStateFlow(sesion.usuarioId())
    val usuarioId: StateFlow<Long?> = _usuarioId.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun login(correo: String, password: String, onExito: () -> Unit) {
        viewModelScope.launch {
            _cargando.value = true
            repo.login(correo, password)
                .onSuccess {
                    entrar(it)
                    onExito()
                }
                .onFailure { _mensaje.value = it.message }
            _cargando.value = false
        }
    }

    fun registrar(
        nombre: String,
        telefono: String,
        correo: String,
        password: String,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            _cargando.value = true
            repo.registrar(nombre, telefono, correo, password)
                .onSuccess {
                    entrar(it)
                    onExito()
                }
                .onFailure { _mensaje.value = it.message }
            _cargando.value = false
        }
    }

    fun cerrarSesion() {
        sesion.cerrar()
        _usuarioId.value = null
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    private fun entrar(usuario: Usuario) {
        sesion.guardar(usuario)
        _usuarioId.value = usuario.id.toLongOrNull()
    }
}