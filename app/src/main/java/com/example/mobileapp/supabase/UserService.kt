package com.example.mobileapp.supabase

import android.util.Log
import com.example.mobileapp.User
import com.example.mobileapp.supabase.models.RemoteUser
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

class UserService {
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

    suspend fun createUser(user: User): Result<RemoteUser> {
        return try {
            Log.d("UserService", "Creating user: ${user.name} (${user.email})")
            
            val remoteUser = RemoteUser(
                id = user.id,
                name = user.name,
                email = user.email
            )

            Log.d("UserService", "Sending request to: $supabaseUrl/rest/v1/users")
            Log.d("UserService", "User data: $remoteUser")

            val response = client.post("$supabaseUrl/rest/v1/users") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(remoteUser)
            }

            Log.d("UserService", "Response status: ${response.status}")
            val responseBody = response.body<String>()
            Log.d("UserService", "Response body: $responseBody")

            if (response.status.isSuccess()) {
                val createdUser = response.body<List<RemoteUser>>().first()
                Log.d("UserService", "User created successfully: $createdUser")
                Result.success(createdUser)
            } else {
                Log.e("UserService", "Failed to create user: ${response.status} - $responseBody")
                Result.failure(Exception("Failed to create user: ${response.status} - $responseBody"))
            }
        } catch (e: Exception) {
            Log.e("UserService", "Exception creating user", e)
            Result.failure(e)
        }
    }

    suspend fun getUserById(id: String): Result<RemoteUser?> {
        return try {
            val response = client.get("$supabaseUrl/rest/v1/users?id=eq.$id") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }

            if (response.status.isSuccess()) {
                val users = response.body<List<RemoteUser>>()
                Result.success(users.firstOrNull())
            } else {
                Result.failure(Exception("Failed to get user: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(user: User): Result<RemoteUser> {
        return try {
            val remoteUser = RemoteUser(
                id = user.id,
                name = user.name,
                email = user.email,
            )

            val response = client.patch("$supabaseUrl/rest/v1/users?id=eq.${user.id}") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(remoteUser)
            }

            if (response.status.isSuccess()) {
                val updatedUser = response.body<List<RemoteUser>>().first()
                Result.success(updatedUser)
            } else {
                Result.failure(Exception("Failed to update user: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUser(id: String): Result<Boolean> {
        return try {
            val response = client.delete("$supabaseUrl/rest/v1/users?id=eq.$id") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }

            if (response.status.isSuccess()) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to delete user: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllUsers(): List<RemoteUser> {
        return try {
            val response = client.get("$supabaseUrl/rest/v1/users") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }
            
            if (response.status.isSuccess()) {
                val responseBody = response.body<String>()
                kotlinx.serialization.json.Json.decodeFromString<List<RemoteUser>>(responseBody)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("UserService", "Error getting users: ${e.message}", e)
            emptyList()
        }
    }

    fun close() {
        client.close()
    }
}
