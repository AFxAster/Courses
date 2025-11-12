package com.example.domain.entity

import java.util.Date

data class Course(
    val id: Int,
    val price: String,
    val publishDate: Date,
    val rate: String,
    val startDate: Date,
    val text: String,
    val title: String,
    val hasLike: Boolean,
)
