package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AttendanceStatus
import com.example.data.model.DateUtils
import com.example.data.model.ExamKind
import com.example.data.model.ExamStatus
import com.example.data.model.MistakeType
import com.example.data.model.ModelJsonCodec
import com.example.data.model.RecitationType
import com.example.data.model.WordMistake
import java.util.Calendar

@Database(
    entities = [
        SchoolEntity::class,
        TeacherEntity::class,
        HalaqaEntity::class,
        StudentEntity::class,
        RecitationSessionEntity::class,
        AttendanceEntity::class,
        ExamEntity::class,
        CachedMushafPageEntity::class,
        FeedbackNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rabiaDao(): RabiaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rabia_bin_kab_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedDataProvider {
    const val DEMO_SCHOOL_ID = "school_amr_726691"
    const val DEMO_DIRECTOR_ID = "director_abdullah"
    const val TEACHER_AMJED_ID = "teacher_amjed"
    const val TEACHER_AFAN_ID = "teacher_afan"
    const val TEACHER_MOHAMMED_ID = "teacher_mohammed"
    const val HALAQA_RABIA_ID = "halaqa_rabia"
    const val HALAQA_SIDDIQ_ID = "halaqa_siddiq"

    suspend fun ensureSeeded(dao: RabiaDao) {
        if (dao.countSchools() > 0) return

        val today = DateUtils.todayIso()
        val yesterday = DateUtils.daysAgoIso(1)
        val twoDaysAgo = DateUtils.daysAgoIso(2)
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
        }
        val anasTimestamp = cal.timeInMillis

        val school = SchoolEntity(
            id = DEMO_SCHOOL_ID,
            code = "726691",
            name = "مدرسة عمرو بن العاص لتحفيظ القرآن الكريم",
            district = "وادي المدام",
            city = "تعز",
            directorName = "عبدالله أحمد قائد",
            directorUsername = "Abdullah",
            directorPassword = "123456",
            maxHifzErrorsPerPage = 3,
            maxTajweedErrorsPerPage = 3,
            maxTotalErrorsPerPage = 6,
            holidayDaysCsv = "3,5",
            deductionForgot = 10,
            deductionHesitation = 5,
            deductionSubstitution = 8,
            deductionTajweed = 5,
            deductionAtash = 3,
            examPassScore = 70
        )
        dao.upsertSchool(school)

        val teachers = listOf(
            TeacherEntity(
                id = TEACHER_AMJED_ID,
                schoolId = DEMO_SCHOOL_ID,
                name = "أمجد جميل",
                username = "Amjed",
                password = "123456"
            ),
            TeacherEntity(
                id = TEACHER_AFAN_ID,
                schoolId = DEMO_SCHOOL_ID,
                name = "الأستاذ عفان",
                username = "Afan",
                password = "123456"
            ),
            TeacherEntity(
                id = TEACHER_MOHAMMED_ID,
                schoolId = DEMO_SCHOOL_ID,
                name = "محمد سعيد",
                username = "mohammed",
                password = "123456"
            )
        )
        dao.upsertTeachers(teachers)

        val halaqat = listOf(
            HalaqaEntity(
                id = HALAQA_RABIA_ID,
                schoolId = DEMO_SCHOOL_ID,
                teacherId = TEACHER_AMJED_ID,
                name = "ربيعة بن كعب"
            ),
            HalaqaEntity(
                id = HALAQA_SIDDIQ_ID,
                schoolId = DEMO_SCHOOL_ID,
                teacherId = TEACHER_AFAN_ID,
                name = "الصديق"
            )
        )
        dao.upsertHalaqat(halaqat)

        // 8 students in Rabia bin Ka'b halaqa
        val rabiaStudents = listOf(
            StudentEntity(
                id = "st_anas",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "أنس حسين",
                nextHifzSurah = 34,
                nextHifzAyah = 15,
                nextHifzPage = 430,
                nextReviewSurah = 114,
                nextReviewAyah = 1,
                nextReviewPage = 604,
                nominatedForAdminExam = false
            ),
            StudentEntity(
                id = "st_msalah",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "محمد صلاح",
                nextHifzSurah = 32,
                nextHifzAyah = 12,
                nextHifzPage = 415,
                nextReviewSurah = 31,
                nextReviewAyah = 1,
                nextReviewPage = 411,
                nominatedForAdminExam = true,
                nominationDate = today
            ),
            StudentEntity(
                id = "st_omar",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "عمر مختار",
                nextHifzSurah = 31,
                nextHifzAyah = 1,
                nextHifzPage = 411,
                nextReviewSurah = 1,
                nextReviewAyah = 1,
                nextReviewPage = 1,
                nominatedForAdminExam = false
            ),
            StudentEntity(
                id = "st_khalid",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "خالد عبدالرحمن",
                nextHifzSurah = 34,
                nextHifzAyah = 20,
                nextHifzPage = 430,
                nextReviewSurah = 112,
                nextReviewAyah = 1,
                nextReviewPage = 604
            ),
            StudentEntity(
                id = "st_yusuf",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "يوسف طارق",
                nextHifzSurah = 32,
                nextHifzAyah = 8,
                nextHifzPage = 415,
                nextReviewSurah = 114,
                nextReviewAyah = 1,
                nextReviewPage = 604
            ),
            StudentEntity(
                id = "st_abdulaziz",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "عبدالعزيز فهد",
                nextHifzSurah = 31,
                nextHifzAyah = 8,
                nextHifzPage = 411,
                nextReviewSurah = 113,
                nextReviewAyah = 1,
                nextReviewPage = 604
            ),
            StudentEntity(
                id = "st_ibrahim",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "إبراهيم سالم",
                nextHifzSurah = 34,
                nextHifzAyah = 15,
                nextHifzPage = 430,
                nextReviewSurah = 1,
                nextReviewAyah = 1,
                nextReviewPage = 1
            ),
            StudentEntity(
                id = "st_muadh",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                name = "معاذ ناصر",
                nextHifzSurah = 32,
                nextHifzAyah = 5,
                nextHifzPage = 415,
                nextReviewSurah = 114,
                nextReviewAyah = 1,
                nextReviewPage = 604
            )
        )

        // 13 students in As-Siddiq halaqa
        val siddiqNames = listOf(
            "حمزة وليد", "سلمان ياسين", "عبدالرحمن نبيل", "زياد محمود",
            "بلال فؤاد", "مصعب علي", "صهيب عبدالله", "أسامة منصور",
            "براء عادل", "حذيفة قاسم", "طارق رشيد", "سعيد منير", "وليد حامد"
        )
        val siddiqStudents = siddiqNames.mapIndexed { idx, name ->
            StudentEntity(
                id = "st_siddiq_${idx + 1}",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_SIDDIQ_ID,
                name = name,
                nextHifzSurah = if (idx % 2 == 0) 31 else 32,
                nextHifzAyah = 1,
                nextHifzPage = if (idx % 2 == 0) 411 else 415,
                nextReviewSurah = 114,
                nextReviewAyah = 1,
                nextReviewPage = 604
            )
        }
        dao.upsertStudents(rabiaStudents + siddiqStudents)

        // Recitation sessions
        val sessions = mutableListOf<RecitationSessionEntity>()

        // Anas Hussein exact session: Saba 8..14, score 100, 0 errors
        sessions.add(
            RecitationSessionEntity(
                id = "sess_anas_1",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                studentId = "st_anas",
                type = RecitationType.HIFZ.name,
                dateIso = today,
                timestampMillis = anasTimestamp,
                pageNumber = 429,
                startSurah = 34,
                startAyah = 8,
                endSurah = 34,
                endAyah = 14,
                ayahCount = 7,
                score = 100,
                errorsJson = "[]",
                errorCount = 0,
                hifzErrorCount = 0,
                tajweedErrorCount = 0
            )
        )

        // Other 6 students in Rabia bin Ka'b who completed recitation today (making 7/8!)
        val sampleMistake1 = listOf(
            WordMistake(32, 4, 5, "السَّمَاوَاتِ", MistakeType.TAJWEED)
        )
        val sampleMistake2 = listOf(
            WordMistake(34, 16, 2, "فَأَرْسَلْنَا", MistakeType.HESITATION),
            WordMistake(34, 16, 6, "الْعَرِمِ", MistakeType.ATASH)
        )
        val rabiaCompletedToday = listOf(
            Triple("st_msalah", RecitationType.HIFZ, Pair(95, sampleMistake1)),
            Triple("st_khalid", RecitationType.HIFZ, Pair(92, sampleMistake2)),
            Triple("st_yusuf", RecitationType.REVIEW, Pair(100, emptyList())),
            Triple("st_abdulaziz", RecitationType.HIFZ, Pair(100, emptyList())),
            Triple("st_ibrahim", RecitationType.REVIEW, Pair(95, sampleMistake1)),
            Triple("st_muadh", RecitationType.HIFZ, Pair(100, emptyList()))
        )
        rabiaCompletedToday.forEachIndexed { idx, (stId, type, scoreMistakes) ->
            val mistakes = scoreMistakes.second
            sessions.add(
                RecitationSessionEntity(
                    id = "sess_rabia_today_${idx + 1}",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_RABIA_ID,
                    studentId = stId,
                    type = type.name,
                    dateIso = today,
                    timestampMillis = now - (idx + 1) * 900_000L,
                    pageNumber = if (type == RecitationType.HIFZ) 415 else 604,
                    startSurah = if (type == RecitationType.HIFZ) 32 else 114,
                    startAyah = 1,
                    endSurah = if (type == RecitationType.HIFZ) 32 else 114,
                    endAyah = 6,
                    ayahCount = 6,
                    score = scoreMistakes.first,
                    errorsJson = ModelJsonCodec.encodeMistakes(mistakes),
                    errorCount = mistakes.size,
                    hifzErrorCount = mistakes.count { it.type.isHifzCategory },
                    tajweedErrorCount = mistakes.count { !it.type.isHifzCategory }
                )
            )
        }

        // Some completed sessions for As-Siddiq halaqa today (9/13)
        siddiqStudents.take(9).forEachIndexed { idx, st ->
            val mistakes = if (idx % 3 == 0) sampleMistake1 else emptyList()
            val isReview = idx % 3 == 2
            sessions.add(
                RecitationSessionEntity(
                    id = "sess_siddiq_today_${idx + 1}",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_SIDDIQ_ID,
                    studentId = st.id,
                    type = if (isReview) RecitationType.REVIEW.name else RecitationType.HIFZ.name,
                    dateIso = today,
                    timestampMillis = now - (idx + 2) * 1_100_000L,
                    pageNumber = if (isReview) 604 else 411,
                    startSurah = if (isReview) 114 else 31,
                    startAyah = 1,
                    endSurah = if (isReview) 114 else 31,
                    endAyah = 5,
                    ayahCount = 5,
                    score = 100 - mistakes.size * 5,
                    errorsJson = ModelJsonCodec.encodeMistakes(mistakes),
                    errorCount = mistakes.size,
                    hifzErrorCount = mistakes.count { it.type.isHifzCategory },
                    tajweedErrorCount = mistakes.count { !it.type.isHifzCategory }
                )
            )
        }
        dao.upsertSessions(sessions)

        // Attendance records
        val attendances = mutableListOf<AttendanceEntity>()

        // Anas Hussein: 2/2 (present today & yesterday, 0 absent)
        attendances.add(
            AttendanceEntity(
                id = "st_anas_$today",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                studentId = "st_anas",
                dateIso = today,
                status = AttendanceStatus.PRESENT.name,
                recitedToday = true
            )
        )
        attendances.add(
            AttendanceEntity(
                id = "st_anas_$yesterday",
                schoolId = DEMO_SCHOOL_ID,
                halaqaId = HALAQA_RABIA_ID,
                studentId = "st_anas",
                dateIso = yesterday,
                status = AttendanceStatus.PRESENT.name,
                recitedToday = false
            )
        )

        // Other 6 students in Rabia who recited today: PRESENT & recitedToday=true
        // Note: Omar Mukhtar (st_omar) is intentionally NOT marked today!
        listOf("st_msalah", "st_khalid", "st_yusuf", "st_abdulaziz", "st_ibrahim", "st_muadh").forEach { stId ->
            attendances.add(
                AttendanceEntity(
                    id = "${stId}_$today",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_RABIA_ID,
                    studentId = stId,
                    dateIso = today,
                    status = AttendanceStatus.PRESENT.name,
                    recitedToday = true
                )
            )
        }

        // As-Siddiq attendance today
        siddiqStudents.take(9).forEach { st ->
            attendances.add(
                AttendanceEntity(
                    id = "${st.id}_$today",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_SIDDIQ_ID,
                    studentId = st.id,
                    dateIso = today,
                    status = AttendanceStatus.PRESENT.name,
                    recitedToday = true
                )
            )
        }
        dao.upsertAttendances(attendances)

        // Exams: one pending nomination (Muhammad Salah) and one completed past exam (Khalid Abdulrahman)
        dao.upsertExams(
            listOf(
                ExamEntity(
                    id = "exam_pending_msalah",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_RABIA_ID,
                    studentId = "st_msalah",
                    examKind = ExamKind.ADMIN.name,
                    status = ExamStatus.PENDING.name,
                    score = null,
                    passed = false,
                    notes = "مرشح لاختبار سورة السجدة",
                    dateIso = today,
                    timestampMillis = now - 3_600_000L
                ),
                ExamEntity(
                    id = "exam_done_khalid",
                    schoolId = DEMO_SCHOOL_ID,
                    halaqaId = HALAQA_RABIA_ID,
                    studentId = "st_khalid",
                    examKind = ExamKind.ADMIN.name,
                    status = ExamStatus.COMPLETED.name,
                    score = 94,
                    passed = true,
                    notes = "إتقان ممتاز في سورة لقمان وتجويد منضبط",
                    dateIso = twoDaysAgo,
                    timestampMillis = now - 172_800_000L
                )
            )
        )

        dao.upsertNote(
            FeedbackNoteEntity(
                id = "note_welcome",
                schoolId = DEMO_SCHOOL_ID,
                authorName = "إدارة المنصة",
                message = "مرحباً بكم في تطبيق ربيعة بن كعب. جميع البيانات تعمل محلياً وجاهزة للعمل دون اتصال بالإنترنت.",
                dateIso = today
            )
        )
    }
}
