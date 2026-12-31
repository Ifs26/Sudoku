package com.anto.sudoku.data.model

data class Cell(
    val row: Int,
    val column: Int,
    val value: Int? = null,
    //val region : Int,
    val notes: Set<Int> = emptySet(),
    val isFixed: Boolean = false
) {
    fun setValue(newValue: Int): Cell {
        require(!isFixed)
        require(newValue in 1..9)
        return copy(value = newValue)
    }

    fun cleanValue(): Cell {
        require(!isFixed)
        return copy(value = null)
    }

    fun setNote(note: Int): Cell {
        require(!isFixed)
        require(note in 1..9)
        return copy(notes = notes + note)
    }

    fun cleanNote(note: Int): Cell {
        require(!isFixed)
        return copy(notes = notes - note)
    }

    fun checkEmpty(): Boolean {
        return value == null
    }
}