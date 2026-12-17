package com.example.rumbopeandroidapp.data.supabase

import com.example.rumbopeandroidapp.BuildConfig

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.ktor.websocket.WebSocketDeflateExtension.Companion.install
import io.github.jan.supabase.realtime.Realtime
object SupabaseClientConfig {

    private val SUPABASE_URL = BuildConfig.RUMBOPE_SUPABASE_URL
    private val SUPABASE_KEY = BuildConfig.RUMBOPE_SUPABASE_KEY


    val supabaseUrl: String = SUPABASE_URL

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }
    }
}
