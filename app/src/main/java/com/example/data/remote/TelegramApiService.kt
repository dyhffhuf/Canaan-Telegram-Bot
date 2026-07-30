package com.example.data.remote

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface TelegramApiService {
    @GET("bot{token}/getMe")
    suspend fun getMe(@Path("token") token: String): Response<TelegramUserResponse>

    companion object {
        private const val BASE_URL = "https://api.telegram.org/"

        fun create(): TelegramApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(TelegramApiService::class.java)
        }
    }
}
