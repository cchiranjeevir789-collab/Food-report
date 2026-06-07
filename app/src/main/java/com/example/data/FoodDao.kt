package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_inventory WHERE isConsumed = 0 AND isDiscarded = 0 ORDER BY expiryDate ASC")
    fun getActiveInventory(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_inventory ORDER BY id DESC")
    fun getAllHistory(): Flow<List<FoodItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItem)

    @Update
    suspend fun update(item: FoodItem)

    @Delete
    suspend fun delete(item: FoodItem)

    @Query("SELECT * FROM food_inventory WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): FoodItem?

    @Query("DELETE FROM food_inventory")
    suspend fun clearAll()
}
