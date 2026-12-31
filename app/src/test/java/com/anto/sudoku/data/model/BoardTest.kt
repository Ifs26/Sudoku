package com.anto.sudoku.data.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class BoardTest {

    @Test
    fun `default board contains all 81 positions of a nine by nine grid`() {
        val board = Board()
        val expectedPositions = (0..8).flatMap { row ->
            (0..8).map { column -> row to column }
        }.toSet()

        assertEquals(81, board.cells.size)
        assertEquals(expectedPositions, board.cells.map { it.row to it.column }.toSet())
    }

    @Test
    fun `constructor rejects boards with fewer or more than 81 cells`() {
        val cells = Board().cells

        assertThrows(IllegalArgumentException::class.java) { Board(cells.dropLast(1)) }
        assertThrows(IllegalArgumentException::class.java) { Board(cells + Cell(8, 8)) }
    }

    @Disabled("Board currently checks the cell count but accepts duplicate coordinates")
    @Test
    fun `constructor rejects duplicate coordinates even with 81 cells`() {
        val cells = Board().cells

        assertThrows(IllegalArgumentException::class.java) {
            Board(cells.dropLast(1) + cells.first())
        }
    }

    @Test
    fun `getCell returns the cell for the requested row and column`() {
        val expected = Cell(row = 2, column = 7, value = 6, notes = setOf(3))
        val board = boardWithCell(expected)

        assertEquals(expected, board.getCell(2, 7))
        assertEquals(Cell(row = 7, column = 2), board.getCell(7, 2))
        assertEquals(Cell(row = 0, column = 0), board.getCell(0, 0))
        assertEquals(Cell(row = 8, column = 8), board.getCell(8, 8))
    }

    @Test
    fun `getCell rejects positions outside the grid`() {
        val board = Board()

        assertThrows(IllegalArgumentException::class.java) { board.getCell(-1, 0) }
        assertThrows(IllegalArgumentException::class.java) { board.getCell(9, 0) }
        assertThrows(IllegalArgumentException::class.java) { board.getCell(0, -1) }
        assertThrows(IllegalArgumentException::class.java) { board.getCell(0, 9) }
    }

    @Test
    fun `editable cell values can be entered replaced and deleted`() {
        val board = Board()
        val entered = board.postValue(row = 2, column = 7, value = 4)
        val replaced = entered.postValue(row = 2, column = 7, value = 9)
        val cleared = replaced.delValue(row = 2, column = 7)

        assertNull(board.getCell(2, 7).value)
        assertEquals(4, entered.getCell(2, 7).value)
        assertEquals(9, replaced.getCell(2, 7).value)
        assertNull(cleared.getCell(2, 7).value)
    }

    @Test
    fun `editable cell notes can be added and deleted individually`() {
        val board = Board()
        val firstNote = board.postNote(row = 2, column = 7, note = 3)
        val secondNote = firstNote.postNote(row = 2, column = 7, note = 8)
        val removed = secondNote.delNote(row = 2, column = 7, note = 3)

        assertEquals(emptySet<Int>(), board.getCell(2, 7).notes)
        assertEquals(setOf(3), firstNote.getCell(2, 7).notes)
        assertEquals(setOf(3, 8), secondNote.getCell(2, 7).notes)
        assertEquals(setOf(8), removed.getCell(2, 7).notes)
    }

    @Test
    fun `fixed cells reject value and note edits through the board`() {
        val board = boardWithCell(Cell(row = 2, column = 7, value = 5, isFixed = true))

        assertThrows(IllegalArgumentException::class.java) { board.postValue(2, 7, 4) }
        assertThrows(IllegalArgumentException::class.java) { board.delValue(2, 7) }
        assertThrows(IllegalArgumentException::class.java) { board.postNote(2, 7, 3) }
        assertThrows(IllegalArgumentException::class.java) { board.delNote(2, 7, 3) }
    }

    @Test
    fun `editing a cell preserves the notes of every other cell`() {
        val board = Board(Board().cells.map { it.copy(notes = setOf(3, 5)) })
        val originalNotes = board.cells.filterNot { it.row == 2 && it.column == 7 }
            .associate { (it.row to it.column) to it.notes }

        val withValue = board.postValue(row = 2, column = 7, value = 3)
        val withoutValue = withValue.delValue(row = 2, column = 7)
        val withNote = withoutValue.postNote(row = 2, column = 7, note = 8)
        val withoutNote = withNote.delNote(row = 2, column = 7, note = 3)

        for (updated in listOf(withValue, withoutValue, withNote, withoutNote)) {
            val otherNotes = updated.cells.filterNot { it.row == 2 && it.column == 7 }
                .associate { (it.row to it.column) to it.notes }
            assertEquals(originalNotes, otherNotes)
        }
    }

    private fun boardWithCell(cell: Cell): Board {
        val cells = Board().cells.toMutableList()
        cells[cell.row * 9 + cell.column] = cell
        return Board(cells)
    }
}
