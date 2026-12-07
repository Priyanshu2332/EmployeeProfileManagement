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

    private fun createSampleEmployee(
        id: Long,
        name: String,
        email: String,
        phone: String,
        salary: Double,
        department: String = "Engineering",
        isActive: Boolean = true,
        joiningDate: Long = 1000000L
    ): Employee {
        return Employee(
            id = id,
            name = name,
            email = email,
            phone = phone,
            normalizedPhone = phone.filter { it.isDigit() },
            address = "123 Main Street",
            gender = "Male",
            department = department,
            skills = listOf("Kotlin", "Android"),
            employmentType = "Full-Time",
            isActive = isActive,
            joiningDate = joiningDate,
            salary = salary,
            createdAt = 1000000L,
            updatedAt = 1000000L
        )
    }

    @Test
    fun test1_validateNameValid() {
        assertTrue(EmployeeValidator.validateName("John Doe").isValid)
    }

    @Test
    fun test2_validateNameTooShort() {
        assertFalse(EmployeeValidator.validateName("Jo").isValid)
    }

    @Test
    fun test3_validateEmailValid() {
        assertTrue(EmployeeValidator.validateEmail("john@test.com").isValid)
    }

    @Test
    fun test4_validateEmailInvalid() {
        assertFalse(EmployeeValidator.validateEmail("invalid-email").isValid)
    }

    @Test
    fun test5_validatePhoneValid() {
        assertTrue(EmployeeValidator.validatePhone("+1 (987) 654-3210").isValid)
    }

    @Test
    fun test6_validatePhoneInvalid() {
        assertFalse(EmployeeValidator.validatePhone("12345").isValid)
    }

    @Test
    fun test7_validateSalaryPositive() {
        assertTrue(EmployeeValidator.validateSalary("50000").isValid)
    }

    @Test
    fun test8_validateSalaryNegative() {
        assertFalse(EmployeeValidator.validateSalary("-100").isValid)
    }

    @Test
    fun test9_duplicateDetectorEmailAndPhone() {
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
    fun test10_salaryRankerMinHeap() {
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
        assertEquals(150000.0, top5[0].salary)
        assertEquals(120000.0, top5[1].salary)
        assertEquals(110000.0, top5[2].salary)
        assertEquals(95000.0, top5[3].salary)
        assertEquals(80000.0, top5[4].salary)
    }

    @Test
    fun test11_undoDeleteManager() {
        val manager = UndoDeleteManager(maxDepth = 10, validityDurationMs = 5000L)
        val emp = createSampleEmployee(1L, "Deleted Emp", "del@test.com", "1234567890", 60000.0)

        val now = 10000L
        manager.pushDeleted(emp, now)

        assertTrue(manager.isUndoAvailable(now + 2000L))
        val restored = manager.popUndo(now + 2000L)
        assertNotNull(restored)
        assertEquals(1L, restored.id)

        manager.pushDeleted(emp, now)
        val expired = manager.popUndo(now + 6000L)
        assertNull(expired)
    }

    @Test
    fun test12_employeeTriePrefixSearch() {
        val trie = EmployeeTrie()
        val e1 = createSampleEmployee(1L, "Sarah Connor", "sarah@test.com", "1111111111", 70000.0)
        val e2 = createSampleEmployee(2L, "Samuel Jackson", "samuel@test.com", "2222222222", 90000.0)

        trie.rebuild(listOf(e1, e2))

        val sMatches = trie.searchPrefix("Sa")
        assertEquals(2, sMatches.size)

        val sarMatches = trie.searchPrefix("Sara")
        assertEquals(1, sarMatches.size)
        assertTrue(sarMatches.contains(1L))
    }

    @Test
    fun test13_phoneNormalization() {
        val detector = DuplicateDetector()
        val normalized = detector.normalizePhone("+91 (987) 654-3210")
        assertEquals("9876543210", normalized)
    }

    @Test
    fun test14_validateJoiningDateFuture() {
        val futureDate = currentTimeMillis() + 10000000L
        val res = EmployeeValidator.validateJoiningDate(futureDate, currentTimeMillis())
        assertFalse(res.isValid)
    }

    @Test
    fun test15_validateAddressTooShort() {
        val res = EmployeeValidator.validateAddress("Home")
        assertFalse(res.isValid)
    }

    @Test
    fun test16_duplicateDetectorNameWithSelfExclusion() {
        val detector = DuplicateDetector()
        val e1 = createSampleEmployee(1L, "John Doe", "john@test.com", "9876543210", 70000.0)
        detector.rebuildIndex(listOf(e1))

        assertTrue(detector.isNameDuplicate("John Doe"))
        assertFalse(detector.isNameDuplicate("John Doe", excludeEmployeeId = 1L))
        assertFalse(detector.isNameDuplicate("Jane Smith"))
    }

    @Test
    fun test17_salaryRankerFewerThan5() {
        val list = listOf(
            createSampleEmployee(1L, "Emp1", "e1@test.com", "1111111111", 50000.0),
            createSampleEmployee(2L, "Emp2", "e2@test.com", "2222222222", 120000.0)
        )
        val top5 = SalaryRanker.getTopHighestPaid(list, 5)
        assertEquals(2, top5.size)
        assertEquals(120000.0, top5[0].salary)
        assertEquals(50000.0, top5[1].salary)
    }

    @Test
    fun test18_undoDeleteManagerCapacityLimit() {
        val manager = UndoDeleteManager(maxDepth = 2, validityDurationMs = 5000L)
        val e1 = createSampleEmployee(1L, "E1", "e1@test.com", "1111111111", 50000.0)
        val e2 = createSampleEmployee(2L, "E2", "e2@test.com", "2222222222", 60000.0)
        val e3 = createSampleEmployee(3L, "E3", "e3@test.com", "3333333333", 70000.0)

        val now = 10000L
        manager.pushDeleted(e1, now)
        manager.pushDeleted(e2, now)
        manager.pushDeleted(e3, now) // E1 should be evicted due to capacity 2

        val pop1 = manager.popUndo(now)
        assertNotNull(pop1)
        assertEquals(3L, pop1.id)

        val pop2 = manager.popUndo(now)
        assertNotNull(pop2)
        assertEquals(2L, pop2.id)

        val pop3 = manager.popUndo(now)
        assertNull(pop3) // E1 was evicted
    }
}
