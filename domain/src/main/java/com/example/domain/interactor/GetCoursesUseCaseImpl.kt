package com.example.domain.interactor

import com.example.domain.api.GetCoursesUseCase
import com.example.domain.repository.CoursesRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow

class GetCoursesUseCaseImpl(
    private val coursesRepository: CoursesRepository
) : GetCoursesUseCase {

    override fun getCourses(): Flow<CourseResource> {
        return coursesRepository.getCourses()
    }

}