package com.wingspan.kidsapp.ui.theme.screen


import android.R.attr.onClick
import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ViewAgenda

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wingspan.kidsapp.models.HabitTrackingResponse
import com.wingspan.kidsapp.ui.theme.CardBackground
import com.wingspan.kidsapp.ui.theme.GradientStart
import com.wingspan.kidsapp.ui.theme.LightBackground
import com.wingspan.kidsapp.ui.theme.LightSkyBlue
import com.wingspan.kidsapp.ui.theme.SoftLavender
import com.wingspan.kidsapp.utils.NetworkUtils
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import com.wingspan.kidsapp.viewmodel.CalenderViewModel

import java.time.LocalDate
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen(
    navController: NavHostController,
    kidId: String,
    viewmodel: CalenderViewModel = hiltViewModel(),
    kidName: String,
    habitsSize: String
) {


    var selectedDay by remember {
        mutableStateOf(LocalDate.now())
    }
    var currentMonth by remember {
        mutableStateOf( YearMonth.from(selectedDay))
    }
    var context= LocalContext.current
    val getKidState by viewmodel.getKidHabitStatus.collectAsState()

    var allPost by remember { mutableStateOf<List<HabitTrackingResponse>>(emptyList()) }


    LaunchedEffect(getKidState) {
        var data=getKidState
      when(data){
          is Resource.Success->{
              allPost=data.data ?:emptyList()

          }
          is Resource.Error->{
              Toast.makeText(context,data.message,Toast.LENGTH_SHORT).show()
          }
          is Resource.Loading->{}

      }
    }

    val formatters = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a"), // 10:47 AM
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),   // 22:47
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss") // 22:47:30
    )

    val postCountByDate = remember(allPost) {
        allPost
            .mapNotNull { post ->
                runCatching {
                    LocalDate.parse(post.trackingDate.trim())
                }.getOrNull()
            }
            .groupingBy { it }
            .eachCount()
    }


    val daysOfWeek = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

    LaunchedEffect(Unit) {

        apiCall(viewmodel=viewmodel,currentmonth=currentMonth.toString(),context=context,kidId=kidId)

    }


    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_habit_screen/${kidId}") },
                containerColor = GradientStart,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(WindowInsets.navigationBars.asPaddingValues())
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add post", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LightBackground,
                            CardBackground,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .asPaddingValues()
                    )
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                item {
                    CalendarTopBar(kidName, habitsSize, onBackClick = {
                        navController.popBackStack()
                    })
                }
                item {
                    MonthSelector(
                        currentMonth = currentMonth,
                        selectedDay = selectedDay,
                        onMonthChange = {
                            currentMonth = it
                            apiCall(viewmodel, it.toString(), context, kidId)
                        }
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                daysOfWeek.forEach {
                                    Text(
                                        text = it,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GradientStart
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            CalendarGrid(
                                currentMonth,
                                postCountByDate
                            ) { day, posts ->
                                selectedDay = LocalDate.of(
                                    currentMonth.year,
                                    currentMonth.month,
                                    day
                                )
                            }
                        }
                    }
                }

                item {
                    SimpleColumnExample(allPost, selectedDay)
                }

                item {
                    TopHabitsRanking(allPost)
                }

                 }
            }
        }
    }


@Composable
fun CalendarTopBar(kidName: String, habitsSize: Int, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.Black // or whatever color you prefer
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = kidName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "$habitsSize Habits",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SimpleColumnExample(
    allPost: List<HabitTrackingResponse>,
    selectedDay: LocalDate
) {

    val habitNames = remember(allPost, selectedDay) {
        allPost
            .mapNotNull { post ->
                runCatching {
                    LocalDate.parse(post.trackingDate.trim())
                }.getOrNull()
                    ?.takeIf { it == selectedDay }
                    ?.let { post.habitName }
            }
            .joinToString(",")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Habits on $selectedDay",
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            color = Color.Red
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (habitNames.isEmpty()) "No habits for this day"
            else habitNames
        )
    }
}



@Composable
fun TopHabitsRanking(allPost: List<HabitTrackingResponse>) {

    val topHabits = remember(allPost) {
        allPost
            .mapNotNull { it.habitName }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }

    }

    val medals = listOf("🥇", "🥈", "🥉")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(
            text = "Top Followed Habits",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GradientStart
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (topHabits.isEmpty()) {
            Text("No habits tracked yet")
        } else {
            topHabits.forEachIndexed { index, habit ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "${medals.getOrNull(index) ?: ""} ",
                        fontSize = 20.sp
                    )

                    Text(
                        text = "${habit.first} (${habit.second} times)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
@Composable
fun CalendarTopBar(kidName: String, habitsSize: String, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.Black // or whatever color you prefer
            )
        }

        Spacer(modifier = Modifier.width(8.dp))
        // Left Side Title
        Column {
            Text(
                text = "Calendar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Total Habits : ${habitsSize}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Right Side Segmented Control
        Row(
            modifier = Modifier
                .padding(4.dp)
        ) {
            Text(
                text = kidName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MonthSelector(
    currentMonth: YearMonth,
    selectedDay: LocalDate?,
    onMonthChange: (YearMonth) -> Unit

) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // Left Icon
            IconButton(
                onClick = { onMonthChange(currentMonth.minusMonths(1)) },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        GradientStart.copy(alpha = 0.12f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous",
                    tint = GradientStart
                )
            }

            // Center Text
            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            // Right Icon
            IconButton(
                onClick = { onMonthChange(currentMonth.plusMonths(1)) },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        GradientStart.copy(alpha = 0.12f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next",
                    tint = GradientStart
                )
            }
        }


    }

}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarGrid(currentMonth: YearMonth,
                 postCountByDate: Map<LocalDate, Int>,OnClick: (Int, Int) -> Unit) {

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value // 1 = Monday

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        userScrollEnabled = false,   // ⭐ IMPORTANT
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp * 6)     // ⭐ FIXED HEIGHT (6 rows)
    ) {
        items(42) { index ->
            val dayNumber = index - (firstDayOfWeek - 1) + 1

            val posts = if (dayNumber in 1..daysInMonth) {
                val date = LocalDate.of(
                    currentMonth.year,
                    currentMonth.month,
                    dayNumber
                )
                postCountByDate[date] ?: 0
            } else 0
            Log.d("dayNumber","--${dayNumber}....${posts}")
            CalendarDay(
                day = if (dayNumber in 1..daysInMonth) dayNumber else null,
                posts = posts,
                onClick = {
                    if (dayNumber in 1..daysInMonth) {
                        OnClick(dayNumber, posts)
                    }
                }
            )
        }
    }
}

@Composable
fun CalendarDay(day: Int?, posts: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(56.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (posts > 0) GradientStart.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = 0.5.dp,
                color = if (posts > 0) GradientStart.copy(alpha = 0.25f) else Color.LightGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
            )

        .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (day != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = day.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (posts > 0) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$posts H",
                        color = GradientStart,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}


fun hourGradient(hour: Int): Brush {
    return when (hour) {

        // Early morning – very soft
        in 5..7 -> Brush.horizontalGradient(
            listOf(SoftLavender.copy(alpha = 0.3f), LightSkyBlue.copy(alpha = 0.3f))
        )

        // Morning – balanced
        in 8..11 -> Brush.horizontalGradient(
            listOf(SoftLavender.copy(alpha = 0.5f), LightSkyBlue.copy(alpha = 0.5f))
        )

        // Afternoon – strongest (peak hours)
        in 12..17 -> Brush.horizontalGradient(
            listOf(SoftLavender.copy(alpha = 0.55f), LightSkyBlue.copy(alpha = 0.55f))
        )

        // Evening – slightly reduced
        in 18..23 -> Brush.horizontalGradient(
            listOf(SoftLavender.copy(alpha = 0.75f), LightSkyBlue.copy(alpha = 0.75f))

        )

        // Night – no highlight
        else -> Brush.horizontalGradient(
            listOf(Color.Transparent, Color.Transparent)
        )
    }
}

private fun apiCall(viewmodel: CalenderViewModel,currentmonth:String, context: Context,kidId:String) {
    Log.d("data","--->${currentmonth}")
    var dataString= currentmonth.split("-")
    var year=dataString[0]
    var month=dataString[1]
    if(NetworkUtils.isNetworkAvailable(context =context)){
        viewmodel.getKidHabit(kidId,month,year)
    }else{
        Toast.makeText(context,"Check your internet connection", Toast.LENGTH_SHORT).show()
    }
}

