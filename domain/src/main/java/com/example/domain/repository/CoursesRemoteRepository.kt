package com.example.domain.repository

import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow

interface CoursesRemoteRepository {

    fun getCourses(): Flow<CourseResource>
}