package com.lotan.games

object Rules {

    fun inMill(board: List<Int>, i: Int): Boolean {
        val p = board[i]
        if (p == 0) return false
        return Board.mills.any { line -> i in line && line.all { board[it] == p } }
    }

    // Wo goti jo hatai ja sakti hain (mill wali nahi)
    fun removable(s: GameState): List<Int> {
        val opp = 3 - s.current
        return (0 until 24).filter { s.board[it] == opp && !inMill(s.board, it) }
    }

    fun hasMove(board: List<Int>, p: Int): Boolean =
        (0 until 24).any { i -> board[i] == p && Board.neighbors[i].any { board[it] == 0 } }

    private fun afterAction(s: GameState): GameState {
        val me = s.current
        val opp = 3 - me
        if (s.count(opp) < 3) return s.copy(selected = -1, winner = me)
        val placingNow = s.toPlace[me] > 0
        val switchTurn = !placingNow || s.placedThisTurn >= s.batch
        if (!switchTurn) return s.copy(selected = -1)
        val next = s.copy(current = opp, placedThisTurn = 0, selected = -1)
        if (next.toPlace[opp] == 0 && !hasMove(next.board, opp)) {
            return next.copy(winner = me)
        }
        return next
    }

    private fun startRemove(s: GameState): GameState =
        if (removable(s).isEmpty()) afterAction(s)
        else s.copy(removing = true, selected = -1)

    // Kisi point par tap karne ka nateeja
    fun tap(s: GameState, i: Int): GameState {
        if (s.winner != 0) return s
        val me = s.current
        val opp = 3 - me

        if (s.removing) {
            if (s.board[i] != opp || inMill(s.board, i)) return s
            val nb = s.board.toMutableList()
            nb[i] = 0
            return afterAction(s.copy(board = nb, removing = false))
        }

        if (s.toPlace[me] > 0) {
            if (s.board[i] != 0) return s
            val nb = s.board.toMutableList()
            nb[i] = me
            val np = s.toPlace.toMutableList()
            np[me] = np[me] - 1
            val ns = s.copy(board = nb, toPlace = np, placedThisTurn = s.placedThisTurn + 1)
            return if (inMill(nb, i)) startRemove(ns) else afterAction(ns)
        }

        if (s.board[i] == me) return s.copy(selected = i)
        if (s.selected != -1 && s.board[i] == 0 && i in Board.neighbors[s.selected]) {
            val nb = s.board.toMutableList()
            nb[s.selected] = 0
            nb[i] = me
            val ns = s.copy(board = nb, selected = -1)
            return if (inMill(nb, i)) startRemove(ns) else afterAction(ns)
        }
        return s.copy(selected = -1)
    }
}