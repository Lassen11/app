package com.example.mobileapp.supabase

import com.example.mobileapp.data.Transaction
import com.example.mobileapp.supabase.models.RemoteTransaction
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

class TransactionService {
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

    suspend fun createTransaction(transaction: Transaction): Result<RemoteTransaction> {
        return try {
            val remoteTransaction = RemoteTransaction(
                id = transaction.id.toString(),
                amount = transaction.amount,
                description = transaction.description ?: "",
                category = transaction.category,
                type = transaction.type.name,
                date = transaction.date.time,
                user_id = transaction.userId ?: "guest",
                created_at = System.currentTimeMillis().toString(),
                updated_at = System.currentTimeMillis().toString()
            )

            val response = client.post("$supabaseUrl/rest/v1/transactions") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(remoteTransaction)
            }

            if (response.status.isSuccess()) {
                val createdTransaction = response.body<List<RemoteTransaction>>().first()
                Result.success(createdTransaction)
            } else {
                Result.failure(Exception("Failed to create transaction: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTransactionsByUser(userId: String): Result<List<RemoteTransaction>> {
        return try {
            val response = client.get("$supabaseUrl/rest/v1/transactions?user_id=eq.$userId") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }

            if (response.status.isSuccess()) {
                val transactions = response.body<List<RemoteTransaction>>()
                Result.success(transactions)
            } else {
                Result.failure(Exception("Failed to get transactions: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTransaction(transaction: Transaction): Result<RemoteTransaction> {
        return try {
            val remoteTransaction = RemoteTransaction(
                id = transaction.id.toString(),
                amount = transaction.amount,
                description = transaction.description ?: "",
                category = transaction.category,
                type = transaction.type.name,
                date = transaction.date.time,
                user_id = transaction.userId ?: "guest",
                created_at = System.currentTimeMillis().toString(),
                updated_at = System.currentTimeMillis().toString()
            )

            val response = client.patch("$supabaseUrl/rest/v1/transactions?id=eq.${transaction.id}") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(remoteTransaction)
            }

            if (response.status.isSuccess()) {
                val updatedTransaction = response.body<List<RemoteTransaction>>().first()
                Result.success(updatedTransaction)
            } else {
                Result.failure(Exception("Failed to update transaction: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(transactionId: String): Result<Boolean> {
        return try {
            val response = client.delete("$supabaseUrl/rest/v1/transactions?id=eq.$transactionId") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
            }

            if (response.status.isSuccess()) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to delete transaction: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        client.close()
    }
}
