package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class ExpiryState {
    SAFE,       // Remaining Days > 7
    WARNING,    // 0 < Remaining Days <= 7
    CRITICAL    // Remaining Days <= 0 (Expired)
}

@Entity(tableName = "food_inventory")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // e.g., "Dairy", "Grains & Pantry", "Fruits & Veg", "Meat & Fish", "Snacks & Bakery", "Others"
    val quantity: String, // e.g., "500g", "3 Liters", "2 Units"
    val expiryDate: Long, // Epoch timestamp in milliseconds
    val addedDate: Long = System.currentTimeMillis(), // Epoch timestamp
    val isConsumed: Boolean = false, // Items consumed before expiry
    val isDiscarded: Boolean = false, // Items wasted (expired and thrown away)
    val barcode: String? = null // For scanning simulation
) {
    // Calculates Remaining Days = ExpiryDate - CurrentDate, ignoring time parts
    fun getRemainingDays(currentDateMillis: Long = System.currentTimeMillis()): Int {
        val currentCalendar = Calendar.getInstance().apply {
            timeInMillis = currentDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val expiryCalendar = Calendar.getInstance().apply {
            timeInMillis = expiryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val diffInMillis = expiryCalendar.timeInMillis - currentCalendar.timeInMillis
        // Convert to absolute days with sign
        val msInDay = 24 * 60 * 60 * 1000L
        return (diffInMillis / msInDay).toInt()
    }

    fun getExpiryState(currentDateMillis: Long = System.currentTimeMillis()): ExpiryState {
        val remainingDays = getRemainingDays(currentDateMillis)
        return when {
            remainingDays > 7 -> ExpiryState.SAFE
            remainingDays in 1..7 -> ExpiryState.WARNING
            else -> ExpiryState.CRITICAL
        }
    }
}
