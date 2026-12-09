package com.lotan.games

object Board {
    const val POINTS = 24

    private fun id(ring: Int, pos: Int) = ring * 8 + pos

    // Har point ki jagah (x, y), 0 se 6 ke grid par
    val coords: List<Pair<Int, Int>> = (0 until 24).map { i ->
        val r = i / 8
        val p = i % 8
        val a = r
        val b = 6 - r
        val m = 3
        when (p) {
            0 -> Pair(a, a)
            1 -> Pair(m, a)
            2 -> Pair(b, a)
            3 -> Pair(b, m)
            4 -> Pair(b, b)
            5 -> Pair(m, b)
            6 -> Pair(a, b)
            else -> Pair(a, m)
        }
    }

    // Har point se kin points tak chal sakte hain
    val neighbors: List<List<Int>> = (0 until 24).map { i ->
        val r = i / 8
        val p = i % 8
        val list = mutableListOf(id(r, (p + 1) % 8), id(r, (p + 7) % 8))
        if (p % 2 == 1) {
            if (r > 0) list.add(id(r - 1, p))
            if (r < 2) list.add(id(r + 1, p))
        }
        list
    }

    // Mill ki 16 lines
    val mills: List<List<Int>> = buildList {
        for (r in 0..2) {
            for (s in 0..3) {
                val p = s * 2
                add(listOf(id(r, p), id(r, p + 1), id(r, (p + 2) % 8)))
            }
        }
        for (p in listOf(1, 3, 5, 7)) {
            add(listOf(id(0, p), id(1, p), id(2, p)))
        }
    }
}