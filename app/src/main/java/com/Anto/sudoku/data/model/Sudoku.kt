package com.Anto.sudoku.data.model

data class Sudoku(
    val id : Long,
    val initialGrid : Board,
    val solutionGrid : Board,
    val difficulty : Difficulty,
    val variant : SudokuVariant,
    val additionalRestrictions: List<Constraint> = emptyList()
) {

    /* Los getters ya existen
    sudoku.initialGrid
    sudoku.solutionGrid
    sudoku.additionalRestrictions
    */
}
