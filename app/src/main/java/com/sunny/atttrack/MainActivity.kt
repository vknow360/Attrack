package com.sunny.Attrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sunny.Attrack.ui.screens.AddSubjectScreen
import com.sunny.Attrack.ui.screens.HomeScreen
import com.sunny.Attrack.ui.screens.SubjectDetailScreen
import com.sunny.Attrack.ui.theme.AttrackTheme
import com.sunny.Attrack.viewmodel.AttendanceViewModel
import com.sunny.Attrack.viewmodel.AttendanceViewModelFactory
import com.sunny.Attrack.data.AppDatabase
import com.sunny.Attrack.data.Lecture

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(applicationContext)

        val viewModel: AttendanceViewModel by viewModels {
            AttendanceViewModelFactory(db.attendanceDao())
        }

        setContent {
            AttrackTheme {
                AttendanceApp(viewModel)
            }
        }

    }
}

@Composable
fun AttendanceApp(viewModel: AttendanceViewModel) {
    val navController = rememberNavController()
    val subjects by viewModel.subjects.collectAsState(initial = emptyList())

    NavHost(
        navController = navController,
        startDestination = "home",
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(500)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(500)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(500)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(500)
            )
        }
    ) {
        composable("home") {
            HomeScreen(
                subjects = subjects,
                viewModel = viewModel,
                onNavigateToDetail = {
                        subjectId -> navController.navigate("detail/$subjectId")
                },
                onDeleteSubject = { id ->
                    viewModel.deleteSubject(id)
                },
                onAddSubject = {subjectName, subjectCode ->
                    viewModel.addSubject(subjectName, subjectCode)
                }
            )
        }

        composable("detail/{subjectId}"){ backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId")?.toInt()
            val selectedSubject = subjects.find {it.id == subjectId}

            val lectures by if(subjectId != null) {
                viewModel.getLectures(subjectId).collectAsState(initial = emptyList())
            }else {
                remember { mutableStateOf(emptyList<Lecture>()) }
            }

            SubjectDetailScreen(
                subject = selectedSubject,
                lectures = lectures,
                onMarkAttendance = { subject, attended, date ->
                    viewModel.markLecture(subject, attended, date)
                },
                onDeleteLecture = { lecture ->
                    viewModel.deleteLecture(lecture)
                },
                onToggleAttendance = {lecture ->
                    viewModel.toggleAttendance(lecture)
                }
            )
        }
    }
}
