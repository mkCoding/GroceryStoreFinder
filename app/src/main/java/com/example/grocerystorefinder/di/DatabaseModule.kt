package com.example.grocerystorefinder.di

import android.content.Context
import androidx.room.Room
import com.example.grocerystorefinder.data.local.GroceryDatabase
import com.example.grocerystorefinder.data.local.StoreDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providesGroceryDatabase(
        @ApplicationContext context: Context
    ): GroceryDatabase =
        Room.databaseBuilder(
            context,
            GroceryDatabase::class.java,
            GroceryDatabase.DATABASE_NAME
        )
            // version 1 only held stores that can be downloaded again, so it's cleared, not converted
            .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1)
            .build()

    @Provides
    @Singleton
    fun providesStoreDao(database: GroceryDatabase): StoreDao =
        database.storeDao()
}