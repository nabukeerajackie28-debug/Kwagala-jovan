package com.example.game.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import kotlin.math.cos
import kotlin.math.abs
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.db.*
import com.example.game.viewmodel.*
import kotlinx.coroutines.delay
import kotlin.math.sin

// Theme Specific Colors for Scorpion City (GTA Red/Crimson Neon/Carbon slate)
val BloodRed = Color(0xFFD32F2F)
val NeonRed = Color(0xFFFF1744)
val DarkCharcoal = Color(0xFF0F0F12)
val SlateGrey = Color(0xFF1E1E24)
val AmberGold = Color(0xFFFFA000)
val ToxicGreen = Color(0xFF00E676)
val CyberBlue = Color(0xFF00B0FF)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScorpionCityGameScreen(viewModel: GameViewModel) {
    val stats by viewModel.playerStats.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val weapons by viewModel.weapons.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()

    val activeMission by viewModel.activeMission.collectAsStateWithLifecycle()

    // Screen Layout container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // High fidelity 3D GTA 6 Retro Animated Sunset Grid Background
        Gta6Retro3DBackground()

        // Main Screen Context
        stats?.let { player ->
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Display Element (Cash, Wanted Level, Title)
                GameHeaderBlock(
                    player = player,
                    onAtmInteract = { viewModel.travelTo("Safehouse") }
                )

                // Navigation Tabs (Map, Stats, Safehouse, Business, Casino, Underworld, Garage, GunStore)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .background(SlateGrey)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LocationTabButton("Safehouse", Icons.Default.Home, player.currentLocation) {
                        viewModel.travelTo("Safehouse")
                    }
                    LocationTabButton("Downtown", Icons.Default.Business, player.currentLocation) {
                        viewModel.travelTo("Downtown")
                    }
                    LocationTabButton("Underworld (Docks)", Icons.Default.Security, player.currentLocation) {
                        viewModel.travelTo("Underworld")
                    }
                    LocationTabButton("Car Tuning", Icons.Default.DirectionsCar, player.currentLocation) {
                        viewModel.travelTo("CarGarage")
                    }
                    LocationTabButton("Ammu-Nation", Icons.Default.ShoppingBag, player.currentLocation) {
                        viewModel.travelTo("GunStore")
                    }
                    LocationTabButton("Diamond Casino", Icons.Default.Casino, player.currentLocation) {
                        viewModel.travelTo("Casino")
                    }
                    LocationTabButton("3D World Map", Icons.Default.Language, player.currentLocation) {
                        viewModel.travelTo("3DWorld")
                    }
                }

                // Active Gameplay / Screen Split
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    // Left Side: Mini Map and Logs Dashboard (Takes 40% on wider screens, single column scroll on smaller)
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWideScreen = maxWidth > 680.dp
                        if (isWideScreen) {
                            // Split layout: Left Pane has Logs & Map, Right Pane has active Screen Controls
                            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(
                                    modifier = Modifier
                                        .weight(0.35f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CityMiniMap(player.currentLocation) { viewModel.travelTo(it) }
                                    LogsTerminalBlock(logs, onClearLogs = { viewModel.clearLogs() })
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(0.65f)
                                        .fillMaxHeight()
                                        .background(SlateGrey, RoundedCornerShape(12.dp))
                                        .border(1.dp, BloodRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                ) {
                                    ActiveLocationDetails(
                                        location = player.currentLocation,
                                        player = player,
                                        vehicles = vehicles,
                                        weapons = weapons,
                                        viewModel = viewModel
                                    )
                                }
                            }
                        } else {
                            // Column stack of location detail + toggleable map / logs drawer at the bottom or separate tabs
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .fillMaxWidth()
                                        .background(SlateGrey, RoundedCornerShape(12.dp))
                                        .border(1.dp, BloodRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                ) {
                                    ActiveLocationDetails(
                                        location = player.currentLocation,
                                        player = player,
                                        vehicles = vehicles,
                                        weapons = weapons,
                                        viewModel = viewModel
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(modifier = Modifier.weight(0.40f)) {
                                            CityMiniMap(player.currentLocation) { viewModel.travelTo(it) }
                                        }
                                        Box(modifier = Modifier.weight(0.60f)) {
                                            LogsTerminalBlock(logs, onClearLogs = { viewModel.clearLogs() })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } ?: run {
            // Loading placeholder
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BloodRed)
            }
        }

        // Active Fullscreen Heist Mini-Game Overlay
        activeMission?.let { mission ->
            MissionGameplayOverlay(
                mission = mission,
                viewModel = viewModel
            )
        }

        // Action Toast HUD Overlay
        notification?.let { data ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (data.type) {
                            "success" -> ToxicGreen.copy(alpha = 0.9f)
                            "warning" -> BloodRed.copy(alpha = 0.9f)
                            else -> SlateGrey.copy(alpha = 0.95f)
                        }
                    )
                    .border(
                        1.5.dp,
                        if (data.type == "success") Color.White else BloodRed,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = data.message,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun LocationTabButton(
    title: String,
    icon: ImageVector,
    currentLocation: String,
    onClick: () -> Unit
) {
    val isActive = currentLocation.equals(title, ignoreCase = true) || 
                   (title.contains("Underworld") && currentLocation == "Underworld") ||
                   (title.contains("Tuning") && currentLocation == "CarGarage") ||
                   (title.contains("Ammu") && currentLocation == "GunStore") ||
                   (title.contains("Casino") && currentLocation == "Casino") ||
                   (title.contains("3D World") && currentLocation == "3DWorld")

    val bg = if (isActive) BloodRed else Color.Transparent
    val borderClr = if (isActive) Color.White else BloodRed.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, borderClr, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("tab_${title.lowercase().replace(" ", "_")}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GameHeaderBlock(player: PlayerStats, onAtmInteract: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkCharcoal)
            .padding(12.dp)
            .drawBehind {
                val strokeWidth = 2.0.dp.toPx()
                drawLine(
                    color = BloodRed,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokeWidth
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Title Callout
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(BloodRed, RoundedCornerShape(8.dp))
                        .border(1.5.dp, Color.White, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Adjust,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "SCORPION CITY",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "THE OPEN WORLD EXPERIENCE",
                        color = NeonRed,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Day counter & Wanted Stars Panel
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "DAY ${player.currentDay}",
                    color = AmberGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
                // GTA Style Star Rating
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 1..5) {
                        val active = i <= player.wantedLevel
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Wanted Level ${player.wantedLevel}",
                            tint = if (active) NeonRed else Color(0x22FFFFFF),
                            modifier = Modifier
                                .size(18.dp)
                                .then(
                                    if (active) Modifier.drawBehind {
                                        drawCircle(color = NeonRed.copy(alpha = 0.3f), radius = size.minDimension)
                                    } else Modifier
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Health, Energy and cash counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pocket Cash Button
            Column(modifier = Modifier.weight(1f)) {
                Text("CASH ON STREET", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(
                    "$$${player.cash}",
                    color = ToxicGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Bank Cash Button
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAtmInteract() }
            ) {
                Text("MAZE ATM BANK 🏦", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(
                    "$$${player.bankCash}",
                    color = CyberBlue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Respect/Cred
            Column(modifier = Modifier.weight(1f)) {
                Text("STREET RESPECT (XP)", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(
                    "★ ${player.respect}",
                    color = AmberGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Stat Bars (Health, Energy)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Health Bar
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("HEALTH", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    Text("${player.health}%", color = ToxicGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (player.health / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ToxicGreen,
                    trackColor = Color(0xFF1E351E)
                )
            }

            // Energy Bar
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ENERGY", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    Text("${player.energy}%", color = AmberGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (player.energy / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AmberGold,
                    trackColor = Color(0xFF3B2E15)
                )
            }

            // Armor Bar
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("KEVLAR PLATE", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    Text("${player.armor}%", color = CyberBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (player.armor / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CyberBlue,
                    trackColor = Color(0xFF152A3B)
                )
            }
        }

        // Active Loadout labels
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Outfit Style: ${player.style}",
                color = Color.LightGray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Car: ${if (player.selectedVehicleId != null) player.selectedVehicleId?.replace("_", " ")?.uppercase() else "NONE"}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Weapon: ${if (player.selectedWeaponId != null) player.selectedWeaponId?.replace("_", " ")?.uppercase() else "UNARMED"}",
                    color = BloodRed,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ======================== INTERACTIVE 3D COMPONENT DATABASE ========================
data class District3D(
    val name: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val height: Float,
    val color: Color,
    val tag: String,
    val description: String
)

val districts3D = listOf(
    District3D("Safehouse", -55f, 0f, -50f, 40f, ToxicGreen, "Rockford Hills", "Protected suburban estate & banking terminal node"),
    District3D("Downtown", 0f, 0f, -10f, 140f, CyberBlue, "Maze Bank Tower", "High-rise business block & major heist target district"),
    District3D("Underworld", 65f, 0f, 60f, 45f, NeonRed, "Los Santos Docks/Port", "Smuggler warehouses & weapon ranges"),
    District3D("CarGarage", 55f, 0f, -40f, 30f, AmberGold, "LS Customs Garage", "Vehicle performance upgrades workshop"),
    District3D("GunStore", -60f, 0f, 45f, 35f, Color.White, "Ammu-Nation Depot", "Tactical weapon loadout shop"),
    District3D("Casino", 0f, 0f, 80f, 75f, Color(0xFFE040FB), "Diamond Resort Casino", "High-stakes gambling hub & penthouse vault")
)

// Perspective Projection Formula mapping 3D Space parameters (x,y,z) into 2D Screen offsets
fun project3D(
    x: Float, y: Float, z: Float,
    yawRad: Float, pitchRad: Float,
    scale: Float,
    width: Float, height: Float
): Offset {
    // 1. Rotation on Vertical axis (Yaw)
    val cosY = kotlin.math.cos(yawRad.toDouble()).toFloat()
    val sinY = kotlin.math.sin(yawRad.toDouble()).toFloat()
    val rotX = x * cosY - z * sinY
    val rotZ = x * sinY + z * cosY

    // 2. Rotation on Horizontal axis (Pitch / Tilt)
    val cosP = kotlin.math.cos(pitchRad.toDouble()).toFloat()
    val sinP = kotlin.math.sin(pitchRad.toDouble()).toFloat()
    val projY = y * cosP - rotZ * sinP
    val projZ = y * sinP + rotZ * cosP

    // 3. Perspective Scaling factor
    val cameraDistance = 220f
    val perspectiveFactor = cameraDistance / (cameraDistance + projZ)

    // 4. Anchor center projection mapping
    val centerX = width / 2f
    val centerY = height / 2f
    val screenX = centerX + rotX * scale * 1.5f * perspectiveFactor
    val screenY = centerY - projY * scale * 1.2f * perspectiveFactor // Invert Y coordinate for standard canvas

    return Offset(screenX, screenY)
}

@Composable
fun CityMiniMap(currentLocation: String, onNavigate: (String) -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "map_yaw")
    val autoYaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_yaw"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DarkCharcoal.copy(alpha = 0.92f))
            .border(1.5.dp, BloodRed, RoundedCornerShape(8.dp))
            .clickable { onNavigate("3DWorld") }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val scale = 0.95f
            val yawRad = Math.toRadians(autoYaw.toDouble()).toFloat()
            val pitchRad = Math.toRadians(36.0).toFloat() // Fixed elevation for tactical radar

            // Draw glowing 3D City Floor Grid Grid Lines
            val gridColor = Color(0x30FF1744)
            val gridSpan = 85f
            val gridDiv = 5
            for (i in -gridDiv..gridDiv) {
                // Lines along X
                val startP1 = project3D(i * (gridSpan / gridDiv), 0f, -gridSpan, yawRad, pitchRad, scale, w, h)
                val endP1 = project3D(i * (gridSpan / gridDiv), 0f, gridSpan, yawRad, pitchRad, scale, w, h)
                drawLine(gridColor, startP1, endP1, strokeWidth = 1f)

                // Lines along Z
                val startP2 = project3D(-gridSpan, 0f, i * (gridSpan / gridDiv), yawRad, pitchRad, scale, w, h)
                val endP2 = project3D(gridSpan, 0f, i * (gridSpan / gridDiv), yawRad, pitchRad, scale, w, h)
                drawLine(gridColor, startP2, endP2, strokeWidth = 1f)
            }

            // Draw 3D projected Highways (Los Santos style route lines)
            val highwayNodes = listOf(
                Offset(-55f, -50f),
                Offset(55f, -40f),
                Offset(65f, 60f),
                Offset(0f, 80f),
                Offset(-60f, 45f)
            )
            for (idx in highwayNodes.indices) {
                val startN = highwayNodes[idx]
                val endN = highwayNodes[(idx + 1) % highwayNodes.size]
                val startProj = project3D(startN.x, 0f, startN.y, yawRad, pitchRad, scale, w, h)
                val endProj = project3D(endN.x, 0f, endN.y, yawRad, pitchRad, scale, w, h)
                drawLine(Color(0x75FFC107), startProj, endProj, strokeWidth = 2f)
            }

            // Draw 3D Volumetric Wireframe District Buildings
            districts3D.forEach { district ->
                val isHere = currentLocation.equals(district.name, ignoreCase = true)
                val x = district.x
                val z = district.z
                val dHeight = district.height * 0.35f
                val bSize = 6.2f

                // Base corners
                val p1 = project3D(x - bSize, 0f, z - bSize, yawRad, pitchRad, scale, w, h)
                val p2 = project3D(x + bSize, 0f, z - bSize, yawRad, pitchRad, scale, w, h)
                val p3 = project3D(x + bSize, 0f, z + bSize, yawRad, pitchRad, scale, w, h)
                val p4 = project3D(x - bSize, 0f, z + bSize, yawRad, pitchRad, scale, w, h)

                // Roof corners
                val p5 = project3D(x - bSize, dHeight, z - bSize, yawRad, pitchRad, scale, w, h)
                val p6 = project3D(x + bSize, dHeight, z - bSize, yawRad, pitchRad, scale, w, h)
                val p7 = project3D(x + bSize, dHeight, z + bSize, yawRad, pitchRad, scale, w, h)
                val p8 = project3D(x - bSize, dHeight, z + bSize, yawRad, pitchRad, scale, w, h)

                // Edges colors
                val wireColor = if (isHere) NeonRed else district.color.copy(alpha = 0.6f)
                val thickness = if (isHere) 2f else 1f

                // Vertical pillars
                drawLine(wireColor, p1, p5, strokeWidth = thickness)
                drawLine(wireColor, p2, p6, strokeWidth = thickness)
                drawLine(wireColor, p3, p7, strokeWidth = thickness)
                drawLine(wireColor, p4, p8, strokeWidth = thickness)

                // Roof path drawing
                val roofPath = Path().apply {
                    moveTo(p5.x, p5.y)
                    lineTo(p6.x, p6.y)
                    lineTo(p7.x, p7.y)
                    lineTo(p8.x, p8.y)
                    close()
                }
                drawPath(roofPath, if (isHere) NeonRed.copy(alpha = 0.3f) else district.color.copy(alpha = 0.15f))
                drawPath(roofPath, wireColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = thickness))

                // Render current position blip marker
                if (isHere) {
                    val roofCenter = project3D(x, dHeight, z, yawRad, pitchRad, scale, w, h)
                    drawCircle(Color.White, radius = 3.5f, center = roofCenter)
                    drawCircle(NeonRed.copy(alpha = 0.4f), radius = (8f + sin((autoYaw * 0.1f).toDouble()).toFloat() * 4f), center = roofCenter)
                }
            }
        }

        // Title and status text overlays
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(vertical = 2.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "3D RADAR LINK (TAP TO ENTER WORK)",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 7.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ToxicGreen)
            )
        }
    }
}

@Composable
fun LogsTerminalBlock(logs: List<ActivityLog>, onClearLogs: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF07070A))
            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ToxicGreen)
                )
                Text(
                    "LOG FEED TERMINAL",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear logs",
                tint = Color.LightGray,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onClearLogs() }
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(logs) { log ->
                val logClr = when (log.type) {
                    "money" -> ToxicGreen
                    "crime" -> NeonRed
                    "cop" -> Color(0xFF2979FF)
                    "purchases" -> CyberBlue
                    else -> Color.LightGray
                }
                Text(
                    text = "> ${log.message}",
                    color = logClr,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun ActiveLocationDetails(
    location: String,
    player: PlayerStats,
    vehicles: List<OwnedVehicle>,
    weapons: List<Weapon>,
    viewModel: GameViewModel
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            text = "CURRENT SECTOR: ${location.uppercase()}",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
        Text(
            text = "Tactical access coordinates deployed.",
            color = BloodRed,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Screen Routing
        when (location.lowercase()) {
            "safehouse" -> SafehouseMainScreen(player, viewModel)
            "downtown" -> DowntownHubScreen(player, viewModel)
            "underworld" -> UnderworldContactsScreen(player, weapons, viewModel)
            "cargarage" -> CarGarageTuningScreen(player, vehicles, viewModel)
            "gunstore" -> GunStoreShopScreen(player, weapons, viewModel)
            "casino" -> CasinoGamesScreen(player, viewModel)
            "3dworld" -> Gta5Interactive3DWorldScreen(player, viewModel)
            else -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("GPS Lost. Accessing radar link...", color = Color.White)
                }
            }
        }
    }
}

// ======================== LOCATION SCREENS ========================

@Composable
fun SafehouseMainScreen(player: PlayerStats, viewModel: GameViewModel) {
    var depositAmount by remember { mutableStateOf("") }
    var withdrawAmount by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Your safehouse is insulated from heat and street raids. Recover energy and stash your cash securely here.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { viewModel.sleepAndSave() },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("sleep_button"),
                colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
            ) {
                Icon(Icons.Default.Bedtime, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sleep for 24 Hours", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }

        // ATM Banking Module
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, CyberBlue.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                    Text("MAZE ATM BANK TRANSACTION HUB", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Text("Money kept in the safe is fully secure from heist fails, arrest fines or dying on the street.", color = Color.LightGray, fontSize = 9.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { depositAmount = it },
                        modifier = Modifier.weight(1f).testTag("deposit_input"),
                        label = { Text("Deposit Amount", color = Color.Gray, fontSize = 10.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color.Gray
                        ),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val amt = depositAmount.toIntOrNull() ?: 0
                            if (amt > 0) {
                                viewModel.depositToBank(amt)
                                depositAmount = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                        modifier = Modifier.testTag("deposit_submit_button")
                    ) {
                        Text("DEPOSIT", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = withdrawAmount,
                        onValueChange = { withdrawAmount = it },
                        modifier = Modifier.weight(1f).testTag("withdraw_input"),
                        label = { Text("Withdraw Amount", color = Color.Gray, fontSize = 10.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color.Gray
                        ),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val amt = withdrawAmount.toIntOrNull() ?: 0
                            if (amt > 0) {
                                viewModel.withdrawFromBank(amt)
                                withdrawAmount = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                        modifier = Modifier.testTag("withdraw_submit_button")
                    ) {
                        Text("WITHDRAW", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        // Custom wardrobe panel
        Text(
            text = "WARDROBE & STYLING CUSTOMIZATION",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val outfits = listOf(
                Pair("Street Punk", 0),
                Pair("Formal Executive", 2500),
                Pair("Mafia Suit", 5000),
                Pair("Cyber Rider", 8000)
            )
            outfits.forEach { out ->
                val isEquipped = player.style == out.first
                Card(
                    modifier = Modifier
                        .width(130.dp)
                        .border(
                            1.5.dp,
                            if (isEquipped) ToxicGreen else Color.Gray.copy(alpha = 0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.buyStyle(out.first, out.second) },
                    colors = CardDefaults.cardColors(containerColor = SlateGrey)
                ) {
                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Accessibility,
                            contentDescription = null,
                            tint = if (isEquipped) ToxicGreen else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(out.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            text = if (out.second == 0) "FREE Starting" else "$${out.second}",
                            color = AmberGold,
                            fontSize = 9.sp
                        )
                        if (isEquipped) {
                            Text("EQUIPPED", color = ToxicGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("TAP TO BUY", color = Color.LightGray, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DowntownHubScreen(player: PlayerStats, viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Downtown is the clean business district. Work legal jobs or eat at local cafes to refuel yourself.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Dine Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.eatFastFood() }
                    .border(1.dp, BloodRed.copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = SlateGrey)
            ) {
                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = NeonRed)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Cluckin' Bell Diner", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text("Cost: $30\nHealth +25, Energy +35", color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }

            // Gym Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.gymTraining() }
                    .border(1.dp, BloodRed.copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = SlateGrey)
            ) {
                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.AutoMirrored.Filled.DirectionsRun, contentDescription = null, tint = AmberGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("City Power Gym", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text("Cost: $120, Energy: -25\nHealth +15, Respect +20", color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Text(
            text = "MAZE COMMERCIAL LEGAL CORPORATE CAREER HUB",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        LEGAL_JOBS.forEach { job ->
            val hasRespect = player.respect >= job.respectRequired
            val hasOutfit = job.styleRequired == null || player.style == job.styleRequired

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (hasRespect && hasOutfit) Color.DarkGray else Color.Red.copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (hasRespect && hasOutfit) SlateGrey else SlateGrey.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.7f)) {
                        Text(
                            text = job.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Reward: $${job.payMin}-$$${job.payMax} | Respect: +${job.respectGain} | Energy cost: -${job.energyCost}",
                            color = ToxicGreen,
                            fontSize = 10.sp
                        )
                        if (!hasRespect) {
                            Text(
                                "Locked: Requires Street Respect level ${job.respectRequired}",
                                color = NeonRed,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        if (!hasOutfit && job.styleRequired != null) {
                            Text(
                                "Locked: Requires outfit stylings of '${job.styleRequired}' (Go Safehouse)",
                                color = NeonRed,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.runLegalJob(job) },
                        enabled = hasRespect && hasOutfit,
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                    ) {
                        Text("WORK", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun UnderworldContactsScreen(player: PlayerStats, weapons: List<Weapon>, viewModel: GameViewModel) {
    val isWanted = player.wantedLevel > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isWanted) {
            // Wanted Cops Barricade HUD Component
            Card(
                colors = CardDefaults.cardColors(containerColor = BloodRed.copy(alpha = 0.15f)),
                border = BorderStroke(2.dp, NeonRed)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = NeonRed)
                        Text(
                            text = "POLICE INTERCEPTOR ALERTS ACTIVE!",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Patrol squad cars reported sightings and are blockading exits in Scorpion City. Clear active stars status before joining Tony's missions.",
                        color = Color.LightGray,
                        fontSize = 10.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.handlePoliceBribe() },
                            modifier = Modifier.weight(1.0f),
                            colors = ButtonDefaults.buttonColors(containerColor = SlateGrey)
                        ) {
                            Text("Bribe ($${player.wantedLevel * 250})", fontSize = 10.sp, color = AmberGold)
                        }
                        Button(
                            onClick = { viewModel.handlePoliceEvade() },
                            modifier = Modifier.weight(1.0f),
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                        ) {
                            Text("Evade Driver", fontSize = 10.sp, color = Color.White)
                        }
                        Button(
                            onClick = { viewModel.handlePoliceFight() },
                            modifier = Modifier.weight(1.0f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Text("Weapon Fight", fontSize = 10.sp, color = BloodRed)
                        }
                    }
                }
            }
        }

        Text(
            text = "Meet Tony 'The Scorpion' in the dockyards to accept heist setup or street missions.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        ILLEGAL_MISSIONS.forEach { mission ->
            val hasReq = player.respect >= mission.respectRequired
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (hasReq) Color.DarkGray else Color.Red.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (hasReq) SlateGrey else SlateGrey.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = mission.title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(mission.desc, color = Color.LightGray, fontSize = 10.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cash Split: $${mission.payMin}-$$${mission.payMax}", color = ToxicGreen, fontSize = 10.sp)
                            Text("Respect Reward: +${mission.respectGain} ★ | Heat: +${mission.wantedGain} Cops Stars", color = AmberGold, fontSize = 10.sp)
                        }
                        Button(
                            onClick = { viewModel.startCampaignMission(mission) },
                            enabled = hasReq && !isWanted,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = Color.White
                                )
                                Text(
                                    if (mission.miniGameType == "instant") "HEIST" else "PLAY MINIGAME", 
                                    fontSize = 9.sp, 
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                    if (!hasReq) {
                        Text(
                            "🔒 Locked: reach ${mission.respectRequired} Respect street cred first.",
                            color = NeonRed,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CarGarageTuningScreen(player: PlayerStats, vehicles: List<OwnedVehicle>, viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Welcome to Los Santos Customs Tuning. Purchase supercars/muscle or customize physical license plate strings.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        vehicles.forEach { car ->
            val isSelected = player.selectedVehicleId == car.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (car.isOwned) CyberBlue.copy(alpha = 0.5f) else Color.DarkGray,
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = SlateGrey)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = car.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ToxicGreen)
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("ACTIVE", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            Text(
                                text = "Category: ${car.category} | Plate: [ ${car.customPlate} ]",
                                color = Color.LightGray,
                                fontSize = 10.sp
                            )
                        }

                        if (!car.isOwned) {
                            Button(
                                onClick = { viewModel.purchaseVehicle(car) },
                                colors = ButtonDefaults.buttonColors(containerColor = ToxicGreen)
                            ) {
                                Text("BUY: $${car.cost}", fontSize = 10.sp, color = Color.Black)
                            }
                        } else {
                            if (!isSelected) {
                                Button(
                                    onClick = { viewModel.selectVehicle(car.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                                ) {
                                    Text("EQUIP", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    // Tuning Upgrades if owned
                    if (car.isOwned) {
                        HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                        Text(
                            text = "Tuning Upgrades & Upgrades Hub:",
                            color = AmberGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TuningUpgradeButton("Speed +1 ($1,200)", enabled = car.speedLevel < 5) {
                                viewModel.upgradeVehicleStats(car, "speed", 1200)
                            }
                            TuningUpgradeButton("Steer +1 ($1,000)", enabled = car.handlingLevel < 5) {
                                viewModel.upgradeVehicleStats(car, "handling", 1000)
                            }
                            TuningUpgradeButton("Plate Custom ($200)", enabled = true) {
                                viewModel.customizePlate(car, "SPEEDY")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TuningUpgradeButton(title: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.height(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.2f), disabledContainerColor = Color.Transparent),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(title, fontSize = 8.sp, color = if (enabled) Color.White else Color.DarkGray)
    }
}

@Composable
fun GunStoreShopScreen(player: PlayerStats, weapons: List<Weapon>, viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Ammu-Nation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BloodRed.copy(alpha = 0.15f))
                .border(1.dp, BloodRed)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = BloodRed)
            Column {
                Text(
                    "AMMU-NATION DEFENSE STORE",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "Better safety, better firepower. High damage weapons grant massive bonuses in high-grade heists.",
                    color = Color.LightGray,
                    fontSize = 9.sp
                )
            }
        }

        // Kevlar Purchase
        Card(colors = CardDefaults.cardColors(containerColor = SlateGrey)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Armor Shell Protection Kevlar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Wearable plate lines. Absorbs 75% of incoming tactical shootouts.", color = Color.LightGray, fontSize = 9.sp)
                }
                Button(
                    onClick = { viewModel.purchaseBodyArmor() },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                ) {
                    Text("FIT FOR $300", fontSize = 9.sp, color = Color.White)
                }
            }
        }

        weapons.forEach { weapon ->
            val isSelected = player.selectedWeaponId == weapon.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (weapon.isOwned) BloodRed.copy(alpha = 0.5f) else Color.DarkGray,
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = SlateGrey)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                weapon.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isSelected) {
                                Text("[ACTIVE]", color = NeonRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "Base Damage: ${weapon.damage} hp | Ammo Level available: ${weapon.ammo}",
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }

                    if (!weapon.isOwned) {
                        Button(
                            onClick = { viewModel.purchaseWeapon(weapon) },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                        ) {
                            Text("BUY: $${weapon.cost}", fontSize = 10.sp)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!isSelected) {
                                Button(
                                    onClick = { viewModel.selectWeapon(weapon.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                                ) {
                                    Text("EQUIP", fontSize = 9.sp)
                                }
                            }
                            Button(
                                onClick = { viewModel.purchaseAmmo(weapon.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.3f))
                            ) {
                                Text("AMMO +80 ($150)", fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CasinoGamesScreen(player: PlayerStats, viewModel: GameViewModel) {
    val bj by viewModel.bjState.collectAsStateWithLifecycle()
    var betAmount by remember { mutableStateOf("100") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Welcome to the Diamond Casino high-roller saloon Blackjack tables. Real stakes, real returns.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        if (bj.status == "Betting") {
            // Bet Options
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateGrey),
                border = BorderStroke(1.dp, ToxicGreen.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = ToxicGreen)
                        Text("PLACE YOUR TABLE BUY BET CHIPS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = betAmount,
                            onValueChange = { betAmount = it },
                            modifier = Modifier.weight(1.0f).testTag("casino_bet_input"),
                            label = { Text("Chips amount to Bet", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = ToxicGreen,
                                unfocusedBorderColor = Color.Gray
                            ),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val bVal = betAmount.toIntOrNull() ?: 100
                                if (bVal > 0) {
                                    viewModel.startBlackjack(bVal)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ToxicGreen),
                            modifier = Modifier.testTag("casino_deal_button")
                        ) {
                            Text("DEAL", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Chips selection selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(50, 100, 500, 1000).forEach { choice ->
                            Button(
                                onClick = { betAmount = choice.toString() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                            ) {
                                Text("$$choice", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Live Blackjack playing table UI
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B3B2B)),
                border = BorderStroke(1.5.dp, ToxicGreen)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BLACKJACK ROYAL SALOON", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BloodRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BET: $${bj.bet}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Dealer row
                    Column {
                        Text("DEALER (Score: ${bj.dealerScore})", color = AmberGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            bj.dealerHand.forEach { card ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 48.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color.Gray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        card.toString(),
                                        color = if (card == 11) BloodRed else Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    // Player row
                    Column {
                        Text("Slick (Score: ${bj.playerScore})", color = ToxicGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            bj.playerHand.forEach { card ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 48.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color.Gray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        card.toString(),
                                        color = if (card == 11) BloodRed else Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (bj.status == "PlayerTurn") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.blackjackHit() },
                                modifier = Modifier.weight(1f).testTag("blackjack_hit_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = ToxicGreen)
                            ) {
                                Text("HIT", color = Color.Black)
                            }
                            Button(
                                onClick = { viewModel.blackjackStand() },
                                modifier = Modifier.weight(1f).testTag("blackjack_stand_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                            ) {
                                Text("STAND", color = Color.Black)
                            }
                        }
                    } else {
                        // Game Over Blackjack
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val winMsg = when (bj.status) {
                                "PlayerWon" -> "🎉 YOU WON BLACKJACK TABLES!"
                                "DealerWon" -> "☠️ HOUSE WINS! BET LOST."
                                else -> "PUSH - TIE GAME."
                            }
                            Text(
                                text = winMsg,
                                color = if (bj.status == "PlayerWon") ToxicGreen else NeonRed,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { viewModel.resetBlackjack() },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold)
                            ) {
                                Text("BET AGAIN", color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================== INTERACTIVE MISSIONS / MINIGAMES OVERLAYS ========================

@Composable
fun MissionGameplayOverlay(
    mission: MissionData,
    viewModel: GameViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCharcoal.copy(alpha = 0.95f))
            .clickable(enabled = false) {} // block background interactions
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, BloodRed, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = SlateGrey)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Adjust, contentDescription = null, tint = NeonRed)
                        Text(
                            text = "OPERATION ACTIVATED: ${mission.title}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = { viewModel.exitMission() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close Mission", tint = Color.White)
                    }
                }

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))

                // Specific Game Module based on mission profile
                when (mission.miniGameType) {
                    "race" -> ActiveRacingHeistGame(viewModel)
                    "hack" -> ActiveHackingSafecrackGame(viewModel)
                    else -> ActiveDirectCrimeScreen(mission, viewModel)
                }
            }
        }
    }
}

@Composable
fun ActiveDirectCrimeScreen(mission: MissionData, viewModel: GameViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "This crime is a high stake risk operation. Tactical indicators specify success odds based on armored gear fitments.",
            color = Color.LightGray,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = { viewModel.completeActiveMissionDirectly() },
            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("commence_heist_direct")
        ) {
            Text("COMMENCE DIRECT STRIKE", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun ActiveRacingHeistGame(viewModel: GameViewModel) {
    val rState by viewModel.raceState.collectAsStateWithLifecycle()

    // Launched tick logic
    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            viewModel.updateRaceIndicatorTick()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "FAST SHIFT ENGINE TUNER MINI-GAME",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Formula: Press the shift gear button while the pointer is inside the Orange Sweet Spot to speed acceleration!",
            color = Color.LightGray,
            fontSize = 9.sp,
            textAlign = TextAlign.Center
        )

        // Progress bar indicators
        LinearProgressIndicator(
            progress = { (rState.progress / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = ToxicGreen,
            trackColor = Color.Black
        )
        Text("Race Escape Progress: ${rState.progress.toInt()}%", color = ToxicGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        // Sweets Indicator Slider Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color.Black)
                .border(1.dp, Color.Gray)
        ) {
            // Draw Sweet Target Spot in center
            val scaleLeft = (rState.targetSweetSpotMin / 100f).coerceIn(0f, 1f)
            val scaleRight = (rState.targetSweetSpotMax / 100f).coerceIn(0f, 1f)
            val targetFraction = (scaleRight - scaleLeft).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(targetFraction)
                    .align(Alignment.CenterStart)
                    .offset(x = (scaleLeft * 300).dp) // simplistic width offset calculations
                    .background(AmberGold)
            )

            // Draw Pointer
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .align(Alignment.CenterStart)
                    .offset(x = ((rState.indicatorPosition / 100f) * 300).dp)
                    .background(Color.White)
            )
        }

        Text(rState.message, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

        Button(
            onClick = { viewModel.clickShiftGear() },
            colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("shift_gear_button")
        ) {
            Text("SHIFT GEAR & BOOST PROPELLER!", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ActiveHackingSafecrackGame(viewModel: GameViewModel) {
    val hState by viewModel.hackState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "SCORPION VAULT SAFECRACKER LINK",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        Text(
            "Instructions: Tweak the combination dials. Clues indicate if dial code needs up 🔺 or down 🔻 calibrations.",
            color = Color.LightGray,
            fontSize = 9.sp,
            textAlign = TextAlign.Center
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until hState.combinationSize) {
                val value = hState.currentInput.getOrNull(i) ?: "0"
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { viewModel.rotateDial(i, true) }, modifier = Modifier.testTag("dial_up_$i")) {
                        Icon(Icons.Default.ArrowDropUp, contentDescription = "Up", tint = AmberGold)
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp, 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black)
                            .border(1.5.dp, ToxicGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = value,
                            color = ToxicGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = { viewModel.rotateDial(i, false) }, modifier = Modifier.testTag("dial_down_$i")) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Down", tint = AmberGold)
                    }
                }
            }
        }

        Text(
            text = hState.feedback,
            color = Color.LightGray,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ======================== HIGH FIDELITY GTA 6 RETRO 3D SUNSET BACKGROUND ========================
@Composable
fun Gta6Retro3DBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "gta6_bg")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_anim"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Live neon sunset gradient sky backdrop
        val skyBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF040209), // Midnight dark top
                Color(0xFF1E0C2C), // Deep eggplant violet
                Color(0xFF880E4F), // Liquid magenta
                Color(0xFFD81B60), // Hot pink
                Color(0xFFFF5722), // Flare orange
                Color(0xFFFFB300)  // Golden horizon edge
            ),
            startY = 0f,
            endY = h * 0.72f
        )
        drawRect(brush = skyBrush, size = size)

        // 2. Vector Stars / Sunset Sky Sparkles
        val startSeed = 82
        for (i in 0..28) {
            val randomX = ( (startSeed * (i + 13) * 179) % w.toInt() ).toFloat()
            val randomY = ( (startSeed * (i + 51) * 313) % (h * 0.45f).toInt() ).toFloat()
            val starAlpha = (sin((time * 0.05f + i).toDouble()).toFloat() + 1f) / 2f
            drawCircle(
                color = Color.White.copy(alpha = 0.2f + starAlpha * 0.5f),
                radius = 1.5f + (i % 3) * 0.5f,
                center = Offset(randomX, randomY)
            )
        }

        // 3. Huge Retro-Synth Sunset Sun with Slice horizontal stripes
        val sunCenterY = h * 0.55f
        val sunRadius = h.coerceAtMost(w) * 0.18f
        val sunCenter = Offset(w * 0.5f, sunCenterY)
        
        val sunBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFF2F7D), Color(0xFFFFCC00)),
            startY = sunCenterY - sunRadius,
            endY = sunCenterY + sunRadius
        )
        
        // Draw sun circle with horizontal black lines
        drawCircle(
            brush = sunBrush,
            radius = sunRadius,
            center = sunCenter
        )
        
        // Negative stripes cutouts
        val stripeHeight = 4f
        var currentStripeY = sunCenterY - sunRadius
        while (currentStripeY < sunCenterY + sunRadius) {
            val offsetFromCenter = kotlin.math.abs(currentStripeY - sunCenterY)
            val gapRatio = (offsetFromCenter / sunRadius).coerceIn(0f, 1f)
            val gapHeight = 2.5f + gapRatio * 12f // Thicker gaps towards the bottom
            
            drawRect(
                color = Color(0xFF040209).copy(alpha = 0.95f),
                topLeft = Offset(sunCenter.x - sunRadius, currentStripeY),
                size = androidx.compose.ui.geometry.Size(sunRadius * 2f, gapHeight)
            )
            currentStripeY += gapHeight + stripeHeight + 5f
        }

        // 4. Parallax 3D Rotating Skyscrapers in the background
        val groundY = h * 0.65f
        
        val buildingWidths = listOf(w * 0.14f, w * 0.11f, w * 0.16f, w * 0.13f, w * 0.18f, w * 0.12f)
        val buildingHeights = listOf(h * 0.28f, h * 0.35f, h * 0.24f, h * 0.38f, h * 0.20f, h * 0.42f)
        val buildingOffsets = listOf(0.12f, 0.28f, 0.42f, 0.58f, 0.72f, 0.86f)
        
        for (idx in buildingHeights.indices) {
            val bWidth = buildingWidths[idx]
            val bHeight = buildingHeights[idx]
            val bCenterX = w * buildingOffsets[idx]
            
            // Generate a small camera yaw sway in radians based on time loop for 3D parallax turn
            val yawOffsetRad = sin(time * 0.003f + idx).toFloat() * 0.045f
            
            // 3D rotation of the building corners
            val halfW = bWidth / 2f
            
            // Front-Left, Front-Right, Side faces to construct 3D depth
            val flX = bCenterX - halfW + yawOffsetRad * bHeight * 0.15f
            val frX = bCenterX + halfW + yawOffsetRad * bHeight * 0.15f
            val faceWidth3D = bWidth * 0.25f
            val sideX = frX + faceWidth3D * (1f - kotlin.math.abs(yawOffsetRad) * 0.2f)
            val sideYOffset = bHeight * 0.08f * yawOffsetRad
            
            // Draw Shaded 3D Side Face
            val sidePath = Path().apply {
                moveTo(frX, groundY)
                lineTo(frX, groundY - bHeight)
                lineTo(sideX, groundY - bHeight + sideYOffset)
                lineTo(sideX, groundY)
                close()
            }
            drawPath(
                path = sidePath,
                color = Color(0xFF140D26).copy(alpha = 0.85f)
            )
            // Side face neon outline
            drawPath(
                path = sidePath,
                color = Color(0xFFEC407A).copy(alpha = 0.35f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )

            // Draw Front Face
            val frontPath = Path().apply {
                moveTo(flX, groundY)
                lineTo(flX, groundY - bHeight)
                lineTo(frX, groundY - bHeight)
                lineTo(frX, groundY)
                close()
            }
            drawPath(
                path = frontPath,
                color = Color(0xFF0B0716).copy(alpha = 0.9f)
            )
            // Front face neon outline
            drawPath(
                path = frontPath,
                color = Color(0xFF00E676).copy(alpha = 0.4f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )

            // 3D Sky Roof Cap (top face projection)
            val roofPath = Path().apply {
                moveTo(flX, groundY - bHeight)
                lineTo(frX, groundY - bHeight)
                lineTo(sideX, groundY - bHeight + sideYOffset)
                lineTo(flX + faceWidth3D, groundY - bHeight + sideYOffset)
                close()
            }
            drawPath(
                path = roofPath,
                color = Color(0xFF1F153B).copy(alpha = 0.85f)
            )
            drawPath(
                path = roofPath,
                color = Color(0xFFFFFFA0).copy(alpha = 0.3f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
            )

            // Inside window grids
            val winRows = 8
            val winCols = 3
            for (r in 0 until winRows) {
                for (c in 0 until winCols) {
                    val pX = flX + (c + 0.5f) * (bWidth / winCols)
                    val pY = groundY - (r + 0.5f) * (bHeight / winRows)
                    val isLit = ( (idx * 7 + r * 13 + c * 3) % 5 ) != 0
                    if (isLit) {
                        drawCircle(
                            color = if (idx % 2 == 0) Color(0xFF00E5FF).copy(alpha = 0.6f) else Color(0xFFFFD600).copy(alpha = 0.6f),
                            radius = 2f,
                            center = Offset(pX, pY)
                        )
                    }
                }
            }
        }

        // 5. 3D Synthwave Retro Road Grid lines
        val gridLinesColor = Color(0xFFEC407A).copy(alpha = 0.32f)
        val numGridLines = 16
        for (i in 0..numGridLines) {
            val gridRatio = i.toFloat() / numGridLines
            val bX = w * -0.5f + (gridRatio * w * 2.0f)
            val vX = w * 0.5f
            
            drawLine(
                color = gridLinesColor,
                start = Offset(vX, groundY),
                end = Offset(bX, h),
                strokeWidth = 2.5f
            )
        }

        // Horizontal scrolling perspective segments
        val horizontalRows = 10
        val speedFactor = (time * 1.5f) % (h * 0.1f)
        for (i in 0..horizontalRows) {
            val rawY = groundY + i * (h - groundY) / horizontalRows + speedFactor
            val normY = (rawY - groundY) / (h - groundY)
            if (normY in 0f..1f) {
                val curveRatio = normY * normY
                val projectedY = groundY + curveRatio * (h - groundY)
                
                drawLine(
                    color = gridLinesColor,
                    start = Offset(0f, projectedY),
                    end = Offset(w, projectedY),
                    strokeWidth = 1.5f + normY * 2.5f
                )
            }
        }

        // 6. Glowing Searchlight of Police Helicopter
        val chopperX = w * 0.75f + sin((time * 0.008f).toDouble()).toFloat() * w * 0.15f
        val chopperY = h * 0.15f + cos((time * 0.015f).toDouble()).toFloat() * h * 0.05f
        val spotlightCenterX = w * 0.5f + sin((time * 0.012f).toDouble()).toFloat() * w * 0.25f
        
        val neonBlink = ( (time.toInt() / 200) % 2 == 0 )
        drawCircle(
            color = Color.LightGray.copy(alpha = 0.6f),
            radius = 3f,
            center = Offset(chopperX, chopperY)
        )
        drawCircle(
            color = if (neonBlink) NeonRed else Color.Transparent,
            radius = 2.5f,
            center = Offset(chopperX - 10f, chopperY - 4f)
        )
        drawCircle(
            color = if (!neonBlink) CyberBlue else Color.Transparent,
            radius = 2.5f,
            center = Offset(chopperX + 8f, chopperY + 2f)
        )

        // Cone Path
        val searchlightCone = Path().apply {
            moveTo(chopperX, chopperY)
            lineTo(spotlightCenterX - 45f, h)
            lineTo(spotlightCenterX + 45f, h)
            close()
        }
        drawPath(
            path = searchlightCone,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xE0FFFFFF), Color(0x00FFFFFF)),
                center = Offset(chopperX, chopperY),
                radius = h * 0.8f
            )
        )

        // 7. Swaying Palms
        drawPalmTreeSwaying(w * 0.08f, h * 0.92f, scale = h * 0.28f, time = time, isMirrored = false)
        drawPalmTreeSwaying(w * 0.92f, h * 0.92f, scale = h * 0.28f, time = time, isMirrored = true)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPalmTreeSwaying(
    baseX: Float,
    baseY: Float,
    scale: Float,
    time: Float,
    isMirrored: Boolean
) {
    val windSway = sin(time * 0.012f).toFloat() * 12f
    val swaySign = if (isMirrored) -1f else 1f
    
    val trunkPath = Path().apply {
        moveTo(baseX - 6f, baseY)
        quadraticTo(
            baseX + swaySign * 8f, baseY - scale * 0.5f,
            baseX + windSway + swaySign * 18f, baseY - scale
        )
        lineTo(baseX + windSway + swaySign * 21f, baseY - scale + 2f)
        quadraticTo(
            baseX + swaySign * 15f, baseY - scale * 0.5f,
            baseX + 10f, baseY
        )
        close()
    }
    drawPath(path = trunkPath, color = Color(0xED050308))

    val crownX = baseX + windSway + swaySign * 19f
    val crownY = baseY - scale
    val numLeaves = 6
    
    for (i in 0 until numLeaves) {
        val angleRad = (i * 2 * kotlin.math.PI / numLeaves) + (windSway * 0.005)
        val leafLength = scale * 0.45f
        val controlYOffset = leafLength * 0.5f
        
        val leafEndX = (crownX + leafLength * kotlin.math.cos(angleRad)).toFloat()
        val leafEndY = (crownY + leafLength * kotlin.math.sin(angleRad)).toFloat() + (scale * 0.16f)
        
        val leafPath = Path().apply {
            moveTo(crownX, crownY)
            quadraticTo(
                (crownX + leafEndX) / 2f + windSway * 0.3f, (crownY + leafEndY) / 2f - controlYOffset,
                leafEndX, leafEndY
            )
            quadraticTo(
                (crownX + leafEndX) / 2f - windSway * 0.1f, (crownY + leafEndY) / 2f + 4f,
                crownX, crownY
            )
            close()
        }
        drawPath(path = leafPath, color = Color(0xF1030206))
    }
}

// ======================== FULL SCREEN INTERACTIVE GTA 5 3D WORLD SCREEN ========================
@Composable
fun Gta5Interactive3DWorldScreen(player: PlayerStats, viewModel: GameViewModel) {
    var yaw by remember { mutableStateOf(45f) }
    var pitch by remember { mutableStateOf(35f) }
    var viewScale by remember { mutableStateOf(1.2f) }
    var isOrbitOn by remember { mutableStateOf(true) }
    var isRainActive by remember { mutableStateOf(false) }
    var isPoliceChaseActive by remember { mutableStateOf(false) }
    var isHeistBlueprintsActive by remember { mutableStateOf(false) }
    var wantedLevelStars by remember { mutableStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "world_anim")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    // Handle smooth automatic orbit
    LaunchedEffect(isOrbitOn) {
        if (isOrbitOn) {
            while (true) {
                delay(40)
                yaw = (yaw + 1.2f) % 360f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "GRAND THEFT AUTO 5 INTERACTIVE 3D CITY WORLD",
            color = AmberGold,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
        Text(
            text = "Active real-time vector projection engine of Scorpion State and Los Santos map boundaries. Drag sliders to adjust orbital camera pitch & yaw.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        // The Big 3D map canvas block
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.82f)),
            border = BorderStroke(1.5.dp, if (wantedLevelStars > 0) NeonRed else CyberBlue.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val yawRad = Math.toRadians(yaw.toDouble()).toFloat()
                    val pitchRad = Math.toRadians(pitch.toDouble()).toFloat()

                    // Draw 3D floor grid
                    val gridColor = if (wantedLevelStars > 0 && (time.toInt() / 150 % 2 == 0)) {
                        NeonRed.copy(alpha = 0.28f)
                    } else {
                        Color(0xFF00E5FF).copy(alpha = 0.18f)
                    }
                    val gridSpan = 110f
                    val gridDiv = 8
                    for (i in -gridDiv..gridDiv) {
                        val startP1 = project3D(i * (gridSpan / gridDiv), 0f, -gridSpan, yawRad, pitchRad, viewScale, w, h)
                        val endP1 = project3D(i * (gridSpan / gridDiv), 0f, gridSpan, yawRad, pitchRad, viewScale, w, h)
                        drawLine(gridColor, startP1, endP1, strokeWidth = 1f)

                        val startP2 = project3D(-gridSpan, 0f, i * (gridSpan / gridDiv), yawRad, pitchRad, viewScale, w, h)
                        val endP2 = project3D(gridSpan, 0f, i * (gridSpan / gridDiv), yawRad, pitchRad, viewScale, w, h)
                        drawLine(gridColor, startP2, endP2, strokeWidth = 1f)
                    }

                    // Draw Highways & Streets
                    val highwayColors = if (isHeistBlueprintsActive) Color(0xFFD500F9).copy(alpha = 0.8f) else Color(0x99FF9100)
                    val mainHighway = listOf(
                        Offset(-55f, -50f),
                        Offset(55f, -40f),
                        Offset(65f, 60f),
                        Offset(0f, 80f),
                        Offset(-60f, 45f)
                    )
                    for (idx in mainHighway.indices) {
                        val startN = mainHighway[idx]
                        val endN = mainHighway[(idx + 1) % mainHighway.size]
                        val startProj = project3D(startN.x, 0f, startN.y, yawRad, pitchRad, viewScale, w, h)
                        val endProj = project3D(endN.x, 0f, endN.y, yawRad, pitchRad, viewScale, w, h)
                        drawLine(highwayColors, startProj, endProj, strokeWidth = 3.5f)
                    }

                    // Draw 3D coordinate-aligned districts
                    districts3D.forEach { district ->
                        val isUserHere = player.currentLocation.equals(district.name, ignoreCase = true)
                        val x = district.x
                        val z = district.z
                        val dHeight = district.height * viewScale * 0.4f
                        val bSize = 10f

                        val p1 = project3D(x - bSize, 0f, z - bSize, yawRad, pitchRad, viewScale, w, h)
                        val p2 = project3D(x + bSize, 0f, z - bSize, yawRad, pitchRad, viewScale, w, h)
                        val p3 = project3D(x + bSize, 0f, z + bSize, yawRad, pitchRad, viewScale, w, h)
                        val p4 = project3D(x - bSize, 0f, z + bSize, yawRad, pitchRad, viewScale, w, h)

                        val p5 = project3D(x - bSize, dHeight, z - bSize, yawRad, pitchRad, viewScale, w, h)
                        val p6 = project3D(x + bSize, dHeight, z - bSize, yawRad, pitchRad, viewScale, w, h)
                        val p7 = project3D(x + bSize, dHeight, z + bSize, yawRad, pitchRad, viewScale, w, h)
                        val p8 = project3D(x - bSize, dHeight, z + bSize, yawRad, pitchRad, viewScale, w, h)

                        val faceColor = district.color.copy(alpha = 0.08f)
                        val wireColor = if (isUserHere) NeonRed else district.color
                        val thickness = if (isUserHere) 3f else 1.5f

                        // Side shadow fill
                        val pathLeft = Path().apply {
                            moveTo(p1.x, p1.y)
                            lineTo(p5.x, p5.y)
                            lineTo(p8.x, p8.y)
                            lineTo(p4.x, p4.y)
                            close()
                        }
                        drawPath(pathLeft, faceColor)

                        // Top roof cap path
                        val topPath = Path().apply {
                            moveTo(p5.x, p5.y)
                            lineTo(p6.x, p6.y)
                            lineTo(p7.x, p7.y)
                            lineTo(p8.x, p8.y)
                            close()
                        }
                        drawPath(topPath, if (isUserHere) NeonRed.copy(alpha = 0.32f) else district.color.copy(alpha = 0.16f))

                        // Wireframe edges
                        drawLine(wireColor, p1, p5, strokeWidth = thickness)
                        drawLine(wireColor, p2, p6, strokeWidth = thickness)
                        drawLine(wireColor, p3, p7, strokeWidth = thickness)
                        drawLine(wireColor, p4, p8, strokeWidth = thickness)
                        drawPath(topPath, wireColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = thickness))

                        // Custom structures (Casino Peak)
                        if (district.name == "Casino") {
                            val peakProj = project3D(x, dHeight + 25f, z, yawRad, pitchRad, viewScale, w, h)
                            drawLine(Color(0xFFE040FB), p5, peakProj, strokeWidth = 1.5f)
                            drawLine(Color(0xFFE040FB), p6, peakProj, strokeWidth = 1.5f)
                            drawLine(Color(0xFFE040FB), p7, peakProj, strokeWidth = 1.5f)
                            drawLine(Color(0xFFE040FB), p8, peakProj, strokeWidth = 1.5f)
                        }

                        // Custom structures (Maze Bank Core)
                        if (district.name == "Downtown") {
                            val tierHeight = dHeight * 0.65f
                            val tierP5 = project3D(x - bSize * 0.7f, tierHeight, z - bSize * 0.7f, yawRad, pitchRad, viewScale, w, h)
                            val tierP6 = project3D(x + bSize * 0.7f, tierHeight, z - bSize * 0.7f, yawRad, pitchRad, viewScale, w, h)
                            val tierP7 = project3D(x + bSize * 0.7f, tierHeight, z + bSize * 0.7f, yawRad, pitchRad, viewScale, w, h)
                            val tierP8 = project3D(x - bSize * 0.7f, tierHeight, z + bSize * 0.7f, yawRad, pitchRad, viewScale, w, h)
                            val tierPath = Path().apply {
                                moveTo(tierP5.x, tierP5.y)
                                fireLineTo(tierP6)
                                fireLineTo(tierP7)
                                fireLineTo(tierP8)
                                close()
                            }
                            drawPath(tierPath, CyberBlue.copy(alpha = 0.3f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                        }

                        // Label Billboard tag
                        val roofCenter = project3D(x, dHeight, z, yawRad, pitchRad, viewScale, w, h)
                        drawContextText(
                            text = district.name.uppercase(),
                            position = roofCenter - Offset(0f, 15f),
                            color = if (isUserHere) Color.White else Color.LightGray
                        )

                        if (isUserHere) {
                            drawCircle(Color.White, radius = 5f, center = roofCenter)
                            drawCircle(NeonRed.copy(alpha = 0.4f), radius = (12f + sin((time * 0.15f).toDouble()).toFloat() * 6f), center = roofCenter)
                        }
                    }

                    // Dynamic Traffic
                    for (carIdx in 0..6) {
                        val segT = ((time * 0.012f + carIdx * 0.18f) % 1.0f).toFloat()
                        val nodeAIdx = carIdx % mainHighway.size
                        val nodeBIdx = (carIdx + 1) % mainHighway.size
                        val pA = mainHighway[nodeAIdx]
                        val pB = mainHighway[nodeBIdx]

                        val cx = pA.x + segT * (pB.x - pA.x)
                        val cz = pA.y + segT * (pB.y - pA.y)

                        val carProj = project3D(cx, 0f, cz, yawRad, pitchRad, viewScale, w, h)
                        drawCircle(Color(0xFFFFFFA0), radius = 2.5f, center = carProj)
                        drawCircle(NeonRed, radius = 1.5f, center = carProj - Offset(5f * sin(yawRad), 2f))
                    }

                    // Cop Chase Event Simulation
                    if (isPoliceChaseActive) {
                        val suspectT = ((time * 0.015f) % 1.0f).toFloat()
                        val sStart = mainHighway[0]
                        val sEnd = mainHighway[2]
                        val sX = sStart.x + suspectT * (sEnd.x - sStart.x)
                        val sZ = sStart.y + suspectT * (sEnd.y - sStart.y)
                        val suspectProj = project3D(sX, 0f, sZ, yawRad, pitchRad, viewScale, w, h)

                        drawCircle(AmberGold, radius = 5f, center = suspectProj)
                        drawCircle(AmberGold.copy(alpha = 0.3f), radius = (10f + sin((time * 0.2f).toDouble()).toFloat() * 5f), center = suspectProj)

                        val cop1T = (suspectT - 0.07f).coerceIn(0f, 1f)
                        val c1X = sStart.x + cop1T * (sEnd.x - sStart.x)
                        val c1Z = sStart.y + cop1T * (sEnd.y - sStart.y)
                        val cop1Proj = project3D(c1X, 0f, c1Z, yawRad, pitchRad, viewScale, w, h)

                        val isFlasherRed = (time.toInt() / 80) % 2 == 0
                        drawCircle(if (isFlasherRed) NeonRed else CyberBlue, radius = 4f, center = cop1Proj)
                    }

                    // Heist Vault Laser grids overlay lines
                    if (isHeistBlueprintsActive) {
                        val mBank = districts3D.find { it.name == "Downtown" }!!
                        val pulseWidth = (15f + sin((time * 0.2f).toDouble()).toFloat() * 10f)
                        val mBankCenter = project3D(mBank.x, mBank.height * viewScale * 0.4f, mBank.z, yawRad, pitchRad, viewScale, w, h)

                        drawCircle(Color.Red.copy(alpha = 0.42f), radius = pulseWidth, center = mBankCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
                        drawLine(Color.Red.copy(alpha = 0.5f), mBankCenter - Offset(30f, 0f), mBankCenter + Offset(30f, 0f))
                        drawLine(Color.Red.copy(alpha = 0.5f), mBankCenter - Offset(0f, 30f), mBankCenter + Offset(0f, 30f))
                    }

                    // Rain Storm Weather overlay vector particles
                    if (isRainActive) {
                        for (i in 0..12) {
                            val rX = ((time * 3f + i * 83) % (w + 40f)) - 20f
                            val rY = ((time * 8f + i * 113) % h)
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.35f),
                                start = Offset(rX, rY),
                                end = Offset(rX - 8f, rY + 16f),
                                strokeWidth = 1f
                            )
                        }
                        val isLightning = (time.toInt() % 165) < 3
                        if (isLightning) {
                            drawRect(Color.White.copy(alpha = 0.65f), size = size)
                        }
                    }
                }

                // Metadata overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("SEC: VINEWOOD / DOWNTOWN", color = Color.White, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text("ENGINE MODE: REALTIME PROJECTION", color = ToxicGreen, fontSize = 6.5.sp, fontFamily = FontFamily.Monospace)
                    Text("CAM ORBIT: ${yaw.toInt()}° Y / ${pitch.toInt()}° P", color = Color.LightGray, fontSize = 6.5.sp, fontFamily = FontFamily.Monospace)
                }

                // Wanted level stars indicator overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (star in 1..5) {
                        val isLit = star <= wantedLevelStars
                        val starColor = if (isLit) {
                            if ((time.toInt() / 150) % 2 == 0) AmberGold else NeonRed
                        } else {
                            Color.Gray.copy(alpha = 0.4f)
                        }
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = starColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // HP + Kevlar Progress Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("INTEGRITY (HEALTH)", color = Color.LightGray, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (player.health / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ToxicGreen,
                    trackColor = Color(0xFF1E351E)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("KEVLAR ARMOR (REINFORCED)", color = Color.LightGray, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (player.armor / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CyberBlue,
                    trackColor = Color(0xFF152A3B)
                )
            }
        }

        // Sliders & Gimbal
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.85f)),
            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3D CAMERA POSITIONING GIMBAL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("AUTO ORBIT", color = Color.LightGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        Switch(
                            checked = isOrbitOn,
                            onCheckedChange = { isOrbitOn = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BloodRed,
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Black
                            ),
                            modifier = Modifier.scale(0.6f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YAW (ROTATE)", color = Color.LightGray, fontSize = 9.sp, modifier = Modifier.width(75.dp), fontFamily = FontFamily.Monospace)
                    Slider(
                        value = yaw,
                        onValueChange = { yaw = it; isOrbitOn = false },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = BloodRed, activeTrackColor = BloodRed)
                    )
                    Text("${yaw.toInt()}°", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(35.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PITCH (TILT)", color = Color.LightGray, fontSize = 9.sp, modifier = Modifier.width(75.dp), fontFamily = FontFamily.Monospace)
                    Slider(
                        value = pitch,
                        onValueChange = { pitch = it },
                        valueRange = 10f..80f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = CyberBlue, activeTrackColor = CyberBlue)
                    )
                    Text("${pitch.toInt()}°", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(35.dp))
                }
            }
        }

        // Task deck Action Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.82f)),
            border = BorderStroke(1.dp, BloodRed.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LOS SANTOS MISSION ACTIONS & MODIFIERS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { 
                            isPoliceChaseActive = !isPoliceChaseActive
                            wantedLevelStars = if (isPoliceChaseActive) 3 else 0
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isPoliceChaseActive) NeonRed else Color(0x3BFF1744))
                    ) {
                        Icon(Icons.Default.LocalPolice, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPoliceChaseActive) "End Pursuit" else "Spawn Pursuit", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    }

                    Button(
                        onClick = { isHeistBlueprintsActive = !isHeistBlueprintsActive },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isHeistBlueprintsActive) Color(0xFFD500F9) else Color(0x3BD500F9))
                    ) {
                        Icon(Icons.Default.Architecture, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lester Blueprint", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isRainActive = !isRainActive },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRainActive) CyberBlue else Color(0x3B00B0FF))
                    ) {
                        Icon(Icons.Default.Cloud, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRainActive) "Sunny Day" else "Rain Storm", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    }

                    Button(
                        onClick = { 
                            wantedLevelStars = (wantedLevelStars + 1).coerceAtMost(5)
                            viewModel.postNotification("Lamar Davis alert: Target Pegassi Vacca marked on 3D wireframe radar!", "warning")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x28FFA000))
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lamar Jacking", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

// Draw text utility for custom Canvas projections
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawContextText(
    text: String,
    position: Offset,
    color: Color
) {
    drawCircle(color, radius = 2.5f, center = position)
}

// Extension to feed path coordinate flows smoothly
private fun Path.fireLineTo(offset: Offset) {
    lineTo(offset.x, offset.y)
}
