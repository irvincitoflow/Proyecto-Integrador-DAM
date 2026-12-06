package mx.edu.utez.proyectointegrador.navigation

import android.location.Location
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import mx.edu.utez.proyectointegrador.ui.screens.HistorialPaseosScreen
import mx.edu.utez.proyectointegrador.ui.screens.HomeScreen
import mx.edu.utez.proyectointegrador.ui.screens.LoginScreen
import mx.edu.utez.proyectointegrador.ui.screens.MascotaFormScreen
import mx.edu.utez.proyectointegrador.ui.screens.PaseoScreen
import mx.edu.utez.proyectointegrador.ui.screens.RegisterScreen
import mx.edu.utez.proyectointegrador.ui.screens.SeleccionMascotaScreen
import mx.edu.utez.proyectointegrador.ui.viewmodel.AuthViewModel
import mx.edu.utez.proyectointegrador.ui.viewmodel.MascotaViewModel
import mx.edu.utez.proyectointegrador.ui.viewmodel.PaseoViewModel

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
fun AppNavigation(
    authVM: AuthViewModel = viewModel(),
    mascotaVM: MascotaViewModel = viewModel(),
    paseoVM: PaseoViewModel = viewModel()
) {
    val nav = rememberNavController()
    val contexto = LocalContext.current

    val usuarioId by authVM.usuarioId.collectAsState()
    val mascotas by mascotaVM.mascotas.collectAsState()
    val paseos by paseoVM.paseos.collectAsState()

    val mensajeAuth by authVM.mensaje.collectAsState()
    val mensajeMascota by mascotaVM.mensaje.collectAsState()
    val mensajePaseo by paseoVM.mensaje.collectAsState()

    LaunchedEffect(mensajeAuth) {
        mensajeAuth?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            authVM.mensajeMostrado()
        }
    }
    LaunchedEffect(mensajeMascota) {
        mensajeMascota?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            mascotaVM.mensajeMostrado()
        }
    }
    LaunchedEffect(mensajePaseo) {
        mensajePaseo?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            paseoVM.mensajeMostrado()
        }
    }

    // Si ya hay sesion guardada, arranca directo en Home
    val inicio = remember {
        if (authVM.usuarioId.value != null) Rutas.HOME else Rutas.LOGIN
    }

    NavHost(navController = nav, startDestination = inicio) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onLogin = { correo, password ->
                    authVM.login(correo, password) {
                        nav.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                    }
                },
                onIrRegistro = { nav.navigate(Rutas.REGISTRO) }
            )
        }

        composable(Rutas.REGISTRO) {
            RegisterScreen(
                onRegistrar = { nombre, telefono, correo, password ->
                    authVM.registrar(nombre, telefono, correo, password) {
                        nav.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                    }
                },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.HOME) {
            val uid = usuarioId ?: return@composable

            // Actualiza la lista cada 5 segundos mientras esta pantalla este abierta
            LaunchedEffect(uid) {
                while (true) {
                    mascotaVM.refrescar(uid)
                    delay(5000)
                }
            }

            HomeScreen(
                mascotas = mascotas,
                onAgregar = { nav.navigate("form/nuevo") },
                onEditar = { nav.navigate("form/${it.id}") },
                onPaseo = { nav.navigate(Rutas.SELECCION) },
                onHistorial = { nav.navigate(Rutas.HISTORIAL) },
                onLogout = {
                    authVM.cerrarSesion()
                    mascotaVM.limpiar()
                    paseoVM.limpiar()
                    nav.navigate(Rutas.LOGIN) { popUpTo(Rutas.HOME) { inclusive = true } }
                }
            )
        }

        composable(
            Rutas.FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val uid = usuarioId ?: return@composable
            val id = entry.arguments?.getString("id")
            val mascota = mascotas.find { it.id == id }
            MascotaFormScreen(
                mascota = mascota,
                onGuardar = { m ->
                    mascotaVM.guardar(uid, m) { nav.popBackStack() }
                },
                onEliminar = mascota?.let { m ->
                    { mascotaVM.eliminar(uid, m) { nav.popBackStack() } }
                },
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
            val uid = usuarioId ?: return@composable
            val id = entry.arguments?.getString("id")
            val mascota = mascotas.find { it.id == id } ?: return@composable

            var enCurso by remember { mutableStateOf(false) }
            var activo by remember { mutableStateOf(false) }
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
                onIniciar = { _ ->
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
                    paseoVM.guardar(uid, mascota, distancia, duracion, ruta.toList()) {
                        enCurso = false
                        nav.navigate(Rutas.HISTORIAL) {
                            popUpTo(Rutas.SELECCION) { inclusive = true }
                        }
                    }
                },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.HISTORIAL) {
            val uid = usuarioId ?: return@composable

            LaunchedEffect(uid) {
                while (true) {
                    paseoVM.refrescar(uid)
                    delay(5000)
                }
            }

            HistorialPaseosScreen(
                paseos,
                onEliminar = { paseoVM.eliminar(uid, it) },
                onVolver = { nav.popBackStack() }
            )
        }
    }
}