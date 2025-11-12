package com.example.presentation.adapter

import android.graphics.Matrix
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.domain.entity.Course
import com.example.presentation.R
import com.example.presentation.databinding.CourseItemBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CourseViewHolder(
    private val binding: CourseItemBinding
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(course: Course, onFavoriteClick: ((id: Int) -> Unit)?) {
        with(binding) {
            name.text = course.title
            price.text = itemView.resources.getString(R.string.price_pattern, course.price)
            description.text = course.text
            publishDate.text = course.publishDate.toFormattedString()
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

private fun Date.toFormattedString(): String {
    val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))
    return outputFormat.format(this)
}