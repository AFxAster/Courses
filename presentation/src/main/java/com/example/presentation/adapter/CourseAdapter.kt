package com.example.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.domain.entity.Course
import com.example.presentation.databinding.CourseItemBinding

class CourseAdapter : RecyclerView.Adapter<CourseViewHolder>() {

    var courses: List<Course> = emptyList()
        set(value) {
            val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
                override fun getOldListSize(): Int = field.size

                override fun getNewListSize(): Int = value.size

                override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean =
                    field[oldItemPosition].id == value[newItemPosition].id

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean = field[oldItemPosition] == value[newItemPosition]
            })
            field = value
            diffResult.dispatchUpdatesTo(this)
        }

    private var sortedByAscending: Boolean? = null

    var onFavoriteClick: ((id: Int) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CourseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return CourseViewHolder(
            CourseItemBinding.inflate(inflater, parent, false)
        )
    }

    override fun onBindViewHolder(
        holder: CourseViewHolder,
        position: Int
    ) {
        holder.bind(courses[position], onFavoriteClick)
    }

    override fun getItemCount(): Int = courses.size

    fun sortByDate() {
        if (sortedByAscending == null) {
            sortedByAscending = false
        }
        sortedByAscending?.let { sortedByAscendingNonNull ->
            courses = if (sortedByAscendingNonNull) {
                courses.sortedBy { it.publishDate }
            } else {
                courses.sortedByDescending {
                    it.publishDate
                }
            }
            sortedByAscending = !sortedByAscendingNonNull
        }
    }
}