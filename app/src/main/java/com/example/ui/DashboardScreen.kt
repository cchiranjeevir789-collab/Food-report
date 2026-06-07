package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpiryState
import com.example.data.FoodItem
import com.example.data.SyncStatus
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FoodViewModel,
    onNavigateToScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList by viewModel.sortedInventory.collectAsState()
    val allHistoryList by viewModel.allHistory.collectAsState()
    val syncState by viewModel.syncStatus.collectAsState()
    val currentSort by viewModel.sortOrder.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isSortMenuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Filter list based on search bar
    val filteredList = activeList.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.category.contains(searchQuery, ignoreCase = true) ||
        (it.barcode ?: "").contains(searchQuery)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Floating Action Button to Add Food item manually
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("add_item_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Food Manually")
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Header bar
            DashboardHeader(
                syncStatus = syncState,
                onForceSync = { viewModel.triggerForceSync() }
            )

            // Search Bar & Filter Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search inventory...", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("search_field")
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Sort Action Menu Hub
                Box {
                    IconButton(
                        onClick = { isSortMenuExpanded = true },
                        modifier = Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .testTag("sort_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Sort Options",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    DropdownMenu(
                        expanded = isSortMenuExpanded,
                        onDismissRequest = { isSortMenuExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Soonest to Expire", color = MaterialTheme.colorScheme.onSurface) },
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = EcoGreenPrimary) },
                            onClick = {
                                viewModel.setSortOrder(FoodSortOrder.SOONEST_TO_EXPIRE)
                                isSortMenuExpanded = false
                            },
                            modifier = Modifier.testTag("sort_soonest_to_expire")
                        )
                        DropdownMenuItem(
                            text = { Text("Recently Added", color = MaterialTheme.colorScheme.onSurface) },
                            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = EcoGreenSecondary) },
                            onClick = {
                                viewModel.setSortOrder(FoodSortOrder.RECENTLY_ADDED)
                                isSortMenuExpanded = false
                            },
                            modifier = Modifier.testTag("sort_recently_added")
                        )
                        DropdownMenuItem(
                            text = { Text("Sort by Category", color = MaterialTheme.colorScheme.onSurface) },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = EcoGreenTertiary) },
                            onClick = {
                                viewModel.setSortOrder(FoodSortOrder.BY_CATEGORY)
                                isSortMenuExpanded = false
                            },
                            modifier = Modifier.testTag("sort_by_category")
                        )
                    }
                }
            }

            // Outer Scroll list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Smart Analytics Segment (Only rendered if we have history or active data)
                item {
                    AnalyticsDashboard(historyList = allHistoryList, activeList = activeList)
                }

                // Section Title with active counts
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Food Inventory (${filteredList.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = "Sort: ${currentSort.name.lowercase().replace('_', ' ')}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (filteredList.isEmpty()) {
                    item {
                        EmptyStateWidget(
                            onPreloadDemo = { viewModel.populatePreloadMockData() }
                        )
                    }
                } else {
                    items(filteredList, key = { it.id }) { item ->
                        FoodInventoryCard(
                            item = item,
                            onConsume = { viewModel.markAsConsumed(item) },
                            onDiscard = { viewModel.markAsDiscarded(item) }
                        )
                    }
                }

                // Space for FAB scroll padding
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddFoodItemDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, category, quantity, days ->
                viewModel.addNewItem(name, category, quantity, days)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun DashboardHeader(
    syncStatus: SyncStatus,
    onForceSync: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Eco-Inventory",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Smart College Food Tracker",
                fontSize = 11.sp,
                color = Color.Gray,
                letterSpacing = 0.5.sp
            )
        }

        // Firebase Sync Status indicator Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onForceSync() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            val syncColor = when (syncStatus) {
                SyncStatus.SYNCED -> EcoGreenPrimary
                SyncStatus.SYNCING -> WarningAmberLocal
                else -> Color.Gray
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(syncColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (syncStatus == SyncStatus.SYNCING) "Firestore Syncing..." else "Firestore Active",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AnalyticsDashboard(
    historyList: List<FoodItem>,
    activeList: List<FoodItem>
) {
    // Calculative numbers
    val totalItems = historyList.size
    val consumedCount = historyList.count { it.isConsumed }
    
    // An item is considered "waste" if marked discarded OR if it is in inventory but remainingDays <= 0
    val wastedCount = historyList.count { it.isDiscarded } + activeList.count { it.getRemainingDays() <= 0 }

    // Ecological footprint calculations
    // Industry estimation: 1 discarded food item averages ~2.5 kg of lifecycle carbon dioxide equivalent emissions.
    val footprintSafeKg = consumedCount * 1.2
    val carbonWasteKg = wastedCount * 2.5

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Faculty Analytics Bureau",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            // Progress Rows and Wastage metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Wastage Counter Metrics
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "Wastage Counter",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).background(ConsumedTealLocal, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Consumed: $consumedCount pcs", fontSize = 12.sp, color = Color.LightGray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).background(CriticalRedLocal, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Thrown Away: $wastedCount pcs", fontSize = 12.sp, color = Color.LightGray)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Footprint calculation
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(
                                text = "CO₂ Impact Metrics:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Waste: ${String.format(Locale.US, "%.1f", carbonWasteKg)} kg CO₂\nSaved: ${String.format(Locale.US, "%.1f", footprintSafeKg)} kg CO₂",
                                fontSize = 11.sp,
                                color = Color.White,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Custom Canvas Donut Chart for Categories
                Column(
                    modifier = Modifier.weight(0.8f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CategoryDonutChart(activeList = activeList)
                }
            }
        }
    }
}

@Composable
fun CategoryDonutChart(activeList: List<FoodItem>) {
    val categoryCounts = activeList.groupBy { it.category }.mapValues { it.value.size }
    val total = categoryCounts.values.sum().toFloat()

    if (total == 0f) {
        // Fallback placeholder chart when empty
        Box(
            modifier = Modifier.size(90.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(90.dp)) {
                drawCircle(
                    color = Color.DarkGray,
                    radius = size.minDimension / 2,
                    style = Stroke(width = 15f)
                )
            }
            Text("0 Items", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    } else {
        // Draw real categorization donuts
        val colors = listOf(
            EcoGreenPrimary,
            EcoGreenSecondary,
            EcoGreenTertiary,
            Color(0xFF3498DB), // Blue
            Color(0xFF9B59B6), // Purple
            Color(0xFFE67E22)  // Orange
        )

        var currentAngle = -90f
        
        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(100.dp)) {
                var index = 0
                categoryCounts.forEach { (_, count) ->
                    val sweepAngle = (count / total) * 360f
                    drawArc(
                        color = colors[index % colors.size],
                        startAngle = currentAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                    currentAngle += sweepAngle
                    index++
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${total.toInt()}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Items",
                    fontSize = 9.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FoodInventoryCard(
    item: FoodItem,
    onConsume: () -> Unit,
    onDiscard: () -> Unit
) {
    val remainingDays = item.getRemainingDays()
    val expiryState = item.getExpiryState()

    // Determine values based on states strictly mapped to mathematical constraints:
    // - Safe State (> 7 days): Reassuring green border with success chip
    // - Warning State (1..7 days): Warm Amber border, pulsing low priority warning badge
    // - Critical State (<= 0 days): Solid hot red background/border, consumption lock
    val (borderColor, badgeText, badgeColor, isLocked) = when (expiryState) {
        ExpiryState.SAFE -> {
            RowTuple(SafeGreenLocal, "Safe ($remainingDays Days)", SafeGreenLocal.copy(alpha = 0.15f), false)
        }
        ExpiryState.WARNING -> {
            val pulsingAmber = animateColorAsState(
                targetValue = WarningAmberLocal,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "amber_pulse"
            ).value
            RowTuple(pulsingAmber, "Soon ($remainingDays Days)", WarningAmberLocal.copy(alpha = 0.2f), false)
        }
        ExpiryState.CRITICAL -> {
            RowTuple(CriticalRedLocal, "EXPIRED", CriticalRedLocal.copy(alpha = 0.25f), true)
        }
    }

    // Progress percentage
    val totalDurationMax = 20f // Standard normalization duration for progress rings
    val progressPercent = if (remainingDays <= 0) 0f else (remainingDays.toFloat() / totalDurationMax).coerceAtMost(1.0f)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked) CriticalRedLocal.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isLocked) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .testTag("food_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular countdown ring / custom analytics ring
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progressPercent },
                        color = progressColorForState(expiryState),
                        trackColor = Color.DarkGray.copy(alpha = 0.3f),
                        strokeWidth = 4.dp
                    )
                    Text(
                        text = if (remainingDays < 0) "!" else "$remainingDays",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isLocked) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked - Expired",
                                tint = CriticalRedLocal,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${item.category} • ${item.quantity}",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }

                // Expiry state status Chip indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = if (isLocked) CriticalRedLocal else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Divider actions
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Swipe mimic instant action button shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Barcode info",
                        tint = if (item.barcode != null) EcoGreenPrimary else Color.DarkGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (item.barcode != null) "Barcode: ${item.barcode}" else "No barcode",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Consume Button shortcut (Disabled / Locked if Expired)
                    TextButton(
                        onClick = onConsume,
                        enabled = !isLocked,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = ConsumedTealLocal,
                            disabledContentColor = Color.DarkGray
                        ),
                        modifier = Modifier.testTag("consume_button_${item.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Consume", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Thrown Away / Discarded Button shortcut
                    TextButton(
                        onClick = onDiscard,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = CriticalRedLocal
                        ),
                        modifier = Modifier.testTag("discard_button_${item.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isLocked) "Throw Away" else "Discard", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class RowTuple(
    val borderColor: Color,
    val badgeText: String,
    val badgeColor: Color,
    val isLocked: Boolean
)

fun progressColorForState(expiryState: ExpiryState): Color {
    return when (expiryState) {
        ExpiryState.SAFE -> SafeGreenLocal
        ExpiryState.WARNING -> WarningAmberLocal
        ExpiryState.CRITICAL -> CriticalRedLocal
    }
}

@Composable
fun EmptyStateWidget(onPreloadDemo: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.EnergySavingsLeaf,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Eco-Inventory is empty!",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Use the barcode visual scanner or add food items manually of safe, warning, and expired counts.",
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = onPreloadDemo,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Preload CSE Demo Dataset", fontSize = 13.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var expiryDaysStr by remember { mutableStateOf("7") }
    
    // Choose category
    val categories = listOf("Dairy", "Grains & Pantry", "Fruits & Veg", "Meat & Fish", "Snacks & Bakery", "Others")
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var expandedDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Food Item Manually", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name (e.g. Greek Yogurt)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_item_name")
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity (e.g. 500g, 2 ltrs)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_item_quantity")
                )

                // Category dropdown picker
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Category") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.9f).background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category, color = Color.White) },
                                onClick = {
                                    selectedCategory = category
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = expiryDaysStr,
                    onValueChange = { expiryDaysStr = it },
                    label = { Text("Expires in how many days?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_item_expiry")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && quantity.isNotEmpty()) {
                        val days = expiryDaysStr.toIntOrNull() ?: 7
                        onConfirm(name, selectedCategory, quantity, days)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("dialog_confirm")
            ) {
                Text("Add to Inventory")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}
