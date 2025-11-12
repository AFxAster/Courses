package com.example.data.network

import com.example.data.network.dto.CourseDto
import com.example.domain.entity.Course
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun CourseDto.toCourse(): Course {
    return Course(
        hasLike = hasLike,
        id = id,
        price = price,
        publishDate = publishDate.toFormattedDate(),
        rate = rate,
        startDate = startDate.toFormattedDate(),
        text = text,
        title = title
    )
}

fun List<CourseDto>.toCourses(): List<Course> = map { it.toCourse() }

private fun String.toFormattedDate(): Date {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return inputFormat.parse(this)!!
}