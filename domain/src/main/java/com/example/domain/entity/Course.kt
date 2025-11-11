package com.example.domain.entity

data class Course(
    val id: Int,
    val price: String,
    val publishDate: String,
    val rate: String,
    val startDate: String,
    val text: String,
    val title: String,
    val hasLike: Boolean,
)
