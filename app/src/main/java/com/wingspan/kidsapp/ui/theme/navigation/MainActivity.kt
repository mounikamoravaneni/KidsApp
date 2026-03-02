package com.wingspan.kidsapp.ui.theme.navigation

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wingspan.kidsapp.R
import com.wingspan.kidsapp.ui.theme.HomeScreen
import com.wingspan.kidsapp.ui.theme.screen.CreateHabitScreen

import com.wingspan.kidsapp.ui.theme.KidsAppTheme
import com.wingspan.kidsapp.ui.theme.screen.LoginRoute
import com.wingspan.kidsapp.ui.theme.screen.RegistrationScreen
import com.wingspan.kidsapp.ui.theme.SubjectScreen
import com.wingspan.kidsapp.ui.theme.screen.CalendarScreen
import com.wingspan.kidsapp.utils.Prefs
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var pregs: Prefs
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KidsAppTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController,pregs)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(navController: NavHostController, pregs: Prefs) {
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController,pregs) }
        composable("login") {
            LoginRoute(
                onNavigateToHome = { navController.navigate("home") },
                onNavigateToRegister = { navController.navigate("registration") }
            )
        }
        composable("home") {
            HomeScreen(
                onLogout={
                    pregs.logoutUser()
                    navController.navigate("login"){
                        popUpTo(0)
                        {
                            inclusive=true
                        }
                        launchSingleTop = true
                    }
                },
                moveToCalender ={ kid,kidName,habitsSize->
                    navController.navigate("calender/${kid}/${kidName}/${habitsSize}")
                }
            )
        }
        composable("subject") { SubjectScreen(navController,pregs) }
        composable("registration") { RegistrationScreen(
            onNavigationBackScreen={
                navController.popBackStack()
            },onNavigateToLogin={
                navController.navigate("login")
        }
        )  }
        composable(
            route = "create_habit_screen/{kidId}",
            arguments = listOf(
                navArgument("kidId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val kidId = backStackEntry.arguments?.getString("kidId")

            CreateHabitScreen(
               onBackPress={
                   navController.popBackStack()
               },
                kidId = kidId ?: ""
            )
        }

        composable(
                route = "calender/{kidId}/{kidName}/{habitsSize}",
                arguments = listOf(
                    navArgument("kidId") {
                        type = NavType.StringType
                    } ,navArgument("kidName") {
                        type = NavType.StringType
                    },
                    navArgument("habitsSize") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

            val kidId = backStackEntry.arguments?.getString("kidId") ?: ""
            val kidName = backStackEntry.arguments?.getString("kidName") ?: ""
            val habitsSize = backStackEntry.arguments?.getString("habitsSize") ?: "0"


            CalendarScreen(
                onBackPress = {
                    navController.popBackStack()
                },
                onCreateHabitScreen ={
                    navController.navigate("create_habit_screen/${kidId}")
                },
                kidId = kidId.toString(), kidName = kidName, habitsSize = habitsSize
            )

        }

    }


}
@Composable
fun SplashScreen(navController: NavHostController, pregs: Prefs) {
    // Simulate splash delay
    LaunchedEffect(Unit) {


        if (pregs.isLoggedIn()) {
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }

    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Logo",
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Loading...", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
