package com.wingspan.kidsapp.networks


import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RetrofitInstance {

    var BASE_URL="http://192.168.1.7:8082/"
  // var BASE_URL="http://kidsapp-production.up.railway.app/"
    // ---------- PROVIDE OKHTTP ----------
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // ---------- BACKEND RETROFIT ----------
    private var backendRetrofit: Retrofit? = null

    @Provides
    @Singleton

    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        if (backendRetrofit == null) {
            backendRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return backendRetrofit!!
    }

    @Provides
    @Singleton

    fun provideApiService(retrofit: Retrofit): ApiServices =
        retrofit.create(ApiServices::class.java)

}
