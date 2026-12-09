package com.lotan.games

data class GameState(
    val board: List<Int> = List(24) { 0 },
    val toPlace: List<Int> = listOf(0, 9, 9),
    val current: Int = 1,
    val batch: Int = 1,
    val placedThisTurn: Int = 0,
    val removing: Boolean = false,
    val selected: Int = -1,
    val winner: Int = 0
) {
    fun count(p: Int): Int = board.count { it == p } + toPlace[p]
}