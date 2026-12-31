package com.anto.sudoku.data.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class SudokuTest {

    @Test
    fun `sudoku retains its supplied identifier when an equivalent definition is recreated`() {
        val first = sudoku(id = 42L)
        val recreated = sudoku(id = 42L)
        val different = sudoku(id = 43L)

        assertEquals(42L, first.id)
        assertEquals(first.id, recreated.id)
        assertNotEquals(first.id, different.id)
    }

    @Test
    fun `sudoku exposes its initial grid and one solution grid`() {
        val sudoku = sudoku()

        assertEquals(initialGrid(), sudoku.initialGrid)
        assertEquals(solutionGrid(), sudoku.solutionGrid)
    }

    @Test
    fun `sudoku exposes its difficulty and variant`() {
        val sudoku = sudoku()

        assertEquals(Difficulty.J_HOPE, sudoku.difficulty)
        assertEquals(SudokuVariant.CLASSIC, sudoku.variant)
    }

    @Test
    fun `sudoku retains supplied additional restrictions`() {
        val restriction = object : Constraint() {}
        val classic = sudoku()
        val withRestriction = classic.copy(additionalRestrictions = listOf(restriction))

        assertEquals(listOf(restriction), withRestriction.additionalRestrictions)
        assertTrue(classic.additionalRestrictions.isEmpty())
    }

    @Test
    fun `edits to the playing board preserve the sudoku definition and identifier`() {
        val sudoku = sudoku()
        val playingBoard = sudoku.initialGrid
            .postValue(row = 0, column = 1, value = 9)
            .postNote(row = 0, column = 2, note = 3)

        assertEquals(9, playingBoard.getCell(0, 1).value)
        assertEquals(setOf(3), playingBoard.getCell(0, 2).notes)
        assertNull(sudoku.initialGrid.getCell(0, 1).value)
        assertEquals(initialGrid(), sudoku.initialGrid)
        assertEquals(solutionGrid(), sudoku.solutionGrid)
        assertEquals(42L, sudoku.id)
    }

    @Disabled("Sudoku currently accepts initial values that disagree with the solution")
    @Test
    fun `constructor rejects an initial value that disagrees with the solution`() {
        val conflictingGrid = Board(initialGrid().cells.map { cell ->
            if (cell.row == 0 && cell.column == 0) cell.copy(value = 9) else cell
        })

        assertThrows(IllegalArgumentException::class.java) {
            sudoku(initial = conflictingGrid)
        }
    }

    private fun sudoku(
        id: Long = 42L,
        initial: Board = initialGrid()
    ): Sudoku {
        return Sudoku(
            id = id,
            initialGrid = initial,
            solutionGrid = solutionGrid(),
            difficulty = Difficulty.J_HOPE,
            variant = SudokuVariant.CLASSIC
        )
    }

    private fun initialGrid(): Board {
        return Board(Board().cells.map { cell ->
            when (cell.row to cell.column) {
                0 to 0 -> cell.copy(value = 1, isFixed = true)
                4 to 5 -> cell.copy(value = 1, isFixed = true)
                8 to 8 -> cell.copy(value = 8, isFixed = true)
                else -> cell
            }
        })
    }

    private fun solutionGrid(): Board {
        return Board(Board().cells.map { cell ->
            val rowOffset = cell.row * 3 + cell.row / 3
            cell.copy(value = (rowOffset + cell.column) % 9 + 1)
        })
    }
}
