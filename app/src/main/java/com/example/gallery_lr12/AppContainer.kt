package com.example.gallery_lr12

import android.content.Context
import androidx.room3.Room
import com.example.gallery_lr12.data.AppDatabase
import com.example.gallery_lr12.data.DogRepository
import com.example.gallery_lr12.data.dao.DogApi
import com.example.gallery_lr12.data.datasource.LocalDataSource
import com.example.gallery_lr12.data.datasource.RemoteDataSource
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer(context: Context) {

    // 1. Сетевой слой (Retrofit + OkHttp + Moshi)
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("x-api-key", "live_ujPFyHGHhiSEwNAuwwrNwMLodJKDglfL6WLvjjIO7NVkQU6ygntqTQvkV5GMKIZu")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val dogApi: DogApi = Retrofit.Builder()
        .baseUrl("https://api.thedogapi.com/v1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(DogApi::class.java)

    // 2. Локальный слой (Room)
    private val database = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "dog_database"
    ).build()

    // 3. DataSources
    private val localDataSource = LocalDataSource(database.breedDao())
    private val remoteDataSource = RemoteDataSource(dogApi)

    // 4. Repository (Единая точка доступа, которую видят ViewModels)
    val repository = DogRepository(localDataSource, remoteDataSource)
}