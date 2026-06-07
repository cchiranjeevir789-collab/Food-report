package com.example.data

import kotlinx.coroutines.flow.Flow

enum class SyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    OFFLINE_CACHED
}

interface FoodRepository {
    fun getActiveInventory(): Flow<List<FoodItem>>
    fun getAllHistory(): Flow<List<FoodItem>>
    suspend fun insert(item: FoodItem)
    suspend fun update(item: FoodItem)
    suspend fun delete(item: FoodItem)
    suspend fun getByBarcode(barcode: String): FoodItem?
    fun getSyncStatus(): Flow<SyncStatus>
    suspend fun forceCloudSync()
}
