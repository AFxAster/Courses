package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.api.CoursesInteractor
import com.example.domain.resource.CourseResource
import com.example.presentation.state.CourseState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoriteViewModel(
    private val coursesInteractor: CoursesInteractor
) : ViewModel() {

    private val _state: MutableStateFlow<CourseState> = MutableStateFlow(CourseState.Empty)
    val state: StateFlow<CourseState> get() = _state

    private var job: Job? = null

    init {
        load()
    }

    private fun load() {
        _state.value = CourseState.Loading
        job?.cancel()
        job = viewModelScope.launch {
            coursesInteractor.getFavorites().collect { favoriteResource ->
                when (favoriteResource) {
                    is CourseResource.Error -> _state.value = CourseState.Error

                    is CourseResource.Success -> {
                        _state.value = if (favoriteResource.courses.isNotEmpty())
                            CourseState.Content(favoriteResource.courses)
                        else
                            CourseState.Empty
                    }
                }
            }
        }
    }

    fun changeFavorite(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            coursesInteractor.changeFavorite(id)
        }
    }

    fun refresh() {
        load()
    }

    fun deleteFavorite(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            coursesInteractor.changeFavorite(id)
        }
    }

}