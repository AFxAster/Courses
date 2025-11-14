package com.example.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.presentation.adapter.CourseAdapter
import com.example.presentation.adapter.CourseSpacingItemDecoration
import com.example.presentation.databinding.FragmentHomeBinding
import com.example.presentation.state.CourseState
import com.example.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModel()

    private val adapter = CourseAdapter()

    private val itemDecoration = CourseSpacingItemDecoration(16)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding) {
            root.setOnRefreshListener {
                viewModel.refresh()
            }

            coursesRv.adapter = adapter
            coursesRv.addItemDecoration(itemDecoration)
            adapter.onFavoriteClick = viewModel::changeFavorite

            sortLabel.setOnClickListener {
                viewModel.sortCoursesByDate()
                coursesRv.scrollToPosition(0)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::showState)
            }
        }
    }

    private fun showState(state: CourseState) {
        binding.root.isRefreshing = false
        when (state) {
            is CourseState.Loading -> showLoading()
            is CourseState.Empty -> showEmpty()
            is CourseState.Error -> showError()
            is CourseState.Content -> showContent(state)
        }
    }

    private fun showContent(state: CourseState.Content) {
        adapter.courses = state.courses
        with(binding) {
            coursesRv.isVisible = true
            sortLabel.isVisible = true

            loading.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showLoading() {
        with(binding) {
            loading.isVisible = true

            coursesRv.isVisible = false
            sortLabel.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showEmpty() {
        with(binding) {
            loading.isVisible = false
            coursesRv.isVisible = false
            sortLabel.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showError() {
        with(binding) {
            errorStub.isVisible = true

            loading.isVisible = false
            coursesRv.isVisible = false
            sortLabel.isVisible = false
        }
    }

    override fun onDestroyView() {
        binding.coursesRv.removeItemDecoration(itemDecoration)
        _binding = null
        super.onDestroyView()
    }
}