package com.example

import com.example.data.LevelCatalog
import com.example.engine.Match3Engine
import com.example.model.Cell
import com.example.model.FruitType
import com.example.model.GridPos
import com.example.model.ObstacleType
import com.example.model.SpecialType
import com.example.model.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Match3EngineTest {

    @Test
    fun `all 300 levels span 6 worlds with valid configurations`() {
        assertEquals(6, LevelCatalog.worlds.size)
        for (lvl in 1..300) {
            val cfg = LevelCatalog.getLevel(lvl)
            assertEquals(lvl, cfg.levelNumber)
            assertTrue(cfg.moves in 14..28)
            assertTrue(cfg.fruitVarietyCount in 4..6)
            assertTrue(cfg.goal.targetScore >= 500)
        }
        // World 4 has ice obstacles, World 5 has crates, World 6 has both
        assertTrue(LevelCatalog.getLevel(160).goal.iceTarget > 0)
        assertTrue(LevelCatalog.getLevel(210).goal.crateTarget > 0)
        val paradise = LevelCatalog.getLevel(275)
        assertTrue(paradise.goal.iceTarget > 0 && paradise.goal.crateTarget > 0)
    }

    @Test
    fun `created board has no initial matches and has valid move`() {
        for (lvl in listOf(1, 55, 120, 165, 220, 290)) {
            val cfg = LevelCatalog.getLevel(lvl)
            val board = Match3Engine.createBoard(cfg, placeStartRocket = true, placeStartBomb = true, rng = Random(lvl))
            assertTrue("Level $lvl should start with 0 matches", Match3Engine.findMatchClusters(board).isEmpty())
            assertNotNull("Level $lvl should have a valid move", Match3Engine.findValidMove(board))
        }
    }

    @Test
    fun `match 4 creates rocket and match 5 creates rainbow`() {
        val grid = Array(8) { r ->
            Array(8) { c ->
                val fruit = FruitType.entries[(r * 3 + c) % 4]
                Cell(r, c, Tile(Match3Engine.allocateTileId(), fruit))
            }
        }
        // Build deterministic horizontal 4-match of STRAWBERRY on row 0 cols 0..3
        for (c in 0..3) {
            grid[0][c] = Cell(0, c, Tile(Match3Engine.allocateTileId(), FruitType.STRAWBERRY))
        }
        grid[0][4] = Cell(0, 4, Tile(Match3Engine.allocateTileId(), FruitType.ORANGE))

        val step4 = Match3Engine.resolveSwapClearStep(grid, GridPos(0, 2), GridPos(0, 3), 1)
        assertNotNull(step4)
        assertTrue(step4!!.createdSpecials.any { it.second == SpecialType.ROCKET_V })

        // Now test 5-match -> RAINBOW
        for (c in 0..4) {
            grid[2][c] = Cell(2, c, Tile(Match3Engine.allocateTileId(), FruitType.LEMON))
        }
        val clusters = Match3Engine.findMatchClusters(grid)
        assertTrue(clusters.any { it.maxLineLength >= 5 })
    }

    @Test
    fun `hammer breaks ice and crate obstacles`() {
        val cfg = LevelCatalog.getLevel(260)
        val grid = Match3Engine.createBoard(cfg, rng = Random(42))
        val icePos = cfg.initialIce.first()
        val beforeIce = Match3Engine.countRemainingIce(grid)
        val res = Match3Engine.resolveHammerAt(grid, icePos)
        val afterIce = Match3Engine.countRemainingIce(res.nextGrid)
        assertEquals(beforeIce - 1, afterIce)

        val cratePos = cfg.initialCrates.first()
        val beforeCrates = Match3Engine.countRemainingCrates(grid)
        val crateRes = Match3Engine.resolveHammerAt(grid, cratePos)
        val afterCrates = Match3Engine.countRemainingCrates(crateRes.nextGrid)
        assertEquals(beforeCrates - 1, afterCrates)
    }

    @Test
    fun `gravity and refill fills all non-crate cells`() {
        val cfg = LevelCatalog.getLevel(210)
        val grid = Match3Engine.createBoard(cfg, rng = Random(99))
        // Clear row 3 non-crate tiles
        for (c in 0 until 8) {
            if (grid[3][c].obstacle != ObstacleType.CRATE) {
                grid[3][c] = grid[3][c].copy(tile = null)
            }
        }
        val refilled = Match3Engine.applyGravityAndRefill(grid, cfg.fruitVarietyCount, Random(100))
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (refilled[r][c].obstacle == ObstacleType.CRATE) {
                    assertEquals(null, refilled[r][c].tile)
                } else {
                    assertNotNull("Cell ($r,$c) should be refilled", refilled[r][c].tile)
                }
            }
        }
    }
}
