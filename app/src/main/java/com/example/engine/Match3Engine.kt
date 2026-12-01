package com.example.engine

import com.example.model.Cell
import com.example.model.FruitType
import com.example.model.GridPos
import com.example.model.LevelConfig
import com.example.model.ObstacleType
import com.example.model.SpecialType
import com.example.model.Tile
import kotlin.math.abs
import kotlin.random.Random

data class MatchStepResult(
    val nextGrid: Array<Array<Cell>>,
    val clearedPositions: Set<GridPos>,
    val clearedFruits: Map<FruitType, Int>,
    val scoreGained: Int,
    val rocketsTriggered: Int,
    val bombsTriggered: Int,
    val rainbowsTriggered: Int,
    val iceBrokenCount: Int,
    val cratesBrokenCount: Int,
    val createdSpecials: List<Pair<GridPos, SpecialType>>
)

object Match3Engine {

    const val BOARD_SIZE = 8
    private var nextTileId = 1L

    @Synchronized
    fun allocateTileId(): Long = nextTileId++

    fun createBoard(
        config: LevelConfig,
        placeStartRocket: Boolean = false,
        placeStartBomb: Boolean = false,
        rng: Random = Random.Default
    ): Array<Array<Cell>> {
        val fruits = FruitType.entries.take(config.fruitVarietyCount.coerceIn(4, 6))
        val ice1Set = config.initialIce.toSet()
        val ice2Set = config.initialIce2.toSet()
        val crateSet = config.initialCrates.toSet()

        val grid = Array(BOARD_SIZE) { r ->
            Array(BOARD_SIZE) { c ->
                val pos = GridPos(r, c)
                val obstacle = when {
                    pos in crateSet -> ObstacleType.CRATE
                    pos in ice2Set -> ObstacleType.ICE_2
                    pos in ice1Set -> ObstacleType.ICE_1
                    else -> ObstacleType.NONE
                }
                if (obstacle == ObstacleType.CRATE) {
                    Cell(r, c, tile = null, obstacle = obstacle)
                } else {
                    Cell(r, c, tile = null, obstacle = obstacle)
                }
            }
        }

        // Fill fruits avoiding immediate 3-in-a-row matches
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (grid[r][c].obstacle == ObstacleType.CRATE) continue
                val forbidden = mutableSetOf<FruitType>()
                if (c >= 2) {
                    val t1 = grid[r][c - 1].tile
                    val t2 = grid[r][c - 2].tile
                    if (t1 != null && t2 != null && t1.fruit == t2.fruit) {
                        forbidden.add(t1.fruit)
                    }
                }
                if (r >= 2) {
                    val t1 = grid[r - 1][c].tile
                    val t2 = grid[r - 2][c].tile
                    if (t1 != null && t2 != null && t1.fruit == t2.fruit) {
                        forbidden.add(t1.fruit)
                    }
                }
                val candidates = fruits.filter { it !in forbidden }
                val picked = if (candidates.isNotEmpty()) candidates.random(rng) else fruits.random(rng)
                grid[r][c] = grid[r][c].copy(tile = Tile(allocateTileId(), picked))
            }
        }

        // Ensure at least one valid move exists
        val playableGrid = if (findValidMove(grid) != null) {
            grid
        } else {
            shufflePlayable(grid, config.fruitVarietyCount, rng)
        }

        // Apply optional pre-level boosters on clean non-crate cells
        val openPositions = buildList {
            for (r in 1..6) {
                for (c in 1..6) {
                    if (playableGrid[r][c].tile != null && playableGrid[r][c].obstacle == ObstacleType.NONE) {
                        add(GridPos(r, c))
                    }
                }
            }
        }.shuffled(rng)

        var idx = 0
        if (placeStartRocket && idx < openPositions.size) {
            val p = openPositions[idx++]
            val existing = playableGrid[p.row][p.col].tile!!
            val dir = if (rng.nextBoolean()) SpecialType.ROCKET_H else SpecialType.ROCKET_V
            playableGrid[p.row][p.col] = playableGrid[p.row][p.col].copy(
                tile = existing.copy(special = dir)
            )
        }
        if (placeStartBomb && idx < openPositions.size) {
            val p = openPositions[idx]
            val existing = playableGrid[p.row][p.col].tile!!
            playableGrid[p.row][p.col] = playableGrid[p.row][p.col].copy(
                tile = existing.copy(special = SpecialType.BOMB)
            )
        }

        return playableGrid
    }

    fun copyGrid(grid: Array<Array<Cell>>): Array<Array<Cell>> {
        return Array(BOARD_SIZE) { r ->
            Array(BOARD_SIZE) { c -> grid[r][c] }
        }
    }

    fun canSwap(grid: Array<Array<Cell>>, a: GridPos, b: GridPos): Boolean {
        if (!a.isAdjacentTo(b)) return false
        if (a.row !in 0 until BOARD_SIZE || a.col !in 0 until BOARD_SIZE) return false
        if (b.row !in 0 until BOARD_SIZE || b.col !in 0 until BOARD_SIZE) return false
        val cellA = grid[a.row][a.col]
        val cellB = grid[b.row][b.col]
        return cellA.isSwappable && cellB.isSwappable
    }

    fun isValidPlayerSwap(grid: Array<Array<Cell>>, a: GridPos, b: GridPos): Boolean {
        if (!canSwap(grid, a, b)) return false
        val tileA = grid[a.row][a.col].tile ?: return false
        val tileB = grid[b.row][b.col].tile ?: return false

        // Rainbow + anything OR two specials always form a valid special swap!
        if (tileA.special == SpecialType.RAINBOW || tileB.special == SpecialType.RAINBOW) return true
        if (tileA.special != SpecialType.NONE && tileB.special != SpecialType.NONE) return true

        val testGrid = copyGrid(grid)
        testGrid[a.row][a.col] = testGrid[a.row][a.col].copy(tile = tileB)
        testGrid[b.row][b.col] = testGrid[b.row][b.col].copy(tile = tileA)
        return findMatchClusters(testGrid).isNotEmpty()
    }

    fun findValidMove(grid: Array<Array<Cell>>): Pair<GridPos, GridPos>? {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val p = GridPos(r, c)
                if (c + 1 < BOARD_SIZE) {
                    val right = GridPos(r, c + 1)
                    if (isValidPlayerSwap(grid, p, right)) return p to right
                }
                if (r + 1 < BOARD_SIZE) {
                    val down = GridPos(r + 1, c)
                    if (isValidPlayerSwap(grid, p, down)) return p to down
                }
            }
        }
        return null
    }

    fun shufflePlayable(
        grid: Array<Array<Cell>>,
        varietyCount: Int,
        rng: Random = Random.Default
    ): Array<Array<Cell>> {
        val result = copyGrid(grid)
        val swappablePositions = mutableListOf<GridPos>()
        val tiles = mutableListOf<Tile>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cell = result[r][c]
                if (cell.isSwappable && cell.tile != null) {
                    swappablePositions.add(GridPos(r, c))
                    tiles.add(cell.tile)
                }
            }
        }
        if (swappablePositions.size < 3) return result

        repeat(30) {
            tiles.shuffle(rng)
            swappablePositions.forEachIndexed { idx, pos ->
                result[pos.row][pos.col] = result[pos.row][pos.col].copy(tile = tiles[idx])
            }
            if (findMatchClusters(result).isEmpty() && findValidMove(result) != null) {
                return result
            }
        }

        // Fallback guarantee: force a valid L-pattern match opportunity if random shuffle struggled
        val fruits = FruitType.entries.take(varietyCount.coerceIn(4, 6))
        for (attempt in 0 until 20) {
            swappablePositions.forEach { pos ->
                val existing = result[pos.row][pos.col].tile!!
                result[pos.row][pos.col] = result[pos.row][pos.col].copy(
                    tile = existing.copy(fruit = fruits.random(rng))
                )
            }
            // Remove any immediate matches greedily
            fixImmediateMatches(result, fruits, rng)
            if (findValidMove(result) != null) return result
        }
        return result
    }

    private fun fixImmediateMatches(
        grid: Array<Array<Cell>>,
        fruits: List<FruitType>,
        rng: Random
    ) {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val tile = grid[r][c].tile ?: continue
                if (grid[r][c].obstacle == ObstacleType.CRATE) continue
                val forbidden = mutableSetOf<FruitType>()
                if (c >= 2) {
                    val t1 = grid[r][c - 1].tile
                    val t2 = grid[r][c - 2].tile
                    if (t1 != null && t2 != null && t1.fruit == t2.fruit) forbidden.add(t1.fruit)
                }
                if (r >= 2) {
                    val t1 = grid[r - 1][c].tile
                    val t2 = grid[r - 2][c].tile
                    if (t1 != null && t2 != null && t1.fruit == t2.fruit) forbidden.add(t1.fruit)
                }
                if (tile.fruit in forbidden) {
                    val alt = fruits.filter { it !in forbidden }
                    val picked = if (alt.isNotEmpty()) alt.random(rng) else fruits.random(rng)
                    grid[r][c] = grid[r][c].copy(tile = tile.copy(fruit = picked))
                }
            }
        }
    }

    data class MatchCluster(
        val positions: Set<GridPos>,
        val fruit: FruitType,
        val hasHRun4Plus: Boolean,
        val hasVRun4Plus: Boolean,
        val maxLineLength: Int,
        val isIntersectingLT: Boolean
    )

    fun findMatchClusters(grid: Array<Array<Cell>>): List<MatchCluster> {
        val hLines = mutableListOf<Set<GridPos>>()
        val vLines = mutableListOf<Set<GridPos>>()

        // Horizontal runs
        for (r in 0 until BOARD_SIZE) {
            var c = 0
            while (c < BOARD_SIZE) {
                val cell = grid[r][c]
                val tile = cell.tile
                if (tile == null || cell.obstacle == ObstacleType.CRATE || tile.special == SpecialType.RAINBOW) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < BOARD_SIZE) {
                    val next = grid[r][end]
                    val nextTile = next.tile
                    if (nextTile != null &&
                        next.obstacle != ObstacleType.CRATE &&
                        nextTile.special != SpecialType.RAINBOW &&
                        nextTile.fruit == tile.fruit
                    ) {
                        end++
                    } else {
                        break
                    }
                }
                if (end - c >= 3) {
                    hLines.add((c until end).map { GridPos(r, it) }.toSet())
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until BOARD_SIZE) {
            var r = 0
            while (r < BOARD_SIZE) {
                val cell = grid[r][c]
                val tile = cell.tile
                if (tile == null || cell.obstacle == ObstacleType.CRATE || tile.special == SpecialType.RAINBOW) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < BOARD_SIZE) {
                    val next = grid[end][c]
                    val nextTile = next.tile
                    if (nextTile != null &&
                        next.obstacle != ObstacleType.CRATE &&
                        nextTile.special != SpecialType.RAINBOW &&
                        nextTile.fruit == tile.fruit
                    ) {
                        end++
                    } else {
                        break
                    }
                }
                if (end - r >= 3) {
                    vLines.add((r until end).map { GridPos(it, c) }.toSet())
                }
                r = end
            }
        }

        val allLines = hLines.map { it to true } + vLines.map { it to false }
        if (allLines.isEmpty()) return emptyList()

        // Merge connected lines of the same fruit
        val visited = BooleanArray(allLines.size)
        val clusters = mutableListOf<MatchCluster>()

        for (i in allLines.indices) {
            if (visited[i]) continue
            val queue = ArrayDeque<Int>()
            queue.add(i)
            visited[i] = true

            val positions = mutableSetOf<GridPos>()
            var hasH = false
            var hasV = false
            var hasH4 = false
            var hasV4 = false
            var maxLen = 0
            val firstPos = allLines[i].first.first()
            val fruit = grid[firstPos.row][firstPos.col].tile!!.fruit

            while (queue.isNotEmpty()) {
                val idx = queue.removeFirst()
                val (line, isHoriz) = allLines[idx]
                positions.addAll(line)
                if (isHoriz) {
                    hasH = true
                    if (line.size >= 4) hasH4 = true
                } else {
                    hasV = true
                    if (line.size >= 4) hasV4 = true
                }
                if (line.size > maxLen) maxLen = line.size

                for (j in allLines.indices) {
                    if (!visited[j]) {
                        val otherLine = allLines[j].first
                        val sample = otherLine.first()
                        val otherFruit = grid[sample.row][sample.col].tile?.fruit
                        if (otherFruit == fruit && otherLine.any { it in line }) {
                            visited[j] = true
                            queue.add(j)
                        }
                    }
                }
            }

            clusters.add(
                MatchCluster(
                    positions = positions,
                    fruit = fruit,
                    hasHRun4Plus = hasH4,
                    hasVRun4Plus = hasV4,
                    maxLineLength = maxLen,
                    isIntersectingLT = hasH && hasV
                )
            )
        }
        return clusters
    }

    /**
     * Resolves a player's swapped board (or special-special swap) for ONE clear step.
     * Gravity/refill is done in [applyGravityAndRefill].
     */
    fun resolveSwapClearStep(
        gridAfterSwap: Array<Array<Cell>>,
        swappedA: GridPos,
        swappedB: GridPos,
        comboDepth: Int
    ): MatchStepResult? {
        val tileA = gridAfterSwap[swappedA.row][swappedA.col].tile
        val tileB = gridAfterSwap[swappedB.row][swappedB.col].tile

        val toClear = mutableSetOf<GridPos>()
        var rockets = 0
        var bombs = 0
        var rainbows = 0
        val createdSpecials = mutableListOf<Pair<GridPos, SpecialType>>()

        // 1. Check Special + Special or Rainbow + Anything combos!
        if (tileA != null && tileB != null &&
            (tileA.special == SpecialType.RAINBOW || tileB.special == SpecialType.RAINBOW ||
                (tileA.special != SpecialType.NONE && tileB.special != SpecialType.NONE))
        ) {
            when {
                tileA.special == SpecialType.RAINBOW && tileB.special == SpecialType.RAINBOW -> {
                    rainbows += 2
                    for (r in 0 until BOARD_SIZE) {
                        for (c in 0 until BOARD_SIZE) {
                            toClear.add(GridPos(r, c))
                        }
                    }
                }
                tileA.special == SpecialType.RAINBOW || tileB.special == SpecialType.RAINBOW -> {
                    rainbows++
                    val rainbowPos = if (tileA.special == SpecialType.RAINBOW) swappedA else swappedB
                    val otherPos = if (rainbowPos == swappedA) swappedB else swappedA
                    val otherTile = gridAfterSwap[otherPos.row][otherPos.col].tile!!
                    toClear.add(rainbowPos)
                    toClear.add(otherPos)

                    val targetFruit = otherTile.fruit
                    val convertSpecial = otherTile.special
                    for (r in 0 until BOARD_SIZE) {
                        for (c in 0 until BOARD_SIZE) {
                            val cellTile = gridAfterSwap[r][c].tile
                            if (cellTile != null && cellTile.fruit == targetFruit) {
                                val pos = GridPos(r, c)
                                toClear.add(pos)
                                if (convertSpecial == SpecialType.ROCKET_H || convertSpecial == SpecialType.ROCKET_V) {
                                    rockets++
                                    if ((r + c) % 2 == 0) {
                                        for (cc in 0 until BOARD_SIZE) toClear.add(GridPos(r, cc))
                                    } else {
                                        for (rr in 0 until BOARD_SIZE) toClear.add(GridPos(rr, c))
                                    }
                                } else if (convertSpecial == SpecialType.BOMB) {
                                    bombs++
                                    addBlastRadius(toClear, pos, 1)
                                }
                            }
                        }
                    }
                }
                tileA.special == SpecialType.BOMB && tileB.special == SpecialType.BOMB -> {
                    bombs += 2
                    addBlastRadius(toClear, swappedB, 2)
                }
                (tileA.special == SpecialType.BOMB &&
                    (tileB.special == SpecialType.ROCKET_H || tileB.special == SpecialType.ROCKET_V)) ||
                    (tileB.special == SpecialType.BOMB &&
                        (tileA.special == SpecialType.ROCKET_H || tileA.special == SpecialType.ROCKET_V)) -> {
                    rockets++
                    bombs++
                    for (dr in -1..1) {
                        val rr = (swappedB.row + dr).coerceIn(0, BOARD_SIZE - 1)
                        for (cc in 0 until BOARD_SIZE) toClear.add(GridPos(rr, cc))
                    }
                    for (dc in -1..1) {
                        val cc = (swappedB.col + dc).coerceIn(0, BOARD_SIZE - 1)
                        for (rr in 0 until BOARD_SIZE) toClear.add(GridPos(rr, cc))
                    }
                }
                else -> {
                    // Rocket + Rocket -> full cross at swappedB
                    rockets += 2
                    for (cc in 0 until BOARD_SIZE) toClear.add(GridPos(swappedB.row, cc))
                    for (rr in 0 until BOARD_SIZE) toClear.add(GridPos(rr, swappedB.col))
                }
            }

            // Expand chain reactions from any hit specials
            val chainCounts = expandSpecialChainReactions(gridAfterSwap, toClear, skipRoots = setOf(swappedA, swappedB))
            rockets += chainCounts.first
            bombs += chainCounts.second
            rainbows += chainCounts.third

            return applyClearToGrid(
                grid = gridAfterSwap,
                toClear = toClear,
                createdSpecials = emptyList(),
                comboDepth = comboDepth,
                rockets = rockets,
                bombs = bombs,
                rainbows = rainbows
            )
        }

        // 2. Normal match clusters
        val clusters = findMatchClusters(gridAfterSwap)
        if (clusters.isEmpty()) return null

        val specialBirthCells = mutableMapOf<GridPos, Pair<FruitType, SpecialType>>()
        for (cluster in clusters) {
            toClear.addAll(cluster.positions)
            val spawnSpecial = when {
                cluster.maxLineLength >= 5 -> SpecialType.RAINBOW
                cluster.isIntersectingLT -> SpecialType.BOMB
                cluster.hasHRun4Plus -> SpecialType.ROCKET_V
                cluster.hasVRun4Plus -> SpecialType.ROCKET_H
                else -> SpecialType.NONE
            }
            if (spawnSpecial != SpecialType.NONE) {
                val anchor = when {
                    swappedB in cluster.positions -> swappedB
                    swappedA in cluster.positions -> swappedA
                    else -> cluster.positions.first()
                }
                specialBirthCells[anchor] = cluster.fruit to spawnSpecial
                createdSpecials.add(anchor to spawnSpecial)
            }
        }

        val chainCounts = expandSpecialChainReactions(gridAfterSwap, toClear, skipRoots = emptySet())
        rockets += chainCounts.first
        bombs += chainCounts.second
        rainbows += chainCounts.third

        return applyClearToGrid(
            grid = gridAfterSwap,
            toClear = toClear,
            createdSpecials = specialBirthCells.entries.map { it.key to it.value },
            comboDepth = comboDepth,
            rockets = rockets,
            bombs = bombs,
            rainbows = rainbows
        )
    }

    fun resolveCascadeMatches(
        grid: Array<Array<Cell>>,
        comboDepth: Int
    ): MatchStepResult? {
        val clusters = findMatchClusters(grid)
        if (clusters.isEmpty()) return null

        val toClear = mutableSetOf<GridPos>()
        val specialBirthCells = mutableListOf<Pair<GridPos, Pair<FruitType, SpecialType>>>()
        for (cluster in clusters) {
            toClear.addAll(cluster.positions)
            val spawnSpecial = when {
                cluster.maxLineLength >= 5 -> SpecialType.RAINBOW
                cluster.isIntersectingLT -> SpecialType.BOMB
                cluster.hasHRun4Plus -> SpecialType.ROCKET_V
                cluster.hasVRun4Plus -> SpecialType.ROCKET_H
                else -> SpecialType.NONE
            }
            if (spawnSpecial != SpecialType.NONE) {
                specialBirthCells.add(cluster.positions.first() to (cluster.fruit to spawnSpecial))
            }
        }

        val chainCounts = expandSpecialChainReactions(grid, toClear, skipRoots = emptySet())
        return applyClearToGrid(
            grid = grid,
            toClear = toClear,
            createdSpecials = specialBirthCells,
            comboDepth = comboDepth,
            rockets = chainCounts.first,
            bombs = chainCounts.second,
            rainbows = chainCounts.third
        )
    }

    fun resolveHammerAt(grid: Array<Array<Cell>>, pos: GridPos): MatchStepResult {
        val cell = grid[pos.row][pos.col]
        val toClear = mutableSetOf<GridPos>()
        var rockets = 0
        var bombs = 0
        var rainbows = 0

        if (cell.obstacle == ObstacleType.CRATE || cell.obstacle == ObstacleType.ICE_1 || cell.obstacle == ObstacleType.ICE_2) {
            toClear.add(pos)
        } else if (cell.tile != null) {
            toClear.add(pos)
            val counts = expandSpecialChainReactions(grid, toClear, skipRoots = emptySet())
            rockets += counts.first
            bombs += counts.second
            rainbows += counts.third
        }

        return applyClearToGrid(
            grid = grid,
            toClear = toClear,
            createdSpecials = emptyList(),
            comboDepth = 1,
            rockets = rockets,
            bombs = bombs,
            rainbows = rainbows,
            isDirectObstacleHit = true
        )
    }

    private fun expandSpecialChainReactions(
        grid: Array<Array<Cell>>,
        toClear: MutableSet<GridPos>,
        skipRoots: Set<GridPos>
    ): Triple<Int, Int, Int> {
        var rockets = 0
        var bombs = 0
        var rainbows = 0
        val processedSpecials = mutableSetOf<GridPos>()
        processedSpecials.addAll(skipRoots)

        var added = true
        while (added) {
            added = false
            val snapshot = toClear.toList()
            for (pos in snapshot) {
                if (pos in processedSpecials) continue
                val tile = grid[pos.row][pos.col].tile ?: continue
                if (tile.special == SpecialType.NONE) continue

                processedSpecials.add(pos)
                when (tile.special) {
                    SpecialType.ROCKET_H -> {
                        rockets++
                        for (c in 0 until BOARD_SIZE) {
                            if (toClear.add(GridPos(pos.row, c))) added = true
                        }
                    }
                    SpecialType.ROCKET_V -> {
                        rockets++
                        for (r in 0 until BOARD_SIZE) {
                            if (toClear.add(GridPos(r, pos.col))) added = true
                        }
                    }
                    SpecialType.BOMB -> {
                        bombs++
                        for (dr in -1..1) {
                            for (dc in -1..1) {
                                val nr = pos.row + dr
                                val nc = pos.col + dc
                                if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE) {
                                    if (toClear.add(GridPos(nr, nc))) added = true
                                }
                            }
                        }
                    }
                    SpecialType.RAINBOW -> {
                        rainbows++
                        val dominantFruit = findMostCommonFruit(grid) ?: tile.fruit
                        for (r in 0 until BOARD_SIZE) {
                            for (c in 0 until BOARD_SIZE) {
                                if (grid[r][c].tile?.fruit == dominantFruit) {
                                    if (toClear.add(GridPos(r, c))) added = true
                                }
                            }
                        }
                    }
                    SpecialType.NONE -> Unit
                }
            }
        }
        return Triple(rockets, bombs, rainbows)
    }

    private fun findMostCommonFruit(grid: Array<Array<Cell>>): FruitType? {
        val counts = mutableMapOf<FruitType, Int>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val tile = grid[r][c].tile ?: continue
                if (tile.special != SpecialType.RAINBOW) {
                    counts[tile.fruit] = (counts[tile.fruit] ?: 0) + 1
                }
            }
        }
        return counts.maxByOrNull { it.value }?.key
    }

    private fun addBlastRadius(toClear: MutableSet<GridPos>, center: GridPos, radius: Int) {
        for (dr in -radius..radius) {
            for (dc in -radius..radius) {
                val nr = center.row + dr
                val nc = center.col + dc
                if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE) {
                    toClear.add(GridPos(nr, nc))
                }
            }
        }
    }

    private fun applyClearToGrid(
        grid: Array<Array<Cell>>,
        toClear: Set<GridPos>,
        createdSpecials: List<Pair<GridPos, Pair<FruitType, SpecialType>>>,
        comboDepth: Int,
        rockets: Int,
        bombs: Int,
        rainbows: Int,
        isDirectObstacleHit: Boolean = false
    ): MatchStepResult {
        val next = copyGrid(grid)
        val birthMap = createdSpecials.toMap()
        val clearedFruits = mutableMapOf<FruitType, Int>()
        var iceBroken = 0
        var cratesBroken = 0
        var clearedTileCount = 0

        // Adjacent crates break when non-crate tiles in toClear are adjacent to them
        val adjacentCrateHits = mutableSetOf<GridPos>()
        for (pos in toClear) {
            val cell = next[pos.row][pos.col]
            if (cell.obstacle != ObstacleType.CRATE) {
                val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                for ((dr, dc) in dirs) {
                    val nr = pos.row + dr
                    val nc = pos.col + dc
                    if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE) {
                        if (next[nr][nc].obstacle == ObstacleType.CRATE) {
                            adjacentCrateHits.add(GridPos(nr, nc))
                        }
                    }
                }
            } else if (isDirectObstacleHit || rockets > 0 || bombs > 0 || rainbows > 0) {
                adjacentCrateHits.add(pos)
            }
        }

        for (cratePos in adjacentCrateHits) {
            if (next[cratePos.row][cratePos.col].obstacle == ObstacleType.CRATE) {
                next[cratePos.row][cratePos.col] = next[cratePos.row][cratePos.col].copy(
                    obstacle = ObstacleType.NONE,
                    tile = null
                )
                cratesBroken++
            }
        }

        for (pos in toClear) {
            val cell = next[pos.row][pos.col]
            if (cell.obstacle == ObstacleType.CRATE) continue

            val birth = birthMap[pos]
            if (birth != null) {
                val oldTile = cell.tile
                if (oldTile != null && oldTile.special != SpecialType.RAINBOW) {
                    clearedFruits[oldTile.fruit] = (clearedFruits[oldTile.fruit] ?: 0) + 1
                    clearedTileCount++
                }
                val newObs = when (cell.obstacle) {
                    ObstacleType.ICE_2 -> ObstacleType.ICE_1
                    ObstacleType.ICE_1 -> {
                        iceBroken++
                        ObstacleType.NONE
                    }
                    else -> cell.obstacle
                }
                next[pos.row][pos.col] = cell.copy(
                    tile = Tile(allocateTileId(), birth.first, birth.second),
                    obstacle = newObs
                )
                continue
            }

            if (cell.tile != null) {
                if (cell.tile.special != SpecialType.RAINBOW) {
                    clearedFruits[cell.tile.fruit] = (clearedFruits[cell.tile.fruit] ?: 0) + 1
                }
                clearedTileCount++
            }

            when (cell.obstacle) {
                ObstacleType.ICE_2 -> {
                    next[pos.row][pos.col] = cell.copy(tile = null, obstacle = ObstacleType.ICE_1)
                }
                ObstacleType.ICE_1 -> {
                    next[pos.row][pos.col] = cell.copy(tile = null, obstacle = ObstacleType.NONE)
                    iceBroken++
                }
                ObstacleType.NONE -> {
                    next[pos.row][pos.col] = cell.copy(tile = null)
                }
                ObstacleType.CRATE -> Unit
            }
        }

        val baseScore = clearedTileCount * 30 +
            rockets * 120 +
            bombs * 160 +
            rainbows * 250 +
            iceBroken * 80 +
            cratesBroken * 100
        val multiplier = 1.0f + (comboDepth - 1).coerceAtLeast(0) * 0.35f
        val scoreGained = (baseScore * multiplier).toInt()

        return MatchStepResult(
            nextGrid = next,
            clearedPositions = toClear + adjacentCrateHits,
            clearedFruits = clearedFruits,
            scoreGained = scoreGained,
            rocketsTriggered = rockets,
            bombsTriggered = bombs,
            rainbowsTriggered = rainbows,
            iceBrokenCount = iceBroken,
            cratesBrokenCount = cratesBroken,
            createdSpecials = createdSpecials.map { it.first to it.second.second }
        )
    }

    /**
     * Drops fruits down each column (splitting around fixed CRATE cells) and refills any empty cells.
     */
    fun applyGravityAndRefill(
        grid: Array<Array<Cell>>,
        varietyCount: Int,
        rng: Random = Random.Default
    ): Array<Array<Cell>> {
        val next = copyGrid(grid)
        val fruits = FruitType.entries.take(varietyCount.coerceIn(4, 6))

        for (c in 0 until BOARD_SIZE) {
            // Process column in contiguous segments separated by CRATE blockers
            var segmentBottom = BOARD_SIZE - 1
            while (segmentBottom >= 0) {
                if (next[segmentBottom][c].obstacle == ObstacleType.CRATE) {
                    segmentBottom--
                    continue
                }
                var segmentTop = segmentBottom
                while (segmentTop > 0 && next[segmentTop - 1][c].obstacle != ObstacleType.CRATE) {
                    segmentTop--
                }

                // Collect existing tiles in [segmentTop..segmentBottom] from bottom to top
                val existingTiles = mutableListOf<Tile>()
                for (r in segmentBottom downTo segmentTop) {
                    val t = next[r][c].tile
                    if (t != null) existingTiles.add(t)
                }

                var writeRow = segmentBottom
                for (tile in existingTiles) {
                    next[writeRow][c] = next[writeRow][c].copy(tile = tile)
                    writeRow--
                }
                while (writeRow >= segmentTop) {
                    val freshFruit = fruits.random(rng)
                    next[writeRow][c] = next[writeRow][c].copy(
                        tile = Tile(allocateTileId(), freshFruit, SpecialType.NONE)
                    )
                    writeRow--
                }

                segmentBottom = segmentTop - 1
            }
        }
        return next
    }

    fun countRemainingIce(grid: Array<Array<Cell>>): Int {
        var count = 0
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val obs = grid[r][c].obstacle
                if (obs == ObstacleType.ICE_1 || obs == ObstacleType.ICE_2) count++
            }
        }
        return count
    }

    fun countRemainingCrates(grid: Array<Array<Cell>>): Int {
        var count = 0
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (grid[r][c].obstacle == ObstacleType.CRATE) count++
            }
        }
        return count
    }
}
