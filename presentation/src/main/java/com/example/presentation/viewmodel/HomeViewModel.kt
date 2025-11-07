package com.example.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.api.GetCoursesUseCase
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getCoursesUseCase: GetCoursesUseCase
) : ViewModel() {

    init {
        viewModelScope.launch {
            getCoursesUseCase.getCourses().collect {
                when (it) {
                    is CourseResource.Success -> Log.d("my", "${it.courses}")
                    else -> {}
                }
            }
        }
    }
}