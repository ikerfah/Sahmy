package com.ikerfah.sahmy.data

import android.util.Log
import com.ikerfah.sahmy.BuildConfig
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json

private const val TAG = "SahmyNet"

private const val SUPABASE_URL = "https://reqpvkvxmqbrvyimefsr.supabase.co"
private const val SUPABASE_ANON_KEY = "sb_publishable_1CRoOSpZ8Ki5R5bTKwkHAg_XPztiMCH"

object AppConfig {
    val investorEmail: String = BuildConfig.INVESTOR_EMAIL
    val investorPassword: String = BuildConfig.INVESTOR_PASSWORD

    val canUseSupabase: Boolean
        get() = investorEmail.isNotBlank() && investorPassword.isNotBlank()
}

object AppContainer {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val dealRepository: DealRepository by lazy { buildRepository() }

    @OptIn(SupabaseInternal::class)
    private fun buildRepository(): DealRepository {
        if (!AppConfig.canUseSupabase) {
            Log.d(TAG, "No credentials — using offline demo mode")
            return OfflineDealRepository()
        }

        val client = createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY,
        ) {
            defaultSerializer = KotlinXSerializer(Json { ignoreUnknownKeys = true })
            install(Postgrest)
            install(Auth)
            install(Realtime)
            httpConfig {
                // Fail fast so the UI doesn't hang — auto-falls back to offline on timeout.
                // Note: no socketTimeoutMillis here — that would kill the Realtime WebSocket.
                install(HttpTimeout) {
                    connectTimeoutMillis = 5_000
                    requestTimeoutMillis = 10_000
                }
                install(Logging) {
                    level = LogLevel.ALL
                    logger = object : Logger {
                        override fun log(message: String) {
                            message.chunked(3000).forEach { Log.d(TAG, it) }
                        }
                    }
                }
            }
        }
        return SupabaseDealRepository(
            supabase = client,
            investorEmail = AppConfig.investorEmail,
            investorPassword = AppConfig.investorPassword,
            scope = appScope,
        )
    }
}
