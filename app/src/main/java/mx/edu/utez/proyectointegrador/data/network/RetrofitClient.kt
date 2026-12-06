package mx.edu.utez.proyectointegrador.data.network
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
object RetrofitClient {
    // Instancia en la nube (cuando ya este el .jar subido)
    private const val BASE_URL = "http://129.146.182.179:8081/"

    // Para probar con el emulador y el backend en tu compu:
    // private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: ApiService by lazy {
        val cliente = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}