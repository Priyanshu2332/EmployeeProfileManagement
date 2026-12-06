package com.bookxpert.profilemanagement.util

fun formatSalary(salary: Double): String {
    val intVal = salary.toLong()
    val str = intVal.toString()
    val formatted = if (str.length > 3) {
        val lastThree = str.takeLast(3)
        val rest = str.dropLast(3)
        val formattedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        "$formattedRest,$lastThree"
    } else {
        str
    }
    return "₹$formatted"
}
