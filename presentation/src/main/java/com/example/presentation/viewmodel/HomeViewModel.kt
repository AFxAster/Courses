package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.api.GetCoursesUseCase
import com.example.domain.resource.CourseResource
import com.example.presentation.state.CourseState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getCoursesUseCase: GetCoursesUseCase
) : ViewModel() {

    private val _coursesState: MutableStateFlow<CourseState> = MutableStateFlow(CourseState.Loading)
    val courseState: StateFlow<CourseState> get() = _coursesState

    init {
        viewModelScope.launch {
            getCoursesUseCase.getCourses().collect {
                when (it) {
                    is CourseResource.Success -> {
                        _coursesState.value = CourseState.Content(it.courses)
                    }

                    else -> _coursesState.value = CourseState.Error
                }
            }
        }
    }


    fun changeFavorite(id: Int) {
        val currentState = _coursesState.value
        if (currentState !is CourseState.Content) return
        val updatedCourses = currentState.courses.map {
            if (it.id == id) {
                it.copy(
                    hasLike = !it.hasLike
                )
            } else
                it
        }
        _coursesState.value = CourseState.Content(updatedCourses)
    }
}