package mx.edu.utez.proyectointegrador.navigation

import android.location.Location
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.model.Paseo
import mx.edu.utez.proyectointegrador.ui.screens.HistorialPaseosScreen
import mx.edu.utez.proyectointegrador.ui.screens.HomeScreen
import mx.edu.utez.proyectointegrador.ui.screens.LoginScreen
import mx.edu.utez.proyectointegrador.ui.screens.MascotaFormScreen
import mx.edu.utez.proyectointegrador.ui.screens.PaseoScreen
import mx.edu.utez.proyectointegrador.ui.screens.RegisterScreen
import mx.edu.utez.proyectointegrador.ui.screens.SeleccionMascotaScreen
import java.util.UUID

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val FORM = "form/{id}"
    const val SELECCION = "seleccion"
    const val PASEO = "paseo/{id}"
    const val HISTORIAL = "historial"
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val mascotas = remember {
        mutableStateListOf(Mascota("1", "Firulais", "Perro", "Labrador", 3, 12.5))
    }
    val paseos = remember { mutableStateListOf<Paseo>() }

    NavHost(navController = nav, startDestination = Rutas.LOGIN) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onLogin = { _, _ ->
                    nav.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                },
                onIrRegistro = { nav.navigate(Rutas.REGISTRO) }
            )
        }

        composable(Rutas.REGISTRO) {
            RegisterScreen(
                onRegistrar = { _, _, _, _ ->
                    nav.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.HOME) {
            HomeScreen(
                mascotas = mascotas,
                onAgregar = { nav.navigate("form/nuevo") },
                onEditar = { nav.navigate("form/${it.id}") },
                onPaseo = { nav.navigate(Rutas.SELECCION) },
                onHistorial = { nav.navigate(Rutas.HISTORIAL) },
                onLogout = {
                    nav.navigate(Rutas.LOGIN) { popUpTo(Rutas.HOME) { inclusive = true } }
                }
            )
        }

        composable(
            Rutas.FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val mascota = mascotas.find { it.id == id }
            MascotaFormScreen(
                mascota = mascota,
                onGuardar = { m ->
                    if (m.id.isEmpty()) {
                        mascotas.add(m.copy(id = UUID.randomUUID().toString()))
                    } else {
                        val i = mascotas.indexOfFirst { it.id == m.id }
                        mascotas[i] = m
                    }
                    nav.popBackStack()
                },
                onEliminar = mascota?.let { m -> { mascotas.remove(m); nav.popBackStack() } },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.SELECCION) {
            SeleccionMascotaScreen(
                mascotas = mascotas,
                onContinuar = { m -> nav.navigate("paseo/${m.id}") },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(
            Rutas.PASEO,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val mascota = mascotas.find { it.id == id } ?: return@composable

            var enCurso by remember { mutableStateOf(false) }
            var activo by remember { mutableStateOf(false) }
            var mascotaId by remember { mutableStateOf("") }
            var distancia by remember { mutableStateOf(0.0) }
            var duracion by remember { mutableStateOf(0L) }
            var ultimoPunto by remember { mutableStateOf<LatLng?>(null) }
            val ruta = remember { mutableStateListOf<LatLng>() }

            LaunchedEffect(activo) {
                if (activo) {
                    while (true) {
                        delay(1000)
                        duracion++
                    }
                }
            }

            PaseoScreen(
                mascota = mascota,
                enCurso = enCurso,
                activo = activo,
                distanciaMetros = distancia,
                duracionSegundos = duracion,
                ruta = ruta,
                onUbicacion = { punto ->
                    val anterior = ultimoPunto
                    if (anterior == null) {
                        ruta.add(punto)
                        ultimoPunto = punto
                    } else {
                        val resultado = FloatArray(1)
                        Location.distanceBetween(
                            anterior.latitude, anterior.longitude,
                            punto.latitude, punto.longitude,
                            resultado
                        )
                        if (resultado[0] >= 2f) {
                            distancia += resultado[0]
                            ruta.add(punto)
                            ultimoPunto = punto
                        }
                    }
                },
                onIniciar = { m ->
                    mascotaId = m.id
                    ruta.clear()
                    distancia = 0.0
                    duracion = 0
                    ultimoPunto = null
                    enCurso = true
                    activo = true
                },
                onPausar = { activo = false },
                onContinuar = {
                    ultimoPunto = null
                    activo = true
                },
                onGuardar = {
                    activo = false
                    enCurso = false
                    paseos.add(
                        0,
                        Paseo(
                            id = UUID.randomUUID().toString(),
                            idMascota = mascotaId,
                            distanciaMetros = distancia,
                            duracionSegundos = duracion,
                            fecha = System.currentTimeMillis()
                        )
                    )
                    nav.navigate(Rutas.HISTORIAL) {
                        popUpTo(Rutas.SELECCION) { inclusive = true }
                    }
                },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.HISTORIAL) {
            HistorialPaseosScreen(
                paseos,
                onEliminar = { paseos.remove(it) },
                onVolver = { nav.popBackStack() }
            )
        }
    }
}