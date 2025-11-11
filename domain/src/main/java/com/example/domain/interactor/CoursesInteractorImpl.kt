package com.example.domain.interactor

import com.example.domain.api.CoursesInteractor
import com.example.domain.repository.CoursesLocalRepository
import com.example.domain.repository.CoursesRemoteRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class CoursesInteractorImpl(
    private val remoteRepository: CoursesRemoteRepository,
    private val localRepository: CoursesLocalRepository,
) : CoursesInteractor {

    override fun getCourses(): Flow<CourseResource> = flow {
        localRepository.getCourses().collect { localCourseResource ->
            if (localCourseResource is CourseResource.Success && localCourseResource.courses.isNotEmpty()) {
                emit(localCourseResource)
                return@collect
            }
            remoteRepository.getCourses().collect { remoteCourseResource ->
                if (remoteCourseResource is CourseResource.Success)
                    localRepository.addCourses(remoteCourseResource.courses)

                emit(remoteCourseResource)
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun getFavorites(): Flow<CourseResource> {
        return localRepository.getFavorites()
    }

    override fun changeFavorite(id: Int) {
        localRepository.changeFavorite(id)
    }
}