package com.example.gallery_lr12.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.gallery_lr12.data.dao.BreedDao

@Database(
    entities = [BreedEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun breedDao(): BreedDao
}