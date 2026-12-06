package com.bookxpert.profilemanagement.data.local


import androidx.room.TypeConverter

class EmployeeConverters {

    @TypeConverter
    fun fromSkills(skills: List<String>): String {
        return skills.joinToString(",")
    }

    @TypeConverter
    fun toSkills(value: String): List<String> {
        return if (value.isBlank()) {
            emptyList()
        } else {
            value.split(",")
        }
    }
}