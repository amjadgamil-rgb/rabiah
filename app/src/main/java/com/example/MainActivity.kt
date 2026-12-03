package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.RecitationType
import com.example.data.model.ThemePreference
import com.example.data.model.UserRole
import com.example.ui.i18n.ProvideAppStrings
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.HalaqaStudentsScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.MushafRecitationScreen
import com.example.ui.screens.SchoolLoginScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.theme.RabiaBinKabTheme
import com.example.ui.viewmodel.RabiaViewModel
import java.nio.charset.StandardCharsets

private object Routes {
    const val LANDING = "landing"
    const val LOGIN = "login/{schoolId}"
    const val ADMIN = "admin"
    const val TEACHER = "teacher"
    const val HALAQA = "halaqa/{halaqaId}"
    const val ATTENDANCE = "attendance/{halaqaId}"
    const val STUDENT = "student/{studentId}"
    const val MUSHAF = "mushaf/{studentId}/{type}/{page}"

    fun login(schoolId: String) = "login/$schoolId"
    fun halaqa(halaqaId: String) = "halaqa/$halaqaId"
    fun attendance(halaqaId: String) = "attendance/$halaqaId"
    fun student(studentId: String) = "student/$studentId"
    fun mushaf(studentId: String, type: RecitationType, page: Int) = "mushaf/$studentId/${type.name}/$page"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: RabiaViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val isDark = when (prefs.theme) {
                ThemePreference.DARK -> true
                ThemePreference.LIGHT -> false
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            RabiaBinKabTheme(
                themePreference = prefs.theme,
                language = prefs.language,
                fontSizePreference = prefs.fontSize
            ) {
                ProvideAppStrings(language = prefs.language) {
                    RabiaAppRoot(vm = vm, isDark = isDark)
                }
            }
        }
    }
}

@Composable
private fun RabiaAppRoot(
    vm: RabiaViewModel,
    isDark: Boolean
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val schools by vm.allSchools.collectAsStateWithLifecycle()
    val currentSession by vm.currentSession.collectAsStateWithLifecycle()
    val activeData by vm.activeSchoolData.collectAsStateWithLifecycle()
    val mushafState by vm.mushafState.collectAsStateWithLifecycle()

    // SAF Document Export Launchers (zero storage permissions)
    var pendingExportContent by remember { mutableStateOf<String?>(null) }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(StandardCharsets.UTF_8))
                }
            }.onSuccess {
                vm.showToast(if (prefs.language.name == "AR") "تم حفظ النسخة الاحتياطية (JSON)" else "JSON backup saved")
            }
        }
        pendingExportContent = null
    }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(StandardCharsets.UTF_8))
                }
            }.onSuccess {
                vm.showToast(if (prefs.language.name == "AR") "تم تصدير سجل التسميع Excel (CSV)" else "Excel CSV exported")
            }
        }
        pendingExportContent = null
    }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.LANDING
        ) {
            composable(Routes.LANDING) {
                LandingScreen(
                    schools = schools,
                    language = prefs.language,
                    isDark = isDark,
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleTheme = vm::toggleTheme,
                    onQuickDemoLogin = { role ->
                        vm.quickDemoLogin(role) { session ->
                            val dest = if (session.role == UserRole.DIRECTOR) Routes.ADMIN else Routes.TEACHER
                            navController.navigate(dest) {
                                popUpTo(Routes.LANDING) { inclusive = false }
                            }
                        }
                    },
                    onSelectSchool = { school ->
                        navController.navigate(Routes.login(school.id))
                    },
                    onRegisterSchool = { name, district, city, director, username, password ->
                        vm.registerSchool(name, district, city, director, username, password) { created ->
                            navController.navigate(Routes.login(created.id))
                        }
                    }
                )
            }

            composable(
                route = Routes.LOGIN,
                arguments = listOf(navArgument("schoolId") { type = NavType.StringType })
            ) { backStackEntry ->
                val schoolId = backStackEntry.arguments?.getString("schoolId") ?: return@composable
                val school = schools.firstOrNull { it.id == schoolId }
                if (school != null) {
                    SchoolLoginScreen(
                        school = school,
                        onBack = { navController.popBackStack() },
                        onLoginAttempt = { user, pass, onError ->
                            vm.login(schoolId, user, pass) { session ->
                                if (session == null) {
                                    onError()
                                } else {
                                    val dest = if (session.role == UserRole.DIRECTOR) Routes.ADMIN else Routes.TEACHER
                                    navController.navigate(dest) {
                                        popUpTo(Routes.LANDING) { inclusive = false }
                                    }
                                }
                            }
                        }
                    )
                }
            }

            composable(Routes.ADMIN) {
                AdminDashboardScreen(
                    data = activeData,
                    preferences = prefs,
                    onOpenHalaqa = { halaqa ->
                        navController.navigate(Routes.halaqa(halaqa.id))
                    },
                    onUpsertHalaqa = { name, teacherId, existingId ->
                        vm.upsertHalaqa(name, teacherId, existingId)
                    },
                    onAddTeacher = vm::addTeacher,
                    onResetTeacherPassword = vm::resetTeacherPassword,
                    onDeleteTeacher = vm::deleteTeacher,
                    onCompleteAdminExam = vm::completeAdminExam,
                    onUpdateSchool = vm::updateSchoolSettings,
                    onDeleteSchool = {
                        vm.deleteActiveSchool {
                            navController.navigate(Routes.LANDING) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    onSetLanguage = vm::setLanguage,
                    onSetTheme = vm::setTheme,
                    onSetFontSize = vm::setFontSize,
                    onExportJson = {
                        vm.buildJsonBackup { json ->
                            pendingExportContent = json
                            jsonExportLauncher.launch("rabia_backup_${activeData.school?.code ?: "school"}.json")
                        }
                    },
                    onExportCsv = {
                        vm.buildCsvExport { csv ->
                            pendingExportContent = csv
                            csvExportLauncher.launch("rabia_recitations_${activeData.school?.code ?: "school"}.csv")
                        }
                    },
                    onAddNote = vm::addNote,
                    onSwitchToTeacherDemo = {
                        vm.quickDemoLogin(UserRole.TEACHER) {
                            navController.navigate(Routes.TEACHER) {
                                popUpTo(Routes.LANDING) { inclusive = false }
                            }
                        }
                    },
                    onLogout = {
                        vm.logout()
                        navController.navigate(Routes.LANDING) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onShowToast = vm::showToast
                )
            }

            composable(Routes.TEACHER) {
                val session = currentSession ?: return@composable
                TeacherDashboardScreen(
                    session = session,
                    data = activeData,
                    language = prefs.language,
                    isDark = isDark,
                    onToggleLanguage = vm::toggleLanguage,
                    onToggleTheme = vm::toggleTheme,
                    onOpenHalaqa = { halaqa ->
                        navController.navigate(Routes.halaqa(halaqa.id))
                    },
                    onAddHalaqa = { name, teacherId ->
                        vm.upsertHalaqa(name, teacherId, null)
                    },
                    onAddNote = vm::addNote,
                    onSwitchToDirectorDemo = {
                        vm.quickDemoLogin(UserRole.DIRECTOR) {
                            navController.navigate(Routes.ADMIN) {
                                popUpTo(Routes.LANDING) { inclusive = false }
                            }
                        }
                    },
                    onLogout = {
                        vm.logout()
                        navController.navigate(Routes.LANDING) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.HALAQA,
                arguments = listOf(navArgument("halaqaId") { type = NavType.StringType })
            ) { entry ->
                val halaqaId = entry.arguments?.getString("halaqaId") ?: return@composable
                val halaqa = activeData.halaqat.firstOrNull { it.id == halaqaId } ?: return@composable
                HalaqaStudentsScreen(
                    halaqa = halaqa,
                    data = activeData,
                    onBack = { navController.popBackStack() },
                    onOpenAttendance = { navController.navigate(Routes.attendance(halaqaId)) },
                    onAddStudent = { name -> vm.addStudent(halaqaId, name) },
                    onOpenStudentProfile = { student -> navController.navigate(Routes.student(student.id)) },
                    onStartRecitation = { student, type ->
                        val page = if (type == RecitationType.HIFZ) student.nextHifzPage else student.nextReviewPage
                        navController.navigate(Routes.mushaf(student.id, type, page))
                    }
                )
            }

            composable(
                route = Routes.ATTENDANCE,
                arguments = listOf(navArgument("halaqaId") { type = NavType.StringType })
            ) { entry ->
                val halaqaId = entry.arguments?.getString("halaqaId") ?: return@composable
                val halaqa = activeData.halaqat.firstOrNull { it.id == halaqaId } ?: return@composable
                AttendanceScreen(
                    halaqa = halaqa,
                    data = activeData,
                    onBack = { navController.popBackStack() },
                    onSetStatus = { studentId, dateIso, status ->
                        vm.setAttendanceStatus(halaqaId, studentId, dateIso, status)
                    },
                    onMarkRemainingPresent = { unmarkedIds, dateIso ->
                        vm.markRemainingPresent(halaqaId, unmarkedIds, dateIso)
                    }
                )
            }

            composable(
                route = Routes.STUDENT,
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { entry ->
                val studentId = entry.arguments?.getString("studentId") ?: return@composable
                val student = activeData.students.firstOrNull { it.id == studentId } ?: return@composable
                StudentProfileScreen(
                    student = student,
                    data = activeData,
                    onBack = { navController.popBackStack() },
                    onStartRecitation = { type, page ->
                        navController.navigate(Routes.mushaf(student.id, type, page))
                    },
                    onRecordTeacherExam = { score, notes ->
                        vm.recordTeacherExam(student, score, notes)
                    },
                    onNominateAdminExam = { vm.nominateForAdminExam(student) },
                    onShowToast = vm::showToast
                )
            }

            composable(
                route = Routes.MUSHAF,
                arguments = listOf(
                    navArgument("studentId") { type = NavType.StringType },
                    navArgument("type") { type = NavType.StringType },
                    navArgument("page") { type = NavType.IntType }
                )
            ) { entry ->
                val studentId = entry.arguments?.getString("studentId") ?: return@composable
                val typeStr = entry.arguments?.getString("type") ?: RecitationType.HIFZ.name
                val page = entry.arguments?.getInt("page") ?: 1
                val type = runCatching { RecitationType.valueOf(typeStr) }.getOrDefault(RecitationType.HIFZ)
                val student = activeData.students.firstOrNull { it.id == studentId } ?: return@composable
                val school = activeData.school ?: return@composable

                MushafRecitationScreen(
                    school = school,
                    student = student,
                    recitationType = type,
                    initialPage = page,
                    mushafFontSp = prefs.mushafFontSp,
                    mushafState = mushafState,
                    onLoadPage = vm::loadMushafPage,
                    onAdjustMushafFont = vm::adjustMushafFont,
                    onBack = { navController.popBackStack() },
                    onCompleteSession = { pageNum, sSurah, sAyah, eSurah, eAyah, ayahCount, mistakes, switchToNext ->
                        vm.saveRecitationSession(
                            student = student,
                            type = type,
                            pageNumber = pageNum,
                            startSurah = sSurah,
                            startAyah = sAyah,
                            endSurah = eSurah,
                            endAyah = eAyah,
                            ayahCount = ayahCount,
                            mistakes = mistakes
                        ) {
                            if (switchToNext != null) {
                                val nextPage = if (switchToNext == RecitationType.HIFZ) {
                                    student.nextHifzPage
                                } else {
                                    student.nextReviewPage
                                }
                                navController.navigate(Routes.mushaf(student.id, switchToNext, nextPage)) {
                                    popUpTo(Routes.MUSHAF) { inclusive = true }
                                }
                            } else {
                                navController.popBackStack()
                            }
                        }
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 12.dp, end = 12.dp)
        )
    }
}
