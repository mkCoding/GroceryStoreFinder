package com.example.grocerystorefinder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface StoreDao {

    @Query("""
        SELECT * FROM stores
        Where country_code = :countryCode AND state_code = :stateCode AND name LIKE '%' ||
        :query || '%'
        ORDER By name
    """)

    fun searchByNameInState(countryCode:String, stateCode:String, query:String): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores WHERE ID = :id")
    suspend fun getById(id:String): StoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stores:List<StoreEntity>)

    @Query("DELETE FROM stores WHERE LAST_UPDATED <:cutoff")
    suspend fun deleteOlderThan(cutoff:Long)



}