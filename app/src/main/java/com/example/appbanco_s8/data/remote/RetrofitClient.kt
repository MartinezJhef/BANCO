package com.example.appbanco_s8.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val baseClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header(SupabaseConfig.HEADER_API_KEY, SupabaseConfig.ANON_KEY)
                .header(SupabaseConfig.HEADER_CONTENT, "application/json")
                .build()

            chain.proceed(request)
        }
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(SupabaseConfig.BASE_URL)
            .client(baseClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: SupabaseAuthApi by lazy {
        retrofit.create(SupabaseAuthApi::class.java)
    }

    val api: SupabaseApi by lazy {
        retrofit.create(SupabaseApi::class.java)
    }

    val transferenciaProgramadaApi: TransferenciaProgramadaApi by lazy {
        retrofit.create(TransferenciaProgramadaApi::class.java)
    }
}