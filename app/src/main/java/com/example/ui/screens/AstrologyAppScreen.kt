package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.example.api.AstroData
import com.example.api.PlanetPosition
import com.example.ui.components.KundliChart
import com.example.ui.theme.*
import com.example.ui.viewmodel.AstroState
import com.example.ui.viewmodel.AstrologyViewModel
import com.example.ui.viewmodel.AshtakootResult
import com.example.ui.viewmodel.NumerologyData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstrologyAppScreen(
    viewModel: AstrologyViewModel,
    modifier: Modifier = Modifier
) {
    val profiles by viewModel.profiles.collectAsState()
    val selectedProfile = viewModel.selectedProfile
    val isAdding = viewModel.isAddingProfile
    val astroState = viewModel.astroState

    val cosmicBgBrush = Brush.verticalGradient(
        colors = listOf(NaturalWarmBg, Color(0xFFFAEDD8))
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (astroState is AstroState.Success && !isAdding) {
                AstrologyBottomNavBar(
                    currentTab = viewModel.currentTab,
                    onTabSelected = { viewModel.currentTab = it },
                    lang = viewModel.currentLanguage
                )
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cosmicBgBrush)
                .padding(innerPadding)
        ) {
            // Background cosmic star decoration
            CosmicDecorativeStars()

            if (viewModel.activeMapPickerField != null) {
                CelestialMapPickerDialog(
                    viewModel = viewModel,
                    onDismiss = { viewModel.activeMapPickerField = null }
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Header of the Application
                AstrologyHeader(viewModel = viewModel)

                if (viewModel.isCheckingKundliMatch) {
                    DualKundliMatchingScreen(viewModel = viewModel)
                } else if (isAdding || selectedProfile == null) {
                    // Show Add/Edit Birth Profile Entry Form
                    BirthProfileForm(
                        viewModel = viewModel,
                        canCancel = selectedProfile != null,
                        onCancel = { viewModel.isAddingProfile = false }
                    )
                } else {
                    // Show main astrological container
                    when (astroState) {
                        is AstroState.Idle -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile icon",
                                        tint = NaturalSaffronAccent,
                                        modifier = Modifier.size(72.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Welcome to Vaidik Jyotish",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NaturalOchrePrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Please touch the main Home button at the top of the screen to configure your birth details, calculate accurate coordinates, and generate your birth chart.",
                                        color = NaturalDeepBrownPoint.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        is AstroState.Loading -> {
                            AstroSpiritualLoader()
                        }

                        is AstroState.Success -> {
                            InteractiveAstroContent(
                                data = astroState.data,
                                viewModel = viewModel,
                                activeTab = viewModel.currentTab
                            )
                        }

                        is AstroState.Error -> {
                            VedicErrorScreen(
                                message = astroState.message,
                                onRetryClicked = {
                                    selectedProfile?.let { viewModel.loadAstrology(it) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CosmicDecorativeStars() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val starCoords = listOf(
            Offset(size.width * 0.15f, size.height * 0.12f),
            Offset(size.width * 0.85f, size.height * 0.18f),
            Offset(size.width * 0.50f, size.height * 0.45f),
            Offset(size.width * 0.25f, size.height * 0.65f),
            Offset(size.width * 0.70f, size.height * 0.82f),
            Offset(size.width * 0.08f, size.height * 0.40f),
            Offset(size.width * 0.90f, size.height * 0.60f),
            Offset(size.width * 0.35f, size.height * 0.25f),
            Offset(size.width * 0.65f, size.height * 0.08f)
        )
        starCoords.forEachIndexed { i, offset ->
            val sizeRadius = if (i % 3 == 0) 2.5.dp.toPx() else 1.5.dp.toPx()
            val alphaVal = if (i % 2 == 0) 0.5f else 0.25f
            drawCircle(
                color = NaturalOchrePrimary,
                radius = sizeRadius,
                center = offset,
                alpha = alphaVal
            )
        }
    }
}

@Composable
fun AstrologyHeader(
    viewModel: AstrologyViewModel
) {
    Surface(
        color = NaturalWarmBg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vaidik Jyotish",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaturalOchrePrimary,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = if (viewModel.currentLanguage == "bn") "শুভ যোগ: শুলা যোগ" else if (viewModel.currentLanguage == "hi") "शुभ योग: शूल योग" else "Auspicious: Shula Yoga",
                        style = MaterialTheme.typography.labelSmall,
                        color = NaturalDeepBrownPoint.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            viewModel.clearAllData()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .background(NaturalPillGold, CircleShape)
                            .border(1.5.dp, NaturalSaffronAccent, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Go Home",
                            tint = NaturalOchrePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Language Selector Dropdown Button
                    var showLangDropdown by remember { mutableStateOf(false) }
                    Box {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .background(NaturalPillGold, RoundedCornerShape(19.dp))
                                .border(1.5.dp, NaturalSaffronAccent, RoundedCornerShape(19.dp))
                                .clickable { showLangDropdown = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val rawLabel = when (viewModel.currentLanguage) {
                                    "bn" -> "Bengali"
                                    "hi" -> "Hindi"
                                    else -> "English"
                                }
                                Text(
                                    text = rawLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NaturalOchrePrimary
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Language",
                                    tint = NaturalOchrePrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showLangDropdown,
                            onDismissRequest = { showLangDropdown = false },
                            modifier = Modifier.background(NaturalWhite)
                        ) {
                            DropdownMenuItem(
                                text = { Text("English", fontWeight = FontWeight.Bold, color = NaturalOchrePrimary, fontSize = 13.sp) },
                                onClick = {
                                    viewModel.currentLanguage = "en"
                                    showLangDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("हिन्दी (Hindi)", fontWeight = FontWeight.Bold, color = NaturalOchrePrimary, fontSize = 13.sp) },
                                onClick = {
                                    viewModel.currentLanguage = "hi"
                                    showLangDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("বাংলা (Bengali)", fontWeight = FontWeight.Bold, color = NaturalOchrePrimary, fontSize = 13.sp) },
                                onClick = {
                                    viewModel.currentLanguage = "bn"
                                    showLangDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BirthProfileForm(
    viewModel: AstrologyViewModel,
    canCancel: Boolean,
    onCancel: () -> Unit
) {
    val genders = listOf("Male", "Female", "Other")
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (viewModel.currentLanguage == "bn") "জন্ম বিবরণী কনফিগার করুন" else if (viewModel.currentLanguage == "hi") "जन्म कुंडली विवरण दर्ज करें" else "Configure Birth Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalOchrePrimary,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = { viewModel.populatePrimaryDemoData() },
                colors = ButtonDefaults.textButtonColors(contentColor = NaturalSaffronAccent),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.border(1.dp, NaturalSaffronAccent, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "✨ Demo Fill",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }
        Text(
            text = if (viewModel.currentLanguage == "bn") "সঠিক স্থান এবং নির্দিষ্ট সময় ও অক্ষাংশ গণনা লহীড়ী অয়নাংশ অনুযায়ী সঠিক লগ্ন ও রাশি নির্ধারণ করতে সাহায্য করে।" else if (viewModel.currentLanguage == "hi") "सटीक स्थान और सही जन्म समय लाहिरी अयनांश के अनुसार सटीक ग्रह स्थिति की गणना के लिए आवश्यक हैं।" else "Accurate location & exact hour are required to map planetary coordinates accurately (Lahiri Ayanamsa).",
            fontSize = 11.sp,
            color = NaturalDeepBrownPoint.copy(alpha = 0.7f),
            lineHeight = 15.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = viewModel.inputName,
            onValueChange = { viewModel.inputName = it },
            label = { Text(if (viewModel.currentLanguage == "bn") "পুরো নাম" else if (viewModel.currentLanguage == "hi") "पूरा नाम" else "Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person Icon") },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = NaturalWhite,
                unfocusedContainerColor = NaturalWhite,
                focusedIndicatorColor = NaturalSaffronAccent,
                unfocusedIndicatorColor = NaturalBorderSand,
                focusedTextColor = NaturalDeepBrownPoint,
                unfocusedTextColor = NaturalDeepBrownPoint
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        // Date of Birth Calendar Dialog Box Wrapper
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable {
                    showDatePicker(context, viewModel.inputDob) { formattedDate ->
                        viewModel.inputDob = formattedDate
                    }
                }
        ) {
            OutlinedTextField(
                value = viewModel.inputDob,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(if (viewModel.currentLanguage == "bn") "জন্ম তারিখ (YYYY-MM-DD)" else if (viewModel.currentLanguage == "hi") "जन्म तिथि (YYYY-MM-DD)" else "Date of Birth (YYYY-MM-DD)") },
                placeholder = { Text("Click to open calendar") },
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar Icon") },
                colors = TextFieldDefaults.colors(
                    disabledContainerColor = NaturalWhite,
                    disabledIndicatorColor = NaturalBorderSand,
                    disabledTextColor = NaturalDeepBrownPoint,
                    disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    disabledLabelColor = NaturalOchrePrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Time of Birth Picker Dialog Box Wrapper
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable {
                    showTimePicker(context, viewModel.inputTob) { formattedTime ->
                        viewModel.inputTob = formattedTime
                    }
                }
        ) {
            OutlinedTextField(
                value = viewModel.inputTob,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(if (viewModel.currentLanguage == "bn") "জন্ম সময় (HH:MM - ২৪ ঘণ্টা)" else if (viewModel.currentLanguage == "hi") "जन्म समय (HH:MM - 24 घंटे)" else "Time of Birth (HH:MM - 24h style)") },
                placeholder = { Text("Click to open dial list") },
                leadingIcon = { Icon(Icons.Default.Info, contentDescription = "Time Icon") },
                colors = TextFieldDefaults.colors(
                    disabledContainerColor = NaturalWhite,
                    disabledIndicatorColor = NaturalBorderSand,
                    disabledTextColor = NaturalDeepBrownPoint,
                    disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    disabledLabelColor = NaturalOchrePrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = viewModel.inputPob,
            onValueChange = {
                viewModel.inputPob = it
                viewModel.querySuggestions(it, "primary")
            },
            label = { Text(if (viewModel.currentLanguage == "bn") "জন্মস্থান (শহর, রাজ্য, দেশ)" else if (viewModel.currentLanguage == "hi") "जन्म स्थान (शहर, राज्य, देश)" else "Place of Birth (City, State, Country)") },
            placeholder = { Text(if (viewModel.currentLanguage == "bn") "যেমন: কলকাতা, পশ্চিমবঙ্গ" else if (viewModel.currentLanguage == "hi") "जैसे: वाराणसी, यूपी, भारत" else "e.g. Kolkata, West Bengal, India") },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location Icon") },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = NaturalWhite,
                unfocusedContainerColor = NaturalWhite,
                focusedIndicatorColor = NaturalSaffronAccent,
                unfocusedIndicatorColor = NaturalBorderSand,
                focusedTextColor = NaturalDeepBrownPoint,
                unfocusedTextColor = NaturalDeepBrownPoint
            ),
            modifier = Modifier
                .fillMaxWidth(),
            singleLine = true
        )

        // Dropdown suggested match cards
        PlacesAutocompleteSuggestions(
            suggestions = viewModel.primarySuggestions,
            onSelect = { item ->
                viewModel.inputPob = item.title
                viewModel.inputLat = "%.4f".format(item.latitude)
                viewModel.inputLon = "%.4f".format(item.longitude)
                viewModel.inputTimezone = item.timezone
                viewModel.primarySuggestions = emptyList() // Clear suggestions after selection
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Coordinates Node Map Picker action button
        Button(
            onClick = { viewModel.activeMapPickerField = "primary" },
            colors = ButtonDefaults.buttonColors(
                containerColor = NaturalPillGold,
                contentColor = NaturalOchrePrimary
            ),
            border = BorderStroke(1.dp, NaturalSaffronAccent),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = NaturalOchrePrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (viewModel.currentLanguage == "bn") "গুগল ম্যাপস থেকে সঠিক স্থানাঙ্ক খুঁজুন" else if (viewModel.currentLanguage == "hi") "गूगल मैप्स से सही निर्देशांक प्राप्त करें" else "Fetch Precise Google Maps Coordinates",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // High fidelity coordinate inputs display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.inputLat,
                onValueChange = { viewModel.inputLat = it },
                label = { Text(if (viewModel.currentLanguage == "bn") "অক্ষাংশ (Lat)" else if (viewModel.currentLanguage == "hi") "अक्षांश (Lat)" else "Latitude") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = NaturalWhite,
                    unfocusedContainerColor = NaturalWhite,
                    focusedIndicatorColor = NaturalSaffronAccent,
                    unfocusedIndicatorColor = NaturalBorderSand,
                    focusedTextColor = NaturalDeepBrownPoint,
                    unfocusedTextColor = NaturalDeepBrownPoint
                ),
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = viewModel.inputLon,
                onValueChange = { viewModel.inputLon = it },
                label = { Text(if (viewModel.currentLanguage == "bn") "দ্রাঘিমাংশ (Lon)" else if (viewModel.currentLanguage == "hi") "देशांतर (Lon)" else "Longitude") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = NaturalWhite,
                    unfocusedContainerColor = NaturalWhite,
                    focusedIndicatorColor = NaturalSaffronAccent,
                    unfocusedIndicatorColor = NaturalBorderSand,
                    focusedTextColor = NaturalDeepBrownPoint,
                    unfocusedTextColor = NaturalDeepBrownPoint
                ),
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = viewModel.inputTimezone,
                onValueChange = { viewModel.inputTimezone = it },
                label = { Text(if (viewModel.currentLanguage == "bn") "সময় অঞ্চল" else if (viewModel.currentLanguage == "hi") "समय क्षेत्र" else "Time Zone") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = NaturalWhite,
                    unfocusedContainerColor = NaturalWhite,
                    focusedIndicatorColor = NaturalSaffronAccent,
                    unfocusedIndicatorColor = NaturalBorderSand,
                    focusedTextColor = NaturalDeepBrownPoint,
                    unfocusedTextColor = NaturalDeepBrownPoint
                ),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (viewModel.currentLanguage == "bn") "লিঙ্গ" else if (viewModel.currentLanguage == "hi") "लिंग" else "Gender",
            color = NaturalDeepBrownPoint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            genders.forEach { gender ->
                val active = viewModel.inputGender == gender
                val displayGender = if (viewModel.currentLanguage == "bn") {
                    when (gender) {
                        "Male" -> "পুরুষ"
                        "Female" -> "মহিলা"
                        else -> "অন্যান্য"
                    }
                } else if (viewModel.currentLanguage == "hi") {
                    when (gender) {
                        "Male" -> "पुरुष"
                        "Female" -> "महिला"
                        else -> "अन्य"
                    }
                } else {
                    gender
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) NaturalPillGold else NaturalWhite,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (active) NaturalSaffronAccent else NaturalBorderSand,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.inputGender = gender }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayGender,
                        color = if (active) NaturalOchrePrimary else NaturalDeepBrownPoint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.saveAndSelectProfile() },
            colors = ButtonDefaults.buttonColors(
                containerColor = NaturalSaffronAccent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                text = if (viewModel.currentLanguage == "bn") "বৈদিক ছক তৈরি করুন" else if (viewModel.currentLanguage == "hi") "वैदिक कुंडली बनाएं" else "Generate Vedic Chart",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                viewModel.clearDualMatchForm()
                viewModel.isCheckingKundliMatch = true
            },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = NaturalOchrePrimary
            ),
            border = BorderStroke(1.5.dp, NaturalSaffronAccent),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🤝", fontSize = 18.sp)
                Text(
                    text = if (viewModel.currentLanguage == "bn") "কুণ্ডলী মিলন পরীক্ষা করুন (Check Kundli)" else if (viewModel.currentLanguage == "hi") "कुंडली मिलान जांचें (Check Kundli)" else "Check Kundli Matching",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalOchrePrimary
                )
            }
        }

        if (canCancel) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCancel,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = NaturalOchrePrimary
                ),
                border = BorderStroke(1.5.dp, NaturalOchrePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = if (viewModel.currentLanguage == "bn") "ফিরে যান" else if (viewModel.currentLanguage == "hi") "पीछे जाएं" else "Go Back",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AstroSpiritualLoader() {
    val infiniteTransition = rememberInfiniteTransition(label = "Spinner")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .rotate(rotationAngle),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(100.dp)) {
                    drawCircle(
                        color = NaturalSaffronAccent,
                        radius = size.width / 2.2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx())
                    )
                    val spokeCount = 12
                    for (i in 0 until spokeCount) {
                        val angleRad = (i * 30) * Math.PI / 180f
                        val startCoord = Offset(
                            (size.width / 2) + (size.width / 2.8f * Math.cos(angleRad)).toFloat(),
                            (size.height / 2) + (size.height / 2.8f * Math.sin(angleRad)).toFloat()
                        )
                        val endCoord = Offset(
                            (size.width / 2) + (size.width / 2.2f * Math.cos(angleRad)).toFloat(),
                            (size.height / 2) + (size.height / 2.2f * Math.sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = NaturalSaffronAccent,
                            start = startCoord,
                            end = endCoord,
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Cosmic sun centering",
                    tint = NaturalOchrePrimary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Calculating Celestial Degrees...",
                color = NaturalOchrePrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "Consulting Vedic Texts & Lahiri Ayanamsa Data",
                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun InteractiveAstroContent(
    data: AstroData,
    viewModel: AstrologyViewModel,
    activeTab: String
) {
    when (activeTab) {
        "dashboard" -> AstroDashboardTab(data, viewModel)
        "chart" -> AstroKundliTab(data, viewModel)
        "predictions" -> AstroForecastTab(data, viewModel)
        "tools" -> AstroToolsTab(data, viewModel)
        "ai_guru" -> AstroAssistantChatTab(viewModel)
        "remedies" -> AstroRemediesTab(data, viewModel)
    }
}

@Composable
fun AstroDashboardTab(data: AstroData, viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isBn = lang == "bn"
    val isHi = lang == "hi"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Result Session Header with New Kundli Reset option
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (viewModel.currentLanguage == "bn") "ফলাফল সেশন" else if (viewModel.currentLanguage == "hi") "परिणाम सत्र" else "Result Session",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                
                TextButton(
                    onClick = {
                        viewModel.clearForm()
                        viewModel.selectProfileNone()
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = NaturalSaffronAccent
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Kundli Inquiry",
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (viewModel.currentLanguage == "bn") "নতুন গণনা" else if (viewModel.currentLanguage == "hi") "नया चार्ट" else "New Kundli",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Personal Janam Kundli Option Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalWhite),
                border = BorderStroke(1.5.dp, NaturalSaffronAccent),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.currentTab = "chart"
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(NaturalPillGold, CircleShape)
                            .border(1.5.dp, NaturalSaffronAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☸️", fontSize = 24.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        val titleText = when (lang) {
                            "bn" -> "আপনার পার্সোনাল জন্ম কুণ্ডলী ছক"
                            "hi" -> "व्यक्तिगत जन्म कुंडली चार्ट"
                            else -> "Personal Janam Kundli Chart"
                        }
                        val subText = when (lang) {
                            "bn" -> "আপনার লগ্ন ছক, নবমাংশ (D9) এবং উচ্চ নির্ভুলতা গ্রহের ডিগ্রি বিশ্লেষণ দেখুন।"
                            "hi" -> "अपना लग्न चार्ट, नवमांश (D9), और उच्च परिशुद्धता ग्रह अंश विश्लेषण देखें।"
                            else -> "Examine Lagna, Navamsa D9 chart, and high precision planetary degrees."
                        }
                        Text(
                            text = titleText,
                            color = NaturalOchrePrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp
                        )
                        Text(
                            text = subText,
                            color = NaturalDeepBrownPoint.copy(alpha = 0.8f),
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Go to Kundli Chart",
                        tint = NaturalOchrePrimary
                    )
                }
            }
        }

        // Birth Stats Grid Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalWhite),
                border = BorderStroke(1.dp, NaturalBorderSand),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isBn) "বৈদিক রাশি ও নক্ষত্র অবস্থান" else if (isHi) "वैदिक ग्रह स्थिति" else "Vedic Star Alignments",
                        color = NaturalOchrePrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("ascendant", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.ascendant, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("moon_sign", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.moonSign, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Divider(
                        color = NaturalBorderSand,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("sun_sign", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.sunSign, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("nakshatra", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.nakshatra, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Divider(
                        color = NaturalBorderSand,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("rashi_lord", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.rashiLord, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                        AstroGridItem(
                            title = com.example.ui.components.AstroTranslations.get("nakshatra_lord", lang),
                            value = com.example.ui.components.AstroTranslations.translateValue(data.nakshatraLord, lang),
                            labelColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Kundli Marriage Compatibility Check Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalPillGold.copy(alpha = 0.5f)),
                border = BorderStroke(1.5.dp, NaturalSaffronAccent),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.currentTab = "tools"
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(NaturalWhite, CircleShape)
                            .border(1.5.dp, NaturalSaffronAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤝", fontSize = 24.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "জন্ম কুন্ডলী মিলান (উভয় পক্ষের যোগ্যতা)" else if (isHi) "जन्म कुण्डली मिलान (विवाह हेतु)" else "Kundli Milan (Marriage Compatibility)",
                            color = NaturalOchrePrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isBn) "অষ্টকূট গুণ ও মাঙ্গলিক দোষ পরীক্ষা করুন" else if (isHi) "वर-विषय मिलान, अष्टकूट गुण एवं दोष परीक्षण" else "Check 8-fold Ashtakoot Milan & Manglik dosha agreement.",
                            color = NaturalDeepBrownPoint.copy(alpha = 0.8f),
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Go to Kundli Milan",
                        tint = NaturalOchrePrimary
                    )
                }
            }
        }

        // Daily Panchang Module Integration
        item {
            PanchangCard(data, lang)
        }

        // Daily prediction detailed card
        item {
            HighlightCard(
                title = if (isBn) "আজকের রাশিফল ও ভবিষ্যৎ" else if (isHi) "दैनिक राशिफल भविष्यफल" else "Today's Horoscope Forecast",
                subtitle = if (isBn) "দৈনিক পূর্বাভাস" else if (isHi) "दैनिक विवेचन" else "DAILY FORECAST",
                details = listOf(
                    (if (isBn) "কর্মজীবন ও অর্থ (Career)" else if (isHi) "करियर और वित्त (Career)" else "Career & Finance") to data.todayPrediction.career,
                    (if (isBn) "স্বাস্থ্য ও জীবনীশক্তি (Health)" else if (isHi) "स्वास्थ्य (Health)" else "Health & Vitality") to data.todayPrediction.health,
                    (if (isBn) "প্রেম ও সম্পর্ক (Love)" else if (isHi) "प्रेम और संबंध (Love)" else "Love & Marriage") to data.todayPrediction.love
                )
            )
        }

        // Lucky factors
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuckyFactorCard(
                    title = if (isBn) "শুভ রঙ" else if (isHi) "शुभ रंग (Color)" else "Lucky Color",
                    value = com.example.ui.components.AstroTranslations.translateValue(data.todayPrediction.luckyColor, lang),
                    colorValue = parseColorFromString(data.todayPrediction.luckyColor),
                    modifier = Modifier.weight(1f)
                )
                LuckyFactorCard(
                    title = if (isBn) "ভাগ্যশালী সংখ্যা" else if (isHi) "भाग्यशाली अंक" else "Lucky Number",
                    value = data.todayPrediction.luckyNumber,
                    colorValue = NaturalOchrePrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Vedic Dosha Analytics Collapse Expand Accordion
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalWhite),
                border = BorderStroke(1.dp, NaturalBorderSand),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isHi) "वैदिक ग्रहीय दोष विश्लेषण" else "Vedic Doshas Analysis",
                        color = NaturalOchrePrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val expandedDoshas = remember(data, lang) {
                        com.example.ui.components.VedicFeaturesHelper.getExtendedDoshas(data, lang)
                    }

                    for (idx in expandedDoshas.indices) {
                        val dosha = expandedDoshas[idx]
                        if (idx > 0) Spacer(modifier = Modifier.height(12.dp))
                        DoshaStatusItem(
                            name = dosha.name,
                            statusText = dosha.statusText,
                            hasDosha = dosha.hasDosha,
                            severity = dosha.severity,
                            description = dosha.cause + "\n" + dosha.impact,
                            remedyText = dosha.remedy
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PanchangCard(data: AstroData, lang: String) {
    val isHi = lang == "hi"
    val isBn = lang == "bn"
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, NaturalBorderSand),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "দৈনিক বৈদিক পঞ্চাঙ্গ" else if (isHi) "दैनिक वैदिक पंचांग" else "Vedic Daily Panchang",
                    color = NaturalOchrePrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp
                )
                Text(
                    text = if (isBn) "সিডেরিয়াল সময়" else "SIDEREAL TIME",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Columns of Panchang Factors
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Col 1
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanchangItemField(
                        title = if (isHi) "तिथि (Tithi)" else "Tithi",
                        value = if (isHi) "शुक्ल एकादशी" else "Shukla Ekadashi",
                        sub = if (isHi) "विष्णु प्रिया" else "Lord Vishnu ruled"
                    )
                    PanchangItemField(
                        title = if (isHi) "नक्षत्र (Nakshatra)" else "Nakshatra",
                        value = data.nakshatra,
                        sub = "Lord: ${data.nakshatraLord}"
                    )
                }
                // Col 2
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanchangItemField(
                        title = if (isHi) "योग (Yoga)" else "Yoga",
                        value = if (data.ascendant.contains("Leo") || data.ascendant.contains("Simh")) "Shubha" else "Shula",
                        sub = if (isHi) "सौम्य योग" else "Cosmic Balance"
                    )
                    PanchangItemField(
                        title = if (isHi) "करण (Karana)" else "Karana",
                        value = "Bava",
                        sub = if (isHi) "इन्द्र देव" else "Success ruled"
                    )
                }
                // Col 3
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanchangItemField(
                        title = if (isHi) "वार (Vara)" else "Vara",
                        value = if (isHi) "सोमवार" else "Somavara",
                        sub = if (isHi) "चन्द्र दिवस" else "Moon's Day"
                    )
                    PanchangItemField(
                        title = if (isHi) "अयनांश" else "Ayanamsa",
                        value = "Lahiri",
                        sub = "24°04'"
                    )
                }
            }

            Divider(color = NaturalBorderSand.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 12.dp))

            // Celestial Timings
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CelestialTimingRow(
                    label = if (isHi) "सूर्योदय/सूर्यास्त" else "SUNRISE / SUNSET",
                    rise = "05:42 AM",
                    set = "06:58 PM",
                    icon = "☀️",
                    modifier = Modifier.weight(1f)
                )
                CelestialTimingRow(
                    label = if (isHi) "चन्द्रोदय/चन्द्रास्त" else "MOONRISE / MOONSET",
                    rise = "04:15 PM",
                    set = "04:48 AM",
                    icon = "🌙",
                    modifier = Modifier.weight(1f)
                )
            }

            Divider(color = NaturalBorderSand.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 12.dp))

            // Vedic Muhurats and Kaals
            Text(
                text = if (isHi) "काल एवं मुहूर्त" else "VEDIC PLANETARY ELECTIVE KAALAS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalOchrePrimary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PlanetaryTimeBar(
                    label = if (isHi) "अभिजीत मुहूर्त" else "Abhijit Muhurat",
                    time = data.todayPrediction.shubhMuhurat,
                    color = ShubhGreen,
                    statusText = if (isHi) "शुभ समय - नवीन कार्य" else "Highly recommended for major actions"
                )
                PlanetaryTimeBar(
                    label = if (isHi) "राहू काल" else "Rahu Kaal",
                    time = data.todayPrediction.rahuKaal,
                    color = VermillionRed,
                    statusText = if (isHi) "अशुभ समय - कार्यों से बचें" else "Inauspicious node-ruled interval"
                )
                PlanetaryTimeBar(
                    label = if (isHi) "गुलिका काल" else "Gulika Kaal",
                    time = "01:30 PM - 03:00 PM",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    statusText = if (isHi) "मध्यम फलदायक" else "Routine activities approved"
                )
                PlanetaryTimeBar(
                    label = if (isHi) "यमगण्ड काल" else "Yamaganda Kaal",
                    time = "08:30 AM - 10:00 AM",
                    color = VermillionRed.copy(alpha = 0.7f),
                    statusText = if (isHi) "बाधा जनक" else "Financial block period"
                )
            }
        }
    }
}

@Composable
fun PanchangItemField(title: String, value: String, sub: String) {
    Column {
        Text(text = title, fontSize = 9.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 12.sp, color = NaturalDeepBrownPoint, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
        Text(text = sub, fontSize = 9.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.6f))
    }
}

@Composable
fun CelestialTimingRow(label: String, rise: String, set: String, icon: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, fontSize = 9.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.5f), fontWeight = FontWeight.ExtraBold)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text(text = "Rise", fontSize = 8.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.4f))
                Text(text = rise, fontSize = 11.sp, color = NaturalDeepBrownPoint, fontWeight = FontWeight.Bold)
            }
            Column {
                Text(text = "Set", fontSize = 8.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.4f))
                Text(text = set, fontSize = 11.sp, color = NaturalDeepBrownPoint, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PlanetaryTimeBar(label: String, time: String, color: Color, statusText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NaturalWarmBg, RoundedCornerShape(8.dp))
            .border(0.5.dp, NaturalBorderSand, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NaturalDeepBrownPoint)
            Text(text = statusText, fontSize = 9.sp, color = color, fontWeight = FontWeight.SemiBold)
        }
        Text(text = time, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = NaturalOchrePrimary)
    }
}

@Composable
fun AstroGridItem(
    title: String,
    value: String,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(vertical = 2.dp)) {
        Text(text = title, color = labelColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(
            text = value.ifBlank { "Unmapped" },
            color = NaturalDeepBrownPoint,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun TimingsCard(
    title: String,
    time: String,
    tint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(tint.copy(alpha = 0.12f), CircleShape)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title, 
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f), 
                    fontSize = 10.sp, 
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = time,
                    color = NaturalDeepBrownPoint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun HighlightCard(
    title: String,
    subtitle: String,
    details: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0x28FFE68A)
        ),
        border = BorderStroke(1.2.dp, Color(0x33F59E0B)),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitle.uppercase(),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .background(NaturalSaffronAccent, RoundedCornerShape(100.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                
                Text(
                    text = "Vaidik Wisdom",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Text(
                text = title,
                color = NaturalOchrePrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            details.forEach { (subKey, dText) ->
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(
                        text = subKey,
                        color = NaturalDeepBrownPoint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dText,
                        color = NaturalDeepBrownPoint.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LuckyFactorCard(
    title: String,
    value: String,
    colorValue: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, NaturalBorderSand),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = NaturalDeepBrownPoint.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = colorValue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DoshaStatusItem(
    name: String,
    statusText: String,
    hasDosha: Boolean,
    severity: String,
    description: String,
    remedyText: String
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .background(NaturalWhite, RoundedCornerShape(12.dp))
            .border(1.dp, NaturalBorderSand, RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = name, color = NaturalDeepBrownPoint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (severity != "NONE") {
                    Text(
                        text = "Severity: $severity",
                        color = if (severity == "HIGH") VermillionRed else NaturalSaffronAccent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = statusText,
                    color = if (hasDosha) VermillionRed else ShubhGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(
                            (if (hasDosha) VermillionRed else ShubhGreen).copy(alpha = 0.1f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (expanded) "▲" else "▼", fontSize = 10.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.5f))
            }
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = NaturalBorderSand.copy(alpha = 0.5f))
            Text(
                text = description,
                color = NaturalDeepBrownPoint.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ShubhGreen.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Remedy / उपाय: ",
                    color = ShubhGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = remedyText,
                    color = NaturalDeepBrownPoint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun AstroKundliTab(data: AstroData, viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isHi = lang == "hi"
    val currentDiv = viewModel.selectedDivisionalChart
    val currentStyle = viewModel.selectedChartStyle

    // Dynamically calculate active divisional chart parameters
    val activeAstroData = remember(data, currentDiv) {
        com.example.ui.components.DivisionalChartCalculator.calculateDivisionalChart(data, currentDiv)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Varga and Layout Preferences Form
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NaturalWhite, RoundedCornerShape(16.dp))
                    .border(1.dp, NaturalBorderSand, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Chart Selection
                Text(
                    text = if (isHi) "कुण्डली रूप सज्जा शैली (Chart Layout Style)" else "CHART LAYOUT STYLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val styles = listOf("North Indian", "South Indian", "East Indian")
                    styles.forEach { style ->
                        val active = currentStyle == style
                        val labelDisplay = when (style) {
                            "North Indian" -> if (isHi) "उत्तर भारतीय" else "North Indian"
                            "South Indian" -> if (isHi) "दक्षिण भारतीय" else "South Indian"
                            else -> if (isHi) "पूर्वी भारतीय" else "East Indian"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) NaturalPillGold else NaturalWarmBg, RoundedCornerShape(10.dp))
                                .border(1.dp, if (active) NaturalSaffronAccent else NaturalBorderSand, RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectedChartStyle = style }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = labelDisplay,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) NaturalOchrePrimary else NaturalDeepBrownPoint
                            )
                        }
                    }
                }

                Divider(color = NaturalBorderSand.copy(alpha = 0.5f))

                // Divisional Chart Slider Row
                Text(
                    text = if (isHi) "षोडशवर्ग कुण्डली विभाजन (Divisional Charts - Varga)" else "DIVISIONAL VEDIC CHARTS (VARGA)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val divisions = listOf(
                        "D1 Lagna", "D2 Hora", "D3 Drekkana", "D4 Chaturthamsa", "D7 Saptamsa",
                        "D9 Navamsa", "D10 Dashamsa", "D12 Dwadasamsa", "D16 Shodashamsa",
                        "D20 Vimsamsa", "D24 Chaturvimsamsa", "D27 Saptavimsamsa", "D30 Trimsamsa",
                        "D40 Khavedamsa", "D45 Akshavedamsa", "D60 Shastiamsa"
                    )
                    divisions.forEach { div ->
                        val active = currentDiv == div
                        val divLabel = when (div) {
                            "D1 Lagna" -> if (isHi) "D1 मुख्य लग्न" else "D1 Lagna"
                            "D9 Navamsa" -> if (isHi) "D9 नवमांश (शादी)" else "D9 Navamsa"
                            "D10 Dashamsa" -> if (isHi) "D10 दशमांश (पेशा)" else "D10 Dashamsa"
                            else -> div
                        }
                        Box(
                            modifier = Modifier
                                .background(if (active) NaturalPillGold else NaturalWarmBg, RoundedCornerShape(12.dp))
                                .border(1.dp, if (active) NaturalSaffronAccent else NaturalBorderSand, RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectedDivisionalChart = div }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = divLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) NaturalOchrePrimary else NaturalDeepBrownPoint
                            )
                        }
                    }
                }
            }
        }

        item {
            val vTitle = if (isHi) {
                when (currentDiv) {
                    "D1 Lagna" -> "लग्न कुण्डली (D1 Main)"
                    "D9 Navamsa" -> "नवमांश कुण्डली (D9 Marriage)"
                    "D10 Dashamsa" -> "दशमांश कुण्डली (D10 Career)"
                    else -> "$currentDiv कुण्डली"
                }
            } else {
                "$currentDiv Chart"
            }
            Text(
                text = vTitle,
                color = NaturalOchrePrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "${currentStyle.uppercase()} FORMAT DISPLAY",
                color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            // Custom Drawn Kundli Chart Component Supporting South + East
            KundliChart(
                houses = activeAstroData.houses,
                chartStyle = currentStyle,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = if (isHi) "ग्रहों की स्पष्ट स्थिति एवं अंश" else "Planetary High Precision Degrees",
                color = NaturalOchrePrimary,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        items(activeAstroData.planetaryPositions) { planet ->
            PlanetRowItem(planet = planet, lang = lang)
        }
    }
}

@Composable
fun PlanetRowItem(planet: PlanetPosition, lang: String) {
    val isHi = lang == "hi"
    val isBn = lang == "bn"
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, NaturalBorderSand),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NaturalPillGold, CircleShape)
                    .border(1.dp, NaturalSaffronAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val symbol = com.example.ui.components.DivisionalChartCalculator.getPlanetShortSymbol(planet.planet)
                Text(
                    text = symbol,
                    color = NaturalOchrePrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val pLabel = when (planet.planet.lowercase()) {
                        "sun" -> if (isHi) "सूर्य (Sun)" else "Sun"
                        "moon" -> if (isHi) "चन्द्र (Moon)" else "Moon"
                        "mars" -> if (isHi) "मंगल (Mars)" else "Mars"
                        "mercury" -> if (isHi) "बुध (Mercury)" else "Mercury"
                        "jupiter" -> if (isHi) "बृहस्पति (Jupiter)" else "Jupiter"
                        "venus" -> if (isHi) "शुक्र (Venus)" else "Venus"
                        "saturn" -> if (isHi) "शनि (Saturn)" else "Saturn"
                        "rahu" -> if (isHi) "राहु (Rahu)" else "Rahu"
                        "ketu" -> if (isHi) "केतु (Ketu)" else "Ketu"
                        else -> planet.planet
                    }
                    Text(
                        text = pLabel,
                        color = NaturalDeepBrownPoint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (planet.isRetrograde) {
                        Text(
                            text = if (isBn) " (বক্রী)" else if (isHi) " (वक्री)" else " (R)",
                            color = VermillionRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                Text(
                    text = if (isBn) "নক্ষত্র: ${com.example.ui.components.AstroTranslations.translateValue(planet.nakshatra, "bn")}"
                           else if (isHi) "नक्षत्र: ${com.example.ui.components.AstroTranslations.translateValue(planet.nakshatra, "hi")}"
                           else "Nakshatra: ${planet.nakshatra}",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.End
            ) {
                val rLabel = when(planet.sign.lowercase()) {
                    "aries" -> if (isBn) "মেষ (Aries)" else if (isHi) "मेष (Aries)" else "Aries"
                    "taurus" -> if (isBn) "বৃষ (Taurus)" else if (isHi) "वृषभ (Taurus)" else "Taurus"
                    "gemini" -> if (isBn) "মিথুন (Gemini)" else if (isHi) "मिथुन (Gemini)" else "Gemini"
                    "cancer" -> if (isBn) "কর্কট (Cancer)" else if (isHi) "कर्क (Cancer)" else "Cancer"
                    "leo" -> if (isBn) "সিংহ (Leo)" else if (isHi) "सिंह (Leo)" else "Leo"
                    "virgo" -> if (isBn) "কন্যা (Virgo)" else if (isHi) "कन्या (Virgo)" else "Virgo"
                    "libra" -> if (isBn) "তুলা (Libra)" else if (isHi) "तुला (Libra)" else "Libra"
                    "scorpio" -> if (isBn) "বৃশ্চিক (Scorpio)" else if (isHi) "वृश्चिक (Scorpio)" else "Scorpio"
                    "sagittarius" -> if (isBn) "ধনু (Sagittarius)" else if (isHi) "धनु (Sagittarius)" else "Sagittarius"
                    "capricorn" -> if (isBn) "মকর (Capricorn)" else if (isHi) "मकर (Capricorn)" else "Capricorn"
                    "aquarius" -> if (isBn) "কুম্ভ (Aquarius)" else if (isHi) "कुंभ (Aquarius)" else "Aquarius"
                    "pisces" -> if (isBn) "মীন (Pisces)" else if (isHi) "मीन (Pisces)" else "Pisces"
                    else -> planet.sign
                }
                Text(
                    text = rLabel,
                    color = NaturalOchrePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = if (isBn) "${planet.degree} - ${planet.house}ম ভাব"
                           else if (isHi) "${planet.degree} भाव ${planet.house} में"
                           else "${planet.degree} in H${planet.house}",
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun AstroForecastTab(data: AstroData, viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isHi = lang == "hi"
    val isBn = lang == "bn"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HighlightCard(
                title = if (isBn) "মাসিক গোচর রাশিফল" else if (isHi) "मासिक गोचर भविष्यफल" else "Monthly Transit Predictions",
                subtitle = if (isBn) "মাসিক পূর্বাভাস" else if (isHi) "मासिक विवेचन" else "MONTH FORECAST",
                details = listOf(
                    (if (isBn) "গোচর সারসংক্ষেপ" else if (isHi) "पारगमन सारांश (Overview)" else "Overview") to data.monthlyPrediction.summary,
                    (if (isBn) "প্রতিকার ও পরামর্শ" else if (isHi) "अपेक्षित सावधानी एवं उपाय" else "Transit Remedies") to data.monthlyPrediction.advice
                )
            )
        }

        item {
            HighlightCard(
                title = if (isBn) "বার্ষিক ভাগ্যফল বিশ্লেষণ" else if (isHi) "वार्षिक भाग्यफल विश्लेषण" else "Yearly Astro Destiny Analysis",
                subtitle = if (isBn) "বার্ষিক পূর্বাভাস" else if (isHi) "वार्षिक विवेचन" else "YEAR FORECAST",
                details = listOf(
                    (if (isBn) "গ্রহের গতি ও অগ্রগতি" else if (isHi) "ग्रहों की चाल व उन्नति काल" else "Progression Pattern") to data.yearlyPrediction.summary,
                    (if (isBn) "শনি ও বৃহস্পতি গোচর প্রভাব" else if (isHi) "शनि एवं बृहस्पति पारगमन फल" else "Saturn & Jupiter Transits Impact") to data.yearlyPrediction.advice
                )
            )
        }
    }
}

@Composable
fun AstroRemediesTab(data: AstroData, viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isHi = lang == "hi"
    val isBn = lang == "bn"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sanskrit Mantras with lyrics, Devanagari, transliteration & meaning!
        item {
            Text(
                text = if (isBn) "বৈদিক সিদ্ধ মহাদেব মন্ত্র" else if (isHi) "वैदिक सिद्ध महामंत्र" else "Sacred Sanskrit Mantras",
                color = NaturalOchrePrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            Text(
                text = if (isBn) "নিম্নলিখিত মন্ত্রগুলির নিয়মিত পাঠ আপনার গ্রহজনিত দোষ শান্ত করবে ও শুভ শক্তি বাড়াবে।"
                     else if (isHi) "निम्नलिखित मंत्रों का जाप ब्रह्मांडीय ग्रह दोषों को शांत कर ऊर्जा संरेखित करता है।"
                     else "Chanting these divine beeja and shanti slokas balances planetary nodes and cleanses spiritual aura.",
                fontSize = 11.sp,
                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val mantras = remember(lang) {
                com.example.ui.components.VedicFeaturesHelper.getSanskritMantras(lang)
            }

            mantras.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = NaturalWhite),
                    border = BorderStroke(1.dp, PureGoldenBrass.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.deity,
                                color = NaturalOchrePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = item.repetition,
                                color = NaturalSaffronAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Text(
                            text = if (isBn) "উদ্দেশ্য: ${item.purpose}" else if (isHi) "उद्देश्य: ${item.purpose}" else "Purpose: ${item.purpose}",
                            color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                        )

                        // Devanagari Block Text
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NaturalWarmBg, RoundedCornerShape(8.dp))
                                .border(0.5.dp, NaturalBorderSand, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = item.mantraDevanagari,
                                    color = NaturalDeepBrownPoint,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "(${item.transliteration})",
                                    color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isBn) "অর্থ: ${item.meaning}" else if (isHi) "अर्थ: ${item.meaning}" else "Meaning: ${item.meaning}",
                            color = NaturalDeepBrownPoint,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (isBn) "অনুকূল কর্ম ও করণীয় (What to Do)" else if (isHi) "अनुकूल कर्म सिद्धांत (What to Do)" else "Planetary Alignments Checklist (Do)",
                color = ShubhGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = if (isBn) "দাম্পত্য সুখ, সৌভাগ্য ও কর্মক্ষেত্রে অগ্রগতির জন্য এই শৃঙ্খলামূলক নিয়মগুলি মেনে চলুন।"
                     else if (isHi) "दाम्पत्य जीवन, धन संचय एवं करियर हेतु ग्रह शांति हेतु इन नियमों का नित्य पालन करें।"
                     else "Positive actions (Upayas) clear karmic residue and align dynamic planetary frequencies.",
                fontSize = 11.sp,
                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        items(data.whatToDo) { remedy ->
            KarmicGuidanceCard(
                text = remedy,
                iconColor = ShubhGreen,
                iconType = Icons.Default.Check
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isBn) "বর্জনীয় আচরণ (What to Avoid)" else if (isHi) "वर्जित आचरण (What to Avoid)" else "Planetary Restrictions (Avoid)",
                color = VermillionRed,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = if (isBn) "দুর্বল গ্রহের অশুভ প্রভাব কাটানোর জন্য এই আচরণগুলি কঠোরভাবে বর্জন করা আবশ্যক।"
                     else if (isHi) "दुर्बल ग्रहों के गोचर काल में ऊर्जा के क्षय को रोकने के लिए इनका पालन करें।"
                     else "Planetary restrictions (Varjya) preserve spiritual magnetism and block negative frequencies.",
                fontSize = 11.sp,
                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        items(data.whatToAvoid) { warning ->
            KarmicGuidanceCard(
                text = warning,
                iconColor = VermillionRed,
                iconType = Icons.Default.Warning
            )
        }
    }
}

@Composable
fun KarmicGuidanceCard(
    text: String,
    iconColor: Color,
    iconType: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, iconColor.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = iconType,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = NaturalDeepBrownPoint,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun VedicErrorScreen(
    message: String,
    onRetryClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(NaturalWhite, RoundedCornerShape(20.dp))
                .border(1.dp, VermillionRed.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning error",
                tint = VermillionRed,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Cosmic Disturbance",
                style = MaterialTheme.typography.titleMedium,
                color = NaturalOchrePrimary,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetryClicked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaturalSaffronAccent,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(text = "Retry Calculation", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AstrologyBottomNavBar(
    currentTab: String,
    onTabSelected: (String) -> Unit,
    lang: String
) {
    val isBn = lang == "bn"
    val isHi = lang == "hi"

    NavigationBar(
        containerColor = NaturalWhite,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().border(width = 1.dp, color = NaturalBorderSand)
    ) {
        val items = listOf(
            Triple("dashboard", Icons.Default.Home, if (isBn) "হোম" else if (isHi) "मुख्य" else "Home"),
            Triple("chart", Icons.Default.Star, if (isBn) "কুণ্ডলী" else if (isHi) "कुंडली" else "Kundli"),
            Triple("predictions", Icons.Default.DateRange, if (isBn) "ভবিষ্যদ্বাণী" else if (isHi) "भविष्यफल" else "Forecast"),
            Triple("tools", Icons.Default.Build, if (isBn) "টুলস" else if (isHi) "साधन" else "Tools"),
            Triple("ai_guru", Icons.Default.Face, if (isBn) "এআই গুরু" else if (isHi) "एआई गुरु" else "AI Chat"),
            Triple("remedies", Icons.Default.Favorite, if (isBn) "প্রতিকার" else if (isHi) "उपाय" else "Remedies")
        )

        items.forEach { (tabId, icon, label) ->
            val isSelected = currentTab == tabId
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                selected = isSelected,
                onClick = { onTabSelected(tabId) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NaturalDeepBrownPoint,
                    selectedTextColor = NaturalOchrePrimary,
                    unselectedIconColor = NaturalDeepBrownPoint.copy(alpha = 0.4f),
                    unselectedTextColor = NaturalDeepBrownPoint.copy(alpha = 0.4f),
                    indicatorColor = NaturalPillGold
                )
            )
        }
    }
}

@Composable
fun AstroToolsTab(data: AstroData, viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isBn = lang == "bn"
    val isHi = lang == "hi"

    var activeSubTab by remember { mutableStateOf("matchmaking") }

    val subTabs = listOf(
        Triple("matchmaking", "💑", if (isBn) "কুণ্ডলী মিলন" else if (isHi) "कुंडली मिलान" else "Kundli Match"),
        Triple("numerology", "🔢", if (isBn) "সংখ্যাতত্ব" else if (isHi) "अंकशास्त्र" else "Numerology"),
        Triple("dashas", "⏳", if (isBn) "বিংশোত্তরী দশা" else if (isHi) "विंशोत्तरी दशा" else "Vimshottari")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalBorderSand),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                subTabs.forEach { (tabId, emoji, label) ->
                    val isSelected = activeSubTab == tabId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NaturalOchrePrimary else Color.Transparent)
                            .clickable { activeSubTab = tabId }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else NaturalDeepBrownPoint.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                "matchmaking" -> AstroMatchmakingSubTab(viewModel)
                "numerology" -> AstroNumerologySubTab(viewModel)
                "dashas" -> AstroVimshottariSubTab(data, viewModel)
            }
        }
    }
}

@Composable
fun AstroMatchmakingSubTab(viewModel: AstrologyViewModel) {
    val lang = viewModel.currentLanguage
    val isBn = lang == "bn"
    val isHi = lang == "hi"

    val res = viewModel.matchResult
    if (res != null) {
        KundliMatchResultTabsView(
            res = res,
            viewModel = viewModel,
            onBack = { viewModel.matchResult = null }
        )
    } else {
        val genderOptions = listOf(
            "Male" to (if (isBn) "পুরুষ" else if (isHi) "पुरुष" else "Male"),
            "Female" to (if (isBn) "নারী" else if (isHi) "महिला" else "Female"),
            "Other" to (if (isBn) "অন্যান্য" else if (isHi) "अन्य" else "Other")
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalBorderSand),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isBn) "অষ্টকূট গুণ মিলন (ম্যাচমেকিং)" else if (isHi) "अष्टकूट गुण मिलान (मैचमेकिंग)" else "Ashtakoot Gun Milan (Matchmaking)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = NaturalOchrePrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = if (isBn) "৮টি ধ্রুপদী কূট (বর্ণ, বশ্য, তারা, যোনি, গ্রহ মৈত্রী, গণ, ভকূট এবং নাড়ী) জুড়ে ৩৬ পয়েন্টের মধ্যে সামঞ্জস্যপূর্ণ স্কোর গণনা করে।"
                           else if (isHi) "8 पारंपरिक कूटों (वर्ण, वश्य, तारा, योनि, ग्रह मैत्री, गण, भकूट और नाड़ी) पर 36 बिंदुओं में से अनुकूलता स्कोर की गणना करता है।"
                           else "Calculates compatibility score out of 36 points across the 8 classic Kootas (Varna, Vashya, Tara, Yoni, Graha Maitri, Gana, Bhakoot, and Nadi).",
                    fontSize = 11.sp,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = viewModel.matchPartnerName,
                    onValueChange = { viewModel.matchPartnerName = it },
                    label = { Text(if (isBn) "সঙ্গীর সম্পূর্ণ নাম" else if (isHi) "साथी का पूरा नाम" else "Partner's Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = NaturalSaffronAccent,
                        unfocusedIndicatorColor = NaturalBorderSand
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = viewModel.matchPartnerDob,
                    onValueChange = { viewModel.matchPartnerDob = it },
                    label = { Text(if (isBn) "সঙ্গীর জন্ম তারিখ (YYYY-MM-DD)" else if (isHi) "साथी की जन्म तिथि (YYYY-MM-DD)" else "Partner's Date of Birth (YYYY-MM-DD)") },
                    placeholder = { Text("e.g. 1996-08-25") },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = NaturalSaffronAccent,
                        unfocusedIndicatorColor = NaturalBorderSand
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Text(
                    text = if (isBn) "সঙ্গীর লিঙ্গ" else if (isHi) "साथी का लिंग" else "Partner's Gender",
                    fontSize = 11.sp,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    genderOptions.forEach { (genderValue, label) ->
                        val active = viewModel.matchPartnerGender == genderValue
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (active) NaturalPillGold else NaturalWarmBg,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    1.dp,
                                    if (active) NaturalSaffronAccent else NaturalBorderSand,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.matchPartnerGender = genderValue }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                color = if (active) NaturalOchrePrimary else NaturalDeepBrownPoint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.runAshtakootMatchmaking() },
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalSaffronAccent, contentColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (viewModel.isCalculatingMatch) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = if (isBn) "মিলন বিচার করুন" else if (isHi) "मिलान अनुकूलता की गणना करें" else "Evaluate Celestial Union",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KundliMatchResultTabsView(
    res: AshtakootResult,
    viewModel: AstrologyViewModel,
    onBack: () -> Unit
) {
    val lang = viewModel.currentLanguage
    val isBn = lang == "bn"
    val isHi = lang == "hi"

    var activeMatchTab by remember { mutableStateOf("overview") }

    val tabsList = listOf(
        "overview" to "📊 " + (if (isBn) "সংক্ষেপ" else if (isHi) "अवलोकन" else "Overview"),
        "scores" to "⚖️ " + (if (isBn) "৮ কূটের স্কোর" else if (isHi) "8-गुण स्कोर" else "8-Fold Scores"),
        "groom" to "🧔 " + (if (isBn) "বরের বিবরণ" else if (isHi) "वर विवरण" else "Groom Analysis"),
        "bride" to "👩 " + (if (isBn) "কনের বিবরণ" else if (isHi) "वधू विवरण" else "Bride Analysis"),
        "joint" to "💖 " + (if (isBn) "যৌথ ভাগ্য" else if (isHi) "संयुक्त भाग्य" else "Joint Destiny")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Upper card summarizing the couple's scores & compatibility
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalSaffronAccent.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
              Column(modifier = Modifier.padding(16.dp)) {
                when (activeMatchTab) {
                    "overview" -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NaturalWarmBg),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NaturalBorderSand),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text("🔱", fontSize = 16.sp)
                                    Text(
                                        text = if (isBn) "মহাজাগতিক সিদ্ধান্ত" else if (isHi) "दैवी निर्णय" else "Vedic Recommendation Verdict",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = NaturalOchrePrimary
                                    )
                                }
                                Text(
                                    text = if (isBn) {
                                        res.recommendation
                                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                                     "অত্যন্ত শুভ মেলবন্ধন! মানসিক, আবেগালুত এবং শারীরিক শক্তির চমৎকার ভারসাম্য রয়েছে। প্রথাগত সম্মতি অত্যন্ত অনুকূল।")
                                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                                     "সন্তোষজনক সামঞ্জস্য। মজবুত গতিশীলতা। সামান্য গ্রহীয় উপাদান প্রশমন (গ্রহ মৈত্রী / যোনি প্রতিকার) চ্যালেঞ্জগুলি প্রতিহত করবে।")
                                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                                     "সতর্কতা জরুরি (কম কুণ্ডলী মিলন স্কোর)। সম্ভাব্য মানসিক মতভেদ বা স্বাস্থ্যের অমিল। গণেশ বন্দনা ও অষ্টকূট মিলন প্রতিকারগুলি অত্যন্ত ফলপ্রসূ হতে পারে।")
                                    } else if (isHi) {
                                        res.recommendation
                                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                                     "अत्यंत शुभ संरेखण! दोनों के बीच मनोवैज्ञानिक, भावनात्मक और शारीरिक ऊर्जा का उत्कृष्ट समन्वय है। पारंपरिक अनुकूलता अत्यंत फलदायी है।")
                                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                                     "संतोषजनक मिलान। सुदृढ़ आधार। कुछ छोटे ग्रह शांति उपाय (विशेषकर ग्रह मैत्री या योनि दोष शांति) करने से सभी चुनौतियाँ समाप्त होंगी।")
                                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                                     "सावधानी अपेक्षित (कम मिलान कुंडली स्कोर)। कुछ भावनात्मक मतभेद या स्वास्थ्य संबंधी चिंताएँ हो सकती हैं। भगवान गणेश की आराधना व अष्टकूट दोष शांति उपाय अत्यंत आवश्यक हैं।")
                                    } else res.recommendation,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = NaturalDeepBrownPoint,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = NaturalWarmBg),
                            border = BorderStroke(1.dp, NaturalBorderSand),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Text("🔥", fontSize = 16.sp)
                                    Text(
                                        text = if (isBn) "মাঙ্গলিক সামঞ্জস্যতা বিচার" else if (isHi) "मांगलिक दोष सामान्यीकरण" else "MANGLIK DOSHA COMPATIBILITY",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NaturalOchrePrimary
                                    )
                                }
                                Text(
                                    text = if (isBn) {
                                        if (res.isManglikCompatible.contains("Compatible")) "সামঞ্জস্যপূর্ণ (উভয় প্রোফাইলে মাঙ্গলিক স্থিতির ভারসাম্য রয়েছে)।"
                                        else "সতর্কতা (কেবলমাত্র একজন সঙ্গীর কুণ্ডলীতে মাঙ্গলিক য�                    "scores" -> {
                        val kootas = listOf(
                            Triple(
                                if (isBn) "বর্ণ (Varna - Work & Ego)" else if (isHi) "वर्ण (मानसिक क्षमता)" else "Varna (Mental & Ego)",
                                res.scoreVarna to 1.0,
                                if (isBn) "বর্ণ: মানসিক শক্তি, মানসিক গুণ ও জীবনের দৃষ্টিভঙ্গির ভারসাম্য।" else if (isHi) "वर्ण: मानसिक क्षमता, ज्ञान और अभिरुचि कूट।" else "Varna: Psychological alignment, ego, and work matching."
                            ),
                            Triple(
                                if (isBn) "বশ্য (Vashya - Influence)" else if (isHi) "वश्य (पारस्परिक प्रभाव)" else "Vashya (Mutual Influence)",
                                res.scoreVashya to 2.0,
                                if (isBn) "বশ্য: পারস্পরিক আকর্ষণ, প্রভাব এবং আধিপত্যের সমতা।" else if (isHi) "वश्य: आपसी आकर्षण, नियंत्रण और पारस्परिक सहजता।" else "Vashya: Mutual influence, attraction, and balance of power."
                            ),
                            Triple(
                                if (isBn) "তারা (Tara - Destiny)" else if (isHi) "तारा (भाग्य एवं आयुष्य)" else "Tara (Destiny & Vitality)",
                                res.scoreTara to 3.0,
                                if (isBn) "তারা: জন্ম নক্ষত্র সাপেক্ষে ভাগ্য, পরমায়ু ও সৌভাগ্য বিস্তার।" else if (isHi) "तारा: जन्म नक्षत्र संबंध, जीवन के अनुकूल उतार-चढ़ाव।" else "Tara: Star longevity correlation, destiny, and health vitality."
                            ),
                            Triple(
                                if (isBn) "যোনি (Yoni - Intimacy)" else if (isHi) "योनि (शारीरिक संबंध)" else "Yoni (Physical Intimacy)",
                                res.scoreYoni to 4.0,
                                if (isBn) "যোনি: শারীরিক মানসিক নৈকট্য, অন্তর্নিহিত আকর্ষণ ও জৈবিক মিলন।" else if (isHi) "योनि: अंतरंग अनुकूलता, शारीरिक समझ व सहज प्रेम।" else "Yoni: Core physical intimacy, magnetic attraction & empathy."
                            ),
                            Triple(
                                if (isBn) "গ্রহ মৈত্রী (Graha Maitri - Friendship)" else if (isHi) "ग्रह मैत्री (बौद्धिक सामंजस्य)" else "Graha Maitri (Intellectual Friendship)",
                                res.scoreMaitri to 5.0,
                                if (isBn) "গ্রহ মৈত্রী: চন্দ্র রাশির অধিপতিদের মধ্যকার পরম বন্ধুত্বপূর্ণ মানসিক বন্ধন।" else if (isHi) "ग्रह मैत्री: चंद्र राशि स्वामियों के बीच बौद्धिक मित्रता।" else "Graha Maitri: Planetary friendship of Moon rulers, intellectual harmony."
                            ),
                            Triple(
                                if (isBn) "গণ (Gana - Temperament)" else if (isHi) "गण (स्वभाव)" else "Gana (Temperament)",
                                res.scoreGana to 6.0,
                                if (isBn) "গণ: মানসিক স্বভাব, দেব-মানুষ-অসুর প্রকৃতির গভীর আধ্যাত্মিক সামঞ্জস্য।" else if (isHi) "गण: स्वभाव स्वभाव, देव-मनुष्य-दानव प्रवृत्ति संरेखण।" else "Gana: Mental temperament, behavioral nature, and spiritual alignment."
                            ),
                            Triple(
                                if (isBn) "ভকূট (Bhakoot - Emotional Bond)" else if (isHi) "भकूट (भावनात्मक संबंध)" else "Bhakoot (Emotional Bond)",
                                res.scoreBhakoot to 7.0,
                                if (isBn) "ভকূট: রাশির পারস্পরিক অবস্থান সাপেক্ষে বৈবাহিক সুখ ও মানসিক একত্ব।" else if (isHi) "भकूट: आपसी राशि अनुकूलता, भावनात्मक समृद्धि व दीर्घायु कूट।" else "Bhakoot: Mutual zodiac relation, emotional connection & life longevity."
                            ),
                            Triple(
                                if (isBn) "নাড়ী (Nadi - Physiology/Health)" else if (isHi) "नाड़ी (शारीरिक अनुकूलता)" else "Nadi (Psychological/Health)",
                                res.scoreNadi to 8.0,
                                if (isBn) "নাড়ী: বংশগত বিশুদ্ধতা, শারীরবৃত্তীয় বা নাড়ীগত সাদৃশ্য ও স্বাস্থ্য সামঞ্জস্য।" else if (isHi) "नाड़ी: स्वास्थ्य एवं शारीरिक अनुकूलता, आनुवंशिक प्रभाव कूट।" else "Nadi: Genotype and physical compatibility, overall health harmony."
                            )
                        )

                        kootas.forEach { (title, scorePair, explanation) ->
                            val (earned, maxPoints) = scorePair
                            val earnedStr = if (earned % 1.0 == 0.0) earned.toInt().toString() else earned.toString()
                            val maxStr = if (maxPoints % 1.0 == 0.0) maxPoints.toInt().toString() else maxPoints.toString()
                            val isMax = earned == maxPoints
                            val isZero = earned == 0.0

                            Card(
                                colors = CardDefaults.cardColors(containerColor = NaturalWarmBg),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NaturalBorderSand),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = NaturalOchrePrimary
                                        )
                                        Text(
                                            text = "$earnedStr / $maxStr pts",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = if (isMax) ShubhGreen else if (isZero) VermillionRed else NaturalOchrePrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = explanation,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = NaturalDeepBrownPoint.copy(alpha = 0.85f5f)
                                    )
                                }
                            }
                        }
                    }
                    "groom" -> {
                        Text(
                            text = if (isBn) "বরের চারিত্রিক ও গ্রহীয় বিশ্লেষণ" else if (isHi) "वर चरित्र एवं ग्रह विश्लेषण" else "GROOM CHARACTER & PLANETARY ANALYSIS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val textToDisplay = res.groomDetailedAnalysis ?: (if (isBn) "বরের বিশ্লেষণ পাওয়া যায়নি।" else "Detailed groom analysis is not available.")
                        RenderFormattedBulletPoints(textToDisplay)
                    }
                    "bride" -> {
                        Text(
                            text = if (isBn) "কনের চারিত্রিক ও গ্রহীয় বিশ্লেষণ" else if (isHi) "वधु चरित्र एवं ग्रह विश्लेषण" else "BRIDE CHARACTER & PLANETARY ANALYSIS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val textToDisplay = res.brideDetailedAnalysis ?: (if (isBn) "কনের বিশ্লেষণ পাওয়া যায়নি।" else "Detailed bride analysis is not available.")
                        RenderFormattedBulletPoints(textToDisplay)
                    }
                    "joint" -> {
                        Text(
                            text = if (isBn) "যৌথ ভাগ্য ও নিশ্চিত প্রতিকার" else if (isHi) "संयुक्त भविष्य एवं अचूक उपाय" else "SHARED DESTINY & REMEDIES/UPAYAS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val textToDisplay = res.jointDetailedAnalysis ?: (if (isBn) "যৌথ ভাগ্য বিশ্লেষণ পাওয়া যায়নি।" else "Detailed joint destiny is not available.")
                        RenderFormattedBulletPoints(textToDisplay)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Reset or Back Button
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = NaturalOchrePrimary, contentColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp).padding(end = 6.dp))
            Text(
                text = if (isBn) "নতুন গণনা করুন" else if (isHi) "नया मिलान जांचें" else "Evaluate Another Match",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
    }
}    fontSize = 12.5.sp
            )
        }
    }
}rFormattedBulletPoints(textToDisplay)
                    }

                    "joint" -> {
                        Text(
                            text = if (isBn) "যৌথ ভাগ্য ও নিশ্চিত প্রতিকার" else if (isHi) "संयुक्त भविष्य एवं अचूक उपाय" else "SHARED DESTINY & REMEDIES/UPAYAS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val textToDisplay = res.jointDetailedAnalysis ?: (if (isBn) "যৌথ ভাগ্য বিশ্লেষণ পাওয়া যায়নি।" else "Detailed joint destiny is not available.")
                        RenderFormattedBulletPoints(textToDisplay)
                    }
                }
            }
        }��হাজাগতিক সিদ্ধান্ত" else if (isHi) "दैवी निर्णय" else "Vedic Recommendation Verdict",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = NaturalOchrePrimary
                                    )
                                }
                                Text(
                                    text = if (isBn) {
                                        res.recommendation
                                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                                     "অত্যন্ত শুভ মেলবন্ধন! মানসিক, আবেগালুত এবং শারীরিক শক্তির চমৎকার ভারসাম্য রয়েছে। প্রথাগত সম্মতি অত্যন্ত অনুকূল।")
                                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                                     "সন্তোষজনক সামঞ্জস্য। মজবুত গতিশীলতা। সামান্য গ্রহীয় উপাদান প্রশমন (গ্রহ মৈত্রী / যোনি প্রতিকার) চ্যালেঞ্জগুলি প্রতিহত করবে।")
                                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                                     "সতর্কতা জরুরি (কম কুণ্ডলী মিলন স্কোর)। সম্ভাব্য মানসিক মতভেদ বা স্বাস্থ্যের অমিল। গণেশ বন্দনা ও অষ্টকূট মিলন প্রতিকারগুলি অত্যন্ত ফলপ্রসূ হতে পারে।")
                                    } else if (isHi) {
                                        res.recommendation
                                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                                     "अत्यंत शुभ संरेखण! दोनों के बीच मनोवैज्ञानिक, भावनात्मक और शारीरिक ऊर्जा का उत्कृष्ट समन्वय है। पारंपरिक अनुकूलता अत्यंत फलदायी है।")
                                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                                     "संतोषजनक मिलान। सुदृढ़ आधार। कुछ छोटे ग्रह शांति उपाय (विशेषकर ग्रह मैत्री या योनि दोष शांति) करने से सभी चुनौतियाँ समाप्त होंगी।")
                                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                                     "सावधानी अपेक्षित (कम मिलान कुंडली स्कोर)। कुछ भावनात्मक मतभेद या स्वास्थ्य संबंधी चिंताएँ हो सकती हैं। भगवान गणेश की आराधना व अष्टकूट दोष शांति उपाय अत्यंत आवश्यक हैं।")
                                    } else res.recommendation,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = NaturalDeepBrownPoint,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }
                    }

                    "scores" -> {
                        // 8-Fold score evaluation
                        Text(
                            text = if (isBn) "৮টি ধ্রুপদী গুণ মিলন বিচার" else if (isHi) "अष्टकूट आठ गुण विश्लेषण" else "8-FOLD DETAILED KOOTA SCORES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val kootas = listOf(
                            Triple(
                                if (isBn) "বর্ণ (Varna - Work & Ego)" else if (isHi) "वर्ण (मानसिक क्षमता)" else "Varna (Mental & Ego)",
                                res.scoreVarna to 1.0,
                                if (isBn) "বর্ণ: মানসিক শক্তি, মানসিক গুণ ও জীবনের দৃষ্টিভঙ্গির ভারসাম্য।" else if (isHi) "वर्ण: मानसिक क्षमता, ज्ञान और अभिरुचि कूट।" else "Varna: Psychological alignment, ego, and work matching."
                            ),
                            Triple(
                                if (isBn) "বশ্য (Vashya - Influence)" else if (isHi) "वश्य (पारस्परिक प्रभाव)" else "Vashya (Mutual Influence)",
                                res.scoreVashya to 2.0,
                                if (isBn) "বশ্য: পারস্পরিক আকর্ষণ, প্রভাব এবং আধিপত্যের সমতা।" else if (isHi) "वश्य: आपसी आकर्षण, नियंत्रण और पारस्परिक सहजता।" else "Vashya: Mutual influence, attraction, and balance of power."
                            ),
                            Triple(
                                if (isBn) "তারা (Tara - Destiny)" else if (isHi) "तारा (भाग्य एवं आयुष्य)" else "Tara (Destiny & Vitality)",
                                res.scoreTara to 3.0,
                                if (isBn) "তারা: জন্ম নক্ষত্র সাপেক্ষে ভাগ্য, পরমায়ু ও সৌভাগ্য বিস্তার।" else if (isHi) "तारा: जन्म नक्षत्र संबंध, जीवन के अनुकूल उतार-चढ़ाव।" else "Tara: Star longevity correlation, destiny, and health vitality."
                            ),
                            Triple(
                                if (isBn) "যোনি (Yoni - Intimacy)" else if (isHi) "योनि (शारीरिक संबंध)" else "Yoni (Physical Intimacy)",
                                res.scoreYoni to 4.0,
                                if (isBn) "যোনি: শারীরিক মানসিক নৈকট্য, অন্তর্নিহিত আকর্ষণ ও জৈবিক মিলন।" else if (isHi) "योनि: अंतरंग अनुकूलता, शारीरिक समझ व सहज प्रेम।" else "Yoni: Core physical intimacy, magnetic attraction & empathy."
                            ),
                            Triple(
                                if (isBn) "গ্রহ মৈত্রী (Graha Maitri - Friendship)" else if (isHi) "ग्रह मैत्री (बौद्धिक सामंजस्य)" else "Graha Maitri (Intellectual Friendship)",
                                res.scoreMaitri to 5.0,
                                if (isBn) "গ্রহ মৈত্রী: চন্দ্র রাশির অধিপতিদের মধ্যকার পরম বন্ধুত্বপূর্ণ মানসিক বন্ধন।" else if (isHi) "ग्रह मैत्री: चंद्र राशि स्वामियों के बीच बौद्धिक मित्रता।" else "Graha Maitri: Planetary friendship of Moon rulers, intellectual harmony."
                            ),
                            Triple(
                                if (isBn) "গণ (Gana - Temperament)" else if (isHi) "गण (�                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }
    }
}গ্য ও নিশ্চিত প্রতিকার" else if (isHi) "संयुक्त भविष्य एवं अचूक उपाय" else "SHARED DESTINY & REMEDIES/UPAYAS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NaturalOchrePrimary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val textToDisplay = res.jointDetailedAnalysis ?: (if (isBn) "যৌথ ভাগ্য বিশ্লেষণ পাওয়া যায়নি।" else "Detailed joint destiny is not available.")
                        RenderFormattedBulletPoints(textToDisplay)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Reset or Back Button
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = NaturalOchrePrimary, contentColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp).padding(end = 6.dp))
            Text(
                text = if (isBn) "নতুন গণনা করুন" else if (isHi) "नया मिलान जांचें" else "Evaluate Another Match",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
    }
}

@Composable
fun RenderFormattedBulletPoints(text: String) {
    Column {
        text.split("\n").forEach { line ->
            if (line.trim().startsWith("*") || line.trim().startsWith("-")) {
                val content = line.trim().substring(1).trim()
                val labelColor = NaturalOchrePrimary
                
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✨", fontSize = 11.sp, color = NaturalSaffronAccent, modifier = Modifier.padding(top = 2.dp))
                    
                    if (content.contains("**")) {
                        val parts = content.split("**")
                        if (parts.size >= 3) {
                            val boldPart = parts[1]
                            val restPart = parts.subList(2, parts.size).joinToString("**")
                            Text(
                                text = buildAnnotatedString {
                                    pushStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = labelColor))
                                    append(boldPart)
                                    pop()
                                    append(restPart)
                                },
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = NaturalDeepBrownPoint
                            )
                        } else {
                            Text(
                                text = content.replace("**", ""),
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = NaturalDeepBrownPoint
                            )
                        }
                    } else {
                        Text(
                            text = content,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = NaturalDeepBrownPoint
                        )
                    }
                }
            } else if (line.trim().isNotBlank()) {
                val cleanLine = line.trim()
                val isHeader = cleanLine.startsWith("###") || cleanLine.endsWith(":") || cleanLine.uppercase().startsWith("FOR ")
                Text(
                    text = cleanLine.replace("###", "").trim(),
                    fontSize = if (isHeader) 13.sp else 12.sp,
                    fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHeader) NaturalOchrePrimary else NaturalDeepBrownPoint,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }
    }
}�ांगलिक स्थिति संतुलित है)।"
                                else "ध्यान दें (केवल एक साथी के पास मांगलिक स्थिति है। मंगलवार का व्रत फलदायी होगा)।"
                            } else res.isManglikCompatible,
                            fontSize = 11.sp,
                            color = NaturalDeepBrownPoint.copy(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Advisory text
                Text(
                    text = if (isBn) "মহাজাগতিক পরমার্শ ও প্রতিকার" else if (isHi) "दिव्य सलाह एवं उपाय" else "CELESTIAL ADVISORY & REMEDIES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalOchrePrimary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBn) {
                        res.recommendation
                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                     "অত্যন্ত শুভ মেলবন্ধন! মানসিক, আবেগালুত এবং শারীরিক শক্তির চমৎকার ভারসাম্য রয়েছে। প্রথাগত সম্মতি অত্যন্ত অনুকূল।")
                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                     "সন্তোষজনক সামঞ্জস্য। মজবুত গতিশীলতা। সামান্য গ্রহীয় উপাদান প্রশমন (গ্রহ মৈত্রী / যোনি প্রতিকার) চ্যালেঞ্জগুলি প্রতিহত করবে।")
                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                     "সতর্কতা জরুরি (কম কুণ্ডলী মিলন স্কোর)। সম্ভাব্য মানসিক মতভেদ বা স্বাস্থ্যের অমিল। গণেশ বন্দনা ও অষ্টকূট মিলন প্রতিকারগুলি অত্যন্ত ফলপ্রসূ হতে পারে।")
                    } else if (isHi) {
                        res.recommendation
                            .replace("Highly Auspicious Match! Excellent alignment of psychological, emotional and physical energies. Traditional approval is highly favorable.", 
                                     "अत्यंत शुभ संरेखण! दोनों के बीच मनोवैज्ञानिक, भावनात्मक और शारीरिक ऊर्जा का उत्कृष्ट समन्वय है। पारंपरिक अनुकूलता अत्यंत फलदायी है।")
                            .replace("Satisfactory Match. Solid dynamic. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges.", 
                                     "संतोषजनक मिलान। सुदृढ़ आधार। कुछ छोटे ग्रह शांति उपाय (विशेषकर ग्रह मैत्री या योनि दोष शांति) करने से सभी चुनौतियाँ समाप्त होंगी।")
                            .replace("Caution Advised (Low Milan score). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended.", 
                                     "सावधानी अपेक्षित (कम मिलान कुंडली स्कोर)। कुछ भावनात्मक मतभेद या स्वास्थ्य संबंधी चिंताएँ हो सकती हैं। भगवान गणेश की आराधना व अष्टकूट दोष शांति उपाय अत्यंत आवश्यक हैं।")
                    } else res.recommendation,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = NaturalDeepBrownPoint,
                    modifier = Modifier
                        .background(NaturalPillGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Breakdown of all 8 classic Kootas
                Text(
                    text = if (isBn) "৮-গুণ মিলন স্কোর বিবরণ" else if (isHi) "8-गुण अष्टकूट मिलान स्कोर" else "8-FOLD ASHTAKOOT SCORE BREAKDOWN",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalOchrePrimary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val kootas = listOf(
                    Triple(if (isBn) "বর্ণ (মানসিক শক্তি)" else if (isHi) "वर्ण (मानसिक)" else "Varna (Mental)", res.scoreVarna, 1),
                    Triple(if (isBn) "বশ্য (আকর্ষণ ও প্রভাব)" else if (isHi) "वश्य (पारस्परिक प्रभाव)" else "Vashya (Influence)", res.scoreVashya, 2),
                    Triple(if (isBn) "তারা (ভাগ্য ও সম্পর্কীয়)" else if (isHi) "तारा (भाग्य)" else "Tara (Destiny)", res.scoreTara, 3),
                    Triple(if (isBn) "যোনি (মানসিক নৈকট্য)" else if (isHi) "योनि (सच्चा प्रेम)" else "Yoni (Intimacy)", res.scoreYoni, 4),
                    Triple(if (isBn) "গ্রহ মৈত্রী (বন্ধুত্ব)" else if (isHi) "ग्रह मैत्री (मैत्री)" else "Graha Maitri (Friendship)", res.scoreMaitri, 5),
                    Triple(if (isBn) "গণ (স্বভাব ও আচরণ)" else if (isHi) "गण (स्वभाव)" else "Gana (Temperament)", res.scoreGana, 6),
                    Triple(if (isBn) "ভকূট (আবেগীয় বন্ধন)" else if (isHi) "भकूट (भावनात्मक संबंध)" else "Bhakoot (Emotional Bond)", res.scoreBhakoot, 7),
                    Triple(if (isBn) "নাড়ী (শারীরবৃত্তীয় মিলন)" else if (isHi) "नाड़ी (शारीरिक)" else "Nadi (Physiology)", res.scoreNadi, 8)
                )

                kootas.forEach { (title, earned, maxPoints) ->
                    val earnedStr = if (earned % 1.0 == 0.0) earned.toInt().toString() else earned.toString()
                    val isMax = earned == maxPoints.toDouble()
                    val isZero = earned == 0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.5.sp,
                            color = NaturalDeepBrownPoint
                        )
                        Text(
                            text = "$earnedStr / $maxPoints pts",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (isMax) ShubhGreen else if (isZero) VermillionRed else NaturalOchrePrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(NaturalBorderSand.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

private fun getTranslatedLifePathInfo(num: Int, lang: String): String {
    val isBn = lang == "bn"
    val isHi = lang == "hi"
    return when (num) {
        1 -> if (isBn) "The Pioneer (Vibration 1)\n\n* **গ্রহ অধিপতি:** সূর্য। আপনাকে প্রচুর সাহস, দৃঢ় ইচ্ছাক্ষমতা, বুদ্ধিমত্তা এবং প্রাকৃতিক নেতৃত্ব গুণ প্রদান করে। নির্বাহী পদ, ব্যবসা বা স্বাধীন স্টার্টআপের জন্য অত্যন্ত শুভ। দৈনিক সকালে উদীয়মান সূর্যকে জল নিবেদন করুন ও শক্তি বৃদ্ধির জন্য সূর্য গায়ত্রী মন্ত্র জপ করুন।"
             else if (isHi) "The Pioneer (Vibration 1)\n\n* **ग्रह स्वामी:** सूर्य। आपको प्रचुर साहस, दृढ़ इच्छाशक्ति और अद्भुत नेतृत्व क्षमता प्रदान करता है। कार्यकारी पदों, व्यवसाय या स्वतंत्र स्टार्टअप के लिए अत्यंत शुभ। प्रतिदिन प्रातःकाल सूर्यदेव को अर्घ्य दें और सूर्य गायत्री मंत्र का जाप करें।"
             else ""
        2 -> if (isBn) "The Peacekeeper (Vibration 2)\n\n* **গ্রহ অধিপতি:** চন্দ্র। আপনাকে গভীর সহানুভূতি, শান্ত স্বভাব এবং চমৎকার সংযোগ গড়ে তোলার ক্ষমতা প্রদান করে। কাউন্সেলিং, সৃজনশীল শিল্প ও মানবসম্পদ বিভাগে কাজের জন্য চমৎকার। সোমবারে শিব পূজা করুন এবং রূপার পাত্রে জল পান করুন।"
             else if (isHi) "The Peacekeeper (Vibration 2)\n\n* **ग्रह स्वामी:** चन्द्र। आपको गहरी सहानुभूति, शांत स्वभाव और उत्कृष्ट संबंध बनाने की क्षमता प्रदान करता है। परामर्श, रचनात्मक कला और जनसंपर्क के लिए उत्कृष्ट। सोमवार को शिव उपासना करें और चांदी के पात्र में जल ग्रहण करें।"
             else ""
        3 -> if (isBn) "The Creative Voice (Vibration 3)\n\n* **গ্রহ অধিপতি:** বৃহস্পতি (গুরু)। আপনাকে উচ্চ জ্ঞান, শিক্ষকতা কলার দক্ষতা এবং সৃজনশীল আত্মপ্রকাশের ক্ষমতা দেয়। শিক্ষা, লেখক, মিডিয়া ও পরামর্শদাতা হিসেবে দারুণ সফল হতে পারেন। বৃহস্পতিবার গুরুজনদের সেবা করুন ও হলুদ ফল দান করুন।"
             else if (isHi) "The Creative Voice (Vibration 3)\n\n* **ग्रह स्वामी:** बृहस्पति (गुरु)। आपको उच्च ज्ञान, शिक्षण कला और रचनात्मक अभिव्यक्ति की क्षमता देता है। शिक्षा, संलेखन, मीडिया और सलाहकार के रूप में अत्यधिक सफल। गुरुवार को बड़ों का आशीर्वाद लें और पीली वस्तुओं का दान करें।"
             else ""
        4 -> if (isBn) "The Foundation Builder (Vibration 4)\n\n* **গ্রহ অধিপতি:** রাহু। আপনাকে অসাধারণ বিশ্লেষণাত্মক ক্ষমতা, নিয়মানুবর্তিতা এবং প্রযুক্তিগত দক্ষতা প্রদান করে। সফটওয়্যার প্রোগ্রামিং, জটিল ইঞ্জিনিয়ারিং ও ফিনান্সিয়াল প্ল্যানিং এর জন্য উপযোগী। শনিবার পাখিদের খাওয়ান ও ঘরের আবর্জনা সরিয়ে রাখুন।"
             else if (isHi) "The Foundation Builder (Vibration 4)\n\n* **ग्रह स्वामी:** राहु। आपको अद्भुत विश्लेषणात्मक क्षमता, तकनीकी कौशल और व्यवस्था निर्माण की शक्ति देता है। सॉफ्टवेयर कोडिंग, जटिल इंजीनियरिंग और योजना निर्माण के लिए उत्तम। शनिवार को पक्षियों को दाना डालें और घर में कबाड़ न रखें।"
             else ""
        5 -> if (isBn) "The Agent of Change (Vibration 5)\n\n* **গ্রহ অধিপতি:** বুধ। আপনাকে অতি-তীক্ষ্ণ বুদ্ধি, দ্রুত ভাব আদান-প্রদান এবং ব্যবসায়ের চাতুর্য দেয়। ডিজিটাল মার্কেটিং, জার্নালিজম ও শেয়ার বাজারের কাজে দারুণ সফল। বুধবারে গরুকে সবুজ ঘাস খাওয়ান ও গণেশের পূজা করুন।"
             else if (isHi) "The Agent of Change (Vibration 5)\n\n* **ग्रह स्वामी:** बुध। आपको तीक्ष्ण बुद्धि, त्वरित संवाद और व्यापारिक सूझबूझ देता है। डिजिटल विपणन, पत्रकारिता और शेयर बाजार के काम में शानदार सफलता। बुधवार को गाय को हरा चारा खिलाएं और गणेश आराधना करें।"
             else ""
        6 -> if (isBn) "The Nurturing Guardian (Vibration 6)\n\n* **গ্রহ অধিপতি:** শুক্র। আপনাকে মার্জিত নান্দনিকতা, পারিবারিক দায়িত্ববোধ ও শৈল্পিক দৃষ্টি প্রদান করে। আর্কিটেকচার, ফ্যাশন-ডিজাইন ও আর্ট ওয়ার্কের জন্য অসাধারণ। শুক্রবারে খাঁটি কেলাস বা ক্রিস্টাল ব্যবহার করুন এবং সাদা পোশাক পরিধান করতে পারেন।"
             else if (isHi) "The Nurturing Guardian (Vibration 6)\n\n* **ग्रह स्वामी:** शुक्र। आपको सुरुचिपूर्ण सौंदर्यशास्त्र, पारिवारिक जिम्मेदारी और कलात्मक दृष्टि देता है। वास्तुकला, फैशन डिजाइन और सौंदर्य संबंधी व्यवसायों के लिए उत्तम। शुक्रवार को सफेद वस्त्र पहनें और मां लक्ष्मी की आराधना करें।"
             else ""
        7 -> if (isBn) "The Mystical Seeker (Vibration 7)\n\n* **গ্রহ অধিপতি:** কেতু। আপনাকে চমৎকার আধ্যাত্মিক অনুসন্ধানী মানসিকতা, গভীর গবেষণার ক্ষমতা এবং তীব্র বৈরাগ্য দেয়। বৈজ্ঞানিক গবেষণা, সফটওয়্যার ডিবাগিং ও সাইবার সিকিউরিটি কাজে অত্যন্ত সফল। শান্ত থাকুন এবং অভাবীদের দান করুন।"
             else if (isHi) "The Mystical Seeker (Vibration 7)\n\n* **ग्रह स्वामी:** केतु। आपको उत्कृष्ट आध्यात्मिक खोजी मानसिकता, गहन अनुसंधान क्षमता और तीक्ष्ण वैराग्य प्रदान करता है। अनुसंधान, सॉफ्टवेयर डिबगिंग और साइबर सुरक्षा के कार्यों में अत्यधिक सफल। एकांत ध्यान और परोपकार करें।"
             else ""
        8 -> if (isBn) "The Material Authority (Vibration 8)\n\n* **গ্রহ অধিপতি:** শনি। আপনাকে অসীম ধৈর্য, কঠোর পরিশ্রম এবং নেতৃত্ব দেওয়ার ক্ষমতা প্রদান করে। ভারী শিল্প পরিচালনা, রিয়েল এস্টেট ও আইনি পরিকাঠামোয় চরম সফল। সর্বদা দরিদ্র মানুষের সাহায্য করুন ও শনি মন্দিরে সর্ষের তেলের প্রদীপ জ্বালান।"
             else if (isHi) "The Material Authority (Vibration 8)\n\n* **ग्रह स्वामी:** शनि। आपको असीम धैर्य, कठिन परिश्रम और संरचनात्मक नेतृत्व की क्षमता देता है। भारी उद्योग, रियल एस्टेट और कानूनी व्यवस्था के कार्यों में अत्यधिक सफल। गरीबों की सहायता करें और शनिवार शाम पीपल के नीचे सरसों के तेल का दीपक जलाएं।"
             else ""
        9 -> if (isBn) "The Divine Philanthropist (Vibration 9)\n\n* **গ্রহ অধিপতি:** মঙ্গল। আপনাকে প্রচুর জীবনী শক্তি, সাহস ও সহানুভূতি প্রদান করে। চিকিৎসা, সুরক্ষা বাহিনী ও ক্রীড়া ক্ষেত্রে দারুণ সফল। মঙ্গলবারে হনুমান চালিসা পাঠ করুন ও মিষ্টি দান করুন।"
             else if (isHi) "The Divine Philanthropist (Vibration 9)\n\n* **ग्रह स्वामी:** मंगल। आपको प्रचुर ऊर्जा, साहस और गहरी करुणा की शक्ति प्रदान करता है। चिकित्सा, सुरक्षा बलों और खेलकूद में उत्कृष्ट सफलता। मंगलवार को हनुमान चालीसा का पाठ करें और परोपकारीय कार्य करें।"
             else ""
        11 -> if (isBn) "The Master Illuminator (Vibration 11)\n\n* **মাস্টার নাম্বার ১১:** আপনাকে অনুকরণীয় অন্তর্দৃষ্টি, উচ্চ আধ্যাত্মিক ক্ষমতা ও নিরাময় শক্তি প্রদান করে। আধ্যাত্মিক গুরু, থেরাপিস্ট, অনুপ্রেরণীয় লেখক বা শিল্পীর কাজে দারুণ সফল। গভীর ধ্যান করুন এবং সর্বদা সততা বজায় রাখুন।"
             else if (isHi) "The Master Illuminator (Vibration 11)\n\n* **मास्टर नंबर 11:** आपको असाधारण अंतर्दृष्टि, उच्च आध्यात्मिक शक्ति और उपचार की क्षमता मिलती है। आध्यात्मिक मार्गदर्शक, परामर्शदाता या प्रेरणादायक लेखक के रूप में सफल। ध्यान करें और नैतिक पारदर्शिता बनाए रखें।"
             else ""
        22 -> if (isBn) "The Master Architect (Vibration 22)\n\n* **মাস্টার নাম্বার ২২ (মাস্টার আর্কিটেক্ট):* আপনাকে বৈশ্বিক পরিকল্পনা বাস্তবায়ন ও বৃহৎ পরিকাঠামো নির্মাণে সাহায্য করে। আপনি রিয়েল এস্টেট সাম্রাজ্য বা আন্তর্জাতিক উন্নয়ন প্রকল্পে দারুণ সফল। নিয়মিত সমাজকল্যাণমূলক কাজে নিজেকে নিযুক্ত রাখুন।"
             else if (isHi) "The Master Architect (Vibration 22)\n\n* **मास्टर नंबर 22 (मास्टर आर्किटेक्ट):** आपको वैश्विक स्तर पर व्यावहारिक निर्माण करने की शक्ति देता है। बड़े उद्योगों, वैश्विक विकास परियोजनाओं में अत्यधिक सफल। समाज कल्याण के कार्यों में अपना सहयोग प्रदान करें।"
             else ""
        else -> ""
    }
}

private fun getTranslatedDestinyInfo(num: Int, lang: String): String {
    val isBn = lang == "bn"
    val isHi = lang == "hi"
    return when (num) {
        1 -> if (isBn) "দীক্ষার মুকুট: আপনার ভাগ্য স্বাধীন পদচিহ্ন স্থাপন, উচ্চ দায়িত্বশীল ভূমিকা গ্রহণ এবং অগ্রগামী কাঠামোগত ব্যবস্থা তৈরির দিকে পরিচালিত করে।"
             else if (isHi) "दीक्षा का मुकुट: आपका भाग्य स्वतंत्र पदचिह्न स्थापित करने, उच्च जिम्मेदारी वाली भूमिकाओं में कदम रखने और अग्रणी प्रणालियों के निर्माण की ओर अग्रसर है।"
             else ""
        2 -> if (isBn) "শান্তির সেতু: আপনার ভাগ্যের শক্তি ঐকমত্য গড়ে তোলার সেতু, অংশীদারিত্ব চাষ করা, বিভাজন মধ্যস্থতা করা এবং অসামান্য গবেষণার বিবরণ বিকাশের চারপাশে কেন্দ্র করে।"
             else if (isHi) "शांति का पुल: आपकी भाग्य ऊर्जा आम सहमति के पुल बनाने, साझेदारी विकसित करने, विभाजन को समाप्त करने और उत्कृष्ट अनुसंधानों के विकास के इर्द-गइर्द केंद्रित है।"
             else ""
        3 -> if (isBn) "সৃজনশীল বিস্তারক: আপনার ভাগ্যের স্পন্দন সরাসরি যোগাযোগের মাধ্যমে প্রবাহিত হয়, শ্রোতাদের অনুপ্রাণিত করা, জ্ঞান প্রকাশ করা এবং আনন্দময় একাডেমিক আলো প্রসারিত করা।"
             else if (isHi) "रचनात्मक विस्तारक: आपके भाग्य का स्पंदन सीधे संवाद, दर्शकों को प्रेरित करने, ज्ञान प्रकाशित करने और आनंदमय अकादमिक प्रकाश के विस्तार के माध्यम से प्रवाहित होता है।"
             else ""
        4 -> if (isBn) "মাস্টার গঠনকারী: আপনার ভাগ্যের পথ দৃঢ় ভিত্তি তৈরি করা, প্রযুক্তিগত কাঠামো বাস্তবায়ন করা, শীর্ষ নির্ভরযোগ্যতা বজায় রাখা এবং দক্ষতা মডেল করতে অনুরোধ করে।"
             else if (isHi) "मास्टर संरचनाकार: आपका भाग्य मार्ग ठोस आधार बनाने, तकनीकी प्रणालियों को लागू करने, शीर्ष विश्वसनीयता बनाए रखने और दक्षता का प्रदर्शन करने पर केंद्रित है।"
             else ""
        5 -> if (isBn) "স্বাধীনতার দূত: আপনার ভাগ্য গতিশীলতায় বিকশিত হয়, বৈচিত্র্যময় জীবনধারা অন্বেষণ করতে সাহায্য করে এবং নতুন বাণিজ্যিক রূপান্তরের পথ দেখায়।"
             else if (isHi) "स्वतंत्रता का दूत: आपका भाग्य गतिशीलता में विकसित होता है, विविध जीवन शैली का पता लगाता है, और नवीन वाणिज्यिक परिवर्तनों का प्रतिनिधित्व करता है।"
             else ""
        6 -> if (isBn) "গৃহের অভিভাবক: আপনার ভাগ্য পারিবারিক সেবা, সমাজকে নির্দেশনা দেওয়া, সৌন্দর্যের সীমানা বৃদ্ধি এবং স্থানীয় সম্পর্ক নিরাময়ের চারপাশে আবর্তিত হয়।"
             else if (isHi) "गृह रक्षक: आपका भाग्य पारिवारिक सेवा, समाज को सलाह देने, सुंदरता बढ़ाने और आपसी संबंधों को मधुर बनाने के इर्द-गिर्द घूमता है।"
             else ""
        7 -> if (isBn) "পবিত্র সন্ধানকারী: আপনার ভাগ্য আপনাকে আধ্যাত্মিক গভীরতা অনুসন্ধানের জন্য অন্তর্মুখী হতে পরিচালিত করে, ধ্যান ও উন্নত প্রযুক্তির বিষয় সমাধান করতে শেখায়।"
             else if (isHi) "पवित्र साधक: आपका भाग्य आपको आध्यात्मिक गहराइयों की खोज करने, उन्नत तकनीकों की जांच करने, रहस्यों को सुलझाने और शांत ध्यान अपनाने के लिए प्रेरित करता है।"
             else ""
        8 -> if (isBn) "সার্বভৌম নিবাহী: আপনার ভাগ্য বস্তুগত কর্তৃত্ব, কর্পোরেট একত্রীকরণ, প্রধান আর্থিক বিষয় পরিচালনা এবং গভীর পার্থিব কর্মের সাথে চরম সততার ভারসাম্য বজায় রাখার ইঙ্গিত দেয়।"
             else if (isHi) "शासक निष्पादक: आपका भाग्य भौतिक अधिकार, कॉर्पोरेट एकीकरण, प्रमुख वित्त को संभालने और गहरी ईमानदारी के साथ सांसारिक कर्म को संतुलित करने की ओर इशारा करता है।"
             else ""
        9 -> if (isBn) "সার্বজনীন চ্যাম্পিয়ন: আপনার ভাগ্যের স্পন্দন সক্রিয় সমাজকল্যাণ, বিশ্বজনীন মানবকল্যাণকে সমর্থন করা এবং প্রতিরক্ষামূলক-নিরাময়মূলক কাজ সম্পাদনে অনুপ্রাণিত করে।"
             else if (isHi) "वैश्विक रक्षक: आपके भाग्य का स्पंदन सक्रिय परोपकार, वैश्विक मानव कल्याण का समर्थन करने और रक्षात्मक-उपचारात्मक कार्यों को निष्पादित करने के लिए प्रेरित करता है।"
             else ""
        11 -> if (isBn) "স্বজ্ঞাত আলো: আপনার ভাগ্য একটি আধ্যাত্মিক আলোকস্তম্ভের মতো কাজ করে, যা মানুষকে স্বজ্ঞাত পথ নির্দেশ করে এবং গভীর মহাজাগতিক জ্ঞান ছড়িয়ে দেয়।"
              else if (isHi) "सच्चा मार्गदर्शक: आपका भाग्य एक आध्यात्मिक प्रकाश स्तंभ के रूप में कार्य करता है, जो लोगों को प्रेरणादायक मार्ग दिखाता है और गहरे ब्रह्मांडीय रहस्य फैलाता।"
              else ""
        22 -> if (isBn) "প্রধান নির্মাতা: আপনার ভাগ্য হল মাস্টার বিল্ডার, যা হাজার হাজার মানুষের সেবা এবং সমৃদ্ধি প্রদানকারী বাস্তবসম্মত বৈশ্বিক উদ্যোগ গড়ে তোলার জন্য ডিজাইন করা হয়েছে।"
              else if (isHi) "महान निर्माता: आपका भाग्य मास्टर बिल्डर का है, जिसे व्यावहारिक वैश्विक उद्यम बनाने के लिए डिज़ाइन किया गया है जो हजारों मानव जीवन की सेवा और विकास कर सके।"
              else ""
        else -> ""
    }
}

private fun getTranslatedSoulUrgeInfo(num: Int, lang: String): String {
    val isBn = lang == "bn"
    val isHi = lang == "hi"
    return when (num) {
        1 -> if (isBn) "আপনার হৃদয়ের অভ্যন্তরে আপনি সম্পূর্ণ সৃজনশীল স্বাধীনতা, এক অনন্য ব্যক্তিগত পরিচয় এবং স্বাধীনভাবে সিদ্ধান্ত বাস্তবায়নের রোমাঞ্চ কামনা করেন।"
             else if (isHi) "आपके दिल के कोने में, आप रचनात्मक स्वतंत्रता, अद्वितीय व्यक्तिगत पहचान और स्वतंत्र निर्णय के रोमांच की लालसा रखते हैं।"
             else ""
        2 -> if (isBn) "আপনার অন্তরাত্মা সুসংগত সংযোগ, উষ্ণ স্নেহ, আবেগগত গভীরতা এবং নির্মল সহযোগিতামূলক পরিবেশে সর্বাধিক শান্তি অনুভব করে।"
             else if (isHi) "आपकी अंतरात्मा को सबसे अधिक शांति सामंजस्यपूर्ण संबंधों, स्नेह, भावनात्मक गहराई और शांत सहयोगी परिवेश में मिलती है।"
             else ""
        3 -> if (isBn) "আপনার অন্তঃকরণ বিকশিত হয় যখন আপনি গান করেন, লেখেন, কথা বলেন বা সৃজনশীল রসাত্মক ভাব প্রকাশ করেন।"
             else if (isHi) "आपका मन गाने, लिखने, बात करने या रचनात्मक हास्य और प्रचुर बौद्धिक खोजों को व्यक्त करने में आनंदित होता है।"
             else ""
        4 -> if (isBn) "আপনার অবচেতন মন গভীর স্থিতিশীলতা, পূর্বাভাসযোগ্য রুটিন, কঠিন শারীরিক কাঠামো এবং পরিষ্কার, নির্ভরযোগ্য নিয়মের ওপর নির্ভর করতে ভালোবাসে।"
             else if (isHi) "आपकी अवचेतन इच्छाएं स्थिरता, पूर्वानुमेय दिनचर्या, ठोस संरचनाओं और स्वच्छ, विश्वसनीय व्यवस्था पर निर्भर करती हैं।"
             else ""
        5 -> if (isBn) "আপনার আত্মা গভীরভাবে পরিবর্তন, অজানা দেশে ভ্রমণ, দীপ্তিময় মনের মানুষের সাথে দেখা করা এবং কঠোর বিধিনিষেধ ছাড়াই জীবনযাপন করতে চায়।"
             else if (isHi) "आपकी आत्मा गहराई से बदलाव, अज्ञात देशों की यात्रा, मेधावी लोगों से मिलने और बिना किसी प्रतिबंध के जीने की लालसा रखती है।"
             else ""
        6 -> if (isBn) "পারিবারিক যত্ন নেওয়া, জীবজন্তুকে সাহায্য করা, বাড়ীকে সুন্দর রাখা এবং সন্তানদের সৎ পথে পরিচালিত করার মাঝে আপনার হৃদয় শান্তি খুঁজে পায়।"
             else if (isHi) "आपका हृदय स्वाभाविक रूप से जानवरों की देखभाल करने, परिवार की मदद करने, घर को सुंदर बनाने और बच्चों का मार्गदर्शन करने में संतोष पाता है।"
             else ""
        7 -> if (isBn) "আপনার অবচেতন মন সত্য অন্বেষণ, নীরব প্রকৃতি, মহাজাগতিক প্রশ্নের উত্তর এবং পরম আধ্যাত্মিক ধ্যান কামনা করে।"
             else if (isHi) "आपका अवचेतन सत्य, प्रकृति की शांति, जटिल ब्रह्मांडीय प्रश्नों के उत्तर और गहरी ध्यानमयी नीरवता की खोज करता है।"
             else ""
        8 -> if (isBn) "আপনার আত্মা কাঠামোগত অধিকার, জাগতিক ফলাফলের উপর নিয়ন্ত্রণ এবং নৈতিক সততার সাথে পার্থিব আর্থিক পরিস্থিতির ভারসাম্য রক্ষা করতে পছন্দ করে।"
             else if (isHi) "आपकी आत्मा संगठित अधिकार, भौतिक परिणामों पर नियंत्रण और पूर्ण ईमानदारी के साथ सांसारिक वित्त का संतुलन चाहती है।"
             else ""
        9 -> if (isBn) "আপনার অবচেতন ইচ্ছা হল মহান মানবিক অবদান এবং পরোপকারের মাধ্যমে মানুষের জীবনে এক সুন্দর ও স্নেহময় জগৎ রেখে যাওয়া।"
             else if (isHi) "आपकी हार्दिक इच्छा मानवीय योगदान और निस्वार्थ सेवा के माध्यम से दुनिया को एक बेहतर और अधिक प्रेमपूर्ण स्थान बनाने की है।"
             else ""
        else -> ""
    }
}

private fun getTranslatedPersonalityInfo(num: Int, lang: String): String {
    val isBn = lang == "bn"
    val isHi = lang == "hi"
    return when (num) {
        1 -> if (isBn) "প্রথম দেখায় লোকেরা আপনাকে অত্যন্ত আত্মনির্ভরশীল, আত্মবিশ্বাসী, স্পষ্টভাষী এবং আদেশদানকারী নেতৃত্বের অধিকারী হিসেবে মনে করে।"
             else if (isHi) "पहली मुलाकात में, लोग आपको आत्मनिर्भर, आत्मविश्वासी, सीधे बात करने वाले और कमांडिंग नेत्तृत्व वाले व्यक्ति के रूप में देखते हैं।"
             else ""
        2 -> if (isBn) "আপনার বাহ্যিক আভা প্রশান্তিদায়ক উষ্ণতা, কূটনৈতিক নম্রতা, ভদ্র আচরণ এবং অসাধারণ শোনার দক্ষতার কথা প্রকাশ করে।"
             else if (isHi) "आपका बाहरी आभा मंडल सुखदायक गर्माहट, राजनयिक सौम्यता, विनम्र व्यवहार और सुनने के असाधारण कौशल को दर्शाता है।"
             else ""
        3 -> if (isBn) "আপনি এক অত্যন্ত কমনীয়, বুদ্ধিমান, প্রফুল্ল এবং সৃজনশীল ব্যক্তিত্বকে প্রতিফলিত করেন যা সামাজিক মেলামেশাকে তাৎক্ষণিকভাবে আনন্দদায়ক করে তোলে।"
             else if (isHi) "आप एक आकर्षक, मजाकिया, हंसमुख और रचनात्मक व्यक्तित्व पेश करते हैं जो सामाजिक मेलजोल को तुरंत जीवंत कर देता है।"
             else ""
        4 -> if (isBn) "অন্যরা আপনাকে শান্ত, সুশৃঙ্খল, অত্যন্ত নির্ভরযোগ্য, বাস্তববাদী এবং পরিপক্ক বিচারবুদ্ধিসম্পন্ন বলে মনে করে।"
             else if (isHi) "अन्य लोग आपको तुरंत एक अनुशासित, शांत, अत्यधिक भरोसेमंद, व्यावहारिक और परिपक्व निर्णय लेने वाले व्यक्ति के रूप में देखते हैं।"
             else ""
        5 -> if (isBn) "আপনি প্রথম দেখায় অসাধারণ প্রাণবন্ত, ফ্যাশনেবল, দুঃসাহসী, যোগাযোগপ্রিয় এবং বুদ্ধিবৃত্তিকভাবে কৌতূহলী ইমপ্রেশন তৈরি করেন।"
             else if (isHi) "आप एक जीवंत, फैशनेबल, साहसी, संचारी और बौद्धिक रूप से जिज्ञासु होने का बाहरी प्रभाव डालते हैं।"
             else ""
        6 -> if (isBn) "আপনার বাহ্যিক উপস্থিতি মার্জিত শৈলী, মাতৃসুলভ/পিতৃসুলভ স্নেহপূর্ণ সুরক্ষা, শৈল্পিক রুচি এবং পরিপক্ক পরামর্শের কথা তুলে ধরে।"
             else if (isHi) "आपकी बाहरी उपस्थिति सुरुचिपूर्ण शैली, स्नेहपूर्ण सुरक्षा, कलात्मक स्वाद और परिपक्व परामर्श का अहसास कराती है।"
             else ""
        7 -> if (isBn) "লোকেরা আপনাকে অত্যন্ত সংরক্ষিত, বুদ্ধিজীবী, শান্ত, তীব্র রহস্যময় চোখের অধিকারী এবং নীরব আধ্যাত্মিকতার বহনকারী হিসেবে দেখে।"
             else if (isHi) "लोग आपको आरक्षित, बुद्धिमान, शांत, तीव्र रहस्यमयी आँखों वाले और शांत रहस्यवाद की आभा ले जाने वाले व्यक्ति के रूप में देखते हैं।"
             else ""
        8 -> if (isBn) "আপনি উচ্চ-প্রযুক্তিগত দক্ষতা, কর্পোরেট নির্বাহী ক্ষমতা, দৃঢ় শক্তি এবং সুশৃঙ্খল আর্থিক সাফল্যের পরিচয় তুলে ধরেন।"
             else if (isHi) "आप उच्च दक्षता, सुदृढ़ संगठनात्मक शक्ति और अनुशासित वित्तीय सफलता का व्यक्तित्व प्रदर्शित करते हैं।"
             else ""
        9 -> if (isBn) "আপনার আভা গতিশীল, উদার, শারীরিকভাবে প্রাণবন্ত, মহৎ এবং এক প্রাকৃতিক রক্ষকের উষ্ণ আধ্যাত্মিক আকর্ষণে ভরপুর।"
             else if (isHi) "आपकी आभा गतिशील, उदार, शारीरिक रूप से जीवंत, महान और एक रक्षक के गर्म आध्यात्मिक आकर्षण से भरी है।"
             else ""
        else -> ""
    }
}

@Composable
fun AstroNumerologySubTab(viewModel: AstrologyViewModel) {
    val num = viewModel.calculatedNumerology ?: return
    val lang = viewModel.currentLanguage
    val isHi = lang == "hi"
    val isBn = lang == "bn"

    val lpDesc = getTranslatedLifePathInfo(num.lifePath, lang).ifBlank { num.lifePathInterpretation }
    val destDesc = getTranslatedDestinyInfo(num.destiny, lang).ifBlank { num.destinyInterpretation }
    val soulDesc = getTranslatedSoulUrgeInfo(num.soulUrge, lang).ifBlank { num.soulUrgeInterpretation }
    val persDesc = getTranslatedPersonalityInfo(num.personality, lang).ifBlank { num.personalityInterpretation }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Quick Explanation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NaturalPillGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .border(1.dp, NaturalBorderSand, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = if (isBn) "আপনার সক্রিয় জন্ম প্রোফাইলের নাম এবং জন্ম তারিখের সংখ্যা থেকে গণনাকৃত বৈদিক সংখ্যাতত্ত্ব বিশ্লেষণ (পীথাগোরাস সূত্র সম্বন্ধীয়)।"
                       else if (isHi) "आपके सक्रिय जन्म विवरण के नाम और जन्म तिथि के अंकों से निकाली गई त्वरित वैदिक अंकज्योतिष (पायथागोरस सूत्र)।"
                       else "Vedic Numerology calculations derived instantly from your active birth profile name and date of birth digits (Pythagorean Formula).",
                fontSize = 11.5.sp,
                color = NaturalDeepBrownPoint,
                lineHeight = 16.sp
            )
        }

        // 1. Life Path Number Card
        NumerologyNumberItem(
            name = if (isBn) "জীবন পথ সংখ্যা (Mulank)" else if (isHi) "जीवन पथ संख्या (मूलांक)" else "Life Path Number (Mulank)",
            number = num.lifePath,
            description = lpDesc
        )

        // 2. Destiny Number Card
        NumerologyNumberItem(
            name = if (isBn) "ভাগ্য প্রকাশ সংখ্যা (Bhagyank)" else if (isHi) "भाग्यशाली संख्या (भाग्यांक)" else "Destiny Expression Number (Bhagyank)",
            number = num.destiny,
            description = destDesc
        )

        // 3. Soul Urge Number Card
        NumerologyNumberItem(
            name = if (isBn) "আত্মার বাসনা সংখ্যা (Atmakarak)" else if (isHi) "आत्मा की इच्छा संख्या (आत्मकारक मूलांक)" else "Soul Urge Number (Atmakarak Mulank)",
            number = num.soulUrge,
            description = soulDesc
        )

        // 4. Personality Number Card
        NumerologyNumberItem(
            name = if (isBn) "ব্যক্তিত্ব প্রকাশ সংখ্যা" else if (isHi) "व्यक्तित्व अभिव्यक्ति संख्या" else "Personality Expression Number",
            number = num.personality,
            description = persDesc
        )

        // 5. Gemstones & Rudrakshas Recommendations Card
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalBorderSand),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isBn) "শুভ রত্ন ও রুদ্রাক্ষের সুপারিশ" else if (isHi) "रत्न एवं रुद्राक्ष पारगमन सुझाव" else "Gemstone & Rudraksha Recommendations",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    color = NaturalOchrePrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = if (isBn) "আপনার জীবন পথের দুর্বল প্রভাব কাটানোর এবং আত্মিক শক্তি বৃদ্ধি করার জন্য প্রয়োজনীয় শুভ রত্ন ও রুদ্রাক্ষ।"
                           else if (isHi) "आपके जीवन पथ के कमजोर पहलुओं को संतुलित करने के लिए शुभ प्राकृतिक क्रिस्टल और पवित्र मनके।"
                           else "Auspicious natural crystals to balance weakening aspects of your Life Path, alongside sacred beads.",
                    fontSize = 11.sp,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val suggestions = when (num.lifePath) {
                    1 -> Triple(
                        if (isBn) "চুনি বা রুবি (Manik)" else if (isHi) "माणिक (Ruby)" else "Ruby (Manik)",
                        if (isBn) "১ মুখী রুদ্রাক্ষ" else if (isHi) "एक मुखी रुद्राक्ष" else "1 Mukhi (Benefits leadership)", 
                        if (isBn) "রবিবার তর্জনীতে সোনার আংটি" else if (isHi) "तर्जनी अंगुली में सोना / रविवार" else "Yellow Gold on Index Finger / Sundays"
                    )
                    2 -> Triple(
                        if (isBn) "মুক্তো (Moti)" else if (isHi) "मोती (Pearl)" else "Pearl (Moti)",
                        if (isBn) "২ মুখী রুদ্রাক্ষ" else if (isHi) "द्विमुखी रुद्राक्ष" else "2 Mukhi (Soothes emotional anxiety)", 
                        if (isBn) "সোমবার কনিষ্ঠায় রূপার আংটি" else if (isHi) "कनिष्ठ अंगुली में चांदी / सोमवार" else "Silver on Little Finger / Mondays"
                    )
                    3 -> Triple(
                        if (isBn) "পোখরাজ (Pukhraj)" else if (isHi) "पुखराज (Yellow Sapphire)" else "Yellow Sapphire (Pukhraj)",
                        if (isBn) "৫ মুখী রুদ্রাক্ষ" else if (isHi) "पंचमुखी रुद्राक्ष" else "5 Mukhi (Increases divine knowledge)", 
                        if (isBn) "বৃহস্পতিবার তর্জনীতে সোনার আংটি" else if (isHi) "तर्जनी अंगुली में सोना / गुरुवार" else "Yellow Gold on Index Finger / Thursdays"
                    )
                    4 -> Triple(
                        if (isBn) "গোমেদ (Gomed)" else if (isHi) "गोमेद (Hessonite)" else "Hessonite (Gomed)",
                        if (isBn) "৮ মুখী রুদ্রাক্ষ" else if (isHi) "अष्टमुखी रुद्राक्ष" else "8 Mukhi (Clears Rahu blockages)", 
                        if (isBn) "শনিবার মধ্যমায় রূপার আংটি" else if (isHi) "मध्यमा अंगुली में चांदी / शनिवार" else "Silver on Middle Finger / Saturdays"
                    )
                    5 -> Triple(
                        if (isBn) "পান্না (Panna)" else if (isHi) "पन्ना (Emerald)" else "Emerald (Panna)",
                        if (isBn) "৪ মুখী রুদ্রাক্ষ" else if (isHi) "चतुर्मुखी रुद्राक्ष" else "4 Mukhi (Boosts communication)", 
                        if (isBn) "বুধবার কনিষ্ঠায় সোনা বা রূপা" else if (isHi) "कनिष्ठ अंगुली में सोना-चांदी / बुधवार" else "Gold/Silver on Little Finger / Wednesdays"
                    )
                    6 -> Triple(
                        if (isBn) "হীরে বা ওপাল (Diamond / Opal)" else if (isHi) "हीरा या ओपल" else "Diamond / Opal",
                        if (isBn) "৬ মুখী রুদ্রাক্ষ" else if (isHi) "षष्ठमुखी रुद्राक्ष" else "6 Mukhi (Saves marital harmony)", 
                        if (isBn) "শুক্রবার অনামিকায় সাদা সোনার আংটি" else if (isHi) "अनामिका अंगुली में श्वेत स्वर्ण / शुक्रवार" else "White Gold on Ring Finger / Fridays"
                    )
                    7 -> Triple(
                        if (isBn) "লহসুনিয়া বা ক্যাটস আই (Cat's Eye)" else if (isHi) "लहसुनिया (Cat's Eye)" else "Cat's Eye (Lehsuniya)",
                        if (isBn) "৯ মুখী রুদ্রাক্ষ" else if (isHi) "नौ मुखी रुद्राक्ष" else "9 Mukhi (Washes Ketu klesha)", 
                        if (isBn) "বুধবার অনামিকায় রূপার আংটি" else if (isHi) "अनामिका अंगुली में चांदी / बुधवार" else "Silver on Ring Finger / Wednesdays"
                    )
                    8 -> Triple(
                        if (isBn) "নীলা (Neelam)" else if (isHi) "नीलम (Blue Sapphire)" else "Blue Sapphire (Neelam)",
                        if (isBn) "৭ মুখী রুদ্রাক্ষ" else if (isHi) "सप्तमुखी रुद्राक्ष" else "7 Mukhi (Brings stable discipline)", 
                        if (isBn) "শনিবার মধ্যমায় লোহা বা রূপা" else if (isHi) "मध्यमा अंगुली में पंचधातु-चांदी / शनिवार" else "Steel/Silver on Middle Finger / Saturdays"
                    )
                    else -> Triple(
                        if (isBn) "প্রবাল বা পলা (Moonga)" else if (isHi) "मूंगा (Red Coral)" else "Red Coral (Moonga)",
                        if (isBn) "৩ মুখী রুদ্রাক্ষ" else if (isHi) "त्रिमुखी रुद्राक्ष" else "3 Mukhi (Vigor and Mars protection)", 
                        if (isBn) "মঙ্গলবার অনামিকায় তামা বা সোনা" else if (isHi) "अनामिका अंगुली में तांबा-सोना / मंगलवार" else "Copper/Gold on Ring Finger / Tuesdays"
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = if (isBn) "প্রস্তাবিত রত্ন" else if (isHi) "अनुशंसित रत्न" else "RECOMMENDED GEMSTONE", fontSize = 10.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                        Text(text = suggestions.first, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NaturalOchrePrimary, modifier = Modifier.padding(top = 2.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = if (isBn) "রুদ্রাক্ষ প্রকার" else if (isHi) "रुद्राक्ष प्रकार" else "RUDRAKSHA TYPE", fontSize = 10.sp, color = NaturalDeepBrownPoint.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                        Text(text = suggestions.second, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NaturalOchrePrimary, modifier = Modifier.padding(top = 2.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isBn) "ধারণ বিধি ও ধাতব পরিবাহিতা" else if (isHi) "धारण करने की विधि एवं धातु संरेखण" else "Wearing Rituals & Metallic Alignment",
                    fontSize = 10.sp,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isBn) "গঙ্গাজল ও কাঁচা দুধে ধুয়ে সকালবেলা সূর্যোদয়ের সময়, ${suggestions.third}-এ খচিত করে ১০৮ বার বীজ মন্ত্র জপ করার পর ধারণ করুন।"
                           else if (isHi) "गंगाजल व कच्चे दूध से धोकर प्रातःकाल सूर्योदय के समय, ${suggestions.third} में जड़ित कर संबंधित बीज मंत्र का 108 बार जाप करके धारण करें।"
                           else "Wear your gem embedded on ${suggestions.third} during Sunrise after dipping in raw cow milk and pure Ganga water while chanting associated beeja mantras 108 times.",
                    fontSize = 12.sp,
                    color = NaturalDeepBrownPoint,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

private fun parseMarkdownToAnnotatedString(text: String, boldColor: Color): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("**")
        for (i in parts.indices) {
            val part = parts[i]
            if (i % 2 == 1) {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor))
                append(part)
                pop()
            } else {
                append(part)
            }
        }
    }
}

@Composable
fun NumerologyNumberItem(
    name: String,
    number: Int,
    description: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NaturalWhite),
        border = BorderStroke(1.dp, NaturalBorderSand),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(NaturalPillGold, CircleShape)
                    .border(2.dp, NaturalSaffronAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$number",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = NaturalOchrePrimary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalOchrePrimary
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                val lines = description.lines().map { it.trim() }.filter { it.isNotEmpty() }
                
                if (lines.size > 1 && !lines[0].startsWith("*")) {
                    // First line is a title or intro
                    Text(
                        text = lines[0],
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = NaturalOchrePrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    // Render other lines
                    lines.drop(1).forEach { line ->
                        if (line.startsWith("*")) {
                            val cleanLine = line.substring(1).trim()
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "✦",
                                    fontSize = 11.sp,
                                    color = NaturalOchrePrimary,
                                    modifier = Modifier.padding(end = 6.dp, top = 2.dp)
                                )
                                Text(
                                    text = parseMarkdownToAnnotatedString(cleanLine, NaturalOchrePrimary),
                                    fontSize = 12.sp,
                                    color = NaturalDeepBrownPoint.copy(alpha = 0.82f),
                                    lineHeight = 17.sp
                                )
                            }
                        } else {
                            Text(
                                text = parseMarkdownToAnnotatedString(line, NaturalOchrePrimary),
                                fontSize = 12.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.82f),
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    // Render normally
                    lines.forEach { line ->
                        if (line.startsWith("*")) {
                            val cleanLine = line.substring(1).trim()
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "✦",
                                    fontSize = 11.sp,
                                    color = NaturalOchrePrimary,
                                    modifier = Modifier.padding(end = 6.dp, top = 2.dp)
                                )
                                Text(
                                    text = parseMarkdownToAnnotatedString(cleanLine, NaturalOchrePrimary),
                                    fontSize = 12.sp,
                                    color = NaturalDeepBrownPoint.copy(alpha = 0.82f),
                                    lineHeight = 17.sp
                                )
                            }
                        } else {
                            Text(
                                text = parseMarkdownToAnnotatedString(line, NaturalOchrePrimary),
                                fontSize = 12.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.82f),
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AstroVimshottariSubTab(data: AstroData, viewModel: AstrologyViewModel) {
    val dobYear = viewModel.selectedProfile?.dateOfBirth?.split("-")?.firstOrNull()?.toIntOrNull() ?: 1994
    val startLord = data.nakshatraLord.lowercase()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NaturalPillGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .border(1.dp, NaturalBorderSand, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "Vedic Life Phases (120 years span) calculated from your birth Nakshatra Lord: ${data.nakshatraLord}. Active planetary phases heavily govern your temporary state.",
                fontSize = 11.5.sp,
                color = NaturalDeepBrownPoint,
                lineHeight = 16.sp
            )
        }

        // Ordered Vimshottari planets and years
        val dashaPlanets = listOf(
            "Ketu" to 7, "Venus" to 20, "Sun" to 6, "Moon" to 10,
            "Mars" to 7, "Rahu" to 18, "Jupiter" to 16, "Saturn" to 19, "Mercury" to 17
        )

        // Find index of start Lord
        val startIndex = dashaPlanets.indexOfFirst { it.first.lowercase().contains(startLord) || startLord.contains(it.first.lowercase()) }.let {
            if (it == -1) 3 else it // Moon fallback
        }

        var runningYear = dobYear

        for (i in 0 until 9) {
            val idx = (startIndex + i) % 9
            val planetName = dashaPlanets[idx].first
            val duration = dashaPlanets[idx].second
            val startDasha = runningYear
            val endDasha = runningYear + duration
            runningYear = endDasha

            val currentYear = 2026
            val isActive = currentYear in startDasha until endDasha

            var isExpanded by remember { mutableStateOf(isActive) }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) NaturalPillGold.copy(alpha = 0.85f) else NaturalWhite
                ),
                border = BorderStroke(1.5.dp, if (isActive) NaturalSaffronAccent else NaturalBorderSand),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(if (isActive) NaturalSaffronAccent else NaturalBorderSand, CircleShape)
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1.5f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$planetName Phase",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NaturalOchrePrimary
                                )
                                if (isActive) {
                                    Text(
                                        text = "ACTIVE",
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(start = 6.dp)
                                            .background(NaturalSaffronAccent, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Duration: $duration yrs | Click to toggle details",
                                fontSize = 11.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$startDasha - $endDasha",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NaturalDeepBrownPoint
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Toggle Details",
                                tint = NaturalOchrePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NaturalBorderSand.copy(alpha = 0.5f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val impacts = getPlanetPhaseImpacts(planetName)
                        impacts.forEach { (category, emoji, description) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(emoji, fontSize = 13.sp)
                                    Text(
                                        text = category,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = NaturalOchrePrimary
                                    )
                                }
                                Text(
                                    text = description,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = NaturalDeepBrownPoint,
                                    modifier = Modifier.padding(start = 22.dp, top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getPlanetPhaseImpacts(planet: String): List<Triple<String, String, String>> {
    return when (planet) {
        "Ketu" -> listOf(
            Triple("Health Impact", "⚕️", "Heightened nervous tension and Vata (wind) system instability, with predisposition to unpredictable neural hypersensitives, skin dry patches, chronic sensory fatigue, and restless sleep cycles accompanied by intense, highly psychic dreams. You are advised to strictly avoid cold, raw foods and high-caffeine beverages; instead, consume warm Satvik soups, practice daily herbal warm sesame oil feet massages before sleeping, and create a calm, electronics-free environment to ground your bio-energetic fields."),
            Triple("Career Impact", "💼", "An exceptional phase for solitary specialized tasks, deep scientific coding, database cryptography, investigative writing, or researching Vedic and esoteric sciences. The spiritual influence of Ketu provides a laser-focused scholarly eye to detect hidden errors that others miss, making you highly efficient in complex debugging or structural audits. However, avoid launching massive public collaborative campaigns or speculative business mergers during this time, of which corporate communication could be chaotic."),
            Triple("Money & Wealth", "💰", "Unresolved karmic transitions and highly unpredictable financial trends. This period discourages rapid, speculative short-term investments, day trading, or informal lending to relatives without legally binding written contracts. Instead, seek sudden passive wealth windfalls from legacy research, ancestral properties, or royalty contracts. Build a robust, highly liquid cash contingency buffer to confidently navigate temporary payment delays."),
            Triple("Marriage & Home Life", "💖", "Spiritual and physical inclinations toward introversion, quiet detachment, or seeking deep individual space. This can occasionally be misconstrued by siblings, your spouse, or parental elders as unexpected emotional distance. Actively schedule conscious, warm, and highly transparent family discussions to share your inner experiences, cultivate mutual emotional trust, and gracefully maintain harmonious domestic bonds."),
            Triple("Vedic Remedies", "✨", "To harmoniously navigate and channel Ketu's intense cosmic waves, chant the sacred Ganesha Atharvashirsha 11 times every Wednesday morning, offer fresh seeds or bread rolls to local street dogs, keep a piece of natural silver foil or coin in your primary storage chest, and donate thick gray woolen blankets to distressed laborers near temples.")
        )
        "Venus" -> listOf(
            Triple("Health Impact", "⚕️", "Generally robust physical immunity, attractive skin radiance, high physical vitality, and general sensory refinement. Be mindful of kidney hydration profiles, throat/vocal cord sensitivities from active social speaking, or sugar-level fluctuations if you overindulge in rich festive foods. Maintain a high-hydration diet filled with organic berries, drink fresh coconut water daily, and enjoy serene evening walks in botanical gardens to keep your energetic body balanced."),
            Triple("Career Impact", "💼", "A remarkably golden era of immense creative growth, professional expansion, and breakthroughs in designing, fashion retail, architectural aesthetics, luxury imports, visual entertainment, and premium consulting. Relationships with female colleagues, managers, or stakeholders act as major catalysts for your career progression. Seek projects where you can express luxury, artistic curation, grand styling, or premium hospitality."),
            Triple("Money & Wealth", "💰", "Blessed with peak material abundance, liquid prosperity, and multiple parallel active and passive streams of wealth compilation. Uniquely favorable for acquiring physical assets, precious metals, gold, high-value decorative art, or premium vehicle properties. It is highly auspicious to invest in creative business ideas and artistic side-ventures, but ensure you avoid impulsive and overly extravagant retail purchases."),
            Triple("Marriage & Home Life", "💖", "An exceptionally harmonious and romantic phase filled with domestic bliss, exquisite mutual understanding, supportive family unions, and peaceful reunions. Highly auspicious for cosmetic home renovations, purchasing elegant furniture, or organizing warm, memorable family celebrations. Your affectionate, caring presence acts as a powerful healing force for disputes among family members."),
            Triple("Vedic Remedies", "✨", "To fully receive and elevate Venus's magnificent protective blessings, scent your workspace with natural jasmine or sandalwood essential oils, wear clean white linen or pure silk clothing on Fridays, chant 'Om Shum Shukraya Namah' 108 times at dawn, and donate milk sweets, curd, or rice to underprivileged young children.")
        )
        "Sun" -> listOf(
            Triple("Health Impact", "⚕️", "Characterized by high physical vitality, robust metabolic fire (Pitta), and solid skeletal bone strength. Be mindful of temporary eye strain from long screen exposure, minor biological heat imbalances, or spinal vertebrae stiffening during sedentary working hours. Prioritize structural spinal posture checks, keep yourself well-shaded during summer heat waves, and cultivate deep relaxation breathing routines to keep your cardiovascular system perfectly synchronized."),
            Triple("Career Impact", "💼", "A highly powerful push toward leadership roles, government-related contracting, executive promotions, independent business startups, or prestigious administrative authority. Your logical foresight, strategic clarity, and command of tasks will be highly respected by both peers and superiors. This is an optimal period to present ambitious ideas, speak on public forums, or direct major corporate teams."),
            Triple("Money & Wealth", "💰", "A guaranteed, highly steady flow of secure wealth and professional compensation. Highly favorable for receiving gains from government ministries, tax returns, pattu-shares, or paternal inheritance properties. Secure your capital resources by prioritizing long-term investments in government-backed bonds, sovereign gold schemes, or reliable blue-chip assets rather than volatile speculative stocks."),
            Triple("Marriage & Home Life", "💖", "A dynamic period that requires you to actively guard against ego-driven speech, parental demanding stance, or domestic impatience. Ensure that familial issues or partner requests are handled with quiet, soft, and highly encouraging conversational tones. Generously value the life experience of parental or father figures in the household, and invest quality time in mentoring children."),
            Triple("Vedic Remedies", "✨", "To channel and stabilize the Sun's powerful solar energy, offer fresh pure water to the rising morning Sun using a copper vessel during sunrise, stand facing East for at least 5 minutes daily, chant the sacred Surya Gayatri Mantra 21 times, and feed fresh rotis wheat bread to roaming cows.")
        )
        "Moon" -> listOf(
            Triple("Health Impact", "⚕️", "Predisposition to minor respiratory congestion, fluid retention changes, and psychological sensitivities that correlate with lunar cycles. You are advised to enjoy warm, nourishing liquids, practice daily grounding yogic breathing, and take barefoot morning walks on green grass to calm your active thoughts. Ensure you maintain a regular bedtime routine and avoid taking ice-cold water late at night."),
            Triple("Career Impact", "💼", "Exceptional success and breakthroughs in public relations, child welfare, public educational frameworks, travel journalism, marine trade, dairy imports, and premium culinary arts. Your maternal empathy, highly intuitive customer care, and cooperative strategies will inspire immense professional loyalty. Avoid rigid engineering tasks and favor roles requiring high emotional intelligence."),
            Triple("Money & Wealth", "💰", "Highly seasonal, fluctuating cash flow waves. Avoid making impulsive, emotionally driven bulk investment decisions or joining high-risk day-trading communities. Focus instead on establishing secure, automatic monthly savings accounts, investing in stable liquid real estate, or conservative wealth funds that guarantee reliable long-term growth and capital safety."),
            Triple("Marriage & Home Life", "💖", "Deep emotional bonding, maternal warmth, and supreme comfort within your living space. Active empathetic listening is highly necessary when interacting with your spouse, children, or maternal relatives to prevent emotional misunderstandings. Be highly protective of your domestic privacy, and fill your home with soothing, ambient light colors."),
            Triple("Vedic Remedies", "✨", "Offer warm, sincere prayers to Lord Shiva on Monday mornings, keep a small silver coin or ornament with you at all times, avoid consuming cold dairy products after sunset, and pour fresh water from a copper vessel onto a leafy green plant at dawn to synchronize your lunar tides.")
        )
        "Mars" -> listOf(
            Triple("Health Impact", "⚕️", "Characterized by high physical vital force, muscular agility, and dynamic stamina, but accompanied by dry body heat, muscular strains, or vulnerability to minor accidental cuts. Ensure you stay highly hydrated during active workouts, practice soothing, deep breathing, and consume a high-fiber satvik diet free of heavy chillies and processed spices to perfectly regulate blood quality."),
            Triple("Career Impact", "💼", "An incredibly progressive phase suitable for major real estate acquisitions, civil engineering, machinery automation, dental or surgical procedures, security operations, and sports. Direct Mars's high-octane drive into highly structured goals with precise action plans. Avoid getting involved in unnecessary corporate politics or administrative altercations."),
            Triple("Money & Wealth", "💰", "Bold, fast material growth and substantial financial gains. Highly favorable opportunities will materialize through real estate sales, land developments, or competitive project contracts. Restrain yourself from lending capital resources to acquaintances without ironclad legal agreements or official security holds to prevent delayed returns."),
            Triple("Marriage & Home Life", "💖", "Highly expressive and passionate household interactions. You must exercise active patience and consciously guard against hair-trigger arguments, dynamic confrontations, or defensive words. Engage in fun joint family physical tasks like gardening, sports, or evening walks to channel physical adrenaline in a constructive, positive way."),
            Triple("Vedic Remedies", "✨", "Chant the sacred Hanuman Chalisa with deep devotion every Tuesday, light a pure cow-ghee lamp in your home temple during sunset, donate red lentils, copper containers, or warm food to public charity shelters, and wear a copper ring on your right ring finger.")
        )
        "Rahu" -> listOf(
            Triple("Health Impact", "⚕️", "Subject to sensory over-stimulation, nervous exhaustion, and high toxicity buildup from unhealthy foods or stressful environments. Put away all digital screens at least 2 hours before bedtime, drink warm lemon-water first thing in the morning to detoxify system filters, and practice grounding deep-breathing exercises to soothe active neural pathways."),
            Triple("Career Impact", "💼", "Remarkable professional growth and sudden breakthrough opportunities in digital media campaigns, international trading networks, corporate software development, or unconventional consulting business ideas. Ensure you strictly avoid speculative, semi-legal shortcuts or complex tax compromises, and keep all agreements completely transparent."),
            Triple("Money & Wealth", "💰", "A highly favorable period that can bring sudden financial windfalls, unexpected stock bonuses, or lucrative offshore gains. Secure these sudden rewards immediately by reinvesting them into tangible long-term assets such as physical gold, land tracts, or solid secure bank deposits rather than leaving them in speculative liquid markets."),
            Triple("Marriage & Home Life", "💖", "Demands deep, active transparency and absolute honesty inside the household. Commit to open, calm conversations with your partner to dispel imaginative doubts, and spend quality screen-free hours with your family members to maintain genuine domestic trust and security."),
            Triple("Vedic Remedies", "✨", "To perfectly align and channel Rahu's volatile intellect, feed stray animals or birds with natural seeds daily, wear a small copper ring or wristband, seek the blessings of elderly maternal figures on Wednesday mornings, and light a sesame oil lamp in a quiet temple on Saturdays.")
        )
        "Jupiter" -> listOf(
            Triple("Health Impact", "⚕️", "Tendency towards slowly adapting liver metabolism, chronic weight fluctuations, or general sluggishness in digestive systems. You are highly advised to prioritize daily morning walks, incorporate organic turmeric and ginger into your meals, and adhere strictly to a satvik, easy-to-digest nutrition program to support your vital digestive organs."),
            Triple("Career Impact", "💼", "An exceptional era for highest professional growth, serving as senior consultants, academic leaders, finance executives, chief mentors, judges, or spiritual educators. Your wisdom-sharing initiatives, systematic teaching skills, and structural guidance will be highly respected and demanded across multiple organizations."),
            Triple("Money & Wealth", "💰", "Prosperous, natural expansion of passive incomes, banking savings, and investment assets! Exceptional financial returns with long-term gains can be expected from publishings, educational courses, and land holdings. Cultivate wise spending habits and avoid lending money out of pure emotional generosity."),
            Triple("Marriage & Home Life", "💖", "A highly beautiful period filled with deep philosophical discussions, mutual respect, children's high educational success, and general domestic peace. This phase brings a calm spiritual environment to your home, making it highly auspicious for organizing sacred ceremonies, pilgrimages, or family spiritual projects."),
            Triple("Vedic Remedies", "✨", "Chant 'Om Brim Brihaspataye Namah' 108 times every Thursday morning, donate yellow chickpea lentils, bananas, or spiritual textbooks to public kitchens or student shelters, and wear light golden-yellow apparel on weekends.")
        )
        "Saturn" -> listOf(
            Triple("Health Impact", "⚕️", "Vulnerable to joint stiffness, knee issues, teeth and bone sensitivity, and general physical tiredness due to heavy workloads. Maintain simple joint-stretching routines, massage your legs and feet with warm black sesame oil before sleep, consume calcium-rich organic foods, and avoid cold, dry, or gaseous foods."),
            Triple("Career Impact", "💼", "Highly permanent long-term success can be achieved in public administration, corporate governance, infrastructure construction, judicial affairs, or mineral logistics. Avoid all shortcuts and lazy strategies, as only rigorous discipline and integrity will bring rewards."),
            Triple("Money & Wealth", "💰", "Highly permanent and durable wealth accumulation. The assets, property, or investments constructed during this period are exceptionally stable and provide lifetime financial security. Commit to methodical, persistent savings plans, and maintain complete records of all expenses."),
            Triple("Marriage & Home Life", "💖", "Highly stable and dutiful domestic relations centered on shared duties and mature patience. Prioritize familial tasks, value the advice of elderly relatives, and invest time in long-term maintenance of structures in your living space. Speak with soft, respectful, and mature tones."),
            Triple("Vedic Remedies", "✨", "Light a small mustard oil lamp under a sacred Peepal tree during Saturday sunsets, perform selfless charity services for manual laborers near construction sites, avoid lying or deceitful practices, and chant the Shani Shanti Mantra weekly.")
        )
        "Mercury" -> listOf(
            Triple("Health Impact", "⚕️", "Highly active nervous system and super-charged executive brain. Guard against mental exhaustion or neural fatigue by taking warm herbal tea, listening to soothing ambient soundscapes, and committing to strict bedtimes. Engage in light creative writing or relaxing outdoor hobbies."),
            Triple("Career Impact", "💼", "Sensational breakthroughs and commercial expansion in digital marketing solutions, logistics management, public journalism, complex programming, and financial trade portals. Your quick wit, active logic, and brilliant communication will help you easily outsmart professional competition."),
            Triple("Money & Wealth", "💰", "Highly dynamic and agile cash flow streams from parallel active of passive sources. Favorable returns are predicted from e-commerce, software development, retail commerce, and short-term tech investments. Avoid high-stakes gamble-trading and focus on systematic investment portals."),
            Triple("Marriage & Home Life", "💖", "Sparkling with playful conversations, light-hearted humor, short family travel trips, and collective intellectual goals. Beautifully cohesive and highly interactive relationships will manifest with your spouse, brothers/sisters, and close neighbors."),
            Triple("Vedic Remedies", "✨", "Nurture clean green broad-leafed indoor plants in your living area, feed fresh green grass to cows on Wednesday afternoons, keep a small emerald-colored crystal, and pray to Lord Ganesha on Wednesdays to boost your intellectual frequencies.")
        )
        else -> emptyList()
    }
}

// --- AI Astrology Assistant Conversational Chat Tab (Gemini) ---
@Composable
fun AstroAssistantChatTab(viewModel: AstrologyViewModel) {
    val chatHistory by viewModel.chatHistory
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to bottom when list grows
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Welcoming introductory banner
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalBorderSand),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(NaturalPillGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🕉️", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "VedaJyotish AI Gurudev",
                        fontWeight = FontWeight.Bold,
                        color = NaturalOchrePrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Trained on Brihat Parasher Shastra, Saravali & Jaimini Sutras.",
                        fontSize = 10.sp,
                        color = NaturalDeepBrownPoint.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // Conversation history list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatHistory.isEmpty()) {
                // Empty State / Query suggestions
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ask AI Astrologer Guru",
                        fontWeight = FontWeight.Bold,
                        color = NaturalOchrePrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Seek pure divine guidance regarding your life paths, active dashas or daily gemstones.",
                        color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    val questions = listOf(
                        "Explain my Vimshottari Mahadasha timeline",
                        "What is the impact of my Ascendant sign?",
                        "Suggest Vedic fasts to cure health blockages",
                        "How does Manglik Dosha affect marriage compatibility?"
                    )

                    questions.forEach { qText ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(NaturalWhite, RoundedCornerShape(20.dp))
                                .border(1.dp, NaturalBorderSand, RoundedCornerShape(20.dp))
                                .clickable { viewModel.chatInput = qText }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "✨   $qText",
                                fontSize = 12.sp,
                                color = NaturalDeepBrownPoint,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(chatHistory) { (msg, isUser) ->
                        ChatBubble(message = msg, isUser = isUser)
                    }

                    if (viewModel.isSendingChat) {
                        item {
                            ChatBubble(message = "Reading planetary degrees and consulting Shastras...", isUser = false, isTyping = true)
                        }
                    }
                }
            }
        }

        // Floating send input area at bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = viewModel.chatInput,
                onValueChange = { viewModel.chatInput = it },
                placeholder = { Text("Ask about your chart or dasha...") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = NaturalWhite,
                    unfocusedContainerColor = NaturalWhite,
                    focusedIndicatorColor = NaturalSaffronAccent,
                    unfocusedIndicatorColor = NaturalBorderSand
                ),
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(20.dp)
            )

            FloatingActionButton(
                onClick = { viewModel.sendChatMessage() },
                containerColor = NaturalSaffronAccent,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send text query",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: String,
    isUser: Boolean,
    isTyping: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(NaturalPillGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🕉️", fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    if (isUser) NaturalSaffronAccent else NaturalWhite,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 16.dp
                    )
                )
                .border(
                    1.dp,
                    if (isUser) Color.Transparent else NaturalBorderSand,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 16.dp
                    )
                )
                .padding(12.dp)
        ) {
            Text(
                text = message,
                fontSize = 12.5.sp,
                color = if (isUser) Color.White else NaturalDeepBrownPoint,
                lineHeight = 17.sp,
                fontStyle = if (isTyping) FontStyle.Italic else FontStyle.Normal
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(NaturalBorderSand, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun DualKundliMatchingScreen(viewModel: AstrologyViewModel) {
    val isBn = viewModel.currentLanguage == "bn"
    val isHi = viewModel.currentLanguage == "hi"
    val context = LocalContext.current

    val scrollState = rememberScrollState()

    // Auto-populate from selectedProfile on screen entry
    LaunchedEffect(viewModel.selectedProfile) {
        viewModel.selectedProfile?.let { profile ->
            if (profile.gender.equals("Female", ignoreCase = true)) {
                if (viewModel.femaleInputName.isBlank()) {
                    viewModel.autofillMatchFromSelectedProfile("female")
                }
            } else {
                if (viewModel.maleInputName.isBlank()) {
                    viewModel.autofillMatchFromSelectedProfile("male")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Navigation & Title Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.isCheckingKundliMatch = false },
                modifier = Modifier
                    .size(36.dp)
                    .background(NaturalWhite, CircleShape)
                    .border(1.dp, NaturalBorderSand, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = NaturalOchrePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = if (isBn) "কুণ্ডলী মিলন (ম্যাচমেকিং)" else if (isHi) "जन्म कुंडली मिलान" else "Vedic Kundli Matching",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NaturalOchrePrimary,
                modifier = Modifier.weight(1f).padding(start = 12.dp)
            )

            // Clear button
            TextButton(
                onClick = { viewModel.clearDualMatchForm() },
                colors = ButtonDefaults.textButtonColors(contentColor = NaturalSaffronAccent)
            ) {
                Text(
                    text = if (isBn) "পুনরায় টাইপ করুন" else if (isHi) "साफ करें" else "Reset",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Quick populate demo row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { viewModel.populateMatchDemoData() },
                colors = ButtonDefaults.textButtonColors(contentColor = NaturalSaffronAccent),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.border(1.dp, NaturalSaffronAccent, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "✨ Fill Vedic Demo Match Data",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // --- MALE DETAILS CARD ---
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.5.dp, Color(0xFF3498DB).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color(0xFF3498DB).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🧔", fontSize = 13.sp)
                        }
                        Text(
                            text = if (isBn) "বরের জন্ম বিবরণ (Male / Groom)" else if (isHi) "वर जन्म विवरण (Groom)" else "Groom's Birth Details (Male)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF2980B9)
                        )
                    }

                    if (viewModel.selectedProfile != null) {
                        TextButton(
                            onClick = { viewModel.autofillMatchFromSelectedProfile("male") },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2980B9)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("✨ Use My Profile", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Name Input
                OutlinedTextField(
                    value = viewModel.maleInputName,
                    onValueChange = { viewModel.maleInputName = it },
                    label = { Text(if (isBn) "পূর্ণ নাম" else if (isHi) "पूरा नाम" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF3498DB)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = Color(0xFF3498DB),
                        unfocusedIndicatorColor = NaturalBorderSand
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )

                // DOB Input wrapped in dialog container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            showDatePicker(context, viewModel.maleInputDob) { formattedDate ->
                                viewModel.maleInputDob = formattedDate
                            }
                        }
                ) {
                    OutlinedTextField(
                        value = viewModel.maleInputDob,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text(if (isBn) "জন্ম তারিখ (YYYY-MM-DD)" else if (isHi) "जन्म तिथि (YYYY-MM-DD)" else "Date of Birth (YYYY-MM-DD)") },
                        placeholder = { Text("Click to select date") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF3498DB)) },
                        colors = TextFieldDefaults.colors(
                            disabledContainerColor = NaturalWarmBg,
                            disabledIndicatorColor = NaturalBorderSand,
                            disabledTextColor = NaturalDeepBrownPoint,
                            disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            disabledLabelColor = Color(0xFF2980B9)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // TOB Input wrapped in dialog container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            showTimePicker(context, viewModel.maleInputTob) { formattedTime ->
                                viewModel.maleInputTob = formattedTime
                            }
                        }
                ) {
                    OutlinedTextField(
                        value = viewModel.maleInputTob,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text(if (isBn) "জন্মের সময় (HH:MM)" else if (isHi) "जन्म समय (HH:MM, २४ घंटे)" else "Time of Birth (HH:MM, 24h)") },
                        placeholder = { Text("Click to select time") },
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF3498DB)) },
                        colors = TextFieldDefaults.colors(
                            disabledContainerColor = NaturalWarmBg,
                            disabledIndicatorColor = NaturalBorderSand,
                            disabledTextColor = NaturalDeepBrownPoint,
                            disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            disabledLabelColor = Color(0xFF2980B9)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // POB Input Row with Merged Map Pin Icon
                OutlinedTextField(
                    value = viewModel.maleInputPob,
                    onValueChange = {
                        viewModel.maleInputPob = it
                        viewModel.querySuggestions(it, "male")
                    },
                    label = { Text(if (isBn) "জন্মস্থান" else if (isHi) "जन्म स्थान" else "Place of Birth") },
                    placeholder = { Text("Search city & fetch coordinate pin") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF3498DB)) },
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.activeMapPickerField = "male" }
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Precision Map Node Pinpoint Locator",
                                tint = Color(0xFFE74C3C)
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = Color(0xFF3498DB),
                        unfocusedIndicatorColor = NaturalBorderSand,
                        focusedTextColor = NaturalDeepBrownPoint,
                        unfocusedTextColor = NaturalDeepBrownPoint
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    singleLine = true
                )

                // Suggested locations autocomplete dropdown
                PlacesAutocompleteSuggestions(
                    suggestions = viewModel.maleSuggestions,
                    onSelect = { item ->
                        viewModel.maleInputPob = item.title
                        viewModel.maleInputLat = "%.4f".format(item.latitude)
                        viewModel.maleInputLon = "%.4f".format(item.longitude)
                        viewModel.maleInputTimezone = item.timezone
                        viewModel.maleSuggestions = emptyList()
                    }
                )

                // Coordinates feedback
                if (viewModel.maleInputLat != "22.5726" || viewModel.maleInputLon != "88.3639") {
                    Text(
                        text = "✓ Map Pinpoint Male coords: ${viewModel.maleInputLat}°N, ${viewModel.maleInputLon}°E | Zone: ${viewModel.maleInputTimezone}",
                        fontSize = 10.5.sp,
                        color = ShubhGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        // --- FEMALE DETAILS CARD ---
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.5.dp, NaturalSaffronAccent.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(NaturalSaffronAccent.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👩", fontSize = 13.sp)
                        }
                        Text(
                            text = if (isBn) "কনের জন্ম বিবরণ (Female / Bride)" else if (isHi) "वधू जन्म विवरण (Bride)" else "Bride's Birth Details (Female)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = NaturalSaffronAccent
                        )
                    }

                    if (viewModel.selectedProfile != null) {
                        TextButton(
                            onClick = { viewModel.autofillMatchFromSelectedProfile("female") },
                            colors = ButtonDefaults.textButtonColors(contentColor = NaturalSaffronAccent),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("✨ Use My Profile", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Name Input
                OutlinedTextField(
                    value = viewModel.femaleInputName,
                    onValueChange = { viewModel.femaleInputName = it },
                    label = { Text(if (isBn) "পূর্ণ নাম" else if (isHi) "पूरा नाम" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NaturalSaffronAccent) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = NaturalSaffronAccent,
                        unfocusedIndicatorColor = NaturalBorderSand
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )

                // DOB Input wrapped in dialog container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            showDatePicker(context, viewModel.femaleInputDob) { formattedDate ->
                                viewModel.femaleInputDob = formattedDate
                            }
                        }
                ) {
                    OutlinedTextField(
                        value = viewModel.femaleInputDob,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text(if (isBn) "জন্ম তারিখ (YYYY-MM-DD)" else if (isHi) "जन्म तिथि (YYYY-MM-DD)" else "Date of Birth (YYYY-MM-DD)") },
                        placeholder = { Text("Click to select date") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = NaturalSaffronAccent) },
                        colors = TextFieldDefaults.colors(
                            disabledContainerColor = NaturalWarmBg,
                            disabledIndicatorColor = NaturalBorderSand,
                            disabledTextColor = NaturalDeepBrownPoint,
                            disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            disabledLabelColor = NaturalSaffronAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // TOB Input wrapped in dialog container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            showTimePicker(context, viewModel.femaleInputTob) { formattedTime ->
                                viewModel.femaleInputTob = formattedTime
                            }
                        }
                ) {
                    OutlinedTextField(
                        value = viewModel.femaleInputTob,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text(if (isBn) "জন্মের সময় (HH:MM)" else if (isHi) "जन्म समय (HH:MM, २४ घंटे)" else "Time of Birth (HH:MM, 24h)") },
                        placeholder = { Text("Click to select time") },
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = NaturalSaffronAccent) },
                        colors = TextFieldDefaults.colors(
                            disabledContainerColor = NaturalWarmBg,
                            disabledIndicatorColor = NaturalBorderSand,
                            disabledTextColor = NaturalDeepBrownPoint,
                            disabledPlaceholderColor = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                            disabledLabelColor = NaturalSaffronAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // POB Input Row with Merged Map Pin Icon
                OutlinedTextField(
                    value = viewModel.femaleInputPob,
                    onValueChange = {
                        viewModel.femaleInputPob = it
                        viewModel.querySuggestions(it, "female")
                    },
                    label = { Text(if (isBn) "জন্মস্থান" else if (isHi) "जन्म स्थान" else "Place of Birth") },
                    placeholder = { Text("Search city & fetch coordinate pin") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = NaturalSaffronAccent) },
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.activeMapPickerField = "female" }
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Precision Map Node Pinpoint Locator",
                                tint = Color(0xFFE74C3C)
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NaturalWarmBg,
                        unfocusedContainerColor = NaturalWarmBg,
                        focusedIndicatorColor = NaturalSaffronAccent,
                        unfocusedIndicatorColor = NaturalBorderSand,
                        focusedTextColor = NaturalDeepBrownPoint,
                        unfocusedTextColor = NaturalDeepBrownPoint
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    singleLine = true
                )

                // Suggested locations autocomplete dropdown
                PlacesAutocompleteSuggestions(
                    suggestions = viewModel.femaleSuggestions,
                    onSelect = { item ->
                        viewModel.femaleInputPob = item.title
                        viewModel.femaleInputLat = "%.4f".format(item.latitude)
                        viewModel.femaleInputLon = "%.4f".format(item.longitude)
                        viewModel.femaleInputTimezone = item.timezone
                        viewModel.femaleSuggestions = emptyList()
                    }
                )

                // Coordinates feedback
                if (viewModel.femaleInputLat != "22.5726" || viewModel.femaleInputLon != "88.3639") {
                    Text(
                        text = "✓ Map Pinpoint Female coords: ${viewModel.femaleInputLat}°N, ${viewModel.femaleInputLon}°E | Zone: ${viewModel.femaleInputTimezone}",
                        fontSize = 10.5.sp,
                        color = ShubhGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        // --- CALCULATION TRIGGER ---
        Button(
            onClick = { viewModel.runDualAshtakootMatchmaking() },
            colors = ButtonDefaults.buttonColors(containerColor = NaturalSaffronAccent, contentColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (viewModel.isCalculatingDualMatch) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text("🕉️", fontSize = 16.sp)
                    Text(
                        text = if (isBn) "কুণ্ডলী মিলন ফলাফল দেখুন" else if (isHi) "जन्म कुंडली मिलान स्कोर जांचें" else "Evaluate Kundli Milan Score",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // --- RESULTS CARD (SHOWS ON COMPUTATION SUCCESS) ---
        val res = viewModel.dualMatchResult
        if (res != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalWhite),
                border = BorderStroke(1.dp, NaturalSaffronAccent.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Overall Match visual summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = if (isBn) " মিলন ফলাফল (Matching Status)" else if (isHi) "मिलान परिणाम" else "Matchmaking Result",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = NaturalOchrePrimary,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Aष्टकूट मिलन (Ashtakoot Milan)",
                                fontSize = 11.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.6f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(NaturalPillGold, CircleShape)
                                .border(2.dp, NaturalSaffronAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${res.totalScore}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NaturalOchrePrimary
                                )
                                Text(
                                    text = "/ 36",
                                    fontSize = 10.sp,
                                    color = NaturalDeepBrownPoint,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Compatibility Progress Bar
                    Text(
                        text = "COMPATIBILITY BAR: ${res.compatibilityPercentage}%",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaturalDeepBrownPoint.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(NaturalWarmBg, RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(res.compatibilityPercentage / 100f)
                                .fillMaxHeight()
                                .background(
                                    if (res.totalScore >= 18) ShubhGreen else VermillionRed,
                                    RoundedCornerShape(5.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Manglik Compatibility check
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NaturalWarmBg, RoundedCornerShape(12.dp))
                            .border(1.dp, NaturalBorderSand, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🔥", fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Manglik Agreement Status",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NaturalOchrePrimary
                            )
                            Text(
                                text = res.isManglikCompatible,
                                fontSize = 11.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Advisory text (Gemini or deterministic fallback)
                    Text(
                        text = "CELESTIAL ADVISORY & REMEDIES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaturalOchrePrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = res.recommendation,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = NaturalDeepBrownPoint,
                        fontStyle = FontStyle.Normal,
                        modifier = Modifier
                            .background(NaturalPillGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Breakdown of all 8 classic Kootas
                    Text(
                        text = "8-FOLD ASHTAKOOT SCORE BREAKDOWN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaturalOchrePrimary,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    val kootas = listOf(
                        Triple("Varna (Mental)", res.scoreVarna, 1),
                        Triple("Vashya (Influence)", res.scoreVashya, 2),
                        Triple("Tara (Destiny)", res.scoreTara, 3),
                        Triple("Yoni (Intimacy)", res.scoreYoni, 4),
                        Triple("Graha Maitri (Friendship)", res.scoreMaitri, 5),
                        Triple("Gana (Temperament)", res.scoreGana, 6),
                        Triple("Bhakoot (Emotional Bond)", res.scoreBhakoot, 7),
                        Triple("Nadi (Physiology)", res.scoreNadi, 8)
                    )

                    kootas.forEach { (title, earned, maxPoints) ->
                        val earnedStr = if (earned % 1.0 == 0.0) earned.toInt().toString() else earned.toString()
                        val isMax = earned == maxPoints.toDouble()
                        val isZero = earned == 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontSize = 11.5.sp,
                                color = NaturalDeepBrownPoint
                            )
                            Text(
                                text = "$earnedStr / $maxPoints pts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (isMax) ShubhGreen else if (isZero) VermillionRed else NaturalOchrePrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NaturalBorderSand.copy(alpha = 0.5f))
                        )
                    }

                    // Detailed Groom, Bride, Joint analytics tabs/sub-sections
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "DEEP VEDIC COMPATIBILITY REPORT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NaturalOchrePrimary,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    var activeSection by remember { mutableStateOf("groom") }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("groom" to "🧔 Groom", "bride" to "👩 Bride", "joint" to "💖 Joint Destiny").forEach { (id, label) ->
                            val selected = activeSection == id
                            Button(
                                onClick = { activeSection = id },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) NaturalOchrePrimary else NaturalWarmBg,
                                    contentColor = if (selected) Color.White else NaturalDeepBrownPoint
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = NaturalWarmBg),
                        border = BorderStroke(1.dp, NaturalBorderSand),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val textToDisplay = when (activeSection) {
                                "groom" -> res.groomDetailedAnalysis ?: "Detailed Groom analysis is not available."
                                "bride" -> res.brideDetailedAnalysis ?: "Detailed Bride analysis is not available."
                                else -> res.jointDetailedAnalysis ?: "Detailed joint destiny analysis is not available."
                            }

                            // Render text beautifully by parsing bullet points
                            textToDisplay.split("\n").forEach { line ->
                                if (line.trim().startsWith("*") || line.trim().startsWith("-")) {
                                    val content = line.trim().substring(1).trim()
                                    Row(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("✨", fontSize = 11.sp, color = NaturalSaffronAccent)
                                        Text(
                                            text = content,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = NaturalDeepBrownPoint
                                        )
                                    }
                                } else if (line.trim().isNotBlank()) {
                                    Text(
                                        text = line.trim(),
                                        fontSize = 12.sp,
                                        fontWeight = if (line.contains("###") || line.endsWith(":")) FontWeight.Bold else FontWeight.Normal,
                                        color = if (line.contains("###")) NaturalOchrePrimary else NaturalDeepBrownPoint,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Return button
        OutlinedButton(
            onClick = { viewModel.isCheckingKundliMatch = false },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NaturalOchrePrimary),
            border = BorderStroke(1.5.dp, NaturalOchrePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                text = if (isBn) "ফিরে যান (Go Back)" else if (isHi) "पीछे जाएं (Go Back)" else "Go Back to Birth Form",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun parseColorFromString(colorName: String): Color {
    val clean = colorName.lowercase()
    return if (clean.contains("gold") || clean.contains("saffron") || clean.contains("yellow")) {
        NaturalSaffronAccent
    } else if (clean.contains("red") || clean.contains("vermillion")) {
        VermillionRed
    } else if (clean.contains("green")) {
        ShubhGreen
    } else if (clean.contains("blue") || clean.contains("indigo")) {
        Color(0xFF3498DB)
    } else if (clean.contains("white") || clean.contains("cream")) {
        NaturalDeepBrownPoint
    } else {
        NaturalOchrePrimary
    }
}

fun showDatePicker(context: android.content.Context, currentDate: String, onDateSelected: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    if (currentDate.isNotBlank()) {
        try {
            val parts = currentDate.split("-")
            if (parts.size == 3) {
                calendar.set(Calendar.YEAR, parts[0].toInt())
                calendar.set(Calendar.MONTH, parts[1].toInt() - 1)
                calendar.set(Calendar.DAY_OF_MONTH, parts[2].toInt())
            }
        } catch (e: Exception) {}
    }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            onDateSelected(formatted)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

fun showTimePicker(context: android.content.Context, currentTime: String, onTimeSelected: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    if (currentTime.isNotBlank()) {
        try {
            val parts = currentTime.split(":")
            if (parts.size == 2) {
                calendar.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                calendar.set(Calendar.MINUTE, parts[1].toInt())
            }
        } catch (e: Exception) {}
    }
    TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val formatted = String.format("%02d:%02d", hourOfDay, minute)
            onTimeSelected(formatted)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true // 24-hour style
    ).show()
}

@Composable
fun PlacesAutocompleteSuggestions(
    suggestions: List<com.example.ui.components.GeocodingResultWithTitle>,
    onSelect: (com.example.ui.components.GeocodingResultWithTitle) -> Unit
) {
    if (suggestions.isNotEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.dp, NaturalSaffronAccent.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .heightIn(max = 200.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                suggestions.forEach { sug ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(sug) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📍", fontSize = 14.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sug.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NaturalOchrePrimary
                            )
                            Text(
                                text = "Coords: ${sug.latitude}, ${sug.longitude} | ${sug.timezone}",
                                fontSize = 10.sp,
                                color = NaturalDeepBrownPoint.copy(alpha = 0.6f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(NaturalBorderSand.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
fun CelestialMapPickerDialog(
    viewModel: AstrologyViewModel,
    onDismiss: () -> Unit
) {
    val field = viewModel.activeMapPickerField ?: return
    var searchTxt by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<com.example.ui.components.GeocodingResultWithTitle>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    // Read current values of the designated field
    var selLat by remember {
        mutableStateOf(
            when (field) {
                "primary" -> viewModel.inputLat.toDoubleOrNull() ?: 22.5726
                "male" -> viewModel.maleInputLat.toDoubleOrNull() ?: 22.5726
                else -> viewModel.femaleInputLat.toDoubleOrNull() ?: 22.5726
            }
        )
    }
    var selLon by remember {
        mutableStateOf(
            when (field) {
                "primary" -> viewModel.inputLon.toDoubleOrNull() ?: 88.3639
                "male" -> viewModel.maleInputLon.toDoubleOrNull() ?: 88.3639
                else -> viewModel.femaleInputLon.toDoubleOrNull() ?: 88.3639
            }
        )
    }

    val coroutineScope = rememberCoroutineScope()

    var webViewRef by remember { mutableStateOf<android.webkit.WebView?>(null) }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    val mapJsInterface = remember {
        object {
            @android.webkit.JavascriptInterface
            fun onLocationSelected(lat: Double, lng: Double) {
                mainHandler.post {
                    selLat = Math.round(lat * 10000.0) / 10000.0
                    selLon = Math.round(lng * 10000.0) / 10000.0
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NaturalWhite),
            border = BorderStroke(1.5.dp, NaturalSaffronAccent),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Celestial Globe & Node Picker 🕉️",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NaturalOchrePrimary
                )
                Text(
                    text = "Tap coordinate matrix or search city to set precise birth nodes directly.",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = NaturalDeepBrownPoint.copy(alpha = 0.7f)
                )

                // Search field
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchTxt,
                        onValueChange = { searchTxt = it },
                        placeholder = { Text("Search city (e.g. London)", fontSize = 11.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = NaturalWarmBg,
                            unfocusedContainerColor = NaturalWarmBg,
                            focusedTextColor = NaturalDeepBrownPoint,
                            unfocusedTextColor = NaturalDeepBrownPoint
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (searchTxt.isNotBlank()) {
                                isSearching = true
                                coroutineScope.launch {
                                    try {
                                        searchResults = com.example.ui.components.CoordinateResolver.searchCities(searchTxt)
                                    } catch (e: Exception) {}
                                    isSearching = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalSaffronAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Inline search results
                if (searchResults.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NaturalWarmBg),
                        border = BorderStroke(0.5.dp, NaturalBorderSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 110.dp)
                    ) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            searchResults.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selLat = item.latitude
                                            selLon = item.longitude
                                            webViewRef?.evaluateJavascript("setCenter(${item.latitude}, ${item.longitude})", null)
                                            searchResults = emptyList()
                                            searchTxt = ""
                                        }
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("📍", fontSize = 11.sp)
                                    Text(item.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = NaturalOchrePrimary)
                                }
                            }
                        }
                    }
                }

                // Interactive Leaflet Map Box Container
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .background(Color(0xFF0F172A), RoundedCornerShape(16.dp))
                        .border(1.5.dp, NaturalSaffronAccent, RoundedCornerShape(16.dp))
                ) {
                    val initialLat = remember { selLat }
                    val initialLon = remember { selLon }
                    val mapHtmlContent = remember {
                        """
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
                            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                            <style>
                                html, body {
                                    margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: #0F172A;
                                }
                                #map {
                                    width: 100%; height: 100%; position: absolute; top: 0; bottom: 0; left: 0; right: 0;
                                }
                                .leaflet-control-zoom { border: 1.5px solid #EAAA3F !important; }
                                .leaflet-bar { box-shadow: none !important; border-radius: 8px !important; }
                            </style>
                        </head>
                        <body>
                            <div id="map"></div>
                            <script>
                                var map = L.map('map', {
                                    center: [$initialLat, $initialLon],
                                    zoom: 12,
                                    zoomControl: true,
                                    attributionControl: false
                                });

                                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                    maxZoom: 19
                                }).addTo(map);

                                var marker = L.marker([$initialLat, $initialLon], {
                                    draggable: true
                                }).addTo(map);

                                function updateKotlin(newLat, newLon) {
                                    if (window.AndroidBridge && typeof window.AndroidBridge.onLocationSelected === 'function') {
                                        window.AndroidBridge.onLocationSelected(newLat, newLon);
                                    }
                                }

                                marker.on('dragend', function(e) {
                                    var position = marker.getLatLng();
                                    updateKotlin(position.lat, position.lng);
                                });

                                map.on('click', function(e) {
                                    var clickLat = e.latlng.lat;
                                    var clickLon = e.latlng.lng;
                                    marker.setLatLng([clickLat, clickLon]);
                                    updateKotlin(clickLat, clickLon);
                                });

                                function setCenter(newLat, newLon) {
                                    map.setView([newLat, newLon], 14);
                                    marker.setLatLng([newLat, newLon]);
                                }
                            </script>
                        </body>
                        </html>
                        """.trimIndent()
                    }

                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { context ->
                            android.webkit.WebView(context).apply {
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                }
                                webViewClient = android.webkit.WebViewClient()
                                addJavascriptInterface(mapJsInterface, "AndroidBridge")
                                loadDataWithBaseURL("https://openstreetmap.org", mapHtmlContent, "text/html", "UTF-8", null)
                                webViewRef = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                // Selected Node Readout Coordinates
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NaturalWarmBg, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Lat: $selLat°",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NaturalOchrePrimary
                        )
                        Text(
                            text = "Lon: $selLon°",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NaturalOchrePrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(NaturalPillGold, RoundedCornerShape(8.dp))
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        val estZone = if (selLon in 68.0..98.0 && selLat in 6.0..37.0) "GMT+5:30" else {
                            val off = Math.round(selLon / 15.0).toInt()
                            if (off >= 0) "GMT+$off:00" else "GMT$off:00"
                        }
                        Text(
                            text = estZone,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NaturalOchrePrimary
                        )
                    }
                }

                // Dialog Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, NaturalSaffronAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NaturalSaffronAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val estZone = if (selLon in 68.0..98.0 && selLat in 6.0..37.0) "GMT+5:30" else {
                                val off = Math.round(selLon / 15.0).toInt()
                                if (off >= 0) "GMT+$off:00" else "GMT$off:00"
                            }
                            
                            val resolvedString = "Grid Node ($selLat, $selLon)"
                            
                            when (field) {
                                "primary" -> {
                                    viewModel.inputLat = "%.4f".format(selLat)
                                    viewModel.inputLon = "%.4f".format(selLon)
                                    viewModel.inputTimezone = estZone
                                    viewModel.inputPob = resolvedString
                                }
                                "male" -> {
                                    viewModel.maleInputLat = "%.4f".format(selLat)
                                    viewModel.maleInputLon = "%.4f".format(selLon)
                                    viewModel.maleInputTimezone = estZone
                                    viewModel.maleInputPob = resolvedString
                                }
                                "female" -> {
                                    viewModel.femaleInputLat = "%.4f".format(selLat)
                                    viewModel.femaleInputLon = "%.4f".format(selLon)
                                    viewModel.femaleInputTimezone = estZone
                                    viewModel.femaleInputPob = resolvedString
                                }
                            }
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalSaffronAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Apply Coordinates Node 🕉️", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
