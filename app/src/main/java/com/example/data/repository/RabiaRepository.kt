package com.example.data.repository

import com.example.data.local.AttendanceEntity
import com.example.data.local.CachedMushafPageEntity
import com.example.data.local.ExamEntity
import com.example.data.local.FeedbackNoteEntity
import com.example.data.local.HalaqaEntity
import com.example.data.local.RabiaDao
import com.example.data.local.RecitationSessionEntity
import com.example.data.local.SchoolEntity
import com.example.data.local.SeedDataProvider
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.CurrentSession
import com.example.data.model.DateUtils
import com.example.data.model.ExamKind
import com.example.data.model.ExamStatus
import com.example.data.model.ModelJsonCodec
import com.example.data.model.MushafPage
import com.example.data.model.RecitationType
import com.example.data.model.UserRole
import com.example.data.model.WordMistake
import com.example.data.quran.AlQuranApiClient
import com.example.data.quran.OfflineMushafData
import com.example.data.quran.QuranMetadata
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.random.Random

class RabiaRepository(
    private val dao: RabiaDao,
    private val apiClient: AlQuranApiClient = AlQuranApiClient()
) {
    val allSchools: Flow<List<SchoolEntity>> = dao.observeAllSchools()

    suspend fun ensureSeeded() {
        SeedDataProvider.ensureSeeded(dao)
    }

    fun observeSchool(schoolId: String): Flow<SchoolEntity?> = dao.observeSchool(schoolId)
    fun observeTeachers(schoolId: String): Flow<List<TeacherEntity>> = dao.observeTeachers(schoolId)
    fun observeHalaqat(schoolId: String): Flow<List<HalaqaEntity>> = dao.observeHalaqat(schoolId)
    fun observeStudents(schoolId: String): Flow<List<StudentEntity>> = dao.observeStudents(schoolId)
    fun observeSessions(schoolId: String): Flow<List<RecitationSessionEntity>> = dao.observeSessions(schoolId)
    fun observeAttendance(schoolId: String): Flow<List<AttendanceEntity>> = dao.observeAttendance(schoolId)
    fun observeExams(schoolId: String): Flow<List<ExamEntity>> = dao.observeExams(schoolId)
    fun observeNotes(schoolId: String): Flow<List<FeedbackNoteEntity>> = dao.observeNotes(schoolId)

    suspend fun registerSchool(
        name: String,
        district: String,
        city: String,
        directorName: String,
        username: String,
        password: String
    ): SchoolEntity {
        var code: String
        do {
            code = Random.nextInt(100000, 999999).toString()
        } while (dao.getSchoolByCode(code) != null)

        val school = SchoolEntity(
            id = "school_${UUID.randomUUID().toString().take(8)}",
            code = code,
            name = name.trim(),
            district = district.trim(),
            city = city.trim(),
            directorName = directorName.trim(),
            directorUsername = username.trim(),
            directorPassword = password
        )
        dao.upsertSchool(school)
        return school
    }

    suspend fun authenticate(
        schoolId: String,
        username: String,
        password: String
    ): CurrentSession? {
        val school = dao.getSchoolById(schoolId) ?: return null
        val trimmedUser = username.trim()
        if (school.directorUsername.equals(trimmedUser, ignoreCase = true) &&
            school.directorPassword == password
        ) {
            return CurrentSession(
                schoolId = school.id,
                role = UserRole.DIRECTOR,
                userId = "director_${school.id}",
                displayName = school.directorName,
                username = school.directorUsername
            )
        }
        val teachers = dao.getTeachersOnce(schoolId)
        val matched = teachers.firstOrNull {
            it.username.equals(trimmedUser, ignoreCase = true) && it.password == password
        }
        return matched?.let {
            CurrentSession(
                schoolId = school.id,
                role = UserRole.TEACHER,
                userId = it.id,
                displayName = it.name,
                username = it.username
            )
        }
    }

    suspend fun updateSchool(school: SchoolEntity) = dao.updateSchool(school)

    suspend fun deleteSchoolCompletely(schoolId: String) {
        dao.deleteNotesBySchool(schoolId)
        dao.deleteExamsBySchool(schoolId)
        dao.deleteAttendanceBySchool(schoolId)
        dao.deleteSessionsBySchool(schoolId)
        dao.deleteStudentsBySchool(schoolId)
        dao.deleteHalaqatBySchool(schoolId)
        dao.deleteTeachersBySchool(schoolId)
        dao.deleteSchool(schoolId)
    }

    suspend fun addTeacher(
        schoolId: String,
        name: String,
        username: String,
        password: String
    ): TeacherEntity {
        val teacher = TeacherEntity(
            id = "teacher_${UUID.randomUUID().toString().take(8)}",
            schoolId = schoolId,
            name = name.trim(),
            username = username.trim(),
            password = password
        )
        dao.upsertTeacher(teacher)
        return teacher
    }

    suspend fun resetTeacherPassword(teacher: TeacherEntity, newPassword: String) {
        dao.upsertTeacher(teacher.copy(password = newPassword))
    }

    suspend fun deleteTeacher(teacherId: String) = dao.deleteTeacher(teacherId)

    suspend fun upsertHalaqa(schoolId: String, teacherId: String, name: String, existingId: String? = null) {
        val entity = HalaqaEntity(
            id = existingId ?: "halaqa_${UUID.randomUUID().toString().take(8)}",
            schoolId = schoolId,
            teacherId = teacherId,
            name = name.trim()
        )
        dao.upsertHalaqa(entity)
    }

    suspend fun addStudent(schoolId: String, halaqaId: String, name: String): StudentEntity {
        val student = StudentEntity(
            id = "st_${UUID.randomUUID().toString().take(8)}",
            schoolId = schoolId,
            halaqaId = halaqaId,
            name = name.trim(),
            nextHifzSurah = 1,
            nextHifzAyah = 1,
            nextHifzPage = 1,
            nextReviewSurah = 114,
            nextReviewAyah = 1,
            nextReviewPage = 604
        )
        dao.upsertStudent(student)
        return student
    }

    suspend fun saveRecitationSession(
        school: SchoolEntity,
        student: StudentEntity,
        type: RecitationType,
        pageNumber: Int,
        startSurah: Int,
        startAyah: Int,
        endSurah: Int,
        endAyah: Int,
        ayahCount: Int,
        mistakes: List<WordMistake>
    ): RecitationSessionEntity {
        val deductions = school.deductionConfig()
        val totalDeduction = mistakes.sumOf { deductions.deductionFor(it.type) }
        val score = (100 - totalDeduction).coerceIn(0, 100)
        val today = DateUtils.todayIso()
        val session = RecitationSessionEntity(
            id = "sess_${UUID.randomUUID().toString().take(8)}",
            schoolId = school.id,
            halaqaId = student.halaqaId,
            studentId = student.id,
            type = type.name,
            dateIso = today,
            timestampMillis = System.currentTimeMillis(),
            pageNumber = pageNumber,
            startSurah = startSurah,
            startAyah = startAyah,
            endSurah = endSurah,
            endAyah = endAyah,
            ayahCount = ayahCount.coerceAtLeast(1),
            score = score,
            errorsJson = ModelJsonCodec.encodeMistakes(mistakes),
            errorCount = mistakes.size,
            hifzErrorCount = mistakes.count { it.type.isHifzCategory },
            tajweedErrorCount = mistakes.count { !it.type.isHifzCategory }
        )
        dao.upsertSession(session)

        // Update student's next hifz/review position automatically
        val endSurahMeta = QuranMetadata.surahByNumber(endSurah)
        val nextAyah = if (endAyah < endSurahMeta.ayahCount) endAyah + 1 else 1
        val nextSurah = if (endAyah < endSurahMeta.ayahCount) {
            endSurah
        } else {
            (endSurah + 1).coerceAtMost(114)
        }
        val nextPage = if (nextSurah != endSurah) {
            QuranMetadata.surahByNumber(nextSurah).startPage
        } else {
            pageNumber
        }

        val updatedStudent = if (type == RecitationType.HIFZ) {
            student.copy(
                nextHifzSurah = nextSurah,
                nextHifzAyah = nextAyah,
                nextHifzPage = nextPage
            )
        } else {
            student.copy(
                nextReviewSurah = nextSurah,
                nextReviewAyah = nextAyah,
                nextReviewPage = nextPage
            )
        }
        dao.upsertStudent(updatedStudent)

        // Automatically mark student PRESENT and recitedToday = true in Attendance
        val attId = "${student.id}_$today"
        dao.upsertAttendance(
            AttendanceEntity(
                id = attId,
                schoolId = school.id,
                halaqaId = student.halaqaId,
                studentId = student.id,
                dateIso = today,
                status = AttendanceStatus.PRESENT.name,
                recitedToday = true
            )
        )
        return session
    }

    suspend fun setAttendanceStatus(
        schoolId: String,
        halaqaId: String,
        studentId: String,
        dateIso: String,
        status: AttendanceStatus
    ) {
        val id = "${studentId}_$dateIso"
        val existing = dao.getAttendanceById(id)
        dao.upsertAttendance(
            AttendanceEntity(
                id = id,
                schoolId = schoolId,
                halaqaId = halaqaId,
                studentId = studentId,
                dateIso = dateIso,
                status = status.name,
                recitedToday = existing?.recitedToday ?: false
            )
        )
    }

    suspend fun markRemainingPresent(
        schoolId: String,
        halaqaId: String,
        unmarkedStudentIds: List<String>,
        dateIso: String
    ) {
        val records = unmarkedStudentIds.map { studentId ->
            AttendanceEntity(
                id = "${studentId}_$dateIso",
                schoolId = schoolId,
                halaqaId = halaqaId,
                studentId = studentId,
                dateIso = dateIso,
                status = AttendanceStatus.PRESENT.name,
                recitedToday = false
            )
        }
        dao.upsertAttendances(records)
    }

    suspend fun nominateStudentForAdminExam(student: StudentEntity) {
        val today = DateUtils.todayIso()
        dao.upsertStudent(
            student.copy(
                nominatedForAdminExam = true,
                nominationDate = today
            )
        )
        dao.upsertExam(
            ExamEntity(
                id = "exam_${UUID.randomUUID().toString().take(8)}",
                schoolId = student.schoolId,
                halaqaId = student.halaqaId,
                studentId = student.id,
                examKind = ExamKind.ADMIN.name,
                status = ExamStatus.PENDING.name,
                score = null,
                passed = false,
                notes = "",
                dateIso = today,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordTeacherExam(
        student: StudentEntity,
        score: Int,
        passThreshold: Int,
        notes: String
    ) {
        val today = DateUtils.todayIso()
        dao.upsertExam(
            ExamEntity(
                id = "exam_t_${UUID.randomUUID().toString().take(8)}",
                schoolId = student.schoolId,
                halaqaId = student.halaqaId,
                studentId = student.id,
                examKind = ExamKind.TEACHER.name,
                status = ExamStatus.COMPLETED.name,
                score = score,
                passed = score >= passThreshold,
                notes = notes.trim(),
                dateIso = today,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeAdminExam(
        exam: ExamEntity,
        score: Int,
        passThreshold: Int,
        notes: String
    ) {
        val passed = score >= passThreshold
        dao.upsertExam(
            exam.copy(
                status = ExamStatus.COMPLETED.name,
                score = score,
                passed = passed,
                notes = notes.trim(),
                dateIso = DateUtils.todayIso(),
                timestampMillis = System.currentTimeMillis()
            )
        )
        val student = dao.getStudentById(exam.studentId)
        if (student != null) {
            dao.upsertStudent(student.copy(nominatedForAdminExam = false))
        }
    }

    suspend fun addNote(schoolId: String, authorName: String, message: String) {
        dao.upsertNote(
            FeedbackNoteEntity(
                id = "note_${UUID.randomUUID().toString().take(8)}",
                schoolId = schoolId,
                authorName = authorName,
                message = message.trim(),
                dateIso = DateUtils.todayIso()
            )
        )
    }

    /**
     * Loads Mushaf page: checks bundled offline pages & Room cache first for instant zero-latency rendering,
     * and fetches from AlQuran Cloud API + caches in Room for any other page (1..604).
     */
    suspend fun loadMushafPage(pageNumber: Int): Result<MushafPage> {
        val safePage = pageNumber.coerceIn(1, 604)

        // 1. Check Room cache first
        val cached = dao.getCachedPage(safePage)
        if (cached != null) {
            val decoded = ModelJsonCodec.decodeMushafPage(cached.payloadJson)
            if (decoded != null && decoded.ayahs.isNotEmpty()) {
                return Result.success(decoded)
            }
        }

        // 2. Check bundled offline pages (instant 100% offline guaranteed)
        val bundled = OfflineMushafData.pages[safePage]
        if (bundled != null) {
            dao.upsertCachedPage(
                CachedMushafPageEntity(
                    pageNumber = safePage,
                    payloadJson = ModelJsonCodec.encodeMushafPage(bundled)
                )
            )
            return Result.success(bundled)
        }

        // 3. Fetch live from AlQuran Cloud API and cache locally
        val apiResult = apiClient.fetchPage(safePage)
        apiResult.onSuccess { fetched ->
            dao.upsertCachedPage(
                CachedMushafPageEntity(
                    pageNumber = safePage,
                    payloadJson = ModelJsonCodec.encodeMushafPage(fetched)
                )
            )
        }
        return apiResult
    }

    suspend fun buildJsonBackup(schoolId: String): String {
        val school = dao.getSchoolById(schoolId) ?: return "{}"
        val teachers = dao.getTeachersOnce(schoolId)
        val halaqat = dao.getHalaqatOnce(schoolId)
        val students = dao.getStudentsOnce(schoolId)
        val sessions = dao.getSessionsOnce(schoolId)
        val attendance = dao.getAttendanceOnce(schoolId)
        val exams = dao.getExamsOnce(schoolId)

        val root = JSONObject().apply {
            put("app", "ربيعة بن كعب")
            put("exportedAt", DateUtils.formatDateTime(System.currentTimeMillis()))
            put("school", JSONObject().apply {
                put("code", school.code)
                put("name", school.name)
                put("district", school.district)
                put("city", school.city)
                put("directorName", school.directorName)
                put("holidayDays", school.holidayDaysCsv)
                put("examPassScore", school.examPassScore)
            })
            put("teachers", JSONArray().apply {
                teachers.forEach { t ->
                    put(JSONObject().apply {
                        put("name", t.name)
                        put("username", t.username)
                    })
                }
            })
            put("halaqat", JSONArray().apply {
                halaqat.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("name", h.name)
                        put("teacherId", h.teacherId)
                    })
                }
            })
            put("studentsCount", students.size)
            put("sessionsCount", sessions.size)
            put("attendanceCount", attendance.size)
            put("examsCount", exams.size)
        }
        return root.toString(2)
    }

    suspend fun buildUtf8BomCsvExport(schoolId: String): String {
        val halaqatMap = dao.getHalaqatOnce(schoolId).associateBy { it.id }
        val studentsMap = dao.getStudentsOnce(schoolId).associateBy { it.id }
        val sessions = dao.getSessionsOnce(schoolId)

        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for full Arabic Excel compatibility
        sb.appendLine("التاريخ,الطالب,الحلقة,النوع,السورة,من آية,إلى آية,عدد الآيات,عدد الأخطاء,الدرجة")
        sessions.forEach { s ->
            val stName = studentsMap[s.studentId]?.name ?: s.studentId
            val hName = halaqatMap[s.halaqaId]?.name ?: s.halaqaId
            val typeLabel = if (s.type == RecitationType.HIFZ.name) "حفظ" else "مراجعة"
            val surahName = QuranMetadata.surahByNumber(s.startSurah).shortNameAr
            sb.appendLine(
                "${s.dateIso},\"$stName\",\"$hName\",$typeLabel,\"$surahName\",${s.startAyah},${s.endAyah},${s.ayahCount},${s.errorCount},${s.score}"
            )
        }
        return sb.toString()
    }
}
