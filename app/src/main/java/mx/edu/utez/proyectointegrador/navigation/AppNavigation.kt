package mx.edu.utez.proyectointegrador.navigation

import androidx.compose.runtime.Composable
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
import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.model.Paseo
import mx.edu.utez.proyectointegrador.ui.screens.HistorialPaseosScreen
import mx.edu.utez.proyectointegrador.ui.screens.HomeScreen
import mx.edu.utez.proyectointegrador.ui.screens.LoginScreen
import mx.edu.utez.proyectointegrador.ui.screens.MascotaFormScreen
import mx.edu.utez.proyectointegrador.ui.screens.PaseoScreen
import mx.edu.utez.proyectointegrador.ui.screens.RegisterScreen
import java.util.UUID

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val FORM = "form/{id}"
    const val PASEO = "paseo"
    const val HISTORIAL = "historial"
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val mascotas = remember {
        mutableStateListOf(Mascota("1", "Firulais", "Perro", "Labrador", 3, 12.5))
    }
    val paseos = remember {
        listOf(Paseo("1", "1", 850.0, 900, System.currentTimeMillis()))
    }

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
                onPaseo = { nav.navigate(Rutas.PASEO) },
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

        composable(Rutas.PASEO) {
            var activo by remember { mutableStateOf(false) }
            PaseoScreen(
                mascotas = mascotas,
                activo = activo,
                distanciaMetros = 0.0,
                duracionSegundos = 0,
                onIniciar = { activo = true },
                onDetener = { activo = false },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.HISTORIAL) {
            HistorialPaseosScreen(paseos, onVolver = { nav.popBackStack() })
        }
    }
}