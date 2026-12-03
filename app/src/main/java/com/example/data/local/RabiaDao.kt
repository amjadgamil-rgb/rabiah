package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RabiaDao {
    // Schools
    @Query("SELECT * FROM schools ORDER BY name ASC")
    fun observeAllSchools(): Flow<List<SchoolEntity>>

    @Query("SELECT * FROM schools WHERE id = :schoolId LIMIT 1")
    fun observeSchool(schoolId: String): Flow<SchoolEntity?>

    @Query("SELECT * FROM schools WHERE id = :schoolId LIMIT 1")
    suspend fun getSchoolById(schoolId: String): SchoolEntity?

    @Query("SELECT COUNT(*) FROM schools")
    suspend fun countSchools(): Int

    @Query("SELECT * FROM schools WHERE code = :code LIMIT 1")
    suspend fun getSchoolByCode(code: String): SchoolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchool(school: SchoolEntity)

    @Update
    suspend fun updateSchool(school: SchoolEntity)

    @Query("DELETE FROM schools WHERE id = :schoolId")
    suspend fun deleteSchool(schoolId: String)

    // Teachers
    @Query("SELECT * FROM teachers WHERE schoolId = :schoolId ORDER BY name ASC")
    fun observeTeachers(schoolId: String): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers WHERE schoolId = :schoolId")
    suspend fun getTeachersOnce(schoolId: String): List<TeacherEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacher(teacher: TeacherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeachers(teachers: List<TeacherEntity>)

    @Query("DELETE FROM teachers WHERE id = :teacherId")
    suspend fun deleteTeacher(teacherId: String)

    @Query("DELETE FROM teachers WHERE schoolId = :schoolId")
    suspend fun deleteTeachersBySchool(schoolId: String)

    // Halaqat
    @Query("SELECT * FROM halaqat WHERE schoolId = :schoolId ORDER BY name ASC")
    fun observeHalaqat(schoolId: String): Flow<List<HalaqaEntity>>

    @Query("SELECT * FROM halaqat WHERE schoolId = :schoolId")
    suspend fun getHalaqatOnce(schoolId: String): List<HalaqaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHalaqa(halaqa: HalaqaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHalaqat(halaqat: List<HalaqaEntity>)

    @Query("DELETE FROM halaqat WHERE id = :halaqaId")
    suspend fun deleteHalaqa(halaqaId: String)

    @Query("DELETE FROM halaqat WHERE schoolId = :schoolId")
    suspend fun deleteHalaqatBySchool(schoolId: String)

    // Students
    @Query("SELECT * FROM students WHERE schoolId = :schoolId ORDER BY name ASC")
    fun observeStudents(schoolId: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: String): StudentEntity?

    @Query("SELECT * FROM students WHERE schoolId = :schoolId")
    suspend fun getStudentsOnce(schoolId: String): List<StudentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentEntity>)

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudent(studentId: String)

    @Query("DELETE FROM students WHERE schoolId = :schoolId")
    suspend fun deleteStudentsBySchool(schoolId: String)

    // Recitation Sessions
    @Query("SELECT * FROM recitation_sessions WHERE schoolId = :schoolId ORDER BY timestampMillis DESC")
    fun observeSessions(schoolId: String): Flow<List<RecitationSessionEntity>>

    @Query("SELECT * FROM recitation_sessions WHERE schoolId = :schoolId ORDER BY timestampMillis DESC")
    suspend fun getSessionsOnce(schoolId: String): List<RecitationSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: RecitationSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessions(sessions: List<RecitationSessionEntity>)

    @Query("DELETE FROM recitation_sessions WHERE schoolId = :schoolId")
    suspend fun deleteSessionsBySchool(schoolId: String)

    // Attendance
    @Query("SELECT * FROM attendance_records WHERE schoolId = :schoolId")
    fun observeAttendance(schoolId: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE schoolId = :schoolId")
    suspend fun getAttendanceOnce(schoolId: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records WHERE id = :id LIMIT 1")
    suspend fun getAttendanceById(id: String): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(attendance: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendances(attendances: List<AttendanceEntity>)

    @Query("DELETE FROM attendance_records WHERE schoolId = :schoolId")
    suspend fun deleteAttendanceBySchool(schoolId: String)

    // Exams
    @Query("SELECT * FROM exams WHERE schoolId = :schoolId ORDER BY timestampMillis DESC")
    fun observeExams(schoolId: String): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE schoolId = :schoolId ORDER BY timestampMillis DESC")
    suspend fun getExamsOnce(schoolId: String): List<ExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExam(exam: ExamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExams(exams: List<ExamEntity>)

    @Query("DELETE FROM exams WHERE schoolId = :schoolId")
    suspend fun deleteExamsBySchool(schoolId: String)

    // Mushaf Cache
    @Query("SELECT * FROM cached_mushaf_pages WHERE pageNumber = :pageNumber LIMIT 1")
    suspend fun getCachedPage(pageNumber: Int): CachedMushafPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedPage(page: CachedMushafPageEntity)

    // Feedback notes
    @Query("SELECT * FROM feedback_notes WHERE schoolId = :schoolId ORDER BY dateIso DESC")
    fun observeNotes(schoolId: String): Flow<List<FeedbackNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: FeedbackNoteEntity)

    @Query("DELETE FROM feedback_notes WHERE schoolId = :schoolId")
    suspend fun deleteNotesBySchool(schoolId: String)
}
