package com.lotan.games

import kotlin.random.Random

object Ai {

    private fun makesMill(board: List<Int>, i: Int, p: Int, from: Int = -1): Boolean {
        val nb = board.toMutableList()
        if (from != -1) nb[from] = 0
        nb[i] = p
        return Rules.inMill(nb, i)
    }

    // Computer agla tap kahan karega
    fun nextTap(s: GameState): Int {
        val me = s.current
        val opp = 3 - me
        val b = s.board

        if (s.removing) {
            val list = Rules.removable(s)
            val threats = list.filter { i ->
                Board.neighbors[i].any { b[it] == 0 && makesMill(b, it, opp, i) }
            }
            return (if (threats.isNotEmpty()) threats else list).random()
        }

        if (s.toPlace[me] > 0) {
            val empty = (0 until 24).filter { b[it] == 0 }
            empty.firstOrNull { makesMill(b, it, me) }?.let { return it }
            empty.firstOrNull { makesMill(b, it, opp) }?.let { return it }
            val best = empty.maxOf { Board.neighbors[it].size }
            return empty.filter { Board.neighbors[it].size == best }.random()
        }

        val moves = mutableListOf<Pair<Int, Int>>()
        for (f in 0 until 24) {
            if (b[f] == me) {
                for (t in Board.neighbors[f]) {
                    if (b[t] == 0) moves.add(Pair(f, t))
                }
            }
        }
        if (moves.isEmpty()) return 0
        val usable = if (s.selected != -1) moves.filter { it.first == s.selected } else moves
        val pool = if (usable.isEmpty()) moves else usable

        fun score(m: Pair<Int, Int>): Int {
            var sc = Random.nextInt(3)
            if (makesMill(b, m.second, me, m.first)) sc += 20
            if (makesMill(b, m.second, opp)) sc += 8
            sc += Board.neighbors[m.second].size
            return sc
        }

        val chosen = pool.maxByOrNull { score(it) }!!
        return if (s.selected == -1) chosen.first else chosen.second
    }
}