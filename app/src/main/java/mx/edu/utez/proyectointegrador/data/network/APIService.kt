package mx.edu.utez.proyectointegrador.data.network

import mx.edu.utez.proyectointegrador.data.model.Mascota
import mx.edu.utez.proyectointegrador.data.model.Paseo
import mx.edu.utez.proyectointegrador.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/registro")
    suspend fun registro(@Body body: RegistroRequest): Response<Usuario>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<Usuario>

    @GET("usuarios/{uid}/mascotas")
    suspend fun listarMascotas(@Path("uid") uid: Long): Response<List<Mascota>>

    @POST("usuarios/{uid}/mascotas")
    suspend fun crearMascota(@Path("uid") uid: Long, @Body body: MascotaRequest): Response<Mascota>

    @PUT("usuarios/{uid}/mascotas/{id}")
    suspend fun editarMascota(
        @Path("uid") uid: Long,
        @Path("id") id: Long,
        @Body body: MascotaRequest
    ): Response<Mascota>

    @DELETE("usuarios/{uid}/mascotas/{id}")
    suspend fun eliminarMascota(@Path("uid") uid: Long, @Path("id") id: Long): Response<Unit>

    @GET("usuarios/{uid}/paseos")
    suspend fun listarPaseos(@Path("uid") uid: Long): Response<List<Paseo>>

    @POST("usuarios/{uid}/paseos")
    suspend fun guardarPaseo(@Path("uid") uid: Long, @Body body: PaseoRequest): Response<Paseo>

    @DELETE("usuarios/{uid}/paseos/{id}")
    suspend fun eliminarPaseo(@Path("uid") uid: Long, @Path("id") id: Long): Response<Unit>
}