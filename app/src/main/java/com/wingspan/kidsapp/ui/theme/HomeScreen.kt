package com.wingspan.kidsapp.ui.theme

import android.annotation.SuppressLint
import android.util.Log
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.wingspan.kidsapp.R
import com.wingspan.kidsapp.models.Habits1
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import com.wingspan.kidsapp.viewmodel.HomeViewModel
import com.wingspan.kidsapp.models.Kid
import com.wingspan.kidsapp.ui.theme.screen.HomeHeader
import com.wingspan.kidsapp.viewmodel.CalenderViewModel

@SuppressLint("MutableCollectionMutableState")
@Composable
fun HomeScreen(
    navController: NavHostController,pregs: Prefs,
    viewmodel: HomeViewModel = hiltViewModel(),viewmodelHabit:CalenderViewModel=hiltViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var kidName by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    val kidPostStatus by viewmodel.addKidState.collectAsState()
    val kidsAllHabits by viewmodelHabit.getHabitStatus.collectAsState()
    val kidGetStatus by viewmodel.getKidState.collectAsState()
    val deleteStatus by viewmodel.deleteKidState.collectAsState()

    var kidsList by remember { mutableStateOf(ArrayList<Kid>()) }
    var habitsSize by remember { mutableStateOf("") }

    val context = LocalContext.current





    LaunchedEffect(Unit) {
        viewmodelHabit.getAllHabits()
    }
    LaunchedEffect(kidsAllHabits) {
        when(kidsAllHabits){
            is Resource.Success ->{
                habitsSize= kidsAllHabits.data?.size.toString()
            }
            is Resource.Error -> {
            }

            is Resource.Loading -> {

            }
        }
    }
    LaunchedEffect(deleteStatus) {
        var kidsData = deleteStatus
        when (kidsData) {

            is Resource.Success -> {

                Toast.makeText(context, "${kidsData?.data?.message}", Toast.LENGTH_SHORT)
                    .show()
                Log.d("state", "--${kidsData.data?.message}")

            }

            is Resource.Error -> {
                Toast.makeText(context, "${kidsData.data?.message}", Toast.LENGTH_SHORT).show()
            }

            else -> {}
        }

    }





    LaunchedEffect(kidPostStatus) {

        when (kidPostStatus) {
            is Resource.Success -> {
                showDialog = false
                kidName = ""

                Log.d("state", "--${kidPostStatus?.data?.message}")
            }

            is Resource.Error -> {
                Toast.makeText(context, "${kidPostStatus?.message}", Toast.LENGTH_SHORT)
                    .show()
            }

            else -> {}
        }


    }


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
                   pregs.logoutUser()
                    navController.navigate("login"){
                        popUpTo(0)
                        {
                            inclusive=true
                        }
                        launchSingleTop = true
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            GreetingSection(
                selectedKidName = pregs.getSelectedKidName()
            )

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
                        onAddKid = { showDialog = true },
                        onAddHabit = { showSubjectDialog = true }
                    )


                    Text(
                        text = "Your little stars",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    kidGetStatus?.let {status ->
                        when (status) {

                            is Resource.Success -> {

                                Toast.makeText(context, "${status.data?.message}", Toast.LENGTH_SHORT)
                                    .show()
                                Log.d("state", "--${status.data?.message}")
                                val apiKids: List<Kid> = status.data?.data?.kids ?: emptyList()
                                kidsList = ArrayList(apiKids)

                                KidsList(
                                    kids = kidsList,
                                    onViewHabits = { kid,kidName ->
                                        Log.d("Kid","---${habitsSize}")
                                        navController.navigate("calender/${kid}/${kidName}/${habitsSize}")
                                    },
                                    onDeleteKid = {id->
                                        viewmodel.deleteKid(id.toString())
                                    }
                                )

                            }

                            is Resource.Error -> {
                                Toast.makeText(context, "${status.data?.message}", Toast.LENGTH_SHORT).show()
                                Log.e("state", "--${status.data?.message}")
                            }


                            is Resource.Loading-> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize(),  // Full width & height
                                    contentAlignment = Alignment.Center // Center the loader
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth(0.1f) // width of indicator (optional)
                                            .height(50.dp),     // height of indicator (optional)
                                        color = GradientStart // or any color you like
                                    )
                                }
                            }
                        }
                    }


                }
            }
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



}

@Composable
fun GreetingSection(
    selectedKidName: String?
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (!selectedKidName.isNullOrBlank()) {
                "Hi, ${selectedKidName}!"
            } else {
                "Hi, Super Parent!"
            },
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
fun KidsList(
    kids: List<Kid>,
    onViewHabits: (String,String) -> Unit,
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
                            onViewHabits(kid.id.toString(),kid.name.toString())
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

