package com.example.domain.resource

import com.example.domain.entity.Course

sealed interface CourseResource {
    data class Error(val errorCode: Int?, val message: String?) : CourseResource
    data class Success(val courses: List<Course>) : CourseResource
}