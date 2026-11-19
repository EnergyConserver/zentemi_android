package com.example.padifeni_android.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientInstance {
    val client = createSupabaseClient(
        supabaseUrl = "https://idlysrekgzneyusyxxwy.supabase.co",
        supabaseKey = "REDACTED_SUPABASE_SECRET"
    ) {
        install(Postgrest)
        install(Auth)
    }
}