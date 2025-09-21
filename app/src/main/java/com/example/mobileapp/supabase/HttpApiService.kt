package com.example.mobileapp.supabase

import android.util.Log
import com.example.mobileapp.User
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

class HttpApiService {
    
    private val client = HttpClient(CIO) {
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
    
    private val supabaseUrl = SupabaseConfig.SUPABASE_URL
    private val supabaseKey = SupabaseConfig.SUPABASE_ANON_KEY
    
    suspend fun testConnection(): Boolean {
        return try {
            Log.d("HttpApiService", "Testing Supabase HTTP API connection...")
            
            val response = client.get("$supabaseUrl/rest/v1/users?select=count") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }
            
            Log.d("HttpApiService", "Response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Response body: $responseBody")
            
            if (response.status.isSuccess()) {
                Log.d("HttpApiService", "Supabase HTTP API connection successful!")
                true
            } else {
                Log.e("HttpApiService", "Supabase HTTP API connection failed: ${response.status}")
                false
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception during connection test", e)
            false
        }
    }
    
    suspend fun createUser(user: User): Result<Boolean> {
        return try {
            Log.d("HttpApiService", "Creating user via HTTP API: ${user.name} (${user.email})")
            
            val userData = mapOf(
                "name" to user.name,
                "email" to user.email
            )
            
            val response = client.post("$supabaseUrl/rest/v1/users") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(userData)
            }
            
            Log.d("HttpApiService", "Create user response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Create user response body: $responseBody")
            
            if (response.status.isSuccess()) {
                Log.d("HttpApiService", "User created successfully via HTTP API")
                // Получаем созданного пользователя для получения UUID
                val getUserResult = getUserByEmail(user.email)
                if (getUserResult.isSuccess) {
                    val createdUser = getUserResult.getOrNull()
                    if (createdUser != null) {
                        Log.d("HttpApiService", "User created with UUID: ${createdUser.id}")
                    }
                }
                Result.success(true)
            } else {
                Log.e("HttpApiService", "Failed to create user via HTTP API: ${response.status} - $responseBody")
                Result.failure(Exception("Failed to create user: ${response.status} - $responseBody"))
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception creating user via HTTP API", e)
            Result.failure(e)
        }
    }
    
    suspend fun getUserByEmail(email: String): Result<User?> {
        return try {
            Log.d("HttpApiService", "Getting user by email via HTTP API: $email")
            
            val response = client.get("$supabaseUrl/rest/v1/users?email=eq.$email") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }
            
            Log.d("HttpApiService", "Get user response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Get user response body: $responseBody")
            
            if (response.status.isSuccess()) {
                val users = response.body<List<Map<String, Any>>>()
                if (users.isNotEmpty()) {
                    val userData = users.first()
                    val user = User(
                        id = userData["id"] as String,
                        name = userData["name"] as String,
                        email = userData["email"] as String,
                        isGuest = false
                    )
                    Log.d("HttpApiService", "User found via HTTP API: $user")
                    Result.success(user)
                } else {
                    Log.d("HttpApiService", "User not found via HTTP API")
                    Result.success(null)
                }
            } else {
                Log.e("HttpApiService", "Failed to get user via HTTP API: ${response.status}")
                Result.failure(Exception("Failed to get user: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception getting user via HTTP API", e)
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(id: String): Result<User?> {
        return try {
            Log.d("HttpApiService", "Getting user by ID via HTTP API: $id")
            
            val response = client.get("$supabaseUrl/rest/v1/users?id=eq.$id") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }
            
            Log.d("HttpApiService", "Get user by ID response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Get user by ID response body: $responseBody")
            
            if (response.status.isSuccess()) {
                val users = response.body<List<Map<String, Any>>>()
                if (users.isNotEmpty()) {
                    val userData = users.first()
                    val user = User(
                        id = userData["id"] as String,
                        name = userData["name"] as String,
                        email = userData["email"] as String,
                        isGuest = false
                    )
                    Log.d("HttpApiService", "User found by ID via HTTP API: $user")
                    Result.success(user)
                } else {
                    Log.d("HttpApiService", "User not found by ID via HTTP API")
                    Result.success(null)
                }
            } else {
                Log.e("HttpApiService", "Failed to get user by ID via HTTP API: ${response.status}")
                Result.failure(Exception("Failed to get user by ID: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception getting user by ID via HTTP API", e)
            Result.failure(e)
        }
    }
    
    suspend fun getUsersCount(): Result<Int> {
        return try {
            Log.d("HttpApiService", "Getting users count via HTTP API")
            
            val response = client.get("$supabaseUrl/rest/v1/users?select=count") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }
            
            Log.d("HttpApiService", "Get count response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Get count response body: $responseBody")
            
            if (response.status.isSuccess()) {
                val countData = response.body<List<Map<String, Any>>>()
                val count = if (countData.isNotEmpty()) {
                    (countData.first()["count"] as? Number)?.toInt() ?: 0
                } else {
                    0
                }
                Log.d("HttpApiService", "Users count via HTTP API: $count")
                Result.success(count)
            } else {
                Log.e("HttpApiService", "Failed to get count via HTTP API: ${response.status}")
                Result.failure(Exception("Failed to get count: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception getting count via HTTP API", e)
            Result.failure(e)
        }
    }
    
    suspend fun createTransaction(transaction: com.example.mobileapp.data.Transaction): Result<Boolean> {
        return try {
            Log.d("HttpApiService", "Creating transaction via HTTP API: ${transaction.description}")
            
            val transactionData = mapOf(
                "id" to transaction.id,
                "amount" to transaction.amount,
                "description" to (transaction.description ?: ""),
                "category" to transaction.category,
                "type" to transaction.type.name,
                "date" to transaction.date.time,
                "user_id" to (transaction.userId ?: "guest")
            )
            
            val response = client.post("$supabaseUrl/rest/v1/transactions") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody(transactionData)
            }
            
            Log.d("HttpApiService", "Create transaction response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("HttpApiService", "Create transaction response body: $responseBody")
            
            if (response.status.isSuccess()) {
                Log.d("HttpApiService", "Transaction created successfully via HTTP API")
                Result.success(true)
            } else {
                Log.e("HttpApiService", "Failed to create transaction via HTTP API: ${response.status} - $responseBody")
                Result.failure(Exception("Failed to create transaction: ${response.status} - $responseBody"))
            }
        } catch (e: Exception) {
            Log.e("HttpApiService", "Exception creating transaction via HTTP API", e)
            Result.failure(e)
        }
    }
    
    fun close() {
        client.close()
    }
}
