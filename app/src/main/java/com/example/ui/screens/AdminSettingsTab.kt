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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.SchoolEntity
import com.example.data.model.AppLanguage
import com.example.data.model.DateUtils
import com.example.data.model.FontSizePreference
import com.example.data.model.MistakeType
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import com.example.ui.components.RabiaCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSettingsTab(
    school: SchoolEntity,
    preferences: UserPreferences,
    onUpdateSchool: (SchoolEntity) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetFontSize: (FontSizePreference) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenDirectorGuide: () -> Unit,
    onOpenTeacherGuide: () -> Unit,
    onDeleteSchool: () -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current

    // Evaluation state
    var maxHifz by remember(school) { mutableStateOf(school.maxHifzErrorsPerPage.toString()) }
    var maxTajweed by remember(school) { mutableStateOf(school.maxTajweedErrorsPerPage.toString()) }
    var maxTotal by remember(school) { mutableStateOf(school.maxTotalErrorsPerPage.toString()) }
    var holidays by remember(school) { mutableStateOf(DateUtils.parseHolidayDays(school.holidayDaysCsv)) }
    var dForgot by remember(school) { mutableStateOf(school.deductionForgot.toString()) }
    var dHesitation by remember(school) { mutableStateOf(school.deductionHesitation.toString()) }
    var dSub by remember(school) { mutableStateOf(school.deductionSubstitution.toString()) }
    var dTajweed by remember(school) { mutableStateOf(school.deductionTajweed.toString()) }
    var dAtash by remember(school) { mutableStateOf(school.deductionAtash.toString()) }
    var passScore by remember(school) { mutableStateOf(school.examPassScore.toString()) }

    // School info state
    var schoolName by remember(school) { mutableStateOf(school.name) }
    var district by remember(school) { mutableStateOf(school.district) }
    var city by remember(school) { mutableStateOf(school.city) }

    // Certificate template state
    var certTemplate by remember(school) { mutableStateOf(school.certificateTemplate) }

    // Dialog states
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var deleteStep by remember { mutableStateOf(0) } // 0 = closed, 1 = first confirm, 2 = final confirm

    val saveEvaluationAndSchool = {
        onUpdateSchool(
            school.copy(
                name = schoolName.ifBlank { school.name },
                district = district.ifBlank { school.district },
                city = city.ifBlank { school.city },
                maxHifzErrorsPerPage = maxHifz.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                maxTajweedErrorsPerPage = maxTajweed.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                maxTotalErrorsPerPage = maxTotal.toIntOrNull()?.coerceIn(1, 40) ?: 6,
                holidayDaysCsv = holidays.sorted().joinToString(","),
                deductionForgot = dForgot.toIntOrNull()?.coerceIn(0, 50) ?: 10,
                deductionHesitation = dHesitation.toIntOrNull()?.coerceIn(0, 50) ?: 5,
                deductionSubstitution = dSub.toIntOrNull()?.coerceIn(0, 50) ?: 8,
                deductionTajweed = dTajweed.toIntOrNull()?.coerceIn(0, 50) ?: 5,
                deductionAtash = dAtash.toIntOrNull()?.coerceIn(0, 50) ?: 3,
                examPassScore = passScore.toIntOrNull()?.coerceIn(10, 100) ?: 70,
                certificateTemplate = certTemplate.ifBlank { SchoolEntity.DEFAULT_CERTIFICATE_TEMPLATE }
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Evaluation & Circles Settings
        item {
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.settingsEvaluationTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallNumberField(maxHifz, { maxHifz = it }, s.maxHifzErrors, Modifier.weight(1f))
                    SmallNumberField(maxTajweed, { maxTajweed = it }, s.maxTajweedErrors, Modifier.weight(1f))
                    SmallNumberField(maxTotal, { maxTotal = it }, s.maxTotalErrors, Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                Text(s.weeklyHolidays, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Arabic week order: Sat(6), Sun(7), Mon(1), Tue(2), Wed(3), Thu(4), Fri(5)
                    listOf(6, 7, 1, 2, 3, 4, 5).forEach { isoDay ->
                        val selected = isoDay in holidays
                        FilterChip(
                            selected = selected,
                            onClick = {
                                holidays = if (selected) holidays - isoDay else holidays + isoDay
                            },
                            label = { Text(DateUtils.formatDayName(isoDay, s.isArabic)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.gold.copy(alpha = 0.22f),
                                selectedLabelColor = ext.gold
                            )
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(s.mistakeDeductions, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallNumberField(dForgot, { dForgot = it }, s.mistakeLabel(MistakeType.FORGOT), Modifier.weight(1f))
                    SmallNumberField(dHesitation, { dHesitation = it }, s.mistakeLabel(MistakeType.HESITATION), Modifier.weight(1f))
                    SmallNumberField(dSub, { dSub = it }, s.mistakeLabel(MistakeType.SUBSTITUTION), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallNumberField(dTajweed, { dTajweed = it }, s.mistakeLabel(MistakeType.TAJWEED), Modifier.weight(1f))
                    SmallNumberField(dAtash, { dAtash = it }, s.mistakeLabel(MistakeType.ATASH), Modifier.weight(1f))
                    SmallNumberField(passScore, { passScore = it }, s.adminExamPassScore, Modifier.weight(1.3f))
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = saveEvaluationAndSchool,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.save)
                }
            }
        }

        // 2. School Information
        item {
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.schoolInfoTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text(s.schoolName) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(s.district) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(s.city) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = saveEvaluationAndSchool,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(s.save) }
            }
        }

        // 3. Certificate Template & Live Preview
        item {
            val previewText = certTemplate
                .replace("{اسم_الطالب}", if (s.isArabic) "أنس حسين" else "Anas Hussein")
                .replace("{الحلقة}", if (s.isArabic) "ربيعة بن كعب" else "Rabia bin Ka'b")
                .replace("{الدرجة}", "98")
                .replace("{التاريخ}", DateUtils.todayIso())

            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.certificateTextTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Text(
                    text = s.certificateVariablesHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = certTemplate,
                    onValueChange = { certTemplate = it },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.surfaceElevated,
                    border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = s.certificatePreview,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.gold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = previewText, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = saveEvaluationAndSchool,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(s.save) }
            }
        }

        // 4. Personalization & Display
        item {
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.appearanceTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Spacer(Modifier.height(10.dp))
                Text(s.languageLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = preferences.language == AppLanguage.AR,
                        onClick = { onSetLanguage(AppLanguage.AR) },
                        label = { Text("العربية") }
                    )
                    FilterChip(
                        selected = preferences.language == AppLanguage.EN,
                        onClick = { onSetLanguage(AppLanguage.EN) },
                        label = { Text("English") }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(s.fontSizeLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = preferences.fontSize == FontSizePreference.SMALL,
                        onClick = { onSetFontSize(FontSizePreference.SMALL) },
                        label = { Text(s.fontSmall) }
                    )
                    FilterChip(
                        selected = preferences.fontSize == FontSizePreference.NORMAL,
                        onClick = { onSetFontSize(FontSizePreference.NORMAL) },
                        label = { Text(s.fontNormal) }
                    )
                    FilterChip(
                        selected = preferences.fontSize == FontSizePreference.LARGE,
                        onClick = { onSetFontSize(FontSizePreference.LARGE) },
                        label = { Text(s.fontLarge) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(s.themeLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = preferences.theme == ThemePreference.DARK,
                        onClick = { onSetTheme(ThemePreference.DARK) },
                        label = { Text(s.themeDark) }
                    )
                    FilterChip(
                        selected = preferences.theme == ThemePreference.LIGHT,
                        onClick = { onSetTheme(ThemePreference.LIGHT) },
                        label = { Text(s.themeLight) }
                    )
                    FilterChip(
                        selected = preferences.theme == ThemePreference.SYSTEM,
                        onClick = { onSetTheme(ThemePreference.SYSTEM) },
                        label = { Text(s.themeAuto) }
                    )
                }
            }
        }

        // 5. Data & Export
        item {
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.dataExportTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.exportJsonBackup)
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onExportCsv,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.exportExcelCsv)
                }
            }
        }

        // 6. Support & Guides
        item {
            RabiaCard(modifier = Modifier.fillMaxWidth()) {
                Text(s.supportTitle, style = MaterialTheme.typography.titleMedium, color = ext.gold)
                Spacer(Modifier.height(6.dp))
                SettingsActionRow(Icons.Outlined.Description, s.platformMessages, onOpenNotes)
                HorizontalDivider(color = ext.cardBorder)
                SettingsActionRow(Icons.Outlined.StickyNote2, s.yourNotes, onOpenNotes)
                HorizontalDivider(color = ext.cardBorder)
                SettingsActionRow(Icons.Outlined.PlayCircle, s.directorVideoGuide, onOpenDirectorGuide)
                HorizontalDivider(color = ext.cardBorder)
                SettingsActionRow(Icons.Outlined.PlayCircle, s.teacherVideoGuide, onOpenTeacherGuide)
                HorizontalDivider(color = ext.cardBorder)
                SettingsActionRow(Icons.Outlined.PrivacyTip, s.privacyPolicy) { showPrivacyDialog = true }
            }
        }

        // 7. Danger Zone
        item {
            RabiaCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ext.errorRed.copy(alpha = 0.55f)
            ) {
                Text(s.dangerZone, style = MaterialTheme.typography.titleMedium, color = ext.errorRed)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { deleteStep = 1 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.errorRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.deleteSchoolButton, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.privacyPolicy) },
            text = {
                Text(
                    text = if (s.isArabic) {
                        "تُحفظ جميع بيانات مدرستك وطلابك محلياً على جهازك بأمان تام. يتم استخدام الاتصال بالإنترنت فقط لجلب صفحات المصحف العثماني من واجهة AlQuran Cloud وتخزينها محلياً للاستخدام دون اتصال."
                    } else {
                        "All your school, circle, and student records are stored locally on your device. Internet access is used solely to fetch Uthmani Mushaf pages from AlQuran Cloud and cache them locally for offline use."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }) { Text(s.close) }
            }
        )
    }

    if (deleteStep == 1) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.deleteSchoolButton, color = ext.errorRed) },
            text = { Text(s.deleteSchoolDoubleConfirm) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorRed),
                    onClick = { deleteStep = 2 }
                ) { Text(if (s.isArabic) "نعم، متابعة" else "Yes, Continue") }
            },
            dismissButton = {
                TextButton(onClick = { deleteStep = 0 }) { Text(s.cancel) }
            }
        )
    } else if (deleteStep == 2) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(if (s.isArabic) "تأكيد الحذف النهائي" else "Final Deletion Confirmation", color = ext.errorRed) },
            text = { Text("${school.name} (${school.code})") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorRed),
                    onClick = {
                        deleteStep = 0
                        onDeleteSchool()
                    }
                ) { Text(s.delete) }
            },
            dismissButton = {
                TextButton(onClick = { deleteStep = 0 }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun SmallNumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 3) onChange(it.filter(Char::isDigit)) },
        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
