
package com.veltix.prak7

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL =
        "https://api.risethub.web.id/v1/"

    private lateinit var client: OkHttpClient
    private lateinit var retrofit: Retrofit

    lateinit var filmApi: FilmApi
        private set

    fun init(context: Context) {

        val sessionManager = SessionManager(context)

        val logging = HttpLoggingInterceptor { message ->
            Log.i("OkHttp", message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        filmApi = retrofit.create(FilmApi::class.java)
    }
}
