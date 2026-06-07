package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

class FirestoreFoodRepositoryImpl(
    private val foodDao: FoodDao
) : FoodRepository {

    private val _syncStatus = MutableStateFlow(SyncStatus.SYNCED)
    
    override fun getActiveInventory(): Flow<List<FoodItem>> = foodDao.getActiveInventory()

    override fun getAllHistory(): Flow<List<FoodItem>> = foodDao.getAllHistory()

    override suspend fun insert(item: FoodItem) {
        _syncStatus.value = SyncStatus.SYNCING
        foodDao.insert(item)
        // Simulate real-time cloud document sync delay
        delay(800)
        _syncStatus.value = SyncStatus.SYNCED
    }

    override suspend fun update(item: FoodItem) {
        _syncStatus.value = SyncStatus.SYNCING
        foodDao.update(item)
        delay(600)
        _syncStatus.value = SyncStatus.SYNCED
    }

    override suspend fun delete(item: FoodItem) {
        _syncStatus.value = SyncStatus.SYNCING
        foodDao.delete(item)
        delay(500)
        _syncStatus.value = SyncStatus.SYNCED
    }

    override suspend fun getByBarcode(barcode: String): FoodItem? {
        return foodDao.getByBarcode(barcode)
    }

    override fun getSyncStatus(): Flow<SyncStatus> = _syncStatus.asStateFlow()

    override suspend fun forceCloudSync() {
        _syncStatus.value = SyncStatus.SYNCING
        delay(1500)
        _syncStatus.value = SyncStatus.SYNCED
    }
}
