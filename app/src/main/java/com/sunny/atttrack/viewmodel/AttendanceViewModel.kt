package com.sunny.Attrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sunny.Attrack.data.AttendanceDAO
import com.sunny.Attrack.data.GlobalStats
import com.sunny.Attrack.data.Lecture
import com.sunny.Attrack.data.Subject
import com.sunny.Attrack.data.SubjectWithAttendance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceViewModel(private val dao: AttendanceDAO) : ViewModel() {
    val subjects: Flow<List<SubjectWithAttendance>> = dao.getSubjectsWithAttendance()
    val globalStats: Flow<GlobalStats?> = dao.getGlobalStats()

    fun addSubject(name: String, code: String) {
        viewModelScope.launch {
            dao.insertSubject(Subject(name = name, code = code))
        }
    }

    fun getLectures(subjectId: Int): Flow<List<Lecture>> {
        return dao.getLecturesForSubject(subjectId)
    }

    fun markLecture(subjectId: Int, attended: Boolean, date: Long) {
        viewModelScope.launch {
            dao.insertLecture(
                Lecture(
                    subjectId = subjectId,
                    date = date,
                    attended = attended
                )
            )
        }
    }

    fun isAlreadyMarked(lectures: List<Lecture>, newDate: Long): Boolean {
        val formatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val newDateStr = formatter.format(Date(newDate))
        return lectures.any { formatter.format(Date(it.date)) == newDateStr }
    }

    fun deleteSubject(subjectId: Int) {
        viewModelScope.launch {
            dao.deleteSubject(Subject(id = subjectId, name = "", code = ""))
        }
    }

    fun deleteLecture(lecture: Lecture) {
        viewModelScope.launch {
            dao.deleteLecture(lecture)
        }
    }

    fun toggleAttendance(lecture: Lecture) {
        viewModelScope.launch {
            dao.updateLecture(lecture.copy(attended = !lecture.attended))
        }
    }

}