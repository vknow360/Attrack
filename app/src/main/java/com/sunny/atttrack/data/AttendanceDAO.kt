package com.sunny.Attrack.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDAO {

    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<Subject>>

    @Insert
    suspend fun insertSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("SELECT * FROM lectures WHERE subject_id = :subjectId ORDER BY lecture_date DESC")
    fun getLecturesForSubject(subjectId: Int): Flow<List<Lecture>>

    @Insert
    suspend fun insertLecture(lecture: Lecture)

    @Update
    suspend fun updateLecture(lecture: Lecture)

    @Delete
    suspend fun deleteLecture(lecture: Lecture)

    @Query("SELECT COUNT(*) as totalLectures, SUM(CASE WHEN attended = 1 THEN 1 ELSE 0 END) as totalAttended FROM lectures")
    fun getGlobalStats(): Flow<GlobalStats?>

    @Query("""
    SELECT id,
     subject_name AS name,
     subject_code AS code,
    (SELECT COUNT(*) FROM lectures WHERE subject_id = subjects.id AND attended = 1) * 100 / 
    CASE WHEN (SELECT COUNT(*) FROM lectures WHERE subject_id = subjects.id) = 0 THEN 1 
    ELSE (SELECT COUNT(*) FROM lectures WHERE subject_id = subjects.id) END as attendancePercentage
    FROM subjects
""")
    fun getSubjectsWithAttendance(): Flow<List<SubjectWithAttendance>>
}