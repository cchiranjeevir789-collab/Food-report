package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EcoGreenPrimary
import com.example.ui.theme.WarningAmberLocal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ScannerScreen(
    viewModel: FoodViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var manualBarcode by remember { mutableStateOf("") }
    var scanResultText by remember { mutableStateOf<String?>(null) }
    var isScanningMode by remember { mutableStateOf(false) }
    var progressMessage by remember { mutableStateOf("Initializing ML Kit Vision API...") }

    // Pulsing and moving laser line overlay
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserOffsetPerc by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_offset"
    )

    // Handle barcode match logic
    val processBarcodeScan: (String) -> Unit = { code ->
        val trimmedCode = code.trim()
        val match = viewModel.mockBarcodeDatabase[trimmedCode]
        if (match != null) {
            viewModel.addNewItem(
                name = match.name,
                category = match.category,
                quantity = match.quantity,
                expiryDays = match.defaultExpiryDaysOffset,
                barcode = trimmedCode
            )
            scanResultText = "Successfully Scanned: ${match.name} (${match.quantity}) added with expiry state categorization!"
        } else {
            scanResultText = "Scanned custom barcode: $trimmedCode. Added generic food item to Eco-Inventory under warning flags."
            viewModel.addNewItem(
                name = "Custom Barcode Item ($trimmedCode)",
                category = "Others",
                quantity = "1 Unit",
                expiryDays = 7,
                barcode = trimmedCode
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = EcoGreenPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ML Kit Barcode Scanner",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Real-time edge analysis, Google Mobile Vision API Simulator",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Camera Viewport Frame (Visual holographic simulation of live device camera feed)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1612)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .border(1.5.dp, EcoGreenPrimary, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isScanningMode) {
                        // Moving laser animation inside viewport
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .fillMaxHeight(0.012f)
                                .align(Alignment.TopCenter)
                                .offset(y = (240.dp * laserOffsetPerc))
                                .background(EcoGreenPrimary)
                        )

                        // Reticle Corners
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .border(2.dp, EcoGreenPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        )

                        // Real-time telemetry log overlays
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text("TELEMETRY STATUS: LIVE", fontSize = 10.sp, color = EcoGreenPrimary, fontWeight = FontWeight.Bold)
                            Text(progressMessage, fontSize = 9.sp, color = Color.Gray)
                        }

                        // Flash toggle top button
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = null,
                                tint = WarningAmberLocal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        // Idle feedback
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = Color.DarkGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Camera Viewport Offline",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Tap any Faculty Mock Barcode below or input manually",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Manual Barcode entry field for examiners wanting to test custom string codes
            OutlinedTextField(
                value = manualBarcode,
                onValueChange = { manualBarcode = it },
                label = { Text("Manual Scanner input (e.g., Code strings)") },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (manualBarcode.isNotEmpty()) {
                                processBarcodeScan(manualBarcode)
                                manualBarcode = ""
                            }
                        },
                        modifier = Modifier.testTag("submit_manual_barcode")
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Parse input", tint = EcoGreenPrimary)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EcoGreenPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("barcode_text_field")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Standard Faculty Preloaded Quick Touch Barcode Scanners List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = "Faculty Demo Barcodes Suite (Tap to simulate scan):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray
                )
                
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.mockBarcodeDatabase.entries.toList()) { entry ->
                        val code = entry.key
                        val info = entry.value
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isScanningMode) return@clickable
                                    coroutineScope.launch {
                                        isScanningMode = true
                                        progressMessage = "Scanning barcode: $code"
                                        delay(400)
                                        progressMessage = "Interfacing Google Mobile Vision, parsing layers..."
                                        delay(450)
                                        progressMessage = "Decoding format UPCE, EAN_13, Aztec compatible..."
                                        delay(300)
                                        processBarcodeScan(code)
                                        isScanningMode = false
                                    }
                                }
                                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = info.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "UPC: $code • ${info.quantity} • Expiry: ${info.defaultExpiryDaysOffset} days",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val pillColor = if (info.defaultExpiryDaysOffset <= 0) Color.Red else EcoGreenPrimary
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(pillColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (info.defaultExpiryDaysOffset <= 0) "Expired" else "Prebuilt",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = pillColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowForwardIos,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated overlay alert dialog card for parsed successfully scanner matching
        if (scanResultText != null) {
            AlertDialog(
                onDismissRequest = { scanResultText = null },
                title = { Text("Scanner Recognition Match", color = Color.White, fontWeight = FontWeight.Black) },
                text = { Text(scanResultText ?: "", color = Color.LightGray) },
                confirmButton = {
                    Button(
                        onClick = { scanResultText = null },
                        colors = ButtonDefaults.buttonColors(containerColor = EcoGreenPrimary)
                    ) {
                        Text("Got it", color = Color.White)
                    }
                }
            )
        }
    }
}
