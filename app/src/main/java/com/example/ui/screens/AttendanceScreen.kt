package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HalaqaEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.DateUtils
import com.example.ui.components.RabiaCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.viewmodel.ActiveSchoolData

private enum class AttendanceFilter { ALL, PRESENT, ABSENT, LATE, EXCUSED, UNMARKED }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AttendanceScreen(
    halaqa: HalaqaEntity,
    data: ActiveSchoolData,
    onBack: () -> Unit,
    onSetStatus: (studentId: String, dateIso: String, status: AttendanceStatus) -> Unit,
    onMarkRemainingPresent: (unmarkedIds: List<String>, dateIso: String) -> Unit
) {
    val school = data.school ?: return
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current

    var selectedDateIso by rememberSaveable { mutableStateOf(DateUtils.todayIso()) }
    var activeFilter by remember { mutableStateOf(AttendanceFilter.ALL) }
    var showDateDialog by remember { mutableStateOf(false) }

    val students = remember(data.students, halaqa.id) {
        data.students.filter { it.halaqaId == halaqa.id }
    }
    val dateAttendanceMap = remember(data.attendance, halaqa.id, selectedDateIso) {
        data.attendance.filter { it.halaqaId == halaqa.id && it.dateIso == selectedDateIso }
            .associateBy { it.studentId }
    }
    val dateRecitedSet = remember(data.sessions, halaqa.id, selectedDateIso) {
        data.sessions.filter { it.halaqaId == halaqa.id && it.dateIso == selectedDateIso }
            .map { it.studentId }.toSet()
    }

    val isHoliday = remember(selectedDateIso, school.holidayDaysCsv) {
        DateUtils.isHoliday(selectedDateIso, school.holidayDaysCsv)
    }

    val presentCount = students.count { dateAttendanceMap[it.id]?.status == AttendanceStatus.PRESENT.name }
    val absentCount = students.count { dateAttendanceMap[it.id]?.status == AttendanceStatus.ABSENT.name }
    val lateCount = students.count { dateAttendanceMap[it.id]?.status == AttendanceStatus.LATE.name }
    val excusedCount = students.count { dateAttendanceMap[it.id]?.status == AttendanceStatus.EXCUSED.name }
    val unmarkedStudents = students.filter { it.id !in dateAttendanceMap }
    val recitedCount = students.count { it.id in dateRecitedSet || dateAttendanceMap[it.id]?.recitedToday == true }
    val notRecitedCount = (students.size - recitedCount).coerceAtLeast(0)

    val displayedStudents = remember(students, dateAttendanceMap, activeFilter) {
        when (activeFilter) {
            AttendanceFilter.ALL -> students
            AttendanceFilter.PRESENT -> students.filter { dateAttendanceMap[it.id]?.status == AttendanceStatus.PRESENT.name }
            AttendanceFilter.ABSENT -> students.filter { dateAttendanceMap[it.id]?.status == AttendanceStatus.ABSENT.name }
            AttendanceFilter.LATE -> students.filter { dateAttendanceMap[it.id]?.status == AttendanceStatus.LATE.name }
            AttendanceFilter.EXCUSED -> students.filter { dateAttendanceMap[it.id]?.status == AttendanceStatus.EXCUSED.name }
            AttendanceFilter.UNMARKED -> students.filter { it.id !in dateAttendanceMap }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("attendance_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.close)
                    }
                },
                title = {
                    Column {
                        Text(text = s.attendance, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = halaqa.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = { showDateDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("attendance_date_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = DateUtils.formatDisplayDate(selectedDateIso, s.isArabic),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 2 rows of colored Status Filter Chips
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AttendanceStatusChip(
                        label = "${s.present} ($presentCount)",
                        color = ext.success,
                        selected = activeFilter == AttendanceFilter.PRESENT,
                        onClick = {
                            activeFilter = if (activeFilter == AttendanceFilter.PRESENT) AttendanceFilter.ALL else AttendanceFilter.PRESENT
                        }
                    )
                    AttendanceStatusChip(
                        label = "${s.absent} ($absentCount)",
                        color = ext.errorRed,
                        selected = activeFilter == AttendanceFilter.ABSENT,
                        onClick = {
                            activeFilter = if (activeFilter == AttendanceFilter.ABSENT) AttendanceFilter.ALL else AttendanceFilter.ABSENT
                        }
                    )
                    AttendanceStatusChip(
                        label = "${s.late} ($lateCount)",
                        color = ext.reviewOrange,
                        selected = activeFilter == AttendanceFilter.LATE,
                        onClick = {
                            activeFilter = if (activeFilter == AttendanceFilter.LATE) AttendanceFilter.ALL else AttendanceFilter.LATE
                        }
                    )
                    AttendanceStatusChip(
                        label = "${s.excused} ($excusedCount)",
                        color = ext.excusedSlate,
                        selected = activeFilter == AttendanceFilter.EXCUSED,
                        onClick = {
                            activeFilter = if (activeFilter == AttendanceFilter.EXCUSED) AttendanceFilter.ALL else AttendanceFilter.EXCUSED
                        }
                    )
                    AttendanceStatusChip(
                        label = "${s.unmarked} (${unmarkedStudents.size})",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        selected = activeFilter == AttendanceFilter.UNMARKED,
                        onClick = {
                            activeFilter = if (activeFilter == AttendanceFilter.UNMARKED) AttendanceFilter.ALL else AttendanceFilter.UNMARKED
                        }
                    )
                }
            }

            // Bulk Action Button: Mark Remaining Present
            if (unmarkedStudents.isNotEmpty()) {
                item {
                    Button(
                        onClick = {
                            onMarkRemainingPresent(unmarkedStudents.map { it.id }, selectedDateIso)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("mark_remaining_present_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.success.copy(alpha = 0.2f),
                            contentColor = ext.success
                        ),
                        border = BorderStroke(1.dp, ext.success.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${s.markRemainingPresent} (${unmarkedStudents.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Automatic Holiday Banner when selected date falls on school's configured holidays
            if (isHoliday) {
                item {
                    RabiaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("holiday_banner_card"),
                        containerColor = ext.holidayBg,
                        borderColor = ext.holidayBorder.copy(alpha = 0.65f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BeachAccess,
                                contentDescription = s.holidayBannerTitle,
                                tint = ext.holidayBorder,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = s.holidayBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.holidayBorder,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.holidayBannerBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Recitation linkage summary line
            item {
                Text(
                    text = "${s.notRecitedCount} ($notRecitedCount) · ${s.recitedCount} ($recitedCount)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Student Attendance Cards
            items(displayedStudents, key = { it.id }) { student ->
                val record = dateAttendanceMap[student.id]
                val recited = student.id in dateRecitedSet || record?.recitedToday == true
                val currentStatus = record?.status?.let {
                    runCatching { AttendanceStatus.valueOf(it) }.getOrNull()
                }

                RabiaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_card_${student.id}"),
                    containerColor = if (recited) ext.presentCardTint else MaterialTheme.colorScheme.surface,
                    borderColor = if (recited) ext.success.copy(alpha = 0.4f) else ext.cardBorder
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
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 4-button segmented one-handed status bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AttendanceActionSegment(
                            label = s.present,
                            selected = currentStatus == AttendanceStatus.PRESENT,
                            color = ext.success,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetStatus(student.id, selectedDateIso, AttendanceStatus.PRESENT) }
                        )
                        AttendanceActionSegment(
                            label = s.absent,
                            selected = currentStatus == AttendanceStatus.ABSENT,
                            color = ext.errorRed,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetStatus(student.id, selectedDateIso, AttendanceStatus.ABSENT) }
                        )
                        AttendanceActionSegment(
                            label = s.late,
                            selected = currentStatus == AttendanceStatus.LATE,
                            color = ext.reviewOrange,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetStatus(student.id, selectedDateIso, AttendanceStatus.LATE) }
                        )
                        AttendanceActionSegment(
                            label = s.excused,
                            selected = currentStatus == AttendanceStatus.EXCUSED,
                            color = ext.excusedSlate,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetStatus(student.id, selectedDateIso, AttendanceStatus.EXCUSED) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showDateDialog) {
        val recentDates = remember { (0..13).map { DateUtils.daysAgoIso(it) } }
        AlertDialog(
            onDismissRequest = { showDateDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (s.isArabic) "اختر التاريخ" else "Select Date")
                    Row {
                        IconButton(onClick = {
                            selectedDateIso = DateUtils.shiftIsoDate(selectedDateIso, -1)
                        }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                        }
                        IconButton(onClick = {
                            selectedDateIso = DateUtils.shiftIsoDate(selectedDateIso, 1)
                        }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentDates.take(7).forEach { iso ->
                        val dayName = DateUtils.formatDayName(DateUtils.isoDayOfWeek(iso), s.isArabic)
                        val holidayTag = if (DateUtils.isHoliday(iso, school.holidayDaysCsv)) {
                            " · ${s.holidayBannerTitle}"
                        } else ""
                        val selected = iso == selectedDateIso
                        Surface(
                            onClick = {
                                selectedDateIso = iso
                                showDateDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${DateUtils.formatDisplayDate(iso, s.isArabic)} ($dayName)$holidayTag",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDateDialog = false }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun AttendanceStatusChip(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) color.copy(alpha = 0.24f) else color.copy(alpha = 0.08f),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, color.copy(alpha = if (selected) 0.9f else 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AttendanceActionSegment(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) color.copy(alpha = 0.24f) else LocalRabiaColors.current.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) color else LocalRabiaColors.current.cardBorder
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
