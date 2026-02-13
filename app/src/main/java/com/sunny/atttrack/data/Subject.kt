package com.sunny.Attrack.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "subject_name")
    val name: String,

    @ColumnInfo(name = "subject_code")
    val code: String
)
