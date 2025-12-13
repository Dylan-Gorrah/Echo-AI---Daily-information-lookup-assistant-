package com.echoai.echoai.feature.createecho.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CircularTimePicker(
    selectedHour: Int,
    selectedMinute: Int,
    isAM: Boolean,
    onHourSelected: (Int) -> Unit,
    onMinuteSelected: (Int) -> Unit,
    onAMPMToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 2.dp,
                color = Color(0xFF9E7758).copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular Clock
        Box(
            modifier = Modifier
                .size(256.dp)
                .background(
                    color = Color(0xFF9E7758).copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .border(
                    width = 4.dp,
                    color = Color(0xFF9E7758).copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Hour buttons arranged in circle
            val hours = listOf(12, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)
            val radius = 100.dp

            hours.forEachIndexed { index, hour ->
                val angle = (index * 30f) - 90f // 30° per hour, start from top
                val radian = Math.toRadians(angle.toDouble())
                val x = (radius.value * cos(radian)).dp
                val y = (radius.value * sin(radian)).dp

                HourButton(
                    hour = hour,
                    isSelected = hour == selectedHour,
                    onClick = { onHourSelected(hour) },
                    modifier = Modifier.offset(x = x, y = y)
                )
            }

            // Clock hand pointing to selected hour
            ClockHand(selectedHour = selectedHour)

            // Center display
            CenterTimeDisplay(hour = selectedHour, isAM = isAM)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Minute selector buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(0, 15, 30, 45).forEach { minute ->
                MinuteButton(
                    minute = minute,
                    isSelected = minute == selectedMinute,
                    onClick = { onMinuteSelected(minute) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AM/PM Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AMPMButton(
                text = "AM",
                isSelected = isAM,
                onClick = { if (!isAM) onAMPMToggle() },
                modifier = Modifier.weight(1f)
            )
            AMPMButton(
                text = "PM",
                isSelected = !isAM,
                onClick = { if (isAM) onAMPMToggle() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun HourButton(
    hour: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color(0xFF9E7758)
        } else {
            Color.White.copy(alpha = 0.5f)
        },
        label = "hourButtonBgColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color.White
        } else {
            Color(0xFF705748)
        },
        label = "hourButtonTextColor"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(enabled = true) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = hour.toString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun CenterTimeDisplay(
    hour: Int,
    isAM: Boolean
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .background(
                color = Color.White.copy(alpha = 0.8f),
                shape = CircleShape
            )
            .border(
                width = 2.dp,
                color = Color(0xFF9E7758).copy(alpha = 0.3f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = hour.toString().padStart(2, '0'),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF302D2E)
            )
            Text(
                text = if (isAM) "AM" else "PM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF705748)
            )
        }
    }
}

@Composable
fun ClockHand(selectedHour: Int) {
    val hourIndex = if (selectedHour == 12) 0 else selectedHour
    val angle = (hourIndex * 30f) - 90f

    Box(
        modifier = Modifier
            .size(2.dp, 100.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF9E7758),
                        Color(0xFF705748)
                    )
                ),
                shape = RoundedCornerShape(1.dp)
            )
            .rotate(angle)
    )
}

@Composable
fun MinuteButton(
    minute: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color(0xFF9E7758)
        } else {
            Color.White.copy(alpha = 0.5f)
        },
        label = "minuteButtonBgColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color.White
        } else {
            Color(0xFF705748)
        },
        label = "minuteButtonTextColor"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = true) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = ":${minute.toString().padStart(2, '0')}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun AMPMButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color(0xFF9E7758)
        } else {
            Color.White.copy(alpha = 0.5f)
        },
        label = "ampmButtonBgColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) {
            Color.White
        } else {
            Color(0xFF705748)
        },
        label = "ampmButtonTextColor"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = true) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
