package mx.edu.utez.proyectointegrador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.repository.MascotaRepository

class MascotaViewModel : ViewModel() {

    private val repo = MascotaRepository()

    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotas: StateFlow<List<Mascota>> = _mascotas.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // Se llama cada pocos segundos desde la pantalla. Si falla no avisa para no llenar de mensajes
    fun refrescar(uid: Long) {
        viewModelScope.launch {
            repo.listar(uid).onSuccess { _mascotas.value = it }
        }
    }

    fun guardar(uid: Long, mascota: Mascota, onListo: () -> Unit) {
        viewModelScope.launch {
            val resultado = if (mascota.id.isEmpty()) repo.crear(uid, mascota) else repo.editar(uid, mascota)
            resultado
                .onSuccess {
                    refrescar(uid)
                    onListo()
                }
                .onFailure { _mensaje.value = it.message }
        }
    }

    fun eliminar(uid: Long, mascota: Mascota, onListo: () -> Unit) {
        viewModelScope.launch {
            repo.eliminar(uid, mascota)
                .onSuccess {
                    refrescar(uid)
                    onListo()
                }
                .onFailure { _mensaje.value = it.message }
        }
    }

    fun limpiar() {
        _mascotas.value = emptyList()
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }


}