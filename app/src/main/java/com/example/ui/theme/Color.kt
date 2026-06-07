package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Eco-Green Dark Theme Colors
val EcoGreenPrimary = Color(0xFF10B981) // Emerald green / emerald-500
val EcoGreenPrimaryContainer = Color(0xFF064E3B)
val EcoGreenSecondary = Color(0xFF34D399) // Soft Mint green / emerald-400
val EcoGreenSecondaryContainer = Color(0xFF065F46)
val EcoGreenTertiary = Color(0xFF6EE7B7) // Light Sage
val EcoGreenBackground = Color(0xFF0B0E14) // Sophisticated dark background (#0B0E14)
val EcoGreenSurface = Color(0xFF161B22) // Sophisticated card surface (#161B22)
val EcoGreenSurfaceVariant = Color(0xFF1F2937) // Slate 800 border-like accent variants (#1F2937)
val EcoGreenOnBackground = Color(0xFFCBD5E1) // slate-300 text
val EcoGreenOnSurface = Color(0xFFE2E8F0) // slate-200 text

// Dynamic status colors mapped perfectly to Sophisticated Dark visual spec:
val SafeGreenLocal = Color(0xFF10B981) // Safe state (> 7 days) (emerald-500)
val WarningAmberLocal = Color(0xFFF59E0B) // Warning state (0 < days <= 7) (amber-500)
val CriticalRedLocal = Color(0xFFF87171) // Critical/Expired state (<= 0 days) (rose-400)
val ConsumedTealLocal = Color(0xFF22D3EE) // Consumed indicator (cyan)
