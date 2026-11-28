package com.example.engine

import com.example.model.GridConstants
import com.example.model.GridCoord
import com.example.model.GridTileCell
import com.example.model.RoomZoneType
import kotlin.math.abs

/**
 * Result of an A* pathfinding query on the canonical 30x30 dynamic grid.
 */
data class PathResult(
    val waypoints: List<GridCoord>,
    val totalCost: Int,
    val softCollisionsEncountered: Int,
    val nodesExpanded: Int
)

/**
 * Milestone 2 & 14.75 Zero-Allocation Primitive A* Pathfinding Engine:
 * - Respects dynamic unlocked grid bounds (from 5x10 up to 30x30).
 * - Treats multi-tile stations (such as the 2x1 Cooking Station) and non-door structures as solid obstacles.
 * - Milestone 14.75 Door Pathfinding & A* Weight Fix:
 *   1. Any entity categorized as a `DOOR` (or `STRUCTURE` with `isPassable = true` / `cell.isAnyDoorway`)
 *      has a pathfinding movement penalty of **exactly `0`** (`DOOR_MOVEMENT_PENALTY = 0`), treated
 *      identical to a flat, empty floor tile (`BASE_STEP_COST`, with `0` soft-collision surcharge).
 *   2. When navigating to or from the `LOADING_DOCK` zone, evaluates the absolute shortest Manhattan
 *      distance through the nearest `DOOR`, ensuring the AI routes directly through the closest doorway
 *      instead of taking a long route around to a further exit.
 */
class AStarPathfinder {

    companion object {
        const val BASE_STEP_COST = 100
        const val DOOR_MOVEMENT_PENALTY = 0 // Milestone 14.75: Passable Doors have a movement penalty of 0
        const val OCCUPIED_TILE_SURCHARGE = 40 // +40% soft-collision traversal penalty on non-door tiles
        const val OCCUPIED_STEP_COST = BASE_STEP_COST + OCCUPIED_TILE_SURCHARGE // 140
    }

    // Pre-allocated primitive buffers for the 30x30 (900-cell) master space
    private val gScore = IntArray(GridConstants.TOTAL_CELLS)
    private val fScore = IntArray(GridConstants.TOTAL_CELLS)
    private val parentIndex = IntArray(GridConstants.TOTAL_CELLS)
    private val closedStamp = IntArray(GridConstants.TOTAL_CELLS)
    private val openStamp = IntArray(GridConstants.TOTAL_CELLS)
    private val openHeap = IntArray(GridConstants.TOTAL_CELLS)
    private var heapSize = 0
    private var searchGeneration = 1

    private val cardinalDx = intArrayOf(0, 1, 0, -1)
    private val cardinalDy = intArrayOf(-1, 0, 1, 0)

    /**
     * Computes the lowest-cost 4-directional path from [start] to [goal].
     *
     * Milestone 14.75 Heuristic Check for `LOADING_DOCK`:
     * When navigating to the `LOADING_DOCK` zone (or returning from `LOADING_DOCK` to an indoor room),
     * evaluates the absolute shortest Manhattan distance through the nearest passable `DOOR` so the AI
     * never routes to a further exit due to an accidental tile weight penalty.
     */
    @Synchronized
    fun findPath(
        cells: List<GridTileCell>,
        start: GridCoord,
        goal: GridCoord,
        occupiedFlatIndices: Set<Int>
    ): PathResult {
        if (!GridConstants.isInMasterBounds(start.x, start.y) ||
            !GridConstants.isInMasterBounds(goal.x, goal.y)
        ) {
            return PathResult(emptyList(), 0, 0, 0)
        }

        val startCell = cells[start.flatIndex]
        val goalCell = cells[goal.flatIndex]
        if (!goalCell.isUnlocked || goalCell.isObstacleBlocked) {
            return PathResult(emptyList(), 0, 0, 0)
        }

        if (start == goal) {
            return PathResult(listOf(goal), 0, 0, 1)
        }

        // Milestone 14.75 Nearest-Door Evaluation for LOADING_DOCK Navigation:
        // If navigating to the LOADING_DOCK zone (or between indoor and exterior LOADING_DOCK tiles),
        // locate the nearest passable DOOR by absolute shortest Manhattan distance:
        //   manhattan(start, door) + manhattan(door, goal)
        val isLoadingDockNavigation = goalCell.zoneType == RoomZoneType.LOADING_DOCK ||
            startCell.zoneType == RoomZoneType.LOADING_DOCK ||
            startCell.isExteriorTile != goalCell.isExteriorTile
        val nearestDoorCoord: GridCoord? = if (isLoadingDockNavigation) {
            findNearestDoorByManhattanDistance(cells, start, goal)
        } else {
            null
        }

        // If crossing between indoor and LOADING_DOCK and a nearest perimeter doorway exists,
        // route directly via `nearestDoorCoord` when start != nearestDoorCoord && goal != nearestDoorCoord
        // so the AI strictly uses the closest door!
        if (nearestDoorCoord != null &&
            startCell.isExteriorTile != goalCell.isExteriorTile &&
            start != nearestDoorCoord &&
            goal != nearestDoorCoord
        ) {
            val legToDoor = runCoreAStar(
                cells = cells,
                start = start,
                goal = nearestDoorCoord,
                occupiedFlatIndices = occupiedFlatIndices,
                nearestLoadingDockDoor = null
            )
            val legFromDoor = runCoreAStar(
                cells = cells,
                start = nearestDoorCoord,
                goal = goal,
                occupiedFlatIndices = occupiedFlatIndices,
                nearestLoadingDockDoor = null
            )
            if (legToDoor.waypoints.isNotEmpty() && legFromDoor.waypoints.isNotEmpty()) {
                return PathResult(
                    waypoints = legToDoor.waypoints + legFromDoor.waypoints,
                    totalCost = legToDoor.totalCost + legFromDoor.totalCost,
                    softCollisionsEncountered = legToDoor.softCollisionsEncountered + legFromDoor.softCollisionsEncountered,
                    nodesExpanded = legToDoor.nodesExpanded + legFromDoor.nodesExpanded
                )
            }
        }

        return runCoreAStar(
            cells = cells,
            start = start,
            goal = goal,
            occupiedFlatIndices = occupiedFlatIndices,
            nearestLoadingDockDoor = nearestDoorCoord
        )
    }

    /**
     * Milestone 14.75 Helper:
     * Evaluates every unlocked passable `DOOR` (`cell.isAnyDoorway`) and returns the door with the
     * minimum total Manhattan distance `|start.x - door.x| + |start.y - door.y| + |door.x - goal.x| + |door.y - goal.y|`.
     */
    private fun findNearestDoorByManhattanDistance(
        cells: List<GridTileCell>,
        start: GridCoord,
        goal: GridCoord
    ): GridCoord? {
        var bestDoor: GridCoord? = null
        var bestManhattanTotal = Int.MAX_VALUE

        for (i in cells.indices) {
            val c = cells[i]
            if (!c.isUnlocked || c.isObstacleBlocked || !c.isAnyDoorway) continue
            val distToDoor = abs(start.x - c.x) + abs(start.y - c.y)
            val distFromDoorToGoal = abs(c.x - goal.x) + abs(c.y - goal.y)
            val totalManhattan = distToDoor + distFromDoorToGoal
            if (totalManhattan < bestManhattanTotal) {
                bestManhattanTotal = totalManhattan
                bestDoor = GridCoord(c.x, c.y)
            }
        }
        return bestDoor
    }

    private fun runCoreAStar(
        cells: List<GridTileCell>,
        start: GridCoord,
        goal: GridCoord,
        occupiedFlatIndices: Set<Int>,
        nearestLoadingDockDoor: GridCoord?
    ): PathResult {
        searchGeneration++
        if (searchGeneration == Int.MAX_VALUE) {
            closedStamp.fill(0)
            openStamp.fill(0)
            searchGeneration = 1
        }
        val gen = searchGeneration
        heapSize = 0

        val startIdx = start.flatIndex
        val goalIdx = goal.flatIndex
        val goalCell = cells[goalIdx]

        gScore[startIdx] = 0
        fScore[startIdx] = computeHeuristic(
            x = start.x,
            y = start.y,
            cell = cells[startIdx],
            goal = goal,
            goalCell = goalCell,
            nearestDoor = nearestLoadingDockDoor
        )
        parentIndex[startIdx] = -1
        openStamp[startIdx] = gen
        heapPush(startIdx)

        var nodesExpanded = 0

        while (heapSize > 0) {
            val currentIdx = heapPop()
            if (closedStamp[currentIdx] == gen) continue
            closedStamp[currentIdx] = gen
            nodesExpanded++

            if (currentIdx == goalIdx) {
                return reconstructPath(
                    startIdx = startIdx,
                    goalIdx = goalIdx,
                    occupiedFlatIndices = occupiedFlatIndices,
                    nodesExpanded = nodesExpanded
                )
            }

            val cx = currentIdx % GridConstants.MAX_GRID_W
            val cy = currentIdx / GridConstants.MAX_GRID_W
            val currentCell = cells[currentIdx]

            for (dir in 0 until 4) {
                val dx = cardinalDx[dir]
                val dy = cardinalDy[dir]
                val nx = cx + dx
                val ny = cy + dy
                if (!GridConstants.isInMasterBounds(nx, ny)) continue

                val neighborIdx = GridConstants.toFlatIndex(nx, ny)
                if (closedStamp[neighborIdx] == gen) continue

                val neighborCell = cells[neighborIdx]
                // Dynamic grid bounds & obstacle check (Passable DOOR tiles are never obstacle-blocked)
                if (!neighborCell.isUnlocked || neighborCell.isObstacleBlocked) continue

                // Respect building perimeter cutaway walls except at designated doorways or passable DOOR structures
                val blockedByPerimeterWall = when {
                    dx == -1 -> currentCell.hasWestWall && !(currentCell.isWestDoorway || currentCell.isPassableDoor)
                    dx == 1 -> neighborCell.hasWestWall && !(neighborCell.isWestDoorway || neighborCell.isPassableDoor)
                    dy == -1 -> currentCell.hasNorthWall && !(currentCell.isNorthDoorway || currentCell.isPassableDoor)
                    dy == 1 -> neighborCell.hasNorthWall && !(neighborCell.isNorthDoorway || neighborCell.isPassableDoor)
                    else -> false
                }
                if (blockedByPerimeterWall) continue

                // Milestone 14.75 Door Weight Fix:
                // Any entity categorized as a DOOR (or STRUCTURE with isPassable = true / isAnyDoorway)
                // has a pathfinding movement penalty of exactly 0 (treated identical to a flat, empty floor tile)
                // and never incurs a soft-collision surcharge.
                val isDoorStep = neighborCell.isAnyDoorway || currentCell.isAnyDoorway
                val stepCost = if (isDoorStep) {
                    BASE_STEP_COST + DOOR_MOVEMENT_PENALTY
                } else if (neighborIdx in occupiedFlatIndices) {
                    OCCUPIED_STEP_COST + neighborCell.pathfindingMovementPenalty
                } else {
                    BASE_STEP_COST + neighborCell.pathfindingMovementPenalty
                }

                val tentativeG = gScore[currentIdx] + stepCost
                val isAlreadyOpen = openStamp[neighborIdx] == gen

                if (!isAlreadyOpen || tentativeG < gScore[neighborIdx]) {
                    parentIndex[neighborIdx] = currentIdx
                    gScore[neighborIdx] = tentativeG
                    fScore[neighborIdx] = tentativeG + computeHeuristic(
                        x = nx,
                        y = ny,
                        cell = neighborCell,
                        goal = goal,
                        goalCell = goalCell,
                        nearestDoor = nearestLoadingDockDoor
                    )
                    openStamp[neighborIdx] = gen
                    heapPush(neighborIdx)
                }
            }
        }

        return PathResult(emptyList(), 0, 0, nodesExpanded)
    }

    /**
     * Milestone 14.75 Heuristic Check:
     * When navigating to the `LOADING_DOCK` zone (or across the indoor/outdoor boundary) and the node `(x, y)`
     * has not yet crossed the nearest `DOOR`, evaluates the Manhattan distance through [nearestDoor]
     * (`manhattan(current, nearestDoor) + manhattan(nearestDoor, goal)`).
     */
    private fun computeHeuristic(
        x: Int,
        y: Int,
        cell: GridTileCell,
        goal: GridCoord,
        goalCell: GridTileCell,
        nearestDoor: GridCoord?
    ): Int {
        if (nearestDoor != null && cell.isExteriorTile != goalCell.isExteriorTile) {
            val toNearestDoor = abs(x - nearestDoor.x) + abs(y - nearestDoor.y)
            val doorToGoal = abs(nearestDoor.x - goal.x) + abs(nearestDoor.y - goal.y)
            return (toNearestDoor + doorToGoal) * BASE_STEP_COST
        }
        return manhattanHeuristic(x, y, goal.x, goal.y)
    }

    private fun manhattanHeuristic(x1: Int, y1: Int, x2: Int, y2: Int): Int {
        return (abs(x1 - x2) + abs(y1 - y2)) * BASE_STEP_COST
    }

    private fun reconstructPath(
        startIdx: Int,
        goalIdx: Int,
        occupiedFlatIndices: Set<Int>,
        nodesExpanded: Int
    ): PathResult {
        val reversed = ArrayList<GridCoord>()
        var curr = goalIdx
        var softCollisions = 0

        while (curr != -1 && curr != startIdx) {
            if (curr in occupiedFlatIndices) {
                softCollisions++
            }
            reversed.add(GridConstants.toCoord(curr))
            curr = parentIndex[curr]
        }

        reversed.reverse()
        return PathResult(
            waypoints = reversed,
            totalCost = gScore[goalIdx],
            softCollisionsEncountered = softCollisions,
            nodesExpanded = nodesExpanded
        )
    }

    private fun heapPush(cellIdx: Int) {
        var i = heapSize++
        openHeap[i] = cellIdx
        while (i > 0) {
            val parent = (i - 1) shr 1
            if (fScore[openHeap[i]] >= fScore[openHeap[parent]]) break
            val tmp = openHeap[i]
            openHeap[i] = openHeap[parent]
            openHeap[parent] = tmp
            i = parent
        }
    }

    private fun heapPop(): Int {
        val result = openHeap[0]
        heapSize--
        if (heapSize > 0) {
            openHeap[0] = openHeap[heapSize]
            var i = 0
            while (true) {
                val left = (i shl 1) + 1
                val right = left + 1
                var smallest = i
                if (left < heapSize && fScore[openHeap[left]] < fScore[openHeap[smallest]]) {
                    smallest = left
                }
                if (right < heapSize && fScore[openHeap[right]] < fScore[openHeap[smallest]]) {
                    smallest = right
                }
                if (smallest == i) break
                val tmp = openHeap[i]
                openHeap[i] = openHeap[smallest]
                openHeap[smallest] = tmp
                i = smallest
            }
        }
        return result
    }
}
