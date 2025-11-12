package com.example.presentation.adapter

import android.content.res.Resources
import android.graphics.Rect
import android.util.TypedValue
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class CourseSpacingItemDecoration(
    private val verticalSpacing: Int,
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val childCount = parent.adapter?.itemCount ?: 0

        val position = parent.getChildAdapterPosition(view)

        when (position) {
            0 -> {
                outRect.top = 0
                outRect.bottom = (verticalSpacing / 2).toPx(view.resources)
            }

            childCount - 1 -> {
                outRect.top = (verticalSpacing / 2).toPx(view.resources)
                outRect.bottom = 0
            }

            else -> {
                outRect.top = (verticalSpacing / 2).toPx(view.resources)
                outRect.bottom = (verticalSpacing / 2).toPx(view.resources)
            }
        }
    }
}

private fun Int.toPx(resources: Resources): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, this.toFloat(), resources.displayMetrics
    ).toInt()
}