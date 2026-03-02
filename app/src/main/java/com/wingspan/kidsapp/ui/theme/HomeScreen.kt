package com.wingspan.kidsapp.ui.theme

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wingspan.kidsapp.R
import com.wingspan.kidsapp.data.models.HomeUiState
import com.wingspan.kidsapp.viewmodel.HomeViewModel
import com.wingspan.kidsapp.data.models.Kid
import com.wingspan.kidsapp.ui.theme.screen.HomeHeader
import com.wingspan.kidsapp.utils.HomeUiEvent

@SuppressLint("MutableCollectionMutableState")
@Composable
fun HomeScreen(
   onLogout:() -> Unit,moveToCalender: (String,String,String) -> Unit ,
    viewmodel: HomeViewModel = hiltViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var kidName by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }

    val uiState by viewmodel.uiState.collectAsState()

    var context = LocalContext.current


    // 🔥 Collect one-time events
    LaunchedEffect(Unit) {
        viewmodel.event.collect { event ->
            when (event) {
                is HomeUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                HomeUiEvent.KidAdded -> {

                }
                HomeUiEvent.NavigateToCalendar -> {

                }
            }
        }
    }



    HomeScreenUI(
        uiState = uiState,
        onLogout = {
            onLogout()
         },
        onAddKidClick = {
            showDialog = true
        },
        onAddHabitClick = {
            showSubjectDialog = true
        },
        onViewHabits = {kid,kidName,habitsSize->
            moveToCalender(kid,kidName,habitsSize)
        },
        onDeleteKid = {id->
            viewmodel.deleteKid(id.toString())
        }
    )

    // 🔹 Dialog overlay
    if (showSubjectDialog) {
        AlertDialog(
            onDismissRequest = {   showSubjectDialog = false },
            title = { Text("Add Subject") },
            text = {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSubjectDialog  = false
                    viewmodel.addHabit(subjectName)
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = {   showSubjectDialog  = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 🔹 Dialog overlay
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Kid") },
            text = {
                OutlinedTextField(
                    value = kidName,
                    onValueChange = { kidName = it },
                    label = { Text("Kid Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewmodel.addKid(kidName)
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }


}

@Composable
fun HomeScreenUI(uiState: HomeUiState,
                 onLogout:()->Unit,
                 onAddKidClick: () -> Unit,
                 onAddHabitClick: () -> Unit,
                 onDeleteKid :(String) -> Unit,
                 onViewHabits:(String,String,String) -> Unit,

                ) {


    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            LightSkyBlue,
                            SoftLavender
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            HomeHeader(
                onLogoutClick = {
                    onLogout()
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            GreetingSection()

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.98f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),

                    ) {

                    HomeActionButtons(
                        onAddKid = { onAddKidClick() },
                        onAddHabit = { onAddHabitClick() }
                    )
                    Text(
                        text = "Your little stars",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )


                    when {
                        uiState.isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        uiState.kids.isEmpty() -> {
                            Text("No kids added yet")
                        }

                        else -> {

                            KidsList(uiState.habits.size,
                                kids = uiState.kids,
                                onViewHabits = onViewHabits,
                                onDeleteKid = onDeleteKid
                            )
                        }


                    }


                }
            }
        }

    }

}

@Composable
fun GreetingSection() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Hi, Super Parent!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Welcome back to your fun learning world.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun KidsList(   habitsSize: Int,
    kids: List<Kid>,
    onViewHabits: (String,String,String) -> Unit,
    onDeleteKid: (String) -> Unit
) {
    Column {
        kids.forEach { kid ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),

            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Profile Image
                    Image(
                        painter = painterResource(id = R.drawable.ic_profile),
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Kid Name
                    Text(
                        text = kid.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )

                    // 🔵 View Button (Small)
                    TextButton(
                        onClick = {

                            onViewHabits(kid.id.toString(),kid.name.toString(),
                                habitsSize.toString()
                            )
                                  },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "View",
                            fontSize = 13.sp
                        )
                    }

                    // 🔴 Delete Button (Small Icon)
                    IconButton(
                        onClick = { onDeleteKid(kid.id.toString()) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Kid",
                            tint = Color.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeActionButtons(
    onAddKid: () -> Unit,
    onAddHabit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        ActionButton(
            text = "Add Kid",
            color = Color(0xFF43A047),
            emoji = "👶",
            onClick = onAddKid,
            modifier = Modifier.weight(1f)
        )

        ActionButton(
            text = "Add Habit",
            color = Color(0xFF1E88E5),
            emoji = "⭐",
            onClick = onAddHabit,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    color: Color,
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .height(72.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        color,
                        color.copy(alpha = 0.85f)
                    )
                )
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = emoji,
                fontSize = 22.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

