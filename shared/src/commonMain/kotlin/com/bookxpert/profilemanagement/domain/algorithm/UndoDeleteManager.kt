package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm C: Undo Delete using Stack/ArrayDeque
 *
 * Maintains a stack of deleted employees with timestamp tracking and maximum capacity of 10.
 * Restores deleted items if requested within the 5-second (5000ms) availability window.
 *
 * Time Complexity:
 * - Push: O(1) time complexity.
 * - Pop/Undo: O(1) time complexity.
 * Space Complexity:
 * - O(C) auxiliary space where C=10 is the maximum capacity.
 */
class UndoDeleteManager(
    private val maxDepth: Int = 10,
    private val validityDurationMs: Long = 5000L
) {
    private data class UndoRecord(
        val employee: Employee,
        val deletedAt: Long
    )

    private val stack = ArrayDeque<UndoRecord>()

    /**
     * Pushes a deleted employee onto the undo stack.
     */
    fun pushDeleted(employee: Employee, currentTimeMs: Long) {
        if (stack.size >= maxDepth) {
            stack.removeFirst() // Evict oldest record when capacity is reached
        }
        stack.addLast(UndoRecord(employee, currentTimeMs))
    }

    /**
     * Pops and returns the most recently deleted employee if within the validity window.
     */
    fun popUndo(currentTimeMs: Long): Employee? {
        if (stack.isEmpty()) return null
        val lastRecord = stack.removeLast()
        return if (currentTimeMs - lastRecord.deletedAt <= validityDurationMs) {
            lastRecord.employee
        } else {
            null
        }
    }

    /**
     * Checks if undo is currently available based on the latest record timestamp.
     */
    fun isUndoAvailable(currentTimeMs: Long): Boolean {
        if (stack.isEmpty()) return false
        val lastRecord = stack.last()
        return (currentTimeMs - lastRecord.deletedAt) <= validityDurationMs
    }

    fun clear() {
        stack.clear()
    }
}
