package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HalaqaEntity
import com.example.data.local.StudentEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceStatus
import com.example.data.model.CurrentSession
import com.example.data.model.DateUtils
import com.example.data.model.RecitationType
import com.example.data.quran.QuranMetadata
import com.example.ui.components.OfflineSyncPill
import com.example.ui.components.RabiaCard
import com.example.ui.components.VideoGuideDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.viewmodel.ActiveSchoolData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    session: CurrentSession,
    data: ActiveSchoolData,
    language: AppLanguage,
    isDark: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenHalaqa: (HalaqaEntity) -> Unit,
    onAddHalaqa: (name: String, teacherId: String) -> Unit,
    onAddNote: (String) -> Unit,
    onSwitchToDirectorDemo: () -> Unit,
    onLogout: () -> Unit
) {
    val school = data.school ?: return
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val today = DateUtils.todayIso()

    val myHalaqat = remember(data.halaqat, session.userId) {
        data.halaqat.filter { it.teacherId == session.userId }
    }
    val myHalaqaIds = remember(myHalaqat) { myHalaqat.map { it.id }.toSet() }
    val myStudents = remember(data.students, myHalaqaIds) {
        data.students.filter { it.halaqaId in myHalaqaIds }
    }
    val todayDoneIds = remember(data.sessions, myHalaqaIds, today) {
        data.sessions.filter { it.halaqaId in myHalaqaIds && it.dateIso == today }
            .map { it.studentId }.toSet()
    }
    val completionPct = if (myStudents.isEmpty()) 0 else (todayDoneIds.size * 100 / myStudents.size)

    var menuOpen by remember { mutableStateOf(false) }
    var showAddHalaqa by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Column {
                        Text(
                            text = session.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = school.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    OfflineSyncPill(compact = true)
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = onToggleLanguage) {
                        Text(if (language == AppLanguage.AR) "EN" else "AR", fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = s.themeLabel,
                            tint = ext.gold
                        )
                    }
                    IconButton(onClick = { showNotesDialog = true }) {
                        Icon(Icons.Outlined.StickyNote2, contentDescription = s.yourNotes, tint = ext.gold)
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = null)
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(s.switchAccount) },
                                leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    onSwitchToDirectorDemo()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(s.logout) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    onLogout()
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddHalaqa = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(s.addHalaqa) },
                modifier = Modifier.testTag("teacher_add_halaqa_fab")
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OfflineSyncPill(compact = false)
            }
            item {
                RabiaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = s.teacherHomeSummary,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${todayDoneIds.size}/${myStudents.size} ${s.finishedToday}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "$completionPct%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.success,
                            fontWeight = FontWeight.Bold
                        )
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

            if (myHalaqat.isEmpty()) {
                item {
                    RabiaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (s.isArabic) "لا توجد حلقات مسندة لك بعد. اضغط «+ حلقة جديدة» للبدء."
                            else "No circles assigned yet. Tap '+ New Circle' to start.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(myHalaqat, key = { it.id }) { halaqa ->
                    val students = data.students.filter { it.halaqaId == halaqa.id }
                    val doneToday = data.sessions
                        .filter { it.halaqaId == halaqa.id && it.dateIso == today }
                        .map { it.studentId }.distinct().size
                    val progress = if (students.isEmpty()) 0f else doneToday.toFloat() / students.size

                    RabiaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teacher_halaqa_card_${halaqa.id}"),
                        onClick = { onOpenHalaqa(halaqa) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = halaqa.name,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = halaqa.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${students.size} ${s.studentsCountSuffix} · ${s.finishedToday}: $doneToday/${students.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.success.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "$doneToday/${students.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.success,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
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
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showGuideDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.gold)
                ) {
                    Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.teacherVideoGuide)
                }
                Spacer(Modifier.height(72.dp))
            }
        }
    }

    if (showAddHalaqa) {
        HalaqaEditorDialog(
            initialHalaqa = null,
            teachers = data.teachers,
            defaultTeacherId = session.userId,
            onDismiss = { showAddHalaqa = false },
            onSave = { name, teacherId ->
                showAddHalaqa = false
                onAddHalaqa(name, teacherId)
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

    if (showGuideDialog) {
        VideoGuideDialog(
            title = s.teacherVideoGuide,
            steps = if (s.isArabic) listOf(
                "الدخول للحلقة والتحضير" to "اضغط على اسم الحلقة ثم زر التحضير لتسجيل حضور الطلاب بلمسة واحدة.",
                "التسميع من المصحف التفاعلي" to "اختر حفظ أو مراجعة بجانب الطالب، اضغط الكلمات للأخطاء ورقم الآية للنطاق.",
                "ملف الطالب والتحليلات" to "اضغط اسم الطالب لاستعراض سجله ومواضع المراجعة وترشيحه لاختبار الإدارة."
            ) else listOf(
                "Open Circle & Attendance" to "Tap a circle then Attendance to mark roll call in one hand.",
                "Interactive Mushaf" to "Tap Hifz or Review beside a student, tap words for mistakes and ayah numbers for range.",
                "Student Profile" to "Tap a student's name to view 30-day analytics and nominate them for admin exams."
            ),
            onDismiss = { showGuideDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalaqaStudentsScreen(
    halaqa: HalaqaEntity,
    data: ActiveSchoolData,
    onBack: () -> Unit,
    onOpenAttendance: () -> Unit,
    onAddStudent: (String) -> Unit,
    onOpenStudentProfile: (StudentEntity) -> Unit,
    onStartRecitation: (StudentEntity, RecitationType) -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val today = DateUtils.todayIso()
    var query by rememberSaveable { mutableStateOf("") }
    var showAddStudentDialog by remember { mutableStateOf(false) }

    val halaqaStudents = remember(data.students, halaqa.id) {
        data.students.filter { it.halaqaId == halaqa.id }
    }
    val todayAttendanceMap = remember(data.attendance, halaqa.id, today) {
        data.attendance.filter { it.halaqaId == halaqa.id && it.dateIso == today }
            .associateBy { it.studentId }
    }
    val todayRecitedSet = remember(data.sessions, halaqa.id, today) {
        data.sessions.filter { it.halaqaId == halaqa.id && it.dateIso == today }
            .map { it.studentId }.toSet()
    }
    val unmarkedCount = remember(halaqaStudents, todayAttendanceMap) {
        halaqaStudents.count { it.id !in todayAttendanceMap }
    }

    val filtered = remember(halaqaStudents, query) {
        val q = query.trim()
        if (q.isEmpty()) halaqaStudents else halaqaStudents.filter { it.name.contains(q, ignoreCase = true) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("students_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.close)
                    }
                },
                title = {
                    Column {
                        Text(text = halaqa.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = "${halaqaStudents.size} ${s.studentsCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = onOpenAttendance,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("open_attendance_button")
                    ) {
                        Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.attendance, style = MaterialTheme.typography.labelLarge)
                        if (unmarkedCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ext.reviewOrange)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$unmarkedCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(s.searchStudentHint, style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showAddStudentDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("add_student_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = s.addStudent, modifier = Modifier.size(20.dp))
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { student ->
                    val att = todayAttendanceMap[student.id]
                    val recited = student.id in todayRecitedSet || att?.recitedToday == true
                    val statusEnum = att?.status?.let {
                        runCatching { AttendanceStatus.valueOf(it) }.getOrNull()
                    }
                    val nextHifzSurah = QuranMetadata.surahByNumber(student.nextHifzSurah)
                    val nextHifzText = if (s.isArabic) {
                        "${nextHifzSurah.nameAr} · آية ${student.nextHifzAyah}"
                    } else {
                        "${nextHifzSurah.nameEn} · Ayah ${student.nextHifzAyah}"
                    }

                    RabiaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_card_${student.id}"),
                        containerColor = if (recited) ext.presentCardTint else MaterialTheme.colorScheme.surface,
                        borderColor = if (recited) ext.success.copy(alpha = 0.35f) else ext.cardBorder,
                        onClick = { onOpenStudentProfile(student) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "${s.hifz}: $nextHifzText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (recited) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ext.success.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, ext.success.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = s.recitedCheck,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.success,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (statusEnum != null) {
                                    val statusColor = when (statusEnum) {
                                        AttendanceStatus.PRESENT -> ext.success
                                        AttendanceStatus.ABSENT -> ext.errorRed
                                        AttendanceStatus.LATE -> ext.reviewOrange
                                        AttendanceStatus.EXCUSED -> ext.excusedSlate
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = statusColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = s.attendanceLabel(statusEnum),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ext.excusedSlate.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = s.unmarked,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.excusedSlate,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onStartRecitation(student, RecitationType.HIFZ) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("start_hifz_${student.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.hifzBlue.copy(alpha = 0.18f),
                                    contentColor = ext.hifzBlue
                                )
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.hifz, style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = { onStartRecitation(student, RecitationType.REVIEW) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("start_review_${student.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.reviewOrange.copy(alpha = 0.18f),
                                    contentColor = ext.reviewOrange
                                )
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.review, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showAddStudentDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.addStudent) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.studentName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddStudent(name)
                        showAddStudentDialog = false
                    }
                ) { Text(s.add) }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text(s.cancel) }
            }
        )
    }
}
