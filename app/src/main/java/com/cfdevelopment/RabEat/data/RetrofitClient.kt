package com.cfdevelopment.RabEat.data

import com.cfdevelopment.RabEat.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitClient {
    private val BASE_URL = BuildConfig.API_BASE_URL

    // 1. Interceptor para agregar la API Key a CADA petición
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val newRequest = originalRequest.newBuilder()
            // Aquí se inyecta la clave secreta desde BuildConfig
            .header("X-API-KEY", BuildConfig.RABEAT_API_KEY) // <--- CORRECCIÓN
            .build()
        chain.proceed(newRequest)
    }

    // 2. Cliente HTTP seguro
    private val httpClient = OkHttpClient.Builder().apply {
        addInterceptor(authInterceptor) // Agregamos el "sello" de seguridad

        // 3. SOLO mostramos logs si estamos programando (DEBUG).
        // En Play Store (RELEASE), esto no se ejecutará.
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            addInterceptor(logging)
        }
    }.build()

    val api: RabEatApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()
            .create(RabEatApi::class.java)
    }
}