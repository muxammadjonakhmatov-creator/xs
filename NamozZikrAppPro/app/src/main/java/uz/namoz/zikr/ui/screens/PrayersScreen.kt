package uz.namoz.zikr.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.namoz.zikr.domain.PrayerType
import uz.namoz.zikr.ui.state.MainUiState
import uz.namoz.zikr.ui.theme.AppColors
import java.time.format.DateTimeFormatter

@Composable
fun PrayersScreen(
    state: MainUiState,
    onTogglePrayer: (PrayerType) -> Unit,
    onOpenSettings: () -> Unit
) {
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d-MMMM") }
    val remaining = state.activeWindow.remainingSeconds(state.now)
    val timerText = String.format("%02d:%02d:%02d", remaining / 3600, (remaining % 3600) / 60, remaining % 60)
    val progress = state.activeWindow.progressFraction(state.now).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(AppColors.GlassSurface)
                        .clickable { onOpenSettings() }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = AppColors.Emerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = state.city.name,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.now.toLocalDate().format(dateFmt),
                        color = AppColors.Muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Sozlamalar",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        // Top Liquid Glass Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppColors.GlassSurface)
                    .border(1.dp, AppColors.GoldBorder, RoundedCornerShape(24.dp))
            ) {
                Box(modifier = Modifier.matchParentSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0x4410B981), Color(0x6606B6D4))
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (state.activeWindow.isUrgent) AppColors.Red else Color(0xFFFCD34D))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = state.activeWindow.title.uppercase(),
                                color = AppColors.GoldText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = timerText,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (state.activeWindow.isUrgent) "Vaqt tugashiga oz qoldi!" else "Qolgan vaqt",
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0x77FCD34D))
                    ) {
                        Text(
                            text = state.activeWindow.nextLabel,
                            color = Color(0xFFFEF3C7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "BUGUNGI 5 MAHAL NAMOZ",
                color = AppColors.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        items(PrayerType.entries) { prayer ->
            val done = state.todayStatus.getOrElse(prayer.index) { false }
            val isActive = state.activeWindow.activePrayer == prayer
            val startTime = state.dailyPrayers.timeFor(prayer).format(timeFmt)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isActive) Color(0x1F06B6D4) else AppColors.GlassSurface)
                    .border(
                        width = 1.dp,
                        color = if (isActive) Color(0x8822D3EE) else AppColors.GlassBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onTogglePrayer(prayer) }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (done) AppColors.Emerald else Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF042F2E),
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${prayer.index + 1}",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = prayer.title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isActive) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Hozirgi",
                                    color = Color(0xFF67E8F9),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0x3322D3EE))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = startTime,
                            color = AppColors.Muted,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Text(
                    text = if (done) "O‘qildi" else "Belgilash",
                    color = if (done) Color(0xFF6EE7B7) else Color(0xFFCBD5E1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (done) AppColors.EmeraldSoft else Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
