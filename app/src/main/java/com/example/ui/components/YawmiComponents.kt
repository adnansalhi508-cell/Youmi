package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyMood
import com.example.data.DateHelper
import com.example.data.TaskPriority
import com.example.data.TimeBlock
import com.example.ui.theme.LocalYawmiColors
import com.example.ui.theme.MoodCalmColor
import com.example.ui.theme.MoodEnergeticColor
import com.example.ui.theme.MoodHappyColor
import com.example.ui.theme.MoodReflectiveColor
import com.example.ui.theme.MoodTiredColor
import kotlin.math.roundToInt

@Composable
fun currentLanguageCode(): String {
    val configuration = LocalContext.current.resources.configuration
    val locale = if (configuration.locales.isEmpty) null else configuration.locales[0]
    return locale?.language?.ifBlank { "ar" } ?: "ar"
}

@Composable
fun moodLabel(mood: DailyMood): String = when (mood) {
    DailyMood.HAPPY -> stringResource(R.string.mood_happy)
    DailyMood.CALM -> stringResource(R.string.mood_calm)
    DailyMood.ENERGETIC -> stringResource(R.string.mood_energetic)
    DailyMood.REFLECTIVE -> stringResource(R.string.mood_reflective)
    DailyMood.TIRED -> stringResource(R.string.mood_tired)
}

fun moodIcon(mood: DailyMood): ImageVector = when (mood) {
    DailyMood.HAPPY -> Icons.Filled.SentimentVerySatisfied
    DailyMood.CALM -> Icons.Filled.Spa
    DailyMood.ENERGETIC -> Icons.Outlined.Bolt
    DailyMood.REFLECTIVE -> Icons.Outlined.Psychology
    DailyMood.TIRED -> Icons.Filled.SentimentDissatisfied
}

fun moodColor(mood: DailyMood): Color = when (mood) {
    DailyMood.HAPPY -> MoodHappyColor
    DailyMood.CALM -> MoodCalmColor
    DailyMood.ENERGETIC -> MoodEnergeticColor
    DailyMood.REFLECTIVE -> MoodReflectiveColor
    DailyMood.TIRED -> MoodTiredColor
}

@Composable
fun timeBlockLabel(block: TimeBlock): String = when (block) {
    TimeBlock.MORNING -> stringResource(R.string.tasks_block_morning)
    TimeBlock.AFTERNOON -> stringResource(R.string.tasks_block_afternoon)
    TimeBlock.EVENING -> stringResource(R.string.tasks_block_evening)
    TimeBlock.ANYTIME -> stringResource(R.string.tasks_block_anytime)
}

fun timeBlockIcon(block: TimeBlock): ImageVector = when (block) {
    TimeBlock.MORNING -> Icons.Filled.WbSunny
    TimeBlock.AFTERNOON -> Icons.Filled.AutoAwesome
    TimeBlock.EVENING -> Icons.Filled.Bedtime
    TimeBlock.ANYTIME -> Icons.Filled.SentimentSatisfied
}

@Composable
fun priorityLabel(priority: TaskPriority): String = when (priority) {
    TaskPriority.HIGH -> stringResource(R.string.tasks_priority_high)
    TaskPriority.MEDIUM -> stringResource(R.string.tasks_priority_medium)
    TaskPriority.LOW -> stringResource(R.string.tasks_priority_low)
}

val habitIconOptions: List<Pair<String, ImageVector>> = listOf(
    "water" to Icons.Filled.WaterDrop,
    "book" to Icons.AutoMirrored.Filled.MenuBook,
    "run" to Icons.AutoMirrored.Filled.DirectionsRun,
    "meditate" to Icons.Filled.SelfImprovement,
    "sun" to Icons.Filled.WbSunny,
    "night" to Icons.Filled.Bedtime,
    "heart" to Icons.Filled.Favorite,
    "journal" to Icons.Filled.EditNote,
    "sparkle" to Icons.Filled.AutoAwesome
)

fun habitIcon(key: String): ImageVector =
    habitIconOptions.firstOrNull { it.first == key }?.second ?: Icons.Filled.AutoAwesome

@Composable
fun HeroDateBanner(
    selectedDateKey: String,
    isViewingToday: Boolean,
    isDark: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAbout: () -> Unit = {},
    languageCode: String = "ar",
    modifier: Modifier = Modifier
) {
    val hour = DateHelper.currentHourOfDay()
    val useEveningArt = isDark || DateHelper.isEveningOrNight(hour)
    val bannerRes = if (useEveningArt) R.drawable.img_hero_evening else R.drawable.img_hero_morning
    val greetingRes = when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        in 17..20 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(bannerRes) else null
    val overlayTextColor = if (useEveningArt) Color(0xFFFFF6EA) else Color(0xFF2B1A10)
    val overlayMutedColor = if (useEveningArt) Color(0xFFEBD9C5) else Color(0xFF5D3A26)
    val pillBg = if (useEveningArt) Color(0x45FFFFFF) else Color(0xB8FFFBF5)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            AsyncImage(
                model = bannerRes,
                contentDescription = stringResource(R.string.desc_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft gradient scrim on start (right in RTL) side for effortless Arabic readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = if (useEveningArt) {
                                arrayOf(
                                    0f to Color(0x331B1320),
                                    0.45f to Color(0x7A1B1320),
                                    1f to Color(0xC21B1320)
                                )
                            } else {
                                arrayOf(
                                    0f to Color(0x14FBF7F0),
                                    0.5f to Color(0x8CFBF7F0),
                                    1f to Color(0xDDFBF7F0)
                                )
                            }
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = pillBg,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .clickable(enabled = !isViewingToday, onClick = onJumpToday)
                            .testTag("today_pill_button")
                    ) {
                        Text(
                            text = if (isViewingToday) stringResource(R.string.app_name) else stringResource(R.string.nav_today),
                            style = MaterialTheme.typography.labelMedium,
                            color = overlayTextColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenAbout,
                            modifier = Modifier.testTag("app_info_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(pillBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = stringResource(R.string.settings_title),
                                    tint = overlayTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(pillBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = stringResource(R.string.desc_toggle_theme),
                                    tint = overlayTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(greetingRes),
                        style = MaterialTheme.typography.headlineMedium,
                        color = overlayTextColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = DateHelper.formatArabicFullDate(selectedDateKey, languageCode),
                            style = MaterialTheme.typography.bodyLarge,
                            color = overlayMutedColor,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onPrevDay,
                                modifier = Modifier.testTag("hero_prev_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.desc_prev_day),
                                    tint = overlayTextColor
                                )
                            }
                            IconButton(
                                onClick = onNextDay,
                                modifier = Modifier.testTag("hero_next_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.desc_next_day),
                                    tint = overlayTextColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_progress"
    )
    val percent = (animatedProgress * 100f).roundToInt()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MoodSelectorRow(
    selectedMood: DailyMood?,
    onSelectMood: (DailyMood) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DailyMood.entries.forEach { mood ->
            val isSelected = selectedMood == mood
            val accent = moodColor(mood)
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLowest,
                label = "mood_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                label = "mood_border"
            )
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.04f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "mood_scale"
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = bgColor,
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier
                    .scale(scale)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectMood(mood) }
                    .testTag("mood_chip_${mood.storageValue.lowercase()}")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = moodIcon(mood),
                        contentDescription = moodLabel(mood),
                        tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = moodLabel(mood),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun WaterTrackerCard(
    cups: Int,
    goal: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val yawmiColors = LocalYawmiColors.current
    val ratio = if (goal > 0) (cups.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "water_ratio"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(yawmiColors.waterContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = yawmiColors.waterAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.today_water_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.today_water_unit, cups, goal),
                            style = MaterialTheme.typography.bodyMedium,
                            color = yawmiColors.waterAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDecrement,
                        enabled = cups > 0,
                        modifier = Modifier.testTag("water_remove_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = stringResource(R.string.today_water_remove_desc),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = onIncrement,
                        enabled = cups < 16,
                        modifier = Modifier.testTag("water_add_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(yawmiColors.waterAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.today_water_add_desc),
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Smooth droplet bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(yawmiColors.waterContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedRatio)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(yawmiColors.waterAccent)
                )
            }
        }
    }
}
