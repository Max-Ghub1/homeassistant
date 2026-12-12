package com.homeassistant.personal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.WeatherData
import com.homeassistant.personal.ui.components.GlassCard
import com.homeassistant.personal.ui.components.TemperatureRangeBar
import com.homeassistant.personal.ui.components.WeatherConditionIcon
import com.homeassistant.personal.ui.theme.HaColors
import java.util.Locale

@Composable
fun WeatherScreen(
    weather: WeatherData,
    isLoading: Boolean,
    isTablet: Boolean,
    onRefreshLocationWeather: () -> Unit
) {
    val weekMin = weather.daily5Days.minOfOrNull { it.minTempC } ?: 0
    val weekMax = weather.daily5Days.maxOfOrNull { it.maxTempC } ?: 20

    val currentCard: @Composable (Modifier) -> Unit = { mod ->
        GlassCard(modifier = mod) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.LocationOn, null, tint = HaColors.AmberPrimary, modifier = Modifier.size(20.dp))
                    Column {
                        Text(weather.locationName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                        Text(
                            text = if (weather.isLiveLocation) "Position GPS • ${weather.lastUpdated}" else "Position par défaut • Appuyez pour localiser",
                            fontSize = 11.sp,
                            color = HaColors.TextSecondary
                        )
                    }
                }

                IconButton(onClick = onRefreshLocationWeather, enabled = !isLoading) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = HaColors.AmberPrimary)
                    } else {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Actualiser ma position", tint = HaColors.DarkButton)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                WeatherConditionIcon(weather.weatherCode, modifier = Modifier.size(64.dp))
                Column {
                    Text(
                        text = "${weather.currentTempC}°C",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light,
                        color = HaColors.TextPrimary
                    )
                    Text(
                        text = "${weather.conditionLabel} • Ressenti ${weather.feelsLikeC}°",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = HaColors.TextSecondary
                    )
                    Text(
                        text = "Max ${weather.highTempC}° / Min ${weather.lowTempC}°",
                        fontSize = 12.sp,
                        color = HaColors.TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeatherDetailBox(Icons.Rounded.Air, "Vent", "${weather.windKmh} km/h", Modifier.weight(1f))
                WeatherDetailBox(Icons.Rounded.WaterDrop, "Humidité", "${weather.humidityPct}%", Modifier.weight(1f))
                WeatherDetailBox(Icons.Rounded.WbSunny, "Indice UV", "${weather.uvIndex}", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text("Prochaines heures", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                weather.hourly.forEach { slot ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(HaColors.CardSurfaceMuted)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(slot.hourLabel, fontSize = 11.sp, color = HaColors.TextSecondary)
                        WeatherConditionIcon(slot.weatherCode, modifier = Modifier.size(22.dp))
                        Text("${slot.tempC}°", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                        if (slot.precipMm > 0.0) {
                            Text(
                                text = String.format(Locale.FRANCE, "%.1f mm", slot.precipMm),
                                fontSize = 10.sp,
                                color = HaColors.SkyPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    val forecast5DayCard: @Composable (Modifier) -> Unit = { mod ->
        GlassCard(modifier = mod) {
            Text(
                text = "Prévisions sur 5 jours",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = HaColors.TextPrimary
            )
            Text(
                text = "Températures min/max et précipitations",
                fontSize = 12.sp,
                color = HaColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                weather.daily5Days.forEachIndexed { idx, day ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.width(64.dp)) {
                            Text(
                                text = day.dayLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HaColors.TextPrimary
                            )
                            Text(
                                text = day.conditionLabel,
                                fontSize = 10.sp,
                                color = HaColors.TextSecondary,
                                maxLines = 1
                            )
                        }

                        WeatherConditionIcon(day.weatherCode, modifier = Modifier.size(24.dp))

                        if (day.precipMm > 0.2) {
                            Text(
                                text = "${day.precipMm.toInt()} mm",
                                fontSize = 11.sp,
                                color = HaColors.SkyPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(42.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.width(42.dp))
                        }

                        Text(
                            text = "${day.minTempC}°",
                            fontSize = 13.sp,
                            color = HaColors.TextSecondary,
                            modifier = Modifier.width(28.dp)
                        )

                        TemperatureRangeBar(
                            minTemp = day.minTempC,
                            maxTemp = day.maxTempC,
                            weekMin = weekMin,
                            weekMax = weekMax,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "${day.maxTempC}°",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = HaColors.TextPrimary,
                            modifier = Modifier.width(30.dp)
                        )
                    }
                    if (idx < weather.daily5Days.lastIndex) {
                        HorizontalDivider(color = HaColors.SliderTrackOff)
                    }
                }
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            currentCard(Modifier.weight(1f))
            forecast5DayCard(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            currentCard(Modifier.fillMaxWidth())
            forecast5DayCard(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun WeatherDetailBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(HaColors.CardSurfaceMuted)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = HaColors.AmberPrimary, modifier = Modifier.size(18.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
        Text(label, fontSize = 11.sp, color = HaColors.TextSecondary)
    }
}
