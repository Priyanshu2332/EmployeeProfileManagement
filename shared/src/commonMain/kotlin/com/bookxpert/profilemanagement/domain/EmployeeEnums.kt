package com.bookxpert.profilemanagement.domain

enum class Gender(val displayName: String) {
    MALE("Male"),
    FEMALE("Female"),
    PREFER_NOT_TO_SAY("Prefer not to say");

    companion object {
        fun fromDisplayName(name: String): Gender {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: PREFER_NOT_TO_SAY
        }
    }
}

enum class Department(val displayName: String) {
    ENGINEERING("Engineering"),
    HR("HR"),
    SALES("Sales"),
    FINANCE("Finance"),
    DESIGN("Design"),
    OPS("Ops");

    fun getSkills(): List<String> {
        return when (this) {
            ENGINEERING -> listOf(
                "Kotlin", "Android", "iOS", "Java",
                "Jetpack Compose", "KMP", "Backend Development", "SQL"
            )
            HR -> listOf(
                "Recruitment", "Talent Acquisition", "Employee Relations",
                "Payroll", "HR Operations", "Performance Management", "Training and Development"
            )
            SALES -> listOf(
                "Lead Generation", "Negotiation", "CRM",
                "Client Relationship Management", "Sales Strategy", "Communication"
            )
            FINANCE -> listOf(
                "Accounting", "Financial Analysis", "Budgeting",
                "Taxation", "Auditing", "Excel"
            )
            DESIGN -> listOf(
                "UI Design", "UX Design", "Figma",
                "Prototyping", "Wireframing", "Visual Design"
            )
            OPS -> listOf(
                "Operations Management", "Process Improvement", "Project Coordination",
                "Inventory Management", "Reporting", "Problem Solving"
            )
        }
    }

    companion object {
        fun fromDisplayName(name: String): Department {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: ENGINEERING
        }
    }
}

enum class EmploymentType(val displayName: String) {
    FULL_TIME("Full-Time"),
    PART_TIME("Part-Time"),
    CONTRACT("Contract");

    companion object {
        fun fromDisplayName(name: String): EmploymentType {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: FULL_TIME
        }
    }
}

enum class Skill(val displayName: String) {
    KOTLIN("Kotlin"),
    ANDROID("Android"),
    IOS("iOS"),
    COMPOSE("Compose"),
    ROOM("Room"),
    KOIN("Koin"),
    ARCHITECTURE("Architecture"),
    TESTING("Testing"),
    GIT("Git"),
    UI_UX("UI/UX"),
    REST_API("REST API"),
    SQL("SQL");

    companion object {
        fun fromDisplayName(name: String): Skill? {
            return entries.find { it.displayName.equals(name, ignoreCase = true) }
        }
    }
}

enum class SortOrder(val displayName: String) {
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    JOINING_DATE_NEWEST("Joining Date (Newest)"),
    JOINING_DATE_OLDEST("Joining Date (Oldest)"),
    SALARY_HIGHEST("Salary (Highest)"),
    SALARY_LOWEST("Salary (Lowest)");
}
