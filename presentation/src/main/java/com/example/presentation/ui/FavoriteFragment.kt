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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.presentation.adapter.CourseAdapter
import com.example.presentation.adapter.CourseSpacingItemDecoration
import com.example.presentation.databinding.FragmentFavoriteBinding
import com.example.presentation.state.CourseState
import com.example.presentation.viewmodel.FavoriteViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModel()

    private val adapter = CourseAdapter()

    private val itemDecoration = CourseSpacingItemDecoration(16)

    private val swipeToDeleteCallback = object :
        ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
        override fun onMove(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            target: RecyclerView.ViewHolder
        ): Boolean = false

        override fun onSwiped(
            viewHolder: RecyclerView.ViewHolder,
            direction: Int
        ) {
            viewModel.deleteFavorite(adapter.courses[viewHolder.layoutPosition].id)
        }
    }
    private val itemTouchHelper = ItemTouchHelper(swipeToDeleteCallback)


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

        with(binding) {
            root.setOnRefreshListener {
                viewModel.refresh()
            }
            favoritesRv.adapter = adapter
            favoritesRv.addItemDecoration(itemDecoration)
            itemTouchHelper.attachToRecyclerView(favoritesRv)
            adapter.onFavoriteClick = viewModel::changeFavorite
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
            favoritesRv.isVisible = true
            emptyStub.isVisible = false
            loading.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showEmpty() {
        with(binding) {
            emptyStub.isVisible = true
            favoritesRv.isVisible = false
            loading.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showLoading() {
        with(binding) {
            loading.isVisible = true
            emptyStub.isVisible = false
            favoritesRv.isVisible = false
            errorStub.isVisible = false
        }
    }

    private fun showError() {
        with(binding) {
            errorStub.isVisible = true
            loading.isVisible = false
            favoritesRv.isVisible = false
            emptyStub.isVisible = false
        }
    }

    override fun onDestroyView() {
        binding.favoritesRv.removeItemDecoration(itemDecoration)
        _binding = null
        super.onDestroyView()
    }
}