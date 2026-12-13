package com.example.sofrehyar.core.network

import android.content.Context
import android.os.Build
import com.example.sofrehyar.core.datastore.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // حالت متصل به بک‌اند واقعی (در صورت نیاز به تست آفلاین، isMockMode را true کنید)
    var isMockMode: Boolean = false

    private const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:8001/"
    private const val DEFAULT_GENYMOTION_URL = "http://10.0.3.2:8001/"
    private const val DEFAULT_LAN_URL = "http://172.16.58.62:8001/"

    fun getBaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences("server_prefs", Context.MODE_PRIVATE)
        val customUrl = prefs.getString("custom_base_url", null)
        if (!customUrl.isNullOrBlank()) {
            return if (customUrl.endsWith("/")) customUrl else "$customUrl/"
        }

        val isStandardEmulator = Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.PRODUCT.contains("sdk")

        val isGenymotion = Build.MANUFACTURER.contains("Genymotion") || Build.PRODUCT.contains("vbox86p")

        return when {
            isGenymotion -> DEFAULT_GENYMOTION_URL
            isStandardEmulator -> DEFAULT_EMULATOR_URL
            else -> DEFAULT_LAN_URL
        }
    }

    @Volatile
    private var retrofit: Retrofit? = null

    fun getClient(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            val tokenManager = TokenManager(context.applicationContext)

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClientBuilder = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(130, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)

            if (isMockMode) {
                okHttpClientBuilder.addInterceptor(MockInterceptor())
            }

            val okHttpClient = okHttpClientBuilder.build()

            Retrofit.Builder()
                .baseUrl(getBaseUrl(context.applicationContext))
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build().also { retrofit = it }
        }
    }

    fun <T> createService(context: Context, serviceClass: Class<T>): T {
        return getClient(context).create(serviceClass)
    }

    fun getAuthApiService(context: Context): AuthApiService {
        return createService(context, AuthApiService::class.java)
    }

    fun getPantryApiService(context: Context): PantryApiService {
        return createService(context, PantryApiService::class.java)
    }

    fun getRecipeApiService(context: Context): RecipeApiService {
        return createService(context, RecipeApiService::class.java)
    }

    fun getShoppingApiService(context: Context): ShoppingApiService {
        return createService(context, ShoppingApiService::class.java)
    }

    fun getNotificationApiService(context: Context): NotificationApiService {
        return createService(context, NotificationApiService::class.java)
    }

    fun getRecipeDocumentApiService(context: Context): RecipeDocumentApiService {
        return createService(context, RecipeDocumentApiService::class.java)
    }
}
