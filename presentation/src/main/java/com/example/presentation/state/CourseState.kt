package com.example.presentation.state

import com.example.domain.entity.Course

sealed interface CourseState {
    data object Loading : CourseState
    data object Empty : CourseState
    data object Error : CourseState
    data class Content(val courses: List<Course>) : CourseState
}