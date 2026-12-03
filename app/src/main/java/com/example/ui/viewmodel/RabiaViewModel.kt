package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AttendanceEntity
import com.example.data.local.ExamEntity
import com.example.data.local.FeedbackNoteEntity
import com.example.data.local.HalaqaEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecitationSessionEntity
import com.example.data.local.SchoolEntity
import com.example.data.local.SeedDataProvider
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceStatus
import com.example.data.model.CurrentSession
import com.example.data.model.FontSizePreference
import com.example.data.model.MushafPage
import com.example.data.model.RecitationType
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import com.example.data.model.UserRole
import com.example.data.model.WordMistake
import com.example.data.repository.RabiaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveSchoolData(
    val school: SchoolEntity? = null,
    val teachers: List<TeacherEntity> = emptyList(),
    val halaqat: List<HalaqaEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val sessions: List<RecitationSessionEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val notes: List<FeedbackNoteEntity> = emptyList()
)

sealed interface MushafPageUiState {
    data object Loading : MushafPageUiState
    data class Ready(val page: MushafPage) : MushafPageUiState
    data class Error(val pageNumber: Int, val message: String) : MushafPageUiState
}

class RabiaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = RabiaRepository(database.rabiaDao())
    private val prefsRepo = PreferencesRepository(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    val allSchools: StateFlow<List<SchoolEntity>> = repository.allSchools.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentSession = MutableStateFlow<CurrentSession?>(null)
    val currentSession: StateFlow<CurrentSession?> = _currentSession.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _mushafState = MutableStateFlow<MushafPageUiState>(MushafPageUiState.Loading)
    val mushafState: StateFlow<MushafPageUiState> = _mushafState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeSchoolData: StateFlow<ActiveSchoolData> = _currentSession
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(ActiveSchoolData())
            } else {
                observeFullSchool(session.schoolId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ActiveSchoolData()
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun observeFullSchool(schoolId: String): Flow<ActiveSchoolData> {
        val coreFlow = combine(
            repository.observeSchool(schoolId),
            repository.observeTeachers(schoolId),
            repository.observeHalaqat(schoolId),
            repository.observeStudents(schoolId)
        ) { school, teachers, halaqat, students ->
            CoreSchoolPart(school, teachers, halaqat, students)
        }
        val activityFlow = combine(
            repository.observeSessions(schoolId),
            repository.observeAttendance(schoolId),
            repository.observeExams(schoolId),
            repository.observeNotes(schoolId)
        ) { sessions, attendance, exams, notes ->
            ActivitySchoolPart(sessions, attendance, exams, notes)
        }
        return combine(coreFlow, activityFlow) { core, act ->
            ActiveSchoolData(
                school = core.school,
                teachers = core.teachers,
                halaqat = core.halaqat,
                students = core.students,
                sessions = act.sessions,
                attendance = act.attendance,
                exams = act.exams,
                notes = act.notes
            )
        }
    }

    private data class CoreSchoolPart(
        val school: SchoolEntity?,
        val teachers: List<TeacherEntity>,
        val halaqat: List<HalaqaEntity>,
        val students: List<StudentEntity>
    )

    private data class ActivitySchoolPart(
        val sessions: List<RecitationSessionEntity>,
        val attendance: List<AttendanceEntity>,
        val exams: List<ExamEntity>,
        val notes: List<FeedbackNoteEntity>
    )

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (preferences.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
            prefsRepo.setLanguage(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val next = if (preferences.value.theme == ThemePreference.DARK) {
                ThemePreference.LIGHT
            } else {
                ThemePreference.DARK
            }
            prefsRepo.setTheme(next)
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setTheme(theme) }
    }

    fun setFontSize(size: FontSizePreference) {
        viewModelScope.launch { prefsRepo.setFontSize(size) }
    }

    fun adjustMushafFont(deltaSp: Int) {
        viewModelScope.launch {
            prefsRepo.setMushafFontSp(preferences.value.mushafFontSp + deltaSp)
        }
    }

    fun quickDemoLogin(role: UserRole, onSuccess: (CurrentSession) -> Unit) {
        viewModelScope.launch {
            repository.ensureSeeded()
            val session = if (role == UserRole.DIRECTOR) {
                repository.authenticate(SeedDataProvider.DEMO_SCHOOL_ID, "Abdullah", "123456")
            } else {
                repository.authenticate(SeedDataProvider.DEMO_SCHOOL_ID, "Amjed", "123456")
            }
            if (session != null) {
                _currentSession.value = session
                onSuccess(session)
            }
        }
    }

    fun login(
        schoolId: String,
        username: String,
        password: String,
        onResult: (CurrentSession?) -> Unit
    ) {
        viewModelScope.launch {
            val session = repository.authenticate(schoolId, username, password)
            if (session != null) {
                _currentSession.value = session
            }
            onResult(session)
        }
    }

    fun logout() {
        _currentSession.value = null
    }

    fun registerSchool(
        name: String,
        district: String,
        city: String,
        directorName: String,
        username: String,
        password: String,
        onCreated: (SchoolEntity) -> Unit
    ) {
        viewModelScope.launch {
            val created = repository.registerSchool(
                name = name,
                district = district,
                city = city,
                directorName = directorName,
                username = username,
                password = password
            )
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم تسجيل المدرسة بنجاح · الرقم: ${created.code}"
                else "School registered · Code: ${created.code}"
            )
            onCreated(created)
        }
    }

    fun upsertHalaqa(name: String, teacherId: String, existingId: String? = null) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            repository.upsertHalaqa(schoolId, teacherId, name, existingId)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تم حفظ بيانات الحلقة" else "Circle saved")
        }
    }

    fun addTeacher(name: String, username: String, password: String, onAdded: (TeacherEntity) -> Unit) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            val teacher = repository.addTeacher(schoolId, name, username, password)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تمت إضافة المعلم ${teacher.name}" else "Teacher ${teacher.name} added")
            onAdded(teacher)
        }
    }

    fun resetTeacherPassword(teacher: TeacherEntity, newPassword: String) {
        viewModelScope.launch {
            repository.resetTeacherPassword(teacher, newPassword)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تم تحديث كلمة المرور" else "Password updated")
        }
    }

    fun deleteTeacher(teacherId: String) {
        viewModelScope.launch {
            repository.deleteTeacher(teacherId)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تم حذف المعلم" else "Teacher removed")
        }
    }

    fun addStudent(halaqaId: String, name: String) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            repository.addStudent(schoolId, halaqaId, name)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تمت إضافة الطالب $name" else "Student $name added")
        }
    }

    fun loadMushafPage(pageNumber: Int) {
        viewModelScope.launch {
            _mushafState.value = MushafPageUiState.Loading
            val res = repository.loadMushafPage(pageNumber)
            _mushafState.value = res.fold(
                onSuccess = { MushafPageUiState.Ready(it) },
                onFailure = { MushafPageUiState.Error(pageNumber, it.message ?: "Network error") }
            )
        }
    }

    fun saveRecitationSession(
        student: StudentEntity,
        type: RecitationType,
        pageNumber: Int,
        startSurah: Int,
        startAyah: Int,
        endSurah: Int,
        endAyah: Int,
        ayahCount: Int,
        mistakes: List<WordMistake>,
        onSaved: (RecitationSessionEntity) -> Unit
    ) {
        val school = activeSchoolData.value.school ?: return
        viewModelScope.launch {
            val saved = repository.saveRecitationSession(
                school = school,
                student = student,
                type = type,
                pageNumber = pageNumber,
                startSurah = startSurah,
                startAyah = startAyah,
                endSurah = endSurah,
                endAyah = endAyah,
                ayahCount = ayahCount,
                mistakes = mistakes
            )
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم حفظ التسميع · الدرجة ${saved.score}/100"
                else "Session saved · Score ${saved.score}/100"
            )
            onSaved(saved)
        }
    }

    fun setAttendanceStatus(
        halaqaId: String,
        studentId: String,
        dateIso: String,
        status: AttendanceStatus
    ) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            repository.setAttendanceStatus(schoolId, halaqaId, studentId, dateIso, status)
        }
    }

    fun markRemainingPresent(
        halaqaId: String,
        unmarkedStudentIds: List<String>,
        dateIso: String
    ) {
        val schoolId = _currentSession.value?.schoolId ?: return
        if (unmarkedStudentIds.isEmpty()) return
        viewModelScope.launch {
            repository.markRemainingPresent(schoolId, halaqaId, unmarkedStudentIds, dateIso)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم تحضير ${unmarkedStudentIds.size} طالب كحاضرين"
                else "Marked ${unmarkedStudentIds.size} remaining students present"
            )
        }
    }

    fun nominateForAdminExam(student: StudentEntity) {
        viewModelScope.launch {
            repository.nominateStudentForAdminExam(student)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم ترشيح ${student.name} لاختبار الإدارة"
                else "${student.name} nominated for Admin Exam"
            )
        }
    }

    fun recordTeacherExam(student: StudentEntity, score: Int, notes: String) {
        val passThreshold = activeSchoolData.value.school?.examPassScore ?: 70
        viewModelScope.launch {
            repository.recordTeacherExam(student, score, passThreshold, notes)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم تسجيل اختبار المعلم · الدرجة $score%"
                else "Teacher exam saved · Score $score%"
            )
        }
    }

    fun completeAdminExam(exam: ExamEntity, score: Int, notes: String) {
        val passThreshold = activeSchoolData.value.school?.examPassScore ?: 70
        viewModelScope.launch {
            repository.completeAdminExam(exam, score, passThreshold, notes)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(
                if (isAr) "تم اعتماد نتيجة الاختبار ($score%)"
                else "Exam graded ($score%)"
            )
        }
    }

    fun updateSchoolSettings(updated: SchoolEntity) {
        viewModelScope.launch {
            repository.updateSchool(updated)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تم حفظ الإعدادات بنجاح" else "Settings saved")
        }
    }

    fun deleteActiveSchool(onDeleted: () -> Unit) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            repository.deleteSchoolCompletely(schoolId)
            _currentSession.value = null
            onDeleted()
        }
    }

    fun addNote(message: String) {
        val session = _currentSession.value ?: return
        if (message.isBlank()) return
        viewModelScope.launch {
            repository.addNote(session.schoolId, session.displayName, message)
            val isAr = preferences.value.language == AppLanguage.AR
            showToast(if (isAr) "تم حفظ الملاحظة" else "Note saved")
        }
    }

    fun buildJsonBackup(onReady: (String) -> Unit) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            onReady(repository.buildJsonBackup(schoolId))
        }
    }

    fun buildCsvExport(onReady: (String) -> Unit) {
        val schoolId = _currentSession.value?.schoolId ?: return
        viewModelScope.launch {
            onReady(repository.buildUtf8BomCsvExport(schoolId))
        }
    }
}
