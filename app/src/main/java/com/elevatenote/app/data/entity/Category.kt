package com.elevatenote.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index("name")]
)
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Int = 0,
    val icon: String = "folder",
    val createdAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0
)
