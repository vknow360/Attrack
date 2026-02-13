package com.sunny.Attrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sunny.Attrack.data.Lecture
import com.sunny.Attrack.data.SubjectWithAttendance
import com.sunny.Attrack.ui.components.ConfirmationDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subject: SubjectWithAttendance?, lectures: List<Lecture>,
    onMarkAttendance: (Int, Boolean, Long) -> Unit,
    onDeleteLecture: (Lecture) -> Unit,
    onToggleAttendance: (Lecture) -> Unit
) {
    val total = lectures.size
    val attended = lectures.count { it.attended }
    val attendancePercent = if (total > 0) (attended * 100 / total) else 0
    var lectureToEdit by remember { mutableStateOf<Lecture?>(null) }
    var lectureToDelete by remember { mutableStateOf<Lecture?>(null) }
    var showDateTimePicker by remember { mutableStateOf(false) }
    var present by remember { mutableStateOf(false) }


    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

   if(showDateTimePicker) {
       DatePickerDialog(
           onDismissRequest = {
               showDateTimePicker = false
           },
           confirmButton = {

               Button(onClick = {

                   val selectedDate = datePickerState.selectedDateMillis
                   val date = Calendar.getInstance()
                   val hour = date.get(Calendar.HOUR_OF_DAY)
                   val minute = date.get(Calendar.MINUTE)

                   if (selectedDate != null) {

                       val calendar = java.util.Calendar.getInstance().apply {
                           timeInMillis = selectedDate
                           set(java.util.Calendar.HOUR_OF_DAY, hour)
                           set(java.util.Calendar.MINUTE, minute)
                       }

                       val finalTimestamp = calendar.timeInMillis
                       onMarkAttendance(subject!!.id, present, finalTimestamp)
                       showDateTimePicker = false
                   }
               }) {
                   Text("OK")
               }
           }
       ) {

           DatePicker(state = datePickerState)
       }
   }

    Scaffold(
        topBar = { TopAppBar(title = { Text("${subject?.name} Detail") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (subject != null) {
                Text(text = "Attendance: ${attendancePercent}%", style = MaterialTheme.typography.bodyLarge)

                Row(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(modifier = Modifier.padding(top = 16.dp), onClick = {
                        present = true
                        showDateTimePicker = true
                    }) {

                        Text(text = "Mark Attendance")
                    }
                    Button(modifier = Modifier.padding(top = 16.dp), onClick = {
                        present = false
                        showDateTimePicker = true
                    }) {
                        Text(text = "Mark Absent")
                    }
                }

                Text(
                    text = "Lecture History",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                )

                lectureToEdit?.let {
                    ConfirmationDialog(
                        title = "Edit Lecture",
                        text = "Change attendance status or delete this record?",
                        confirmButtonText = if (it.attended) "Mark Absent" else "Mark Present",
                        onConfirm = {
                            onToggleAttendance(it)
                            lectureToEdit = null
                        },
                        onDismiss = {
                            lectureToEdit = null
                        }
                    )
                }

                lectureToDelete?.let { lecture ->

                    ConfirmationDialog(
                        title = "Delete Lecture",
                        text = "Are you sure you want to delete this lecture?",
                        confirmButtonText = "Delete",

                        onConfirm = {
                            onDeleteLecture(lecture)
                            lectureToDelete = null
                        },

                        onDismiss = {
                            lectureToDelete = null
                        }
                    )
                }

                if (lectures.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No lectures recorded yet.", style = MaterialTheme.typography.bodyMedium)
                        Text("Click the buttons above to start tracking!", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(lectures) { lecture ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable(true) { lectureToEdit = lecture },
                                colors = CardDefaults.cardColors(
                                    containerColor = if(lecture.attended)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val status = if (lecture.attended) "Present" else "Absent"
                                    Text(text = status, modifier = Modifier.weight(1f))

                                    val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                                        .format(Date(lecture.date))
                                    Text(text = date, style = MaterialTheme.typography.bodySmall)

                                    androidx.compose.material3.IconButton(onClick = {
                                        lectureToDelete = lecture
                                    }) {
                                        androidx.compose.material3.Icon(
                                            imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                            contentDescription = "Delete",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

            }else {
                Text(text = "Subject not found")
            }
        }
    }
}