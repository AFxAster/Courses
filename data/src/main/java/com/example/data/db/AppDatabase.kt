package com.example.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.db.convertor.Converters
import com.example.data.db.dao.CourseDao
import com.example.data.db.entity.CourseEntity

@Database(
    version = 1,
    entities = [CourseEntity::class]
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun getCourseDao(): CourseDao
}