package com.Anto.sudoku.data.model

import kotlin.text.get
import kotlin.times
import com.Anto.sudoku.data.model.Cell

data class Board(
    val cells: List<Cell> = List(81) { index ->
        Cell(
            row = index / 9,
            column = index % 9
        )
    }
) {
    init {
        require(cells.size == 81) {
            "Board must contain exactly 81 cells"
        }
    }

    fun getCell(row: Int, column: Int): Cell {
        require(row in 0..8 && column in 0..8)
        return cells[row * 9 + column]
    }

    fun getRow(row: Int): List<Cell> {
        require(row in 0..8)
        return cells.filter { it.row == row }
    }

    fun getColumn(column: Int): List<Cell> {
        require(column in 0..8)
        return cells.filter { it.column == column }
    }

    fun getRegion(region: Int): List<Cell> {
        require(region in 0..8)
        return cells.filter {
            (it.row / 3) * 3 + (it.column / 3) == region
        }
    }

    private fun updateCell(newCell: Cell): Board {
        return copy(
            cells = cells.map {
                if (it.row == newCell.row && it.column == newCell.column)
                    newCell
                else
                    it
            }
        )
    }

    fun postValue(row: Int, column: Int, value: Int): Board {
        return updateCell(getCell(row, column).setValue(value))
    }

    fun delValue(row: Int, column: Int): Board {
        return updateCell(getCell(row, column).cleanValue())
    }

    fun postNote(row: Int, column: Int, note: Int): Board {
        return updateCell(getCell(row, column).setNote(note))
    }

    fun delNote(row: Int, column: Int, note: Int): Board {
        return updateCell(getCell(row, column).cleanNote(note))
    }
}
