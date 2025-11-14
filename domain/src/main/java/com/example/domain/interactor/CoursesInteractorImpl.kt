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
     * 1. Check local saved courses
     * 2. If there are none, request to network and if successful write response to local repo
     * 3. Return flow from local repo with relevant data
     */
    override fun getCourses(): Flow<CourseResource> = flow {
        val coursesFlow = localRepository.getCourses()
        val first = coursesFlow.first()
        if (first is CourseResource.Success && first.courses.isEmpty()) {
            remoteRepository.getCourses().collect { remoteCourseResource ->
                if (remoteCourseResource is CourseResource.Success) {
                    localRepository.addCourses(remoteCourseResource.courses)
                    emitAll(coursesFlow)
                } else
                    emit(remoteCourseResource)
            }
        } else
            emitAll(coursesFlow)

    }.flowOn(Dispatchers.IO)

    override fun getSortedCourses(sortByAscending: Boolean): Flow<CourseResource> {
        return localRepository.getCourses().map { courseResource ->
            if (courseResource is CourseResource.Success) {
                val courses = courseResource.courses
                val sortedCourses =
                    if (sortByAscending) {
                        courses.sortedBy { it.publishDate }
                    } else {
                        courses.sortedByDescending {
                            it.publishDate
                        }
                    }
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