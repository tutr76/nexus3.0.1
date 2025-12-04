package com.example.nexus.data

import androidx.room.*

@Dao
interface UserDao {
    // Простая вставка
    @Insert
    suspend fun insert(user: User): Long

    // Правильные запросы:
    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    // Простой запрос для проверки существования email
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    suspend fun checkEmailExists(email: String): Boolean

    // Удаление
    @Delete
    suspend fun delete(user: User)
}