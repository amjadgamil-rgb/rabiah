package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamEntity
import com.example.data.local.HalaqaEntity
import com.example.data.local.SchoolEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.AppLanguage
import com.example.data.model.DateUtils
import com.example.data.model.ExamKind
import com.example.data.model.ExamStatus
import com.example.data.model.FontSizePreference
import com.example.data.model.RecitationType
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import com.example.ui.components.AndroidSystemHelpers
import com.example.ui.components.CertificatePreviewDialog
import com.example.ui.components.RabiaCard
import com.example.ui.components.VideoGuideDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.viewmodel.ActiveSchoolData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    data: ActiveSchoolData,
    preferences: UserPreferences,
    onOpenHalaqa: (HalaqaEntity) -> Unit,
    onUpsertHalaqa: (name: String, teacherId: String, existingId: String?) -> Unit,
    onAddTeacher: (name: String, username: String, password: String, onAdded: (TeacherEntity) -> Unit) -> Unit,
    onResetTeacherPassword: (TeacherEntity, String) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onCompleteAdminExam: (ExamEntity, Int, String) -> Unit,
    onUpdateSchool: (SchoolEntity) -> Unit,
    onDeleteSchool: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetFontSize: (FontSizePreference) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onAddNote: (String) -> Unit,
    onSwitchToTeacherDemo: () -> Unit,
    onLogout: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val school = data.school ?: return
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var showHalaqaDialog by remember { mutableStateOf(false) }
    var editingHalaqa by remember { mutableStateOf<HalaqaEntity?>(null) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showDirectorGuide by remember { mutableStateOf(false) }
    var showTeacherGuide by remember { mutableStateOf(false) }

    val pendingExamsCount = remember(data.exams) {
        data.exams.count { it.examKind == ExamKind.ADMIN.name && it.status == ExamStatus.PENDING.name }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column {
                        Text(
                            text = school.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${school.directorName} · ${s.schoolCodeLabel} ${school.code}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onShowToast(s.offlineReady) }) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = s.offlineReady,
                            tint = ext.success
                        )
                    }
                    IconButton(onClick = { showNotesDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.StickyNote2,
                            contentDescription = s.yourNotes,
                            tint = ext.gold
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { topMenuExpanded = true },
                            modifier = Modifier.testTag("admin_more_menu")
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = topMenuExpanded,
                            onDismissRequest = { topMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(s.switchAccount) },
                                leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                                onClick = {
                                    topMenuExpanded = false
                                    onSwitchToTeacherDemo()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(s.logout) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                                onClick = {
                                    topMenuExpanded = false
                                    onLogout()
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            if (selectedTab == 0) Icons.Rounded.School else Icons.Outlined.School,
                            contentDescription = s.tabHalaqat
                        )
                    },
                    label = { Text(s.tabHalaqat, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("admin_tab_halaqat")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            if (selectedTab == 1) Icons.Rounded.Groups else Icons.Outlined.Groups,
                            contentDescription = s.tabTeachers
                        )
                    },
                    label = { Text(s.tabTeachers, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("admin_tab_teachers")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (pendingExamsCount > 0) {
                                    Badge(containerColor = ext.gold, contentColor = Color.Black) {
                                        Text("$pendingExamsCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                if (selectedTab == 2) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium,
                                contentDescription = s.tabExams
                            )
                        }
                    },
                    label = { Text(s.tabExams, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("admin_tab_exams")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Icon(
                            if (selectedTab == 3) Icons.Rounded.Settings else Icons.Outlined.Settings,
                            contentDescription = s.tabSettings
                        )
                    },
                    label = { Text(s.tabSettings, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("admin_tab_settings")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingHalaqa = null
                        showHalaqaDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("admin_add_halaqa_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = s.addHalaqa)
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> AdminHalaqatTab(
                    data = data,
                    onOpenHalaqa = onOpenHalaqa,
                    onEditHalaqa = {
                        editingHalaqa = it
                        showHalaqaDialog = true
                    },
                    onOpenVideoGuide = { showDirectorGuide = true }
                )
                1 -> AdminTeachersTab(
                    data = data,
                    onAddTeacher = onAddTeacher,
                    onResetPassword = onResetTeacherPassword,
                    onDeleteTeacher = onDeleteTeacher,
                    onShowToast = onShowToast
                )
                2 -> AdminExamsTab(
                    data = data,
                    onCompleteExam = onCompleteAdminExam,
                    onShowToast = onShowToast
                )
                else -> AdminSettingsTab(
                    school = school,
                    preferences = preferences,
                    onUpdateSchool = onUpdateSchool,
                    onSetLanguage = onSetLanguage,
                    onSetTheme = onSetTheme,
                    onSetFontSize = onSetFontSize,
                    onExportJson = onExportJson,
                    onExportCsv = onExportCsv,
                    onOpenNotes = { showNotesDialog = true },
                    onOpenDirectorGuide = { showDirectorGuide = true },
                    onOpenTeacherGuide = { showTeacherGuide = true },
                    onDeleteSchool = onDeleteSchool
                )
            }
        }
    }

    if (showHalaqaDialog) {
        HalaqaEditorDialog(
            initialHalaqa = editingHalaqa,
            teachers = data.teachers,
            onDismiss = { showHalaqaDialog = false },
            onSave = { name, teacherId ->
                showHalaqaDialog = false
                onUpsertHalaqa(name, teacherId, editingHalaqa?.id)
            }
        )
    }

    if (showNotesDialog) {
        NotesAndMessagesDialog(
            notes = data.notes,
            onAddNote = onAddNote,
            onDismiss = { showNotesDialog = false }
        )
    }

    if (showDirectorGuide) {
        VideoGuideDialog(
            title = s.directorVideoGuide,
            steps = if (s.isArabic) listOf(
                "متابعة الحلقات يومياً" to "راجع نسبة الإنجاز وأعداد الحفظ والمراجعة والأخطاء لكل حلقة من الشاشة الرئيسية.",
                "دعوة المعلمين" to "أنشئ حسابات المعلمين وشارك بيانات الدخول فوراً عبر واتساب أو النسخ.",
                "الاختبارات والشهادات" to "اعتمد اختبارات الطلاب المرشحين وأصدر شهادة مخصصة قابلة للطباعة والمشاركة."
            ) else listOf(
                "Monitor Daily Progress" to "Review completion rates, memorization, review counts, and mistakes per circle.",
                "Invite Teachers" to "Create teacher accounts and share login credentials directly via WhatsApp.",
                "Exams & Certificates" to "Grade nominated students and issue customized certificates."
            ),
            onDismiss = { showDirectorGuide = false }
        )
    }

    if (showTeacherGuide) {
        VideoGuideDialog(
            title = s.teacherVideoGuide,
            steps = if (s.isArabic) listOf(
                "التحضير السريع" to "حضّر جميع الطلاب بيد واحدة أو بضغطة «الباقون حاضرون»، مع احترام أيام الإجازة.",
                "المصحف التفاعلي" to "انقر على أي كلمة لتحديد نوع الخطأ وعلى رقم الآية لضبط بداية ونهاية التسميع.",
                "متابعة الطالب" to "افتح ملف الطالب لمتابعة التحليلات لآخر 30 يوماً أو ترشيحه لاختبار الإدارة."
            ) else listOf(
                "Fast Attendance" to "Mark attendance in one tap or bulk-mark remaining students present.",
                "Interactive Mushaf" to "Tap any word to log mistakes and tap ayah numbers to set the recitation range.",
                "Student Analytics" to "Review 30-day progress, weak spots, and nominate students for admin exams."
            ),
            onDismiss = { showTeacherGuide = false }
        )
    }
}

@Composable
private fun AdminHalaqatTab(
    data: ActiveSchoolData,
    onOpenHalaqa: (HalaqaEntity) -> Unit,
    onEditHalaqa: (HalaqaEntity) -> Unit,
    onOpenVideoGuide: () -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val today = DateUtils.todayIso()
    val totalStudents = data.students.size
    val todaySessions = remember(data.sessions, today) { data.sessions.filter { it.dateIso == today } }
    val finishedStudentIds = remember(todaySessions) { todaySessions.map { it.studentId }.toSet() }
    val completionPct = if (totalStudents == 0) 0 else (finishedStudentIds.size * 100 / totalStudents)
    val teachersMap = remember(data.teachers) { data.teachers.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RabiaCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = s.totalStudents,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$totalStudents",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = s.dailyCompletion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$completionPct%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.success
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (completionPct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ext.success,
                    trackColor = ext.cardBorder
                )
            }
        }

        items(data.halaqat, key = { it.id }) { halaqa ->
            val studentsInHalaqa = data.students.filter { it.halaqaId == halaqa.id }
            val halaqaSessionsToday = todaySessions.filter { it.halaqaId == halaqa.id }
            val doneCount = halaqaSessionsToday.map { it.studentId }.distinct().size
            val hifzCount = halaqaSessionsToday.count { it.type == RecitationType.HIFZ.name }
            val reviewCount = halaqaSessionsToday.count { it.type == RecitationType.REVIEW.name }
            val errorsCount = halaqaSessionsToday.sumOf { it.errorCount }
            val teacherName = teachersMap[halaqa.teacherId]?.name ?: "-"
            val progress = if (studentsInHalaqa.isEmpty()) 0f else doneCount.toFloat() / studentsInHalaqa.size

            RabiaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("halaqa_card_${halaqa.id}"),
                onClick = { onOpenHalaqa(halaqa) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = halaqa.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$teacherName · ${studentsInHalaqa.size} ${s.studentsCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onEditHalaqa(halaqa) }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = s.editHalaqa,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = ext.cardBorder
                )
                Spacer(Modifier.height(12.dp))
                // 4-column colored stats grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile(
                        label = s.finishedToday,
                        value = "$doneCount/${studentsInHalaqa.size}",
                        color = ext.success,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = s.hifz,
                        value = "$hifzCount",
                        color = ext.hifzBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = s.review,
                        value = "$reviewCount",
                        color = ext.reviewOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = s.mistakes,
                        value = "$errorsCount",
                        color = ext.errorRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenVideoGuide,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.gold)
            ) {
                Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.directorVideoGuide)
            }
            Spacer(Modifier.height(72.dp))
        }
    }
}

@Composable
private fun StatMiniTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminTeachersTab(
    data: ActiveSchoolData,
    onAddTeacher: (String, String, String, (TeacherEntity) -> Unit) -> Unit,
    onResetPassword: (TeacherEntity, String) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val context = LocalContext.current
    val school = data.school ?: return

    var showInviteDialog by remember { mutableStateOf(false) }
    var newlyInvitedTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var resetTarget by remember { mutableStateOf<TeacherEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<TeacherEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = { showInviteDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("invite_teacher_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.inviteTeacher, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }

        items(data.teachers, key = { it.id }) { teacher ->
            val halaqatCount = data.halaqat.count { it.teacherId == teacher.id }
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = teacher.name.take(1),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = teacher.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${teacher.username} · $halaqatCount ${s.halaqatCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { resetTarget = teacher }, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = s.resetPassword,
                            tint = ext.gold
                        )
                    }
                    IconButton(onClick = { deleteTarget = teacher }, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = s.delete,
                            tint = ext.errorRed
                        )
                    }
                }
            }
        }
    }

    if (showInviteDialog) {
        var name by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var tempPass by remember { mutableStateOf("123456") }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.inviteTeacher) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(s.teacherName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(s.username) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempPass,
                        onValueChange = { tempPass = it },
                        label = { Text(s.tempPassword) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && username.isNotBlank() && tempPass.length >= 4,
                    onClick = {
                        showInviteDialog = false
                        onAddTeacher(name, username, tempPass) { created ->
                            newlyInvitedTeacher = created
                        }
                    }
                ) { Text(s.add) }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text(s.cancel) }
            }
        )
    }

    newlyInvitedTeacher?.let { t ->
        val sharePayload = "السلام عليكم أستاذ ${t.name}\nتم تسجيلك في ${school.name} (رقم المدرسة: ${school.code})\nاسم المستخدم: ${t.username}\nكلمة المرور المؤقتة: ${t.password}"
        AlertDialog(
            onDismissRequest = { newlyInvitedTeacher = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(if (s.isArabic) "بيانات دخول المعلم" else "Teacher Credentials") },
            text = { Text(sharePayload, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = {
                    AndroidSystemHelpers.sharePlainText(context, s.shareWhatsapp, sharePayload)
                    newlyInvitedTeacher = null
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.shareWhatsapp)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    AndroidSystemHelpers.copyToClipboard(context, "credentials", sharePayload)
                    onShowToast(if (s.isArabic) "تم نسخ البيانات" else "Copied")
                    newlyInvitedTeacher = null
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.copyCredentials)
                }
            }
        )
    }

    resetTarget?.let { t ->
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("${s.resetPassword}: ${t.name}") },
            text = {
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text(s.newPassword) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = newPass.length >= 4,
                    onClick = {
                        onResetPassword(t, newPass)
                        resetTarget = null
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { resetTarget = null }) { Text(s.cancel) }
            }
        )
    }

    deleteTarget?.let { t ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.delete) },
            text = { Text("${s.deleteTeacherConfirm}\n(${t.name})") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorRed),
                    onClick = {
                        onDeleteTeacher(t.id)
                        deleteTarget = null
                    }
                ) { Text(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun AdminExamsTab(
    data: ActiveSchoolData,
    onCompleteExam: (ExamEntity, Int, String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val context = LocalContext.current
    val school = data.school ?: return
    val studentsMap = remember(data.students) { data.students.associateBy { it.id } }
    val halaqatMap = remember(data.halaqat) { data.halaqat.associateBy { it.id } }

    val pending = remember(data.exams) {
        data.exams.filter { it.examKind == ExamKind.ADMIN.name && it.status == ExamStatus.PENDING.name }
    }
    val completed = remember(data.exams) {
        data.exams.filter { it.status == ExamStatus.COMPLETED.name }
    }

    var gradingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var certificateExam by remember { mutableStateOf<ExamEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = s.pendingExams, style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = CircleShape,
                    color = ext.gold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${pending.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.gold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (pending.isEmpty()) {
            item {
                RabiaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.noNominationsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(pending, key = { it.id }) { exam ->
                val studentName = studentsMap[exam.studentId]?.name ?: "-"
                val halaqaName = halaqatMap[exam.halaqaId]?.name ?: "-"
                RabiaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ext.gold.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = studentName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$halaqaName · ${exam.dateIso}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { gradingExam = exam },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.startExam)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = s.pastExams, style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = CircleShape,
                    color = ext.success.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${completed.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.success,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                    )
                }
            }
        }

        items(completed, key = { it.id }) { exam ->
            val studentName = studentsMap[exam.studentId]?.name ?: "-"
            val halaqaName = halaqatMap[exam.halaqaId]?.name ?: "-"
            val score = exam.score ?: 0
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = studentName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$halaqaName · ${exam.dateIso}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (exam.notes.isNotBlank()) {
                            Text(
                                text = exam.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$score%",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (exam.passed) ext.success else ext.errorRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (exam.passed) s.passedLabel else s.failedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (exam.passed) ext.success else ext.errorRed
                        )
                    }
                }
                if (exam.passed) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { certificateExam = exam },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.gold)
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.previewCertificate)
                    }
                }
            }
        }
    }

    gradingExam?.let { exam ->
        val studentName = studentsMap[exam.studentId]?.name ?: "-"
        var scoreText by remember { mutableStateOf("90") }
        var notes by remember { mutableStateOf(exam.notes) }
        val scoreNum = scoreText.toIntOrNull()?.coerceIn(0, 100)
        val willPass = (scoreNum ?: 0) >= school.examPassScore

        AlertDialog(
            onDismissRequest = { gradingExam = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("${s.startExam}: $studentName") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { if (it.length <= 3) scoreText = it.filter(Char::isDigit) },
                        label = { Text(s.examScore) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (scoreNum != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (willPass) ext.success else ext.errorRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (willPass) {
                                    "${s.passedLabel} (≥ ${school.examPassScore}%)"
                                } else {
                                    "${s.failedLabel} (< ${school.examPassScore}%)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (willPass) ext.success else ext.errorRed
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(s.examNotes) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = scoreNum != null,
                    onClick = {
                        onCompleteExam(exam, scoreNum ?: 0, notes)
                        gradingExam = null
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { gradingExam = null }) { Text(s.cancel) }
            }
        )
    }

    certificateExam?.let { exam ->
        val studentName = studentsMap[exam.studentId]?.name ?: "-"
        val halaqaName = halaqatMap[exam.halaqaId]?.name ?: "-"
        val score = exam.score ?: 0
        val rendered = school.certificateTemplate
            .replace("{اسم_الطالب}", studentName)
            .replace("{الحلقة}", halaqaName)
            .replace("{الدرجة}", "$score")
            .replace("{التاريخ}", exam.dateIso)

        CertificatePreviewDialog(
            schoolName = school.name,
            directorName = school.directorName,
            studentName = studentName,
            halaqaName = halaqaName,
            score = score,
            date = exam.dateIso,
            renderedBody = rendered,
            onShareText = { text ->
                AndroidSystemHelpers.sharePlainText(context, s.previewCertificate, text)
            },
            onPrintHtml = { html ->
                AndroidSystemHelpers.printHtmlDocument(context, "شهادة_$studentName", html)
                onShowToast(if (s.isArabic) "جاري فتح معاينة الطباعة..." else "Opening print dialog...")
            },
            onDismiss = { certificateExam = null }
        )
    }
}

@Composable
fun HalaqaEditorDialog(
    initialHalaqa: HalaqaEntity?,
    teachers: List<TeacherEntity>,
    defaultTeacherId: String? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, teacherId: String) -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initialHalaqa?.name ?: "") }
    var selectedTeacherId by remember {
        mutableStateOf(initialHalaqa?.teacherId ?: defaultTeacherId ?: teachers.firstOrNull()?.id ?: "")
    }
    var teacherDropdownOpen by remember { mutableStateOf(false) }
    val selectedTeacherName = teachers.firstOrNull { it.id == selectedTeacherId }?.name ?: "-"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initialHalaqa == null) s.addHalaqa else s.editHalaqa) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.halaqaName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (teachers.isNotEmpty() && defaultTeacherId == null) {
                    Box {
                        OutlinedButton(
                            onClick = { teacherDropdownOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("${s.assignTeacher}: $selectedTeacherName")
                        }
                        DropdownMenu(
                            expanded = teacherDropdownOpen,
                            onDismissRequest = { teacherDropdownOpen = false }
                        ) {
                            teachers.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.name) },
                                    onClick = {
                                        selectedTeacherId = t.id
                                        teacherDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && selectedTeacherId.isNotBlank(),
                onClick = { onSave(name, selectedTeacherId) }
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
fun NotesAndMessagesDialog(
    notes: List<com.example.data.local.FeedbackNoteEntity>,
    onAddNote: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var newNote by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(s.yourNotes) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notes.take(5).forEach { note ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LocalRabiaColors.current.surfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${note.authorName} · ${note.dateIso}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalRabiaColors.current.gold
                            )
                            Text(text = note.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                HorizontalDivider()
                OutlinedTextField(
                    value = newNote,
                    onValueChange = { newNote = it },
                    label = { Text(if (s.isArabic) "أضف ملاحظة جديدة" else "Add a new note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = newNote.isNotBlank(),
                onClick = {
                    onAddNote(newNote)
                    newNote = ""
                }
            ) { Text(s.add) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.close) }
        }
    )
}
