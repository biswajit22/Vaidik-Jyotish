package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.HouseDetail
import com.example.ui.theme.*

@Composable
fun KundliChart(
    houses: List<HouseDetail>,
    chartStyle: String = "North Indian",
    modifier: Modifier = Modifier
) {
    val safeHouses = if (houses.size == 12) {
        houses
    } else {
        List(12) { i -> HouseDetail(houseNumber = i + 1, rashiNumber = i + 1, rashiName = "", planets = emptyList()) }
    }

    when (chartStyle) {
        "South Indian" -> {
            SouthIndianKundliChart(safeHouses, modifier)
        }
        "East Indian" -> {
            EastIndianKundliChart(safeHouses, modifier)
        }
        else -> {
            NorthIndianKundliChart(safeHouses, modifier)
        }
    }
}

@Composable
fun NorthIndianKundliChart(
    safeHouses: List<HouseDetail>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(4.dp)
            .border(2.dp, PureGoldenBrass, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = SacredChamber,
        shadowElevation = 8.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidthValue = 3.dp.toPx()
                val goldColor = PureGoldenBrass

                // Draw diagonal "X"
                drawLine(
                    color = goldColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokeWidthValue
                )
                drawLine(
                    color = goldColor,
                    start = Offset(size.width, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = strokeWidthValue
                )

                // Draw outer border
                drawRect(
                    color = goldColor,
                    topLeft = Offset(0f, 0f),
                    size = size,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidthValue)
                )

                // Draw inner diamond "+"
                drawLine(
                    color = goldColor,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(0f, size.height / 2f),
                    strokeWidth = strokeWidthValue
                )
                drawLine(
                    color = goldColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = strokeWidthValue
                )
                drawLine(
                    color = goldColor,
                    start = Offset(size.width / 2f, size.height),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = strokeWidthValue
                )
                drawLine(
                    color = goldColor,
                    start = Offset(size.width, size.height / 2f),
                    end = Offset(size.width / 2f, 0f),
                    strokeWidth = strokeWidthValue
                )
            }

            safeHouses.forEach { house ->
                val houseNum = house.houseNumber
                val rashiNo = house.rashiNumber
                val planets = house.planets

                val coords = getHouseTextCoords(houseNum)

                val rashiX = this.maxWidth * coords.rashiXOffset
                val rashiY = this.maxHeight * coords.rashiYOffset

                val planetX = this.maxWidth * coords.planetXOffset
                val planetY = this.maxHeight * coords.planetYOffset

                // Render Rashi number
                Box(
                    modifier = Modifier
                        .offset(x = rashiX - 12.dp, y = rashiY - 10.dp)
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rashiNo.toString(),
                        color = PureGoldenBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Render occupant planets list
                if (planets.isNotEmpty()) {
                    val planetText = planets.joinToString(" ")
                    Box(
                        modifier = Modifier
                            .offset(x = planetX - 45.dp, y = planetY - 15.dp)
                            .width(90.dp)
                            .height(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = planetText,
                            color = NaturalWarmBg,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .background(PureGoldenBrass, RoundedCornerShape(6.dp))
                                .border(1.dp, NaturalDeepBrownPoint.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            lineHeight = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SouthIndianKundliChart(
    safeHouses: List<HouseDetail>,
    modifier: Modifier = Modifier
) {
    // 4x4 Grid where outer 12 boxes represent signs Aries (1) to Pisces (12) clockwise
    // Layout placement indices of the grid:
    // Row 0: [Pisces(12), Aries(1), Taurus(2), Gemini(3)]
    // Row 1: [Aquarius(11), Core, Core, Cancer(4)]
    // Row 2: [Capricorn(10), Core, Core, Leo(5)]
    // Row 3: [Sagittarius(9), Scorpio(8), Libra(7), Virgo(6)]
    val cellRashiMapping = listOf(
        listOf(12, 1, 2, 3),
        listOf(11, -1, -1, 4),
        listOf(10, -1, -1, 5),
        listOf(9, 8, 7, 6)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(4.dp)
            .border(2.dp, PureGoldenBrass, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = SacredChamber,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..3) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0..3) {
                        val rashiNum = cellRashiMapping[row][col]
                        if (rashiNum == -1) {
                            // Center blank square
                            if (row == 1 && col == 1) {
                                Box(
                                    modifier = Modifier
                                        .weight(2f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "SOUTH INDIAN",
                                            color = PureGoldenBrass,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            text = "🕉️ CHART",
                                            color = PureGoldenBrass.copy(alpha = 0.7f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                            // Skip the other center indices as weight(2f) covers it
                        } else {
                            // Border Rashi Box
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, PureGoldenBrass.copy(alpha = 0.4f))
                                    .padding(4.dp)
                            ) {
                                // Rashi name/No label
                                val rNameShort = when (rashiNum) {
                                    1 -> "Mesha" 2 -> "Vrish" 3 -> "Mith" 4 -> "Kark"
                                    5 -> "Simh" 6 -> "Kany" 7 -> "Tula" 8 -> "Vris"
                                    9 -> "Dhan" 10 -> "Mak" 11 -> "Kum" 12 -> "Meen"
                                    else -> ""
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rNameShort,
                                        color = PureGoldenBrass.copy(alpha = 0.6f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = rashiNum.toString(),
                                        color = PureGoldenBrass,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                // Find plane occupant in this Rashi sign
                                val houseForThisRashi = safeHouses.find { it.rashiNumber == rashiNum }
                                val planetsList = houseForThisRashi?.planets ?: emptyList()

                                if (planetsList.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.Center)
                                            .padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = planetsList.joinToString(" "),
                                            color = NaturalWarmBg,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .background(PureGoldenBrass, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EastIndianKundliChart(
    safeHouses: List<HouseDetail>,
    modifier: Modifier = Modifier
) {
    // East Indian is another gorgeous traditional chart style consisting of a grid layout where:
    // Houses are divided symmetrically into diagonal triangles in quadrants.
    // Let's implement an elegant look for East Indian, represented of clean columns
    // displaying exactly which signs occupy which house of current divisional calculation!
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(4.dp)
            .border(2.dp, PureGoldenBrass, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = SacredChamber,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceAround) {
                Text(
                    text = "EAST INDIAN ALIGNMENT STATUS",
                    color = PureGoldenBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // 2 columns of 6 houses each, beautifully aligned with golden borders
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0..5) {
                            val house = safeHouses[i]
                            EastIndianHouseRow(house)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 6..11) {
                            val house = safeHouses[i]
                            EastIndianHouseRow(house)
                        }
                    }
                }

                Text(
                    text = "Lagna Rashi rules House 1, succeeding houses follow sequentially.",
                    color = PureGoldenBrass.copy(alpha = 0.5f),
                    fontSize = 8.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun EastIndianHouseRow(house: HouseDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PureGoldenBrass.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .background(PureGoldenBrass, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = house.houseNumber.toString(),
                color = Color.Black,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Rashi: ${house.rashiName}",
                color = PureGoldenBrass,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            if (house.planets.isNotEmpty()) {
                Text(
                    text = house.planets.joinToString(", "),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class HouseCoords(
    val rashiXOffset: Float,
    val rashiYOffset: Float,
    val planetXOffset: Float,
    val planetYOffset: Float
)

private fun getHouseTextCoords(houseNum: Int): HouseCoords {
    return when (houseNum) {
        1 -> HouseCoords(
            rashiXOffset = 0.50f, rashiYOffset = 0.17f,
            planetXOffset = 0.50f, planetYOffset = 0.32f
        )
        2 -> HouseCoords(
            rashiXOffset = 0.32f, rashiYOffset = 0.08f,
            planetXOffset = 0.28f, planetYOffset = 0.16f
        )
        3 -> HouseCoords(
            rashiXOffset = 0.08f, rashiYOffset = 0.32f,
            planetXOffset = 0.16f, planetYOffset = 0.25f
        )
        4 -> HouseCoords(
            rashiXOffset = 0.17f, rashiYOffset = 0.50f,
            planetXOffset = 0.32f, planetYOffset = 0.50f
        )
        5 -> HouseCoords(
            rashiXOffset = 0.08f, rashiYOffset = 0.68f,
            planetXOffset = 0.16f, planetYOffset = 0.75f
        )
        6 -> HouseCoords(
            rashiXOffset = 0.32f, rashiYOffset = 0.92f,
            planetXOffset = 0.28f, planetYOffset = 0.84f
        )
        7 -> HouseCoords(
            rashiXOffset = 0.50f, rashiYOffset = 0.83f,
            planetXOffset = 0.50f, planetYOffset = 0.68f
        )
        8 -> HouseCoords(
            rashiXOffset = 0.68f, rashiYOffset = 0.92f,
            planetXOffset = 0.72f, planetYOffset = 0.84f
        )
        9 -> HouseCoords(
            rashiXOffset = 0.92f, rashiYOffset = 0.68f,
            planetXOffset = 0.84f, planetYOffset = 0.75f
        )
        10 -> HouseCoords(
            rashiXOffset = 0.83f, rashiYOffset = 0.50f,
            planetXOffset = 0.68f, planetYOffset = 0.50f
        )
        11 -> HouseCoords(
            rashiXOffset = 0.92f, rashiYOffset = 0.32f,
            planetXOffset = 0.84f, planetYOffset = 0.25f
        )
        12 -> HouseCoords(
            rashiXOffset = 0.68f, rashiYOffset = 0.08f,
            planetXOffset = 0.72f, planetYOffset = 0.16f
        )
        else -> HouseCoords(0.5f, 0.5f, 0.5f, 0.5f)
    }
}
