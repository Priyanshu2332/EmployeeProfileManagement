package com.bookxpert.profilemanagement

import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.domain.algorithm.DuplicateDetector
import com.bookxpert.profilemanagement.domain.algorithm.EmployeeTrie
import com.bookxpert.profilemanagement.domain.algorithm.SalaryRanker
import com.bookxpert.profilemanagement.domain.algorithm.UndoDeleteManager
import com.bookxpert.profilemanagement.util.EmployeeValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AlgorithmAndValidationTest {

    private fun createSampleEmployee(id: Long, name: String, email: String, phone: String, salary: Double): Employee {
        return Employee(
            id = id,
            name = name,
            email = email,
            phone = phone,
            normalizedPhone = phone.filter { it.isDigit() },
            address = "123 Main Street",
            gender = "Male",
            department = "Engineering",
            skills = listOf("Kotlin", "Android"),
            employmentType = "Full-Time",
            isActive = true,
            joiningDate = 1000000L,
            salary = salary,
            createdAt = 1000000L,
            updatedAt = 1000000L
        )
    }

    @Test
    fun testValidationRules() {
        assertTrue(EmployeeValidator.validateName("John Doe").isValid)
        assertFalse(EmployeeValidator.validateName("Jo").isValid)

        assertTrue(EmployeeValidator.validateEmail("john@test.com").isValid)
        assertFalse(EmployeeValidator.validateEmail("invalid-email").isValid)

        assertTrue(EmployeeValidator.validatePhone("+1 (987) 654-3210").isValid)
        assertFalse(EmployeeValidator.validatePhone("12345").isValid)

        assertTrue(EmployeeValidator.validateSalary("50000").isValid)
        assertFalse(EmployeeValidator.validateSalary("-100").isValid)
    }

    @Test
    fun testDuplicateDetector() {
        val detector = DuplicateDetector()
        val e1 = createSampleEmployee(1L, "Alice", "alice@test.com", "9876543210", 70000.0)
        val e2 = createSampleEmployee(2L, "Bob", "bob@test.com", "8765432109", 80000.0)

        detector.rebuildIndex(listOf(e1, e2))

        assertTrue(detector.isEmailDuplicate("ALICE@test.com"))
        assertFalse(detector.isEmailDuplicate("alice@test.com", excludeEmployeeId = 1L))
        assertFalse(detector.isEmailDuplicate("charlie@test.com"))

        assertTrue(detector.isPhoneDuplicate("+91 9876543210"))
        assertFalse(detector.isPhoneDuplicate("9876543210", excludeEmployeeId = 1L))
    }

    @Test
    fun testSalaryRankerMinHeap() {
        val list = listOf(
            createSampleEmployee(1L, "Emp1", "e1@test.com", "1111111111", 50000.0),
            createSampleEmployee(2L, "Emp2", "e2@test.com", "2222222222", 120000.0),
            createSampleEmployee(3L, "Emp3", "e3@test.com", "3333333333", 95000.0),
            createSampleEmployee(4L, "Emp4", "e4@test.com", "4444444444", 60000.0),
            createSampleEmployee(5L, "Emp5", "e5@test.com", "5555555555", 150000.0),
            createSampleEmployee(6L, "Emp6", "e6@test.com", "6666666666", 80000.0),
            createSampleEmployee(7L, "Emp7", "e7@test.com", "7777777777", 110000.0)
        )

        val top5 = SalaryRanker.getTopHighestPaid(list, 5)
        assertEquals(5, top5.size)

        // Expected order descending by salary: Emp5 (150k), Emp2 (120k), Emp7 (110k), Emp3 (95k), Emp6 (80k)
        assertEquals(150000.0, top5[0].salary)
        assertEquals(120000.0, top5[1].salary)
        assertEquals(110000.0, top5[2].salary)
        assertEquals(95000.0, top5[3].salary)
        assertEquals(80000.0, top5[4].salary)
    }

    @Test
    fun testUndoDeleteManager() {
        val manager = UndoDeleteManager(maxDepth = 10, validityDurationMs = 5000L)
        val emp = createSampleEmployee(1L, "Deleted Emp", "del@test.com", "1234567890", 60000.0)

        val now = 10000L
        manager.pushDeleted(emp, now)

        assertTrue(manager.isUndoAvailable(now + 2000L))
        val restored = manager.popUndo(now + 2000L)
        assertNotNull(restored)
        assertEquals(1L, restored.id)

        // After window expiry (now + 6000ms > 5000ms)
        manager.pushDeleted(emp, now)
        val expired = manager.popUndo(now + 6000L)
        assertNull(expired)
    }

    @Test
    fun testEmployeeTriePrefixSearch() {
        val trie = EmployeeTrie()
        val e1 = createSampleEmployee(1L, "Sarah Connor", "sarah@test.com", "1111111111", 70000.0)
        val e2 = createSampleEmployee(2L, "Samuel Jackson", "samuel@test.com", "2222222222", 90000.0)

        trie.rebuild(listOf(e1, e2))

        val sMatches = trie.searchPrefix("Sa")
        assertEquals(2, sMatches.size)

        val sarMatches = trie.searchPrefix("Sara")
        assertEquals(1, sarMatches.size)
        assertTrue(sarMatches.contains(1L))

        val connorMatches = trie.searchPrefix("Conn")
        assertEquals(1, connorMatches.size)
        assertTrue(connorMatches.contains(1L))
    }
}
