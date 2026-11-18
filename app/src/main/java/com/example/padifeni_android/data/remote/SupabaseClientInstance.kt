package com.example.padifeni_android.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientInstance {
    val client = createSupabaseClient(
        supabaseUrl = "https://idlysrekgzneyusyxxwy.supabase.co",
        supabaseKey = "sb_publishable_k4aSso4MqwZzYiyt_uXN-w_q1dGdaUq"
    ) {
        install(Postgrest)
        install(Auth)
    }
}