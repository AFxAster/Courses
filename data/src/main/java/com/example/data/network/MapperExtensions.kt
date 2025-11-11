package com.example.data.network

import com.example.data.network.dto.CourseDto
import com.example.domain.entity.Course

fun CourseDto.toCourse(): Course {
    return Course(
        hasLike = hasLike,
        id = id,
        price = price,
        publishDate = publishDate,
        rate = rate,
        startDate = startDate,
        text = text,
        title = title
    )
}

fun List<CourseDto>.toCourses(): List<Course> = map { it.toCourse() }