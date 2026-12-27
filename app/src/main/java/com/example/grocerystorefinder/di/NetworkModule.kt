package com.example.grocerystorefinder.di

import com.example.grocerystorefinder.BuildConfig
import com.example.grocerystorefinder.data.remote.ApiConstants
import com.example.grocerystorefinder.data.remote.GeoapifyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun providesOKHttp(): OkHttpClient{
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val urlWithKey = original.url.newBuilder()
                    .addQueryParameter("apiKey",BuildConfig.API_KEY )
                    .build()

                chain.proceed(original.newBuilder().url(urlWithKey).build())
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }


    @Provides
    @Singleton
    fun providesRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()


    @Provides
    @Singleton
    fun providesGeoapifyApi(retrofit: Retrofit): GeoapifyApi{
        return retrofit.create(GeoapifyApi::class.java)
    }



}
