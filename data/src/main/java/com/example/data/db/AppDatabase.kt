package com.example.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.db.dao.CourseDao
import com.example.data.db.entity.CourseEntity

@Database(
    version = 1,
    entities = [CourseEntity::class]
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun getCourseDao(): CourseDao
}