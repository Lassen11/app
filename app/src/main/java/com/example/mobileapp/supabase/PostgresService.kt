package com.example.mobileapp.supabase

import android.util.Log
import com.example.mobileapp.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet

class PostgresService {
    
    private val connectionString = "jdbc:postgresql://db.gockqcoxxmytqsbmrbxx.supabase.co:5432/postgres?user=postgres&password=geraLORD_090&ssl=true"
    
    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d("PostgresService", "Testing PostgreSQL connection...")
            val connection = DriverManager.getConnection(connectionString)
            val isValid = connection.isValid(5)
            connection.close()
            
            if (isValid) {
                Log.d("PostgresService", "PostgreSQL connection successful!")
            } else {
                Log.e("PostgresService", "PostgreSQL connection failed!")
            }
            
            isValid
        } catch (e: Exception) {
            Log.e("PostgresService", "PostgreSQL connection error", e)
            false
        }
    }
    
    suspend fun createUser(user: User): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d("PostgresService", "Creating user: ${user.name} (${user.email})")
            
            val connection = DriverManager.getConnection(connectionString)
            
            // Проверяем, существует ли пользователь
            val checkQuery = "SELECT id FROM users WHERE id = ? OR email = ?"
            val checkStmt = connection.prepareStatement(checkQuery)
            checkStmt.setString(1, user.id)
            checkStmt.setString(2, user.email)
            val resultSet = checkStmt.executeQuery()
            
            if (resultSet.next()) {
                Log.d("PostgresService", "User already exists")
                resultSet.close()
                checkStmt.close()
                connection.close()
                return@withContext Result.success(true)
            }
            
            // Создаем пользователя
            val insertQuery = """
                INSERT INTO users (id, name, email, created_at, updated_at) 
                VALUES (?, ?, ?, NOW(), NOW())
            """.trimIndent()
            
            val insertStmt = connection.prepareStatement(insertQuery)
            insertStmt.setString(1, user.id)
            insertStmt.setString(2, user.name)
            insertStmt.setString(3, user.email)
            
            val rowsAffected = insertStmt.executeUpdate()
            
            insertStmt.close()
            connection.close()
            
            if (rowsAffected > 0) {
                Log.d("PostgresService", "User created successfully in PostgreSQL")
                Result.success(true)
            } else {
                Log.e("PostgresService", "Failed to create user in PostgreSQL")
                Result.failure(Exception("Failed to create user"))
            }
            
        } catch (e: Exception) {
            Log.e("PostgresService", "Exception creating user in PostgreSQL", e)
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(id: String): Result<User?> = withContext(Dispatchers.IO) {
        try {
            Log.d("PostgresService", "Getting user by ID: $id")
            
            val connection = DriverManager.getConnection(connectionString)
            val query = "SELECT id, name, email FROM users WHERE id = ?"
            val stmt = connection.prepareStatement(query)
            stmt.setString(1, id)
            
            val resultSet = stmt.executeQuery()
            
            if (resultSet.next()) {
                val user = User(
                    id = resultSet.getString("id"),
                    name = resultSet.getString("name"),
                    email = resultSet.getString("email"),
                    isGuest = false
                )
                
                resultSet.close()
                stmt.close()
                connection.close()
                
                Log.d("PostgresService", "User found: $user")
                Result.success(user)
            } else {
                resultSet.close()
                stmt.close()
                connection.close()
                
                Log.d("PostgresService", "User not found")
                Result.success(null)
            }
            
        } catch (e: Exception) {
            Log.e("PostgresService", "Exception getting user from PostgreSQL", e)
            Result.failure(e)
        }
    }
    
    suspend fun createTransaction(transaction: com.example.mobileapp.data.Transaction): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d("PostgresService", "Creating transaction: ${transaction.description}")
            
            val connection = DriverManager.getConnection(connectionString)
            val query = """
                INSERT INTO transactions (id, amount, description, category, type, date, user_id, created_at, updated_at) 
                VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
            """.trimIndent()
            
            val stmt = connection.prepareStatement(query)
            stmt.setLong(1, transaction.id)
            stmt.setDouble(2, transaction.amount)
            stmt.setString(3, transaction.description ?: "")
            stmt.setString(4, transaction.category)
            stmt.setString(5, transaction.type.name)
            stmt.setLong(6, transaction.date.time)
            stmt.setString(7, transaction.userId ?: "guest")
            
            val rowsAffected = stmt.executeUpdate()
            
            stmt.close()
            connection.close()
            
            if (rowsAffected > 0) {
                Log.d("PostgresService", "Transaction created successfully in PostgreSQL")
                Result.success(true)
            } else {
                Log.e("PostgresService", "Failed to create transaction in PostgreSQL")
                Result.failure(Exception("Failed to create transaction"))
            }
            
        } catch (e: Exception) {
            Log.e("PostgresService", "Exception creating transaction in PostgreSQL", e)
            Result.failure(e)
        }
    }
    
    suspend fun getUsersCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val connection = DriverManager.getConnection(connectionString)
            val query = "SELECT COUNT(*) as count FROM users"
            val stmt = connection.prepareStatement(query)
            val resultSet = stmt.executeQuery()
            
            val count = if (resultSet.next()) {
                resultSet.getInt("count")
            } else {
                0
            }
            
            resultSet.close()
            stmt.close()
            connection.close()
            
            Log.d("PostgresService", "Users count: $count")
            Result.success(count)
            
        } catch (e: Exception) {
            Log.e("PostgresService", "Exception getting users count", e)
            Result.failure(e)
        }
    }
}
