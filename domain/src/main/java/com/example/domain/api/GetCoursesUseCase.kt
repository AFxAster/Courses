package com.example.domain.api

import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow

interface GetCoursesUseCase {

    fun getCourses(): Flow<CourseResource>
}