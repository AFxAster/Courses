package com.example.data.db

import com.example.data.db.entity.CourseEntity
import com.example.domain.entity.Course
import java.util.Calendar

fun Course.toCourseEntity(): CourseEntity {
    return CourseEntity(
        id = id,
        price = price,
        publishDate = publishDate,
        rate = rate,
        startDate = startDate,
        text = text,
        title = title,
        hasLike = hasLike,
        updateDateTimeInMillis = Calendar.getInstance().timeInMillis
    )
}

fun List<Course>.toCourseEntities(): List<CourseEntity> = map { it.toCourseEntity() }

fun CourseEntity.toCourse(): Course {
    return Course(
        id = id,
        price = price,
        publishDate = publishDate,
        rate = rate,
        startDate = startDate,
        text = text,
        title = title,
        hasLike = hasLike
    )
}

fun List<CourseEntity>.toCourses(): List<Course> = map { it.toCourse() }