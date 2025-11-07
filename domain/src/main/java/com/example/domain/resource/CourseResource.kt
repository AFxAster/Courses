package com.example.domain.resource

import com.example.domain.entity.Course

sealed interface CourseResource {
    data class Error(val errorCode: Int) : CourseResource
    data class Success(val courses: List<Course>) : CourseResource
}