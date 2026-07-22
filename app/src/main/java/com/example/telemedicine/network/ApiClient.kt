package com.example.telemedicine.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Custom OkHttp Interceptor to catch network connectivity failures and return clear errors.
 */
class NetworkErrorInterceptor : Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        try {
            return chain.proceed(request)
        } catch (e: UnknownHostException) {
            throw IOException("Server unreachable at ${ApiConfig.SERVER_IP}. Verify laptop and mobile phone are connected to the same Wi-Fi network.", e)
        } catch (e: ConnectException) {
            throw IOException("Connection refused by ${ApiConfig.SERVER_IP}. Ensure XAMPP Apache is running and Windows Firewall allows Port 80.", e)
        } catch (e: SocketTimeoutException) {
            throw IOException("Connection timed out waiting for server at ${ApiConfig.SERVER_IP}. Check Wi-Fi signal strength.", e)
        } catch (e: Exception) {
            throw IOException("Network error: ${e.message}", e)
        }
    }
}

/**
 * Centralized ApiClient providing Retrofit & ApiService instances.
 */
object ApiClient {

    val BASE_URL: String
        get() = ApiConfig.BASE_URL

    val IMAGE_BASE_URL: String
        get() = ApiConfig.IMAGE_BASE_URL

    private var retrofitInstance: Retrofit? = null

    private fun buildOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(NetworkErrorInterceptor())
            .addInterceptor(loggingInterceptor)
            .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val retrofit: Retrofit
        get() {
            if (retrofitInstance == null) {
                retrofitInstance = Retrofit.Builder()
                    .baseUrl(ApiConfig.BASE_URL)
                    .client(buildOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return retrofitInstance!!
        }

    val apiService: ApiService
        get() = retrofit.create(ApiService::class.java)

    /**
     * Resets the Retrofit instance if the server IP address is modified dynamically at runtime.
     */
    fun resetClient() {
        retrofitInstance = null
    }
}
