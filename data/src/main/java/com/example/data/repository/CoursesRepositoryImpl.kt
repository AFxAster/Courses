package com.example.data.repository

import com.example.data.network.CoursesApi
import com.example.data.toCourse
import com.example.domain.repository.CoursesRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.net.HttpURLConnection

class CoursesRepositoryImpl(
    private val api: CoursesApi,
) : CoursesRepository {

    override fun getCourses(): Flow<CourseResource> = flow {
        try {
            val response = api.getCourses().body()
            if (response == null) {
                emit(CourseResource.Error(HttpURLConnection.HTTP_INTERNAL_ERROR))
            } else {
                emit(CourseResource.Success(response.courses.map { it.toCourse() }))
            }
        } catch (error: HttpException) {
            emit(CourseResource.Error(error.code()))
        }
    }
}