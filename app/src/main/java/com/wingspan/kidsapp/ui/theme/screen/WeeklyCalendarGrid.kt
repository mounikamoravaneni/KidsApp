@file:OptIn(ExperimentalFoundationApi::class)
package com.wingspan.kidsapp.ui.theme.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wingspan.kidsapp.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wingspan.kidsapp.models.HabitTrackingResponse

import com.wingspan.kidsapp.models.Habits
import com.wingspan.kidsapp.ui.theme.LightSkyBlue
import com.wingspan.kidsapp.ui.theme.SoftLavender
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.collections.contains
import kotlin.collections.first
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.collections.map
import kotlin.collections.orEmpty
import kotlin.collections.remove
import kotlin.let
import kotlin.text.isEmpty
import kotlin.text.isNotEmpty
import kotlin.text.isNullOrEmpty
import kotlin.toString


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyCalendarGrid(
    weekStart: LocalDate,
    postsPerDay: Map<LocalDate, Map<Int, List<HabitTrackingResponse>>>,
    onPostClick: (LocalDate, Int, String) -> Unit = { _, _, _ -> },
    onPostLongPress: (LocalDate, Int, List<HabitTrackingResponse>) -> Unit
) {

    val daysOfWeek = remember(weekStart) {
        (0..6).map { weekStart.plusDays(it.toLong()) }
    }

    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    Row(modifier = Modifier.fillMaxSize()) {

        /* ================= LEFT HOURS COLUMN ================= */
        Column(
            modifier = Modifier.width(70.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Column(modifier = Modifier.verticalScroll(verticalScrollState)) {
                for (hour in 0..23) {
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = formatHour(hour), // ✅ AM / PM
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }
        }

        /* ================= DAYS GRID ================= */
        Row(
            modifier = Modifier.horizontalScroll(horizontalScrollState)
        ) {
            daysOfWeek.forEach { date ->

                Column(
                    modifier = Modifier
                        .width(60.dp)
                        .border(0.5.dp, Color.LightGray)
                ) {

                    /* 🔹 HEADER */
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = date.format(DateTimeFormatter.ofPattern("E d")),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    /* 🔹 SCROLLABLE HOURS */
                    Column(
                        modifier = Modifier.verticalScroll(verticalScrollState)
                    ) {
                        for (hour in 0..23) {
                            val hourPosts =
                                postsPerDay[date]?.get(hour).orEmpty()

                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .fillMaxWidth()
                                    .border(0.5.dp, Color.LightGray)
                            ) {
                                if (hourPosts.isNotEmpty()) {
                                    Card(
                                        colors = CardDefaults.cardColors(),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onClick = {
                                                    onPostClick(
                                                        date,
                                                        hour,
                                                        hourPosts.first().toString()
                                                    )
                                                },
                                                onLongClick = {
                                                    onPostLongPress(
                                                        date,
                                                        hour,
                                                        hourPosts
                                                    )
                                                }
                                            )
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(postCardGradient) // ✅ GRADIENT HERE
                                        ) {
                                            Text(
                                                text = "${hourPosts.size} posts",
                                                fontSize = 10.sp,
                                                color = Color.Black, // better contrast
                                                modifier = Modifier.padding(3.dp)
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
}
val postCardGradient = Brush.horizontalGradient(
    listOf(LightSkyBlue, SoftLavender)
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DailyCalendarGrid(
    selectedDay: LocalDate,
    postsPerHour: Map<Int, List<HabitTrackingResponse>> = emptyMap(),
    onPostClick: (LocalDate, Int, List<HabitTrackingResponse>) -> Unit = { _, _, _ -> },
    onPostLongPress: (LocalDate, Int, List<HabitTrackingResponse>) -> Unit = { _, _, _ -> }
) {
    val verticalScrollState = rememberScrollState()

    Row(modifier = Modifier.fillMaxSize()) {

        /* ================= LEFT TIME COLUMN ================= */
        Column(
            modifier = Modifier.width(70.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp)) // header space

            Column(modifier = Modifier.verticalScroll(verticalScrollState)) {
                for (hour in 0..23) {
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = formatHour(hour),   // ✅ AM/PM format
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }
        }

        /* ================= RIGHT DAY GRID ================= */
        Column(
            modifier = Modifier
                .weight(1f)
                .border(0.5.dp, Color.LightGray)
        ) {

            /* 🔹 FIXED HEADER */
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = selectedDay.format(
                        DateTimeFormatter.ofPattern("EEEE, d MMM")
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            /* 🔹 SCROLLABLE HOURS GRID */
            Column(
                modifier = Modifier.verticalScroll(verticalScrollState)
            ) {
                for (hour in 0..23) {
                    val hourPosts = postsPerHour[hour].orEmpty()

                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth()
                            .background(hourGradient(hour))
                            .border(0.5.dp, Color.LightGray)
                    ) {
                        if (hourPosts.isNotEmpty()) {
                            Card(

                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .padding(4.dp)
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            onPostClick(selectedDay, hour, hourPosts)
                                        },
                                        onLongClick = {
                                            onPostLongPress(selectedDay, hour, hourPosts)
                                        }
                                    )
                            ) {
                                Text(
                                    text = "${hourPosts.size} posts",
                                    fontSize = 12.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(6.dp)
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
fun ScheduleDateBox(label: String, value: String, onClick: () -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .clickable { onClick() }
                .padding(12.dp)
        ) {
            Text(value)
        }
    }
}

@Composable
fun TimeChip(time: String, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Color(0xFFE7F0FF), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(time)
            Spacer(Modifier.width(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_profile),
                contentDescription = null,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onRemove() }
            )
        }
    }
}


@Composable
fun AddTimeChip(onAdd: () -> Unit) {
    Box(
        modifier = Modifier
            .border(1.dp, Color(0xFF1976D2), RoundedCornerShape(20.dp))
            .clickable { onAdd() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text("+ Add Time", color = Color(0xFF1976D2))
    }
}



fun formatHour(hour: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val formattedHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "$formattedHour $amPm"
}



