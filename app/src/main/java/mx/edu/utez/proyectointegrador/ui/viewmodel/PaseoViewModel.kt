package mx.edu.utez.proyectointegrador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.model.Paseo
import mx.edu.utez.proyectointegrador.data.model.PuntoGps
import mx.edu.utez.proyectointegrador.data.network.PaseoRequest
import mx.edu.utez.proyectointegrador.data.repository.PaseoRepository

class PaseoViewModel : ViewModel(){
    private val repo = PaseoRepository()

    private val _paseos = MutableStateFlow<List<Paseo>>(emptyList())
    val paseos: StateFlow<List<Paseo>> = _paseos.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun refrescar(uid: Long) {
        viewModelScope.launch {
            repo.listar(uid).onSuccess { _paseos.value = it }
        }
    }

    fun guardar(
        uid: Long,
        mascota: Mascota,
        distancia: Double,
        duracion: Long,
        ruta: List<LatLng>,
        onListo: () -> Unit
    ) {
        val mascotaId = mascota.id.toLongOrNull() ?: return
        viewModelScope.launch {
            val pedido = PaseoRequest(
                mascotaId = mascotaId,
                distanciaMetros = distancia,
                duracionSegundos = duracion,
                fecha = System.currentTimeMillis(),
                ruta = ruta.map { PuntoGps(it.latitude, it.longitude) }
            )
            repo.guardar(uid, pedido)
                .onSuccess {
                    refrescar(uid)
                    onListo()
                }
                .onFailure { _mensaje.value = it.message }
        }
    }

    fun eliminar(uid: Long, paseo: Paseo) {
        viewModelScope.launch {
            repo.eliminar(uid, paseo)
                .onSuccess { refrescar(uid) }
                .onFailure { _mensaje.value = it.message }
        }
    }

    fun limpiar() {
        _paseos.value = emptyList()
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}