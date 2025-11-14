package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import com.example.data.db.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Insert(onConflict = REPLACE)
    fun insertCourse(entity: CourseEntity)

    @Insert(onConflict = REPLACE)
    fun insertCourse(entities: List<CourseEntity>)

    @Query("SELECT * FROM courses_table")
    fun getFlowableCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses_table WHERE hasLike = 1 ORDER BY updateDateTimeInMillis DESC")
    fun getFlowableFavorites(): Flow<List<CourseEntity>>

    @Query("UPDATE courses_table SET hasLike = NOT hasLike, updateDateTimeInMillis = :updateTime WHERE id = :id")
    fun changeFavorite(id: Int, updateTime: Long)
}