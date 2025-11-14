package com.example.domain.interactor

import com.example.domain.api.CoursesInteractor
import com.example.domain.repository.CoursesLocalRepository
import com.example.domain.repository.CoursesRemoteRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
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
        var wasNetworkError = !tryUpdateDataFromRemote(this)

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
    }.flowOn(Dispatchers.IO)


    override fun getSortedCourses(
        needToRefresh: Boolean,
        sortByAscending: Boolean
    ): Flow<CourseResource> = flow {
        if (needToRefresh)
            tryUpdateDataFromRemote(this)

        val sortedFlow = localRepository.getCourses().map { courseResource ->
            when (courseResource) {
                is CourseResource.Success -> {
                    val courses = courseResource.courses
                    val sortedCourses = if (sortByAscending)
                        courses.sortedBy { it.publishDate }
                    else
                        courses.sortedByDescending { it.publishDate }

                    CourseResource.Success(sortedCourses)
                }

                is CourseResource.Error -> courseResource
            }
        }
        emitAll(sortedFlow)
    }.flowOn(Dispatchers.IO)


    /** @return true if successful, false otherwise */
    private suspend fun tryUpdateDataFromRemote(collector: FlowCollector<CourseResource>): Boolean {
        val remoteCourses = remoteRepository.getCourses().first()
        return when (remoteCourses) {
            is CourseResource.Success -> {
                localRepository.addCourses(remoteCourses.courses)
                true
            }

            is CourseResource.Error -> {
                collector.emit(remoteCourses)
                false
            }
        }
    }


    override fun getFavorites(): Flow<CourseResource> {
        return localRepository.getFavorites()
    }

    override fun changeFavorite(id: Int) {
        localRepository.changeFavorite(id)
    }
}