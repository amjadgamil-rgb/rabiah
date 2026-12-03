package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MistakeDeductionConfig

@Entity(tableName = "schools")
data class SchoolEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val district: String,
    val city: String,
    val directorName: String,
    val directorUsername: String,
    val directorPassword: String,
    val maxHifzErrorsPerPage: Int = 3,
    val maxTajweedErrorsPerPage: Int = 3,
    val maxTotalErrorsPerPage: Int = 6,
    val holidayDaysCsv: String = "3,5", // Wednesday (3) and Friday (5)
    val deductionForgot: Int = 10,
    val deductionHesitation: Int = 5,
    val deductionSubstitution: Int = 8,
    val deductionTajweed: Int = 5,
    val deductionAtash: Int = 3,
    val examPassScore: Int = 70,
    val certificateTemplate: String = DEFAULT_CERTIFICATE_TEMPLATE
) {
    fun deductionConfig(): MistakeDeductionConfig = MistakeDeductionConfig(
        forgot = deductionForgot,
        hesitation = deductionHesitation,
        substitution = deductionSubstitution,
        tajweed = deductionTajweed,
        atash = deductionAtash
    )

    companion object {
        const val DEFAULT_CERTIFICATE_TEMPLATE =
            "تشهد إدارة المدرسة بأن الطالب النجيب {اسم_الطالب} من حلقة {الحلقة} قد اجتاز اختبار الإدارة بنجاح وتفوق بدرجة {الدرجة}% وذلك بتاريخ {التاريخ}، سائلين الله له التوفيق والثبات على كتابه الكريم."
    }
}

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val name: String,
    val username: String,
    val password: String
)

@Entity(tableName = "halaqat")
data class HalaqaEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val teacherId: String,
    val name: String
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val halaqaId: String,
    val name: String,
    val nextHifzSurah: Int = 1,
    val nextHifzAyah: Int = 1,
    val nextHifzPage: Int = 1,
    val nextReviewSurah: Int = 114,
    val nextReviewAyah: Int = 1,
    val nextReviewPage: Int = 604,
    val nominatedForAdminExam: Boolean = false,
    val nominationDate: String? = null
)

@Entity(tableName = "recitation_sessions")
data class RecitationSessionEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val halaqaId: String,
    val studentId: String,
    val type: String, // HIFZ or REVIEW
    val dateIso: String,
    val timestampMillis: Long,
    val pageNumber: Int,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int,
    val ayahCount: Int,
    val score: Int,
    val errorsJson: String,
    val errorCount: Int,
    val hifzErrorCount: Int,
    val tajweedErrorCount: Int
)

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey val id: String, // "${studentId}_${dateIso}"
    val schoolId: String,
    val halaqaId: String,
    val studentId: String,
    val dateIso: String,
    val status: String, // PRESENT, ABSENT, LATE, EXCUSED
    val recitedToday: Boolean = false
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val halaqaId: String,
    val studentId: String,
    val examKind: String, // ADMIN or TEACHER
    val status: String, // PENDING or COMPLETED
    val score: Int? = null,
    val passed: Boolean = false,
    val notes: String = "",
    val dateIso: String,
    val timestampMillis: Long
)

@Entity(tableName = "cached_mushaf_pages")
data class CachedMushafPageEntity(
    @PrimaryKey val pageNumber: Int,
    val payloadJson: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "feedback_notes")
data class FeedbackNoteEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val authorName: String,
    val message: String,
    val dateIso: String
)
