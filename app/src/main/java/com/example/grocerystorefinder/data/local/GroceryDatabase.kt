package com.example.grocerystorefinder.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [StoreEntity::class],
    version = 2,   // 2 added country_code
    exportSchema = true
)

abstract class GroceryDatabase: RoomDatabase(){
    abstract fun storeDao(): StoreDao
    companion object{
        const val DATABASE_NAME = "grocery_finder.db"
    }

}