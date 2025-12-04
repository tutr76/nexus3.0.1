package com.example.nexus.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "password")
    val password: String,

    @ColumnInfo(name = "registration_date")
    val registrationDate: Long = System.currentTimeMillis()
) {
    constructor(fullName: String, email: String, password: String) : this(
        id = 0,
        fullName = fullName,
        email = email,
        password = password,
        registrationDate = System.currentTimeMillis()
    )
}