package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class FoodSortOrder {
    SOONEST_TO_EXPIRE,
    RECENTLY_ADDED,
    BY_CATEGORY
}

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository: FoodRepository = FirestoreFoodRepositoryImpl(db.foodDao())

    // UI state streams
    val activeInventory: StateFlow<List<FoodItem>> = repository.getActiveInventory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHistory: StateFlow<List<FoodItem>> = repository.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncStatus: StateFlow<SyncStatus> = repository.getSyncStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SyncStatus.SYNCED)

    // Current sorting order
    private val _sortOrder = MutableStateFlow(FoodSortOrder.SOONEST_TO_EXPIRE)
    val sortOrder = _sortOrder.asStateFlow()

    // Combined inventory respecting current filters & sort order
    val sortedInventory: StateFlow<List<FoodItem>> = combine(activeInventory, _sortOrder) { list, order ->
        when (order) {
            FoodSortOrder.SOONEST_TO_EXPIRE -> list.sortedBy { it.expiryDate }
            FoodSortOrder.RECENTLY_ADDED -> list.sortedByDescending { it.addedDate }
            FoodSortOrder.BY_CATEGORY -> list.sortedWith(compareBy({ it.category }, { it.expiryDate }))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock scan database items
    val mockBarcodeDatabase = mapOf(
        "7613035123456" to ScannerProduct("Organic Greek Yogurt", "Dairy", "450g", 5), // Expiries in 5 days (Warning)
        "4001234567890" to ScannerProduct("Fresh Whole Milk", "Dairy", "1 Liter", 2),   // Expiries in 2 days (Warning)
        "8801043014847" to ScannerProduct("Premium Ramen Noodles", "Grains & Pantry", "5 Packs", 45), // Safe (45 days)
        "4902505083716" to ScannerProduct("Fresh Green Avocados", "Fruits & Veg", "3 Pack", 9), // Safe (9 days)
        "012000046429" to ScannerProduct("Golden Honey Squeeze", "Grains & Pantry", "350g", -2), // Expired (-2 days)
        "5449000000996" to ScannerProduct("English Breakfast Black Tea", "Others", "20 Tea Bags", 120), // Safe
        "6412401103251" to ScannerProduct("Artisan Cranberry Loaf", "Snacks & Bakery", "400g", 3) // Expiries in 3 days
    )

    fun setSortOrder(order: FoodSortOrder) {
        _sortOrder.value = order
    }

    // Insert manually or via scanned item
    fun addNewItem(name: String, category: String, quantity: String, expiryDays: Int, barcode: String? = null) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, expiryDays)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val newItem = FoodItem(
                name = name,
                category = category,
                quantity = quantity,
                expiryDate = calendar.timeInMillis,
                barcode = barcode
            )
            repository.insert(newItem)
        }
    }

    // Swipe actions
    fun markAsConsumed(item: FoodItem) {
        viewModelScope.launch {
            // Cannot consume already expired items!
            if (item.getRemainingDays() <= 0) return@launch
            
            val updated = item.copy(isConsumed = true)
            repository.update(updated)
        }
    }

    fun markAsDiscarded(item: FoodItem) {
        viewModelScope.launch {
            val updated = item.copy(isDiscarded = true)
            repository.update(updated)
        }
    }

    fun triggerForceSync() {
        viewModelScope.launch {
            repository.forceCloudSync()
        }
    }

    // Clear everything and re-insert high-quality mock data
    fun populatePreloadMockData() {
        viewModelScope.launch {
            repository.insert(FoodItem(name = "Organic Whole Milk", category = "Dairy", quantity = "1 Gallon", expiryDate = getFutureTimeMillis(2)))  // Warning State (2 days)
            repository.insert(FoodItem(name = "Fresh Swiss Cheese Mix", category = "Dairy", quantity = "250g", expiryDate = getFutureTimeMillis(5)))   // Warning State (5 days)
            repository.insert(FoodItem(name = "Premium Fresh Sourdough", category = "Snacks & Bakery", quantity = "1 Loaf", expiryDate = getFutureTimeMillis(1))) // Warning State (1 days)
            repository.insert(FoodItem(name = "Sweet Organic Strawberries", category = "Fruits & Veg", quantity = "1 Basket", expiryDate = getFutureTimeMillis(9))) // Safe State (9 days)
            repository.insert(FoodItem(name = "Fresh Pork Chops", category = "Meat & Fish", quantity = "800g", expiryDate = getFutureTimeMillis(12)))  // Safe State (12 days)
            repository.insert(FoodItem(name = "Aero Soft Sliced Bread", category = "Snacks & Bakery", quantity = "500g", expiryDate = getFutureTimeMillis(-4))) // Critical State (Expired)
            repository.insert(FoodItem(name = "Raw Wild Honey Jar", category = "Grains & Pantry", quantity = "350g", expiryDate = getFutureTimeMillis(94))) // Safe State
            repository.insert(FoodItem(name = "Fresh Atlantic Salmon", category = "Meat & Fish", quantity = "300g", expiryDate = getFutureTimeMillis(-1)))   // Critical State (Expired)
            repository.insert(FoodItem(name = "Assorted Tea Pods", category = "Others", quantity = "12 Pcs", expiryDate = getFutureTimeMillis(150))) // Safe State

            // Populate some already consumed and discarded items history to give graphs life on start
            repository.insert(FoodItem(name = "Greek Blueberry Yogurt", category = "Dairy", quantity = "200g", expiryDate = getFutureTimeMillis(-10), addedDate = getFutureTimeMillis(-15), isConsumed = true))
            repository.insert(FoodItem(name = "Ripe Yellow Bananas", category = "Fruits & Veg", quantity = "1 Bunch", expiryDate = getFutureTimeMillis(-12), addedDate = getFutureTimeMillis(-16), isConsumed = true))
            repository.insert(FoodItem(name = "Minced Beef Angus", category = "Meat & Fish", quantity = "500g", expiryDate = getFutureTimeMillis(-11), addedDate = getFutureTimeMillis(-16), isDiscarded = true))
            repository.insert(FoodItem(name = "White French Baguette", category = "Snacks & Bakery", quantity = "2 Units", expiryDate = getFutureTimeMillis(-8), addedDate = getFutureTimeMillis(-11), isDiscarded = true))
        }
    }

    private fun getFutureTimeMillis(daysAhead: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysAhead)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        .timeInMillis
    }

    fun clearAll() {
        viewModelScope.launch {
            db.foodDao().clearAll()
        }
    }
}

data class ScannerProduct(
    val name: String,
    val category: String,
    val quantity: String,
    val defaultExpiryDaysOffset: Int
)
