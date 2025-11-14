package com.example.domain.interactor

import com.example.domain.api.CoursesInteractor
import com.example.domain.repository.CoursesLocalRepository
import com.example.domain.repository.CoursesRemoteRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class CoursesInteractorImpl(
    private val remoteRepository: CoursesRemoteRepository,
    private val localRepository: CoursesLocalRepository,
) : CoursesInteractor {

    /**
     * 1. Do request to net
     * 2. If successful write response to local repo
     * 3. Return flow from local repo with relevant data
     */
    override fun getCourses(): Flow<CourseResource> = flow {
        remoteRepository.getCourses().collect { courseResource ->
            var wasNetworkError = false
            when (courseResource) {
                is CourseResource.Success -> localRepository.addCourses(courseResource.courses)
                is CourseResource.Error -> {
                    wasNetworkError = true
                    emit(courseResource)
                }
            }

            val localFlow = localRepository.getCourses()
            val localFirst = localFlow.first()
            when (localFirst) {
                is CourseResource.Success -> {
                    // Exclude case when there was no network error but db was empty because response is empty
                    if (!(localFirst.courses.isEmpty() && wasNetworkError))
                        emitAll(localFlow)
                }

                is CourseResource.Error -> emit(localFirst)
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun getSortedCourses(sortByAscending: Boolean): Flow<CourseResource> {
        return localRepository.getCourses().map { courseResource ->
            if (courseResource is CourseResource.Success) {
                val courses = courseResource.courses
                val sortedCourses = if (sortByAscending)
                    courses.sortedBy { it.publishDate }
                else
                    courses.sortedByDescending { it.publishDate }

                CourseResource.Success(sortedCourses)
            } else
                courseResource
        }
    }

    override fun getFavorites(): Flow<CourseResource> {
        return localRepository.getFavorites()
    }

    override fun changeFavorite(id: Int) {
        localRepository.changeFavorite(id)
    }
}