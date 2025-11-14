package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "courses_table")
data class CourseEntity(
    @PrimaryKey
    val id: Int,
    val price: String,
    val publishDate: Date,
    val rate: String,
    val startDate: Date,
    val text: String,
    val title: String,
    val hasLike: Boolean,
    val updateDateTimeInMillis: Long
)