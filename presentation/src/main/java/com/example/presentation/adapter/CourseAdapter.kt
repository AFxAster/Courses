package com.example.presentation.adapter

import android.graphics.Matrix
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.domain.entity.Course
import com.example.presentation.R
import com.example.presentation.databinding.CourseItemBinding


class CourseAdapter : RecyclerView.Adapter<CourseAdapter.CourseHolder>() {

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

    var onFavoriteClick: ((id: Int) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CourseHolder {
        val inflater = LayoutInflater.from(parent.context)
        return CourseHolder(
            CourseItemBinding.inflate(inflater, parent, false)
        )
    }

    override fun onBindViewHolder(
        holder: CourseHolder,
        position: Int
    ) {
        holder.bind(courses[position], onFavoriteClick)
    }

    override fun getItemCount(): Int = courses.size

    class CourseHolder(
        private val binding: CourseItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(course: Course, onFavoriteClick: ((id: Int) -> Unit)?) {
            with(binding) {
                name.text = course.title
                price.text = "${course.price} ₽"
                description.text = course.text
                publishDate.text = course.publishDate
                rating.text = course.rate

                if (course.hasLike) {
                    favoriteBtn.setImageResource(R.drawable.ic_favorite_fill)
                    favoriteBtn.setColorFilter(
                        ContextCompat.getColor(
                            itemView.context,
                            R.color.green
                        )
                    )
                } else {
                    favoriteBtn.setImageResource(R.drawable.ic_favorite)
                    favoriteBtn.setColorFilter(
                        ContextCompat.getColor(
                            itemView.context,
                            R.color.white
                        )
                    )
                }
                onFavoriteClick?.let {
                    favoriteBtn.setOnClickListener {
                        onFavoriteClick(course.id)
                    }
                }

                val assetManager = itemView.context.assets
                val courseImages = assetManager.list("course_images")
                if (courseImages == null || courseImages.size <= 0) return@with

                val matrix = Matrix()
                image.scaleType = ImageView.ScaleType.CENTER_CROP
                matrix.set(image.imageMatrix)

                val values = FloatArray(9)
                matrix.getValues(values)
                values[Matrix.MTRANS_Y] = -80f

                matrix.setValues(values)
                image.imageMatrix = matrix

                image.scaleType = ImageView.ScaleType.MATRIX

                val index = course.id % courseImages.size
                Glide.with(itemView)
                    .load("file:///android_asset/course_images/${courseImages[index]}")
                    .into(image)
            }
        }
    }
}