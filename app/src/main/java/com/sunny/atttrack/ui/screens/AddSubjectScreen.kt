package com.sunny.Attrack.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectScreen(onSave: (String, String) -> Unit) {
    var subjectName by remember { mutableStateOf("") }
    var subjectCode by remember { mutableStateOf("") }

    val isInputValid = subjectName.trim().isNotEmpty() && subjectCode.trim().isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Add Subject") })
        }
    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .padding(16.dp)) {
            TextField(
                value = subjectName,
                onValueChange = {subjectName = it},
                label = { Text("Subject Name") },
                isError = subjectName.isEmpty(),
                supportingText = { if(subjectName.isEmpty()) Text("Field cannot be empty") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            TextField(
                value = subjectCode,
                onValueChange = {subjectCode = it},
                label = { Text("Subject Code") },
                isError = subjectName.isEmpty(),
                supportingText = { if(subjectCode.isEmpty()) Text("Field cannot be empty") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSave(subjectName, subjectCode)
                },
                modifier = Modifier.padding(top = 8.dp),
                enabled = isInputValid
            ){
                Text("Save Subject")
            }
        }
    }
}

