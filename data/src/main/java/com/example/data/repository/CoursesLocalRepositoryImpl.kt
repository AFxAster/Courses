package com.example.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.data.db.dao.CourseDao
import com.example.data.db.toCourseEntities
import com.example.data.db.toCourseEntity
import com.example.data.db.toCourses
import com.example.domain.entity.Course
import com.example.domain.repository.CoursesLocalRepository
import com.example.domain.resource.CourseResource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class CoursesLocalRepositoryImpl(
    private val courseDao: CourseDao
) : CoursesLocalRepository {

    override fun getCourses(): Flow<CourseResource> {
        return try {
            courseDao.getFlowableCourses().map {
                CourseResource.Success(it.toCourses())
            }
        } catch (error: SQLiteConstraintException) {
            flow { emit(CourseResource.Error(null, error.message)) }
        }
    }

    override fun getFavorites(): Flow<CourseResource> {
        return try {
            courseDao.getFlowableFavorites().map {
                CourseResource.Success(it.toCourses())
            }
        } catch (error: SQLiteConstraintException) {
            flow { emit(CourseResource.Error(null, error.message)) }
        }
    }

    override fun addCourse(course: Course) {
        courseDao.insertCourse(course.toCourseEntity())
    }

    override fun addCourses(courses: List<Course>) {
        courseDao.insertCourse(courses.toCourseEntities())
    }

    override fun changeFavorite(id: Int) {
        courseDao.changeFavorite(id, Calendar.getInstance().timeInMillis)
    }
}