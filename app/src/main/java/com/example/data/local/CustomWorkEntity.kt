package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_works")
data class CustomWorkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rate: Int,
    val category: String = "General",
    val unitLabel: String = "Per Activity",
    val isDefault: Boolean = false,
)
