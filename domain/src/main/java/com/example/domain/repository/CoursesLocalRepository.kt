package com.example.domain.repository

import com.example.domain.entity.Course
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow

interface CoursesLocalRepository {

    fun getCourses(): Flow<CourseResource>

    fun getFavorites(): Flow<CourseResource>

    fun addCourse(course: Course)

    fun addCourses(courses: List<Course>)

    fun changeFavorite(id: Int)
}