package com.oaknroast.frontend.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    //TODO: Change this
    //Emulator URL
//    private const val BASE_URL = "http://10.0.2.2:8080/"

    private const val BASE_URL = "https://oak-n-roast-mobile-application-production.up.railway.app/"


    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val orderApi: OrderApiService by lazy {
        retrofit.create(OrderApiService::class.java)
    }

    val menuItemApi: MenuItemApiService by lazy {
        retrofit.create(MenuItemApiService::class.java)
    }

    val customizationApi : CustomizationApiService by lazy {
        retrofit.create(CustomizationApiService::class.java)
    }

}