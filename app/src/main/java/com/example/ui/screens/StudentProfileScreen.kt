package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamEntity
import com.example.data.local.RecitationSessionEntity
import com.example.data.local.StudentEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.DateUtils
import com.example.data.model.ExamKind
import com.example.data.model.ExamStatus
import com.example.data.model.ModelJsonCodec
import com.example.data.model.RecitationType
import com.example.data.quran.QuranMetadata
import com.example.ui.components.AndroidSystemHelpers
import com.example.ui.components.CertificatePreviewDialog
import com.example.ui.components.RabiaCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.theme.UthmaniFontFamily
import com.example.ui.viewmodel.ActiveSchoolData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentProfileScreen(
    student: StudentEntity,
    data: ActiveSchoolData,
    onBack: () -> Unit,
    onStartRecitation: (RecitationType, Int) -> Unit,
    onRecordTeacherExam: (score: Int, notes: String) -> Unit,
    onNominateAdminExam: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val school = data.school ?: return
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current
    val context = LocalContext.current

    val halaqaName = remember(data.halaqat, student.halaqaId) {
        data.halaqat.firstOrNull { it.id == student.halaqaId }?.name ?: "-"
    }

    val allStudentSessions = remember(data.sessions, student.id) {
        data.sessions.filter { it.studentId == student.id }.sortedByDescending { it.timestampMillis }
    }
    val hifzSessions = remember(allStudentSessions) {
        allStudentSessions.filter { it.type == RecitationType.HIFZ.name }
    }
    val reviewSessions = remember(allStudentSessions) {
        allStudentSessions.filter { it.type == RecitationType.REVIEW.name }
    }

    var selectedLogTab by rememberSaveable { mutableStateOf(RecitationType.HIFZ) }
    var inspectingSession by remember { mutableStateOf<RecitationSessionEntity?>(null) }
    var showTeacherExamDialog by remember { mutableStateOf(false) }
    var certificateExam by remember { mutableStateOf<ExamEntity?>(null) }

    // 30-day window analytics
    val cutoffMillis = remember { System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000 }
    val sessions30d = remember(allStudentSessions, cutoffMillis) {
        allStudentSessions.filter { it.timestampMillis >= cutoffMillis }
    }
    val hifzAyahs30d = sessions30d.filter { it.type == RecitationType.HIFZ.name }.sumOf { it.ayahCount }
    val reviewAyahs30d = sessions30d.filter { it.type == RecitationType.REVIEW.name }.sumOf { it.ayahCount }
    val hifzCount30d = sessions30d.count { it.type == RecitationType.HIFZ.name }
    val reviewCount30d = sessions30d.count { it.type == RecitationType.REVIEW.name }
    val avgScore30d = if (sessions30d.isEmpty()) 0 else sessions30d.sumOf { it.score } / sessions30d.size
    val avgErrors30d = if (sessions30d.isEmpty()) 0 else sessions30d.sumOf { it.errorCount } / sessions30d.size

    // Circle 30-day average comparison
    val halaqaSessions30d = remember(data.sessions, student.halaqaId, cutoffMillis) {
        data.sessions.filter { it.halaqaId == student.halaqaId && it.timestampMillis >= cutoffMillis }
    }
    val halaqaAvgScore = if (halaqaSessions30d.isEmpty()) 100 else halaqaSessions30d.sumOf { it.score } / halaqaSessions30d.size

    // Attendance ratio respecting holiday days (holidays never count as absences!)
    val studentAttendance = remember(data.attendance, student.id, school.holidayDaysCsv) {
        data.attendance.filter { it.studentId == student.id }
    }
    val presentDays = studentAttendance.count {
        it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name
    }
    val absentDays = studentAttendance.count {
        it.status == AttendanceStatus.ABSENT.name && !DateUtils.isHoliday(it.dateIso, school.holidayDaysCsv)
    }
    val totalTrackedDays = (presentDays + absentDays).coerceAtLeast(presentDays)

    // Weak spots: pages/surahs with mistakes
    val weakSpots = remember(allStudentSessions) {
        allStudentSessions
            .filter { it.errorCount > 0 }
            .groupBy { Pair(it.startSurah, it.pageNumber) }
            .map { (key, list) ->
                WeakSpotItem(
                    surahNumber = key.first,
                    pageNumber = key.second,
                    totalErrors = list.sumOf { it.errorCount }
                )
            }
            .sortedByDescending { it.totalErrors }
    }

    val studentExams = remember(data.exams, student.id) {
        data.exams.filter { it.studentId == student.id }
    }
    val hasPendingAdminExam = student.nominatedForAdminExam ||
        studentExams.any { it.examKind == ExamKind.ADMIN.name && it.status == ExamStatus.PENDING.name }
    val latestPassedAdminExam = studentExams.firstOrNull {
        it.examKind == ExamKind.ADMIN.name && it.status == ExamStatus.COMPLETED.name && it.passed
    }

    val nextHifzSurah = QuranMetadata.surahByNumber(student.nextHifzSurah)
    val nextReviewSurah = QuranMetadata.surahByNumber(student.nextReviewSurah)

    val buildParentReportText = {
        "📋 تقرير الطالب: ${student.name}\n" +
            "المدرسة: ${school.name}\n" +
            "الحلقة: $halaqaName\n\n" +
            "📖 الحفظ القادم: ${nextHifzSurah.nameAr} · آية ${student.nextHifzAyah}\n" +
            "🔄 المراجعة القادمة: ${nextReviewSurah.nameAr} · آية ${student.nextReviewAyah}\n\n" +
            "📊 ملخص آخر 30 يوماً:\n" +
            "- آيات الحفظ: $hifzAyahs30d | المراجعة: $reviewAyahs30d\n" +
            "- عدد التسميعات: ${sessions30d.size}\n" +
            "- متوسط الدرجة: $avgScore30d% (${s.gradeLabel(avgScore30d)})\n" +
            "- الحضور: $presentDays/$totalTrackedDays (غائب: $absentDays)"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.close)
                    }
                },
                title = {
                    Column {
                        Text(text = student.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = halaqaName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            AndroidSystemHelpers.sharePlainText(context, s.shareReport, buildParentReportText())
                        },
                        modifier = Modifier.testTag("profile_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = s.shareReport, tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = {
                            val html = buildStudentReportHtml(
                                school.name, halaqaName, student.name,
                                "${nextHifzSurah.nameAr} · آية ${student.nextHifzAyah}",
                                "${nextReviewSurah.nameAr} · آية ${student.nextReviewAyah}",
                                hifzAyahs30d, reviewAyahs30d, sessions30d.size, avgScore30d,
                                "$presentDays/$totalTrackedDays", absentDays
                            )
                            AndroidSystemHelpers.printHtmlDocument(context, "تقرير_${student.name}", html)
                            onShowToast(if (s.isArabic) "جاري فتح معاينة الطباعة..." else "Opening print preview...")
                        },
                        modifier = Modifier.testTag("profile_print_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = s.printReport, tint = ext.gold)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Next Path Card
            item {
                val totalErrorsAll = allStudentSessions.sumOf { it.errorCount }
                val summaryLine = if (s.isArabic) {
                    val countWord = if (allStudentSessions.size == 1) "تسميع واحد" else "${allStudentSessions.size} تسميعات"
                    "$countWord · $totalErrorsAll خطأ"
                } else {
                    "${allStudentSessions.size} sessions · $totalErrorsAll mistakes"
                }

                RabiaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = "${s.nextHifzStartsAt} ${if (s.isArabic) nextHifzSurah.nameAr else nextHifzSurah.nameEn} · ${if (s.isArabic) "آية" else "Ayah"} ${student.nextHifzAyah}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.hifzBlue
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${s.nextReviewStartsAt} ${if (s.isArabic) nextReviewSurah.nameAr else nextReviewSurah.nameEn} · ${if (s.isArabic) "آية" else "Ayah"} ${student.nextReviewAyah}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.reviewOrange
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = summaryLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartRecitation(RecitationType.HIFZ, student.nextHifzPage) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.hifzBlue.copy(alpha = 0.2f),
                                contentColor = ext.hifzBlue
                            )
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.hifz, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onStartRecitation(RecitationType.REVIEW, student.nextReviewPage) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.reviewOrange.copy(alpha = 0.2f),
                                contentColor = ext.reviewOrange
                            )
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.review, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Recitation Log Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = s.recitationLogTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = s.recitationLogSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.surfaceElevated)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SegmentedToggleBtn(
                            label = "${s.hifz} (${hifzSessions.size})",
                            selected = selectedLogTab == RecitationType.HIFZ,
                            accent = ext.hifzBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedLogTab = RecitationType.HIFZ }
                        )
                        SegmentedToggleBtn(
                            label = "${s.review} (${reviewSessions.size})",
                            selected = selectedLogTab == RecitationType.REVIEW,
                            accent = ext.reviewOrange,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedLogTab = RecitationType.REVIEW }
                        )
                    }
                }
            }

            val displayedSessions = if (selectedLogTab == RecitationType.HIFZ) hifzSessions else reviewSessions
            if (displayedSessions.isEmpty()) {
                item {
                    RabiaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (s.isArabic) "لا توجد جلسات مسجلة في هذا القسم بعد."
                            else "No sessions recorded in this category yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(displayedSessions, key = { it.id }) { sess ->
                    val startS = QuranMetadata.surahByNumber(sess.startSurah)
                    val endS = QuranMetadata.surahByNumber(sess.endSurah)
                    val rangeText = if (s.isArabic) {
                        "${startS.nameAr} · آية ${sess.startAyah} إلى ${endS.nameAr} · آية ${sess.endAyah}"
                    } else {
                        "${startS.nameEn} · Ayah ${sess.startAyah} to ${endS.nameEn} · Ayah ${sess.endAyah}"
                    }
                    val scoreColor = when {
                        sess.score >= 90 -> ext.success
                        sess.score >= 70 -> ext.reviewOrange
                        else -> ext.errorRed
                    }

                    RabiaCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { inspectingSession = sess }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = DateUtils.formatDateTime(sess.timestampMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = rangeText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (sess.errorCount == 0) s.noMistakesLabel
                                    else "${sess.errorCount} ${s.mistakes} (${s.hifz}: ${sess.hifzErrorCount} · ${if (s.isArabic) "تجويد" else "Tajweed"}: ${sess.tajweedErrorCount})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (sess.errorCount == 0) ext.success else ext.reviewOrange
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${sess.score}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = scoreColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.gradeLabel(sess.score),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scoreColor
                                )
                            }
                        }
                    }
                }
            }

            // 3. Weak Spots Needing Review
            item {
                RabiaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = s.weakSpotsTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                    Text(
                        text = s.weakSpotsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    if (weakSpots.isEmpty()) {
                        Text(
                            text = s.noWeakSpotsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.success
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            weakSpots.forEach { spot ->
                                val surah = QuranMetadata.surahByNumber(spot.surahNumber)
                                Surface(
                                    onClick = { onStartRecitation(RecitationType.REVIEW, spot.pageNumber) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.surfaceElevated,
                                    border = BorderStroke(1.dp, ext.reviewOrange.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${if (s.isArabic) surah.nameAr else surah.nameEn} · ${s.pageLabel} ${spot.pageNumber}",
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${spot.totalErrors} ${s.mistakes}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.errorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Exams Section
            item {
                RabiaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = s.tabExams, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showTeacherExamDialog = true },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = s.teacherExamBtn,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onNominateAdminExam,
                            enabled = !hasPendingAdminExam,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("nominate_admin_exam_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = s.nominateAdminExamBtn,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (hasPendingAdminExam) s.nominatedPending else s.notNominatedYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasPendingAdminExam) ext.gold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (latestPassedAdminExam != null) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { certificateExam = latestPassedAdminExam },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.gold)
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${s.previewCertificate} (${latestPassedAdminExam.score}%)")
                        }
                    }
                }
            }

            // 5. Analytics — Last 30 Days (2x2 Grid + Trend Sparkline)
            item {
                RabiaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = s.analytics30DaysTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                    Spacer(Modifier.height(12.dp))

                    // Row 1 of 2x2 Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsGridTile(
                            headline = "$hifzAyahs30d ${s.hifzAyahsLabel}",
                            subtext = String.format(s.andReviewAyahs, reviewAyahs30d),
                            accent = ext.hifzBlue,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsGridTile(
                            headline = "${sessions30d.size} ${s.totalRecitationsLabel}",
                            subtext = "${s.hifz} $hifzCount30d · ${s.review} $reviewCount30d",
                            accent = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    // Row 2 of 2x2 Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsGridTile(
                            headline = "$avgScore30d · ${s.gradeLabel(avgScore30d)}",
                            subtext = if (s.isArabic) "أخطاء $avgErrors30d في التسميع · الحلقة $halaqaAvgScore"
                            else "Avg $avgErrors30d mistakes · Circle $halaqaAvgScore",
                            accent = ext.success,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsGridTile(
                            headline = "$presentDays/$totalTrackedDays",
                            subtext = String.format(s.absentDaysLabel, absentDays),
                            accent = if (absentDays == 0) ext.success else ext.reviewOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = ext.cardBorder)
                    Spacer(Modifier.height(10.dp))

                    Text(text = s.recentMistakesTrend, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))

                    val recentForTrend = remember(allStudentSessions) {
                        allStudentSessions.take(10).reversed()
                    }
                    if (allStudentSessions.size < 6) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.surfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = s.trendAfter6Sessions,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        MistakesSparklineChart(
                            errorCounts = recentForTrend.map { it.errorCount },
                            lineColor = ext.reviewOrange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Session Mistake Details Modal
    inspectingSession?.let { sess ->
        val decoded = remember(sess.errorsJson) { ModelJsonCodec.decodeMistakes(sess.errorsJson) }
        AlertDialog(
            onDismissRequest = { inspectingSession = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text("${QuranMetadata.surahByNumber(sess.startSurah).nameAr} · ${sess.score}%")
            },
            text = {
                if (decoded.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.success)
                        Text(s.noMistakesLabel, color = ext.success)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        decoded.forEach { m ->
                            val c = mistakeColorFor(m.type)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = c.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, c.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${m.wordText} (${QuranMetadata.decoratedAyahNumber(m.ayahNumber)})",
                                        fontFamily = UthmaniFontFamily,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = s.mistakeLabel(m.type),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { inspectingSession = null }) { Text(s.close) }
            }
        )
    }

    // Teacher Trial Exam Dialog
    if (showTeacherExamDialog) {
        var scoreText by remember { mutableStateOf("92") }
        var notes by remember { mutableStateOf("") }
        val scoreNum = scoreText.toIntOrNull()?.coerceIn(0, 100)
        AlertDialog(
            onDismissRequest = { showTeacherExamDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, tint = ext.gold)
                    Text(s.teacherExamBtn)
                }
            },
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
                        onRecordTeacherExam(scoreNum ?: 0, notes)
                        showTeacherExamDialog = false
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showTeacherExamDialog = false }) { Text(s.cancel) }
            }
        )
    }

    certificateExam?.let { exam ->
        val score = exam.score ?: 0
        val rendered = school.certificateTemplate
            .replace("{اسم_الطالب}", student.name)
            .replace("{الحلقة}", halaqaName)
            .replace("{الدرجة}", "$score")
            .replace("{التاريخ}", exam.dateIso)
        CertificatePreviewDialog(
            schoolName = school.name,
            directorName = school.directorName,
            studentName = student.name,
            halaqaName = halaqaName,
            score = score,
            date = exam.dateIso,
            renderedBody = rendered,
            onShareText = { text -> AndroidSystemHelpers.sharePlainText(context, s.previewCertificate, text) },
            onPrintHtml = { html ->
                AndroidSystemHelpers.printHtmlDocument(context, "شهادة_${student.name}", html)
            },
            onDismiss = { certificateExam = null }
        )
    }
}

private data class WeakSpotItem(
    val surahNumber: Int,
    val pageNumber: Int,
    val totalErrors: Int
)

@Composable
private fun SegmentedToggleBtn(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AnalyticsGridTile(
    headline: String,
    subtext: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalRabiaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceElevated,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MistakesSparklineChart(
    errorCounts: List<Int>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalRabiaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ext.surfaceElevated,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            if (errorCounts.size < 2) return@Canvas
            val maxVal = (errorCounts.maxOrNull() ?: 1).coerceAtLeast(1)
            val stepX = size.width / (errorCounts.size - 1)
            val path = Path()
            errorCounts.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = size.height - (value.toFloat() / maxVal) * size.height
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                drawCircle(color = lineColor, radius = 5f, center = Offset(x, y))
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun buildStudentReportHtml(
    schoolName: String,
    halaqaName: String,
    studentName: String,
    nextHifz: String,
    nextReview: String,
    hifzAyahs: Int,
    reviewAyahs: Int,
    sessionsCount: Int,
    avgScore: Int,
    attendanceRatio: String,
    absentDays: Int
): String = """
    <!DOCTYPE html>
    <html dir="rtl" lang="ar">
    <head>
      <meta charset="UTF-8" />
      <style>
        body { font-family: sans-serif; padding: 28px; color: #111; }
        .box { border: 2px solid #065F46; border-radius: 14px; padding: 24px; max-width: 680px; margin: auto; }
        h1 { color: #065F46; margin-bottom: 4px; }
        .sub { color: #555; margin-bottom: 20px; }
        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
        .tile { background: #F6F8F7; border-radius: 10px; padding: 14px; border: 1px solid #DCE6E2; }
        .val { font-size: 20px; font-weight: bold; color: #065F46; }
      </style>
    </head>
    <body>
      <div class="box">
        <h1>تقرير أداء الطالب: $studentName</h1>
        <div class="sub">$schoolName · حلقة $halaqaName</div>
        <p><strong>الحفظ القادم:</strong> $nextHifz<br/><strong>المراجعة القادمة:</strong> $nextReview</p>
        <div class="grid">
          <div class="tile"><div class="val">$hifzAyahs آية</div>آيات الحفظ (30 يوماً)</div>
          <div class="tile"><div class="val">$reviewAyahs آية</div>آيات المراجعة (30 يوماً)</div>
          <div class="tile"><div class="val">$avgScore%</div>متوسط الدرجة ($sessionsCount تسميع)</div>
          <div class="tile"><div class="val">$attendanceRatio</div>الحضور (غائب: $absentDays)</div>
        </div>
      </div>
    </body>
    </html>
""".trimIndent()
