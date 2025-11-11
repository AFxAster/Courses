package com.example.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.presentation.R
import com.example.presentation.adapter.CourseAdapter
import com.example.presentation.databinding.FragmentFavoriteBinding
import com.example.presentation.state.CourseState
import com.example.presentation.viewmodel.FavoriteViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding: FragmentFavoriteBinding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModel()

    private val adapter = CourseAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.favoritesRv.adapter = adapter
        adapter.onFavoriteClick = viewModel::changeFavorite

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::showState)
            }
        }
    }

    private fun showState(state: CourseState) {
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
            favoritesRv.isVisible = true
            emptyStub.isVisible = false
            loading.isVisible = false
        }
    }

    private fun showEmpty() {
        with(binding) {
            emptyStub.isVisible = true
            favoritesRv.isVisible = false
            loading.isVisible = false
        }
    }

    private fun showLoading() {
        with(binding) {
            loading.isVisible = true
            emptyStub.isVisible = false
            favoritesRv.isVisible = false
        }
    }

    private fun showError() {
        binding.loading.isVisible = false
        Toast.makeText(requireContext(), getString(R.string.network_error), Toast.LENGTH_SHORT)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}