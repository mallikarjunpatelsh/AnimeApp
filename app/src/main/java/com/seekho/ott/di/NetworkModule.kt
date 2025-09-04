package com.seekho.ott.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.seekho.ott.data.remote.api.JikanApiService
import com.seekho.ott.util.Constants.BASE_URL
import com.seekho.ott.util.Constants.CONNECT_TIMEOUT_SECONDS
import com.seekho.ott.util.Constants.INITIAL_DELAY_MS
import com.seekho.ott.util.Constants.MAX_RETRY_ATTEMPTS
import com.seekho.ott.util.Constants.READ_TIMEOUT_SECONDS
import com.seekho.ott.util.Constants.RETRY_DELAY_MULTIPLIER
import com.seekho.ott.util.Constants.TAG_NETWORK_MODULE
import com.seekho.ott.util.Constants.WRITE_TIMEOUT_SECONDS
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import android.util.Log
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return try {
            // Create a trust manager that does not validate certificate chains
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers() = arrayOf<X509Certificate>()
            })

            // Install the all-trusting trust manager
            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, java.security.SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .addInterceptor(createHeaderInterceptor())
                .addInterceptor(createRetryInterceptor())
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .build()
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }

    private fun createHeaderInterceptor(): Interceptor {
        return Interceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
                .header("User-Agent", "Seekho-Android-App/1.0 (https://github.com/seekho/android)")
                .header("Accept", "application/json")
                .header("Connection", "keep-alive")
                .method(original.method, original.body)
            
            val request = requestBuilder.build()
            chain.proceed(request)
        }
    }

    private fun createRetryInterceptor(): Interceptor {
        return Interceptor { chain ->
            val request = chain.request()
            var response: Response? = null
            var exception: Exception? = null
            
            // Try up to MAX_RETRY_ATTEMPTS times with exponential backoff
            for (attempt in 1..MAX_RETRY_ATTEMPTS) {
                try {
                    // Add delay between requests to respect rate limits
                    if (attempt > 1) {
                        Thread.sleep((attempt * RETRY_DELAY_MULTIPLIER * INITIAL_DELAY_MS)) // 2s, 4s, 6s delays
                    } else {
                        Thread.sleep(INITIAL_DELAY_MS) // Initial delay
                    }
                    
                    response = chain.proceed(request)
                    
                    // Log response details for debugging
                    Log.d(TAG_NETWORK_MODULE, "Response code: ${response.code}, URL: ${request.url}")
                    Log.d(TAG_NETWORK_MODULE, "Content-Type: ${response.header("Content-Type")}")
                    Log.d(TAG_NETWORK_MODULE, "Content-Encoding: ${response.header("Content-Encoding")}")
                    
                    // Check if response is successful
                    if (response.isSuccessful) {
                        return@Interceptor response
                    }
                    
                    // If client error (4xx), don't retry
                    if (response.code in 400..499) {
                        Log.w(TAG_NETWORK_MODULE, "Client error ${response.code}, not retrying")
                        return@Interceptor response
                    }
                    
                    // Close the response body to avoid resource leaks
                    response.close()
                } catch (e: Exception) {
                    Log.e(TAG_NETWORK_MODULE, "Request attempt $attempt failed", e)
                    exception = e
                    if (attempt == MAX_RETRY_ATTEMPTS) {
                        throw e
                    }
                }
            }
            
            response ?: throw (exception ?: RuntimeException("Unknown error occurred"))
        }
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideJikanApiService(retrofit: Retrofit): JikanApiService {
        return retrofit.create(JikanApiService::class.java)
    }
}
