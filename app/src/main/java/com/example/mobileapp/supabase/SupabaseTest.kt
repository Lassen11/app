package com.example.mobileapp.supabase

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class SupabaseTest {
    
    suspend fun testConnection(): Boolean {
        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 10000
            }
        }
        
        return try {
            Log.d("SupabaseTest", "Testing connection to Supabase...")
            
            val response = client.get("${SupabaseConfig.SUPABASE_URL}/rest/v1/users?select=count") {
                headers {
                    append("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
                }
            }
            
            Log.d("SupabaseTest", "Response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("SupabaseTest", "Response body: $responseBody")
            
            if (response.status.isSuccess()) {
                Log.d("SupabaseTest", "Connection successful!")
                true
            } else {
                Log.e("SupabaseTest", "Connection failed: ${response.status}")
                false
            }
        } catch (e: Exception) {
            Log.e("SupabaseTest", "Exception during connection test", e)
            false
        } finally {
            client.close()
        }
    }
    
    suspend fun testCreateUser(): Boolean {
        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 10000
            }
        }
        
        return try {
            Log.d("SupabaseTest", "Testing user creation...")
            
            val testUser = mapOf(
                "id" to "test_${System.currentTimeMillis()}",
                "name" to "Test User",
                "email" to "test@example.com"
            )
            
            val response = client.post("${SupabaseConfig.SUPABASE_URL}/rest/v1/users") {
                headers {
                    append("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(testUser)
            }
            
            Log.d("SupabaseTest", "Create user response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("SupabaseTest", "Create user response body: $responseBody")
            
            if (response.status.isSuccess()) {
                Log.d("SupabaseTest", "User creation successful!")
                true
            } else {
                Log.e("SupabaseTest", "User creation failed: ${response.status}")
                false
            }
        } catch (e: Exception) {
            Log.e("SupabaseTest", "Exception during user creation test", e)
            false
        } finally {
            client.close()
        }
    }
}
