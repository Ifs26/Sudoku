package com.anto.sudoku.data.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CellTest {

    @Test
    fun `setValue replaces the value and preserves the other fields`() {
        val cell = Cell(row = 2, column = 4, value = 5, notes = setOf(2, 7))

        assertEquals(Cell(row = 2, column = 4, value = 1, notes = setOf(2, 7)), cell.setValue(1))
        assertEquals(Cell(row = 2, column = 4, value = 9, notes = setOf(2, 7)), cell.setValue(9))
        assertEquals(5, cell.value)
    }

    @Test
    fun `setValue rejects digits outside the Sudoku range`() {
        val cell = Cell(row = 2, column = 4)

        assertThrows(IllegalArgumentException::class.java) { cell.setValue(0) }
        assertThrows(IllegalArgumentException::class.java) { cell.setValue(10) }
    }

    @Test
    fun `cleanValue clears the value and preserves notes`() {
        val cell = Cell(row = 2, column = 4, value = 5, notes = setOf(2, 7))

        assertEquals(Cell(row = 2, column = 4, notes = setOf(2, 7)), cell.cleanValue())
        assertEquals(5, cell.value)
    }

    @Test
    fun `setNote adds digits without duplicating existing notes`() {
        val cell = Cell(row = 2, column = 4, value = 5, notes = setOf(1, 7))

        assertEquals(cell, cell.setNote(1))
        assertEquals(Cell(row = 2, column = 4, value = 5, notes = setOf(1, 7, 9)), cell.setNote(9))
        assertEquals(setOf(1, 7), cell.notes)
    }

    @Test
    fun `setNote rejects digits outside the Sudoku range`() {
        val cell = Cell(row = 2, column = 4)

        assertThrows(IllegalArgumentException::class.java) { cell.setNote(0) }
        assertThrows(IllegalArgumentException::class.java) { cell.setNote(10) }
    }

    @Test
    fun `cleanNote removes only the requested note`() {
        val cell = Cell(row = 2, column = 4, value = 5, notes = setOf(2, 7))

        assertEquals(Cell(row = 2, column = 4, value = 5, notes = setOf(7)), cell.cleanNote(2))
        assertEquals(cell, cell.cleanNote(9))
        assertEquals(setOf(2, 7), cell.notes)
    }

    @Test
    fun `fixed cells reject changes to values and notes`() {
        val cell = Cell(row = 2, column = 4, value = 5, notes = setOf(2), isFixed = true)

        assertThrows(IllegalArgumentException::class.java) { cell.setValue(8) }
        assertThrows(IllegalArgumentException::class.java) { cell.cleanValue() }
        assertThrows(IllegalArgumentException::class.java) { cell.setNote(7) }
        assertThrows(IllegalArgumentException::class.java) { cell.cleanNote(2) }
    }

    @Test
    fun `checkEmpty depends on the value even when notes are present`() {
        val cell = Cell(row = 2, column = 4, notes = setOf(2, 7))

        assertTrue(cell.checkEmpty())
        assertFalse(cell.setValue(5).checkEmpty())
    }
}
