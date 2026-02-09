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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import com.wingspan.kidsapp.viewmodel.HomeViewModel
import com.wingspan.kidsapp.models.Kid
import com.wingspan.kidsapp.models.Subject

@SuppressLint("MutableCollectionMutableState")
@Composable
fun HomeScreen(
    navController: NavHostController,pregs: Prefs,
    viewmodel: HomeViewModel = hiltViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var kidName by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    val kidPostStatus by viewmodel.addKidState.collectAsState()
    val kidGetStatus by viewmodel.getKidState.collectAsState()
    val deleteStatus by viewmodel.deleteKidState.collectAsState()
    val kidSubject by viewmodel.kidsSubjectsState.collectAsState()
    var kidsList by remember { mutableStateOf(ArrayList<Kid>()) }
    var kidSubjectList by remember { mutableStateOf(ArrayList<Subject>()) }
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showSelectKidDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteKidId by remember { mutableStateOf("") }
    var kidnameInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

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
    LaunchedEffect(kidSubject) {
        var kidsData = kidSubject
        when (kidsData) {

            is Resource.Success -> {

                Toast.makeText(context, "${kidsData.data?.message}", Toast.LENGTH_SHORT)
                    .show()
                Log.d("state", "--${kidsData.data?.message}")
                val apiKidSubjects: List<Subject> = kidsData.data?.data?.subjects ?: emptyList()
                kidSubjectList = ArrayList(apiKidSubjects)

            }

            is Resource.Error -> {
                Toast.makeText(context, "${kidsData.data?.message}", Toast.LENGTH_SHORT).show()
            }

            else -> {}
        }

    }
    LaunchedEffect(kidGetStatus) {
        var kidsData = kidGetStatus
        when (kidsData) {

            is Resource.Success -> {

                Toast.makeText(context, "${kidsData.data?.message}", Toast.LENGTH_SHORT)
                    .show()
                Log.d("state", "--${kidsData.data?.message}")
                val apiKids: List<Kid> = kidsData.data?.data?.kids ?: emptyList()
                kidsList = ArrayList(apiKids)
                showSelectKidDialog = true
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
//
//                Toast.makeText(context, "${kidPostStatus?.data?.message}", Toast.LENGTH_SHORT)
//                    .show()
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
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 🔹 Top buttons row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 👤 Profile image
                Image(
                    painter = painterResource(id = R.drawable.ic_profile), // your placeholder
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 👤 User name (bold)
                Text(
                    text = pregs.getSelectedKidName().toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )

                // ⬅️ pushes menu to right
                Spacer(modifier = Modifier.weight(1f))

                // ⋮ Three dots menu
                Box {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { menuExpanded = true }
                    )

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {

                        DropdownMenuItem(
                            text = { Text("Add Kid") },
                            onClick = {
                                menuExpanded = false
                                showDialog = true
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Add Subjects") },
                            onClick = {
                                menuExpanded = false
                                showSubjectDialog = true
                                Toast.makeText(context, "Add Subjects", Toast.LENGTH_SHORT).show()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Select Kid") },
                            onClick = {
                                menuExpanded = false
                                viewmodel.getKids()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Logout", color = Color.Red) },
                            onClick = {
                                menuExpanded = false
                                pregs.logoutUser()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 Center welcome text
            Text(
                text = "Welcome Home!",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 Kids list below
            KidsSubjectsList(
                subjects = kidSubjectList,
                onEdit = { /* edit action */ },
                onDelete = {id->
                    deleteKidId = id
                    showDeleteDialog = true
                }, onItemClicked = {id,name->

                }
            )
        }
        if (showDeleteDialog) {

            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                },
                title = { Text("Confirm Delete") },
                text = {
                    Column {
                        Text("Enter username to confirm delete")

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = kidnameInput,
                            onValueChange = {
                                kidnameInput = it
                                showError = false
                            },
                            isError = showError,
                            placeholder = { Text("Username") }
                        )

                        if (showError) {
                            Text(
                                text = "kidname does not match",
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val savedName = pregs.getSelectedKidName() // ✅ from SharedPreferences
                            if (kidnameInput.trim() == savedName?.trim()) {
                                deleteKidId?.let { viewmodel.deleteKid(it) }
                                showDeleteDialog = false
                            } else {
                                showError = true
                            }
                        }
                    ) {
                        Text("DELETE", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text("CANCEL")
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
                    viewmodel.addSubject(subjectName)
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

    if (showSelectKidDialog) {
        AlertDialog(
            onDismissRequest = { showSelectKidDialog = false },
            title = { Text("Select Kid") },
            text = {
                LazyColumn {
                    items(kidsList.size) { index ->
                        val kid = kidsList[index]

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pregs.saveSelectedKid(
                                        id = kid.id.toString(),
                                        name = kid.name

                                    )
                                    showSelectKidDialog = false
                                    viewmodel.getKidSubjects(kid.id.toString())
                                    Toast.makeText(
                                        context,
                                        "Selected: ${kid.name}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = kid.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {

            },
            dismissButton = {
                TextButton(onClick = { showSelectKidDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}@Composable
fun KidsSubjectsList(
    subjects: List<Subject>,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onItemClicked:(String,String) -> Unit
) {
    val colors = listOf(
        Color(0xFF4FC3F7), // Bright Sky Blue
        Color(0xFFFFB74D), // Bright Orange
        Color(0xFF9575CD), // Bright Purple
        Color(0xFF66BB6A), // Bright Green
        Color(0xFFFF7043), // Bright Coral
        Color(0xFFFFD54F), // Bright Yellow
        Color(0xFFEC407A)  // Bright Pink
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(subjects.size) { index ->
            val subject = subjects[index]
            val backgroundColor = colors[index % colors.size] // rotate colors if more subjects

            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(160.dp).clickable{
                        onItemClicked(subject.id.toString(),subject.name)
                    }
                    .background(backgroundColor, shape = MaterialTheme.shapes.medium)
            ) {
                // 🔹 Subject name on top
                Text(
                    text = subject.name,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                )

                // 🔹 Optional edit/delete icons at bottom
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Subject",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onEdit(subject.id.toString()) }
                    )

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Subject",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onDelete(subject.id.toString()) }
                    )
                }
            }
        }
    }
}
