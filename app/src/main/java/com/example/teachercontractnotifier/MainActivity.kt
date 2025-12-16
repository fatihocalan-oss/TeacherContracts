package com.example.teachercontractnotifier

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teachercontractnotifier.data.TeacherContract
import com.example.teachercontractnotifier.ui.AddEditScreen
import com.example.teachercontractnotifier.ui.HomeScreen
import com.example.teachercontractnotifier.ui.ImportScreen
import com.example.teachercontractnotifier.ui.SchoolTeachersScreen
import com.example.teachercontractnotifier.ui.SettingsScreen
import com.example.teachercontractnotifier.ui.theme.TeacherContractNotifierTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as TeacherApp
        val repository = app.repository

        setContent {
            TeacherContractNotifierTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        val teachers by repository.allTeachers.collectAsState(initial = emptyList())
                        HomeScreen(
                            teachers = teachers,
                            onAddClick = { navController.navigate("add_edit/0") },
                            onSchoolClick = { schoolType -> navController.navigate("school/$schoolType") },
                            onImportClick = { navController.navigate("import") },
                            onSettingsClick = { navController.navigate("settings") }
                        )
                    }
                    composable(
                        "school/{schoolType}",
                        arguments = listOf(navArgument("schoolType") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val schoolType = backStackEntry.arguments?.getString("schoolType") ?: ""
                        val teachers by repository.allTeachers.collectAsState(initial = emptyList())
                        SchoolTeachersScreen(
                            schoolType = schoolType,
                            teachers = teachers,
                            onBackClick = { navController.popBackStack() },
                            onTeacherClick = { teacher -> navController.navigate("add_edit/${teacher.id}") },
                            onDeleteClick = { teacher ->
                                scope.launch { repository.deleteTeacher(teacher) }
                            }
                        )
                    }
                    composable(
                        "add_edit/{teacherId}",
                        arguments = listOf(navArgument("teacherId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val teacherId = backStackEntry.arguments?.getInt("teacherId") ?: 0
                        AddEditScreen(
                            teacherId = teacherId,
                            onSave = { name, branch, endDate, school ->
                                scope.launch {
                                    if (teacherId == 0) {
                                        repository.insertTeacher(TeacherContract(name = name, branch = branch, endDate = endDate, school = school))
                                    } else {
                                        repository.updateTeacher(TeacherContract(id = teacherId, name = name, branch = branch, endDate = endDate, school = school))
                                    }
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() },
                            getTeacher = { id -> repository.getTeacher(id) }
                        )
                    }
                    composable("import") {
                        ImportScreen(
                            onBack = { navController.popBackStack() },
                            onImportFinished = { teachers ->
                                scope.launch {
                                    teachers.forEach { repository.insertTeacher(it) }
                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
