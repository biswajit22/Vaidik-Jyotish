package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- Natural Tones Theme Colors ---
val NaturalWarmBg = Color(0xFFFCF8F1)       // Screen background (Cream/Warm Off-white)
val NaturalDeepBrownPoint = Color(0xFF422006) // Main text/elements (Deep Brown)
val NaturalOchrePrimary = Color(0xFF92400E) // Primary headliner (Amber Brown)
val NaturalSaffronAccent = Color(0xFFF59E0B) // Accent action color (Warm Amber/Saffron)
val NaturalPillGold = Color(0xFFFEF3C7)     // High-accent pill/button background (Light Warm Gold)
val NaturalWhite = Color(0xFFFFFFFF)        // Element backgrounds
val NaturalBorderSand = Color(0xFFE7E5E4)    // Border tint (Warm Sand/Light Gray)
val NaturalMutedBrown = Color(0xFF78350F)    // Medium-contrast text
val NaturalSoftAmberBg = Color(0xFFFFFBF0)   // Card surface soft background

// Compatibility / Utility Mapping so we don't break existing references if any
val DeepAstroIndigo = NaturalWarmBg
val SacredChamber = NaturalSoftAmberBg
val SaffronGold = NaturalSaffronAccent
val PureGoldenBrass = NaturalOchrePrimary
val VermillionRed = Color(0xFFDC2626)        // Organic warm red for warnings/Rahu
val DivineSanskrit = NaturalDeepBrownPoint
val CosmosLavender = Color(0xFF92400E).copy(alpha = 0.75f)
val ShadowBlack = Color(0xFF3F3F46).copy(alpha = 0.15f)
val ShubhGreen = Color(0xFF16A34A)          // Organic leaf green for auspicious Muhurats
