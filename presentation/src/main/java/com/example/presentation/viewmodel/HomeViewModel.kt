package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.api.CoursesInteractor
import com.example.domain.resource.CourseResource
import com.example.presentation.state.CourseState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val coursesInteractor: CoursesInteractor
) : ViewModel() {

    private val _state: MutableStateFlow<CourseState> = MutableStateFlow(CourseState.Loading)
    val state: StateFlow<CourseState> get() = _state

    private var jobWithoutSorting: Job? = null
    private var jobSorting: Job? = null

    private var sortedByAscending: Boolean? = null

    private val courseFlowCollector = FlowCollector<CourseResource> { courseResource ->
        when (courseResource) {
            is CourseResource.Success -> {
                _state.value = if (courseResource.courses.isEmpty())
                    CourseState.Empty
                else
                    CourseState.Content(courseResource.courses)
            }

            else -> _state.value = CourseState.Error
        }
    }

    init {
        load()
    }

    private fun load() {
        _state.value = CourseState.Loading
        jobWithoutSorting?.cancel()
        jobWithoutSorting = viewModelScope.launch {
            coursesInteractor.getCourses().collect(courseFlowCollector)
        }
    }

    private fun loadSorted(needToRefresh: Boolean) {
        _state.value = CourseState.Loading
        jobWithoutSorting?.cancel()
        jobSorting?.cancel()
        jobSorting = viewModelScope.launch {
            coursesInteractor.getSortedCourses(needToRefresh, sortedByAscending!!)
                .collect(courseFlowCollector)
        }
    }

    fun changeFavorite(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            coursesInteractor.changeFavorite(id)
        }
    }

    fun sortCoursesByDate() {
        if (sortedByAscending == null) sortedByAscending = true
        sortedByAscending = !sortedByAscending!!
        loadSorted(false)
    }

    fun refresh() {
        if (sortedByAscending != null)
            loadSorted(true)
        else
            load()
    }
}