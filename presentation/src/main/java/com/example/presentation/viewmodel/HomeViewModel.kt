package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.api.CoursesInteractor
import com.example.domain.resource.CourseResource
import com.example.presentation.state.CourseState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val coursesInteractor: CoursesInteractor
) : ViewModel() {

    private val _state: MutableStateFlow<CourseState> = MutableStateFlow(CourseState.Loading)
    val state: StateFlow<CourseState> get() = _state

    init {
        load()
    }

    private fun load() {
        _state.value = CourseState.Loading
        viewModelScope.launch {
            coursesInteractor.getCourses().collect {
                when (it) {
                    is CourseResource.Success -> {
                        _state.value = CourseState.Content(it.courses)
                    }

                    else -> _state.value = CourseState.Error
                }
            }
        }
    }

    fun changeFavorite(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            coursesInteractor.changeFavorite(id)
        }
    }
}