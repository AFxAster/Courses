package com.example.domain.api

import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow

interface CoursesInteractor {

    fun getCourses(): Flow<CourseResource>

    fun getSortedCourses(sortByAscending: Boolean): Flow<CourseResource>

    fun getFavorites(): Flow<CourseResource>

    fun changeFavorite(id: Int)
}