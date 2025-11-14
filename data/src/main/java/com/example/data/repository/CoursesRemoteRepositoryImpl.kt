package com.example.data.repository

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.network.CoursesApi
import com.example.data.network.toCourses
import com.example.domain.repository.CoursesRemoteRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection

class CoursesRemoteRepositoryImpl(
    private val api: CoursesApi,
    private val connectivityManager: ConnectivityManager
) : CoursesRemoteRepository {

    override fun getCourses(): Flow<CourseResource> = flow {
        if (!isNetworkAvailable()) {
            emit(CourseResource.Error(HttpURLConnection.HTTP_UNAVAILABLE, null))
            return@flow
        }

        try {
            val response = api.getCourses().body()
            if (response == null) {
                emit(CourseResource.Error(HttpURLConnection.HTTP_INTERNAL_ERROR, null))
            } else {
                emit(CourseResource.Success(response.courses.toCourses()))
            }
        } catch (error: HttpException) {
            emit(CourseResource.Error(error.code(), error.message()))
        } catch (error: IOException) {
            emit(CourseResource.Error(null, error.message))
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        return networkCapabilities != null &&
                (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
    }
}