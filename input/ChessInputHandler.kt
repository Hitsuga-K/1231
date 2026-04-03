package com.chess3d.input

import de.fabmax.kool.InputManager
import de.fabmax.kool.KoolContext
import de.fabmax.kool.math.RayTest
import de.fabmax.kool.scene.Scene
import com.chess3d.logic.Position
import com.chess3d.render.BoardView
import com.chess3d.logic.Board
import de.fabmax.kool.math.Vec3f
import de.fabmax.kool.util.logD

class ChessInputHandler(val board: Board, val boardView: BoardView, val scene: Scene) {
    private var selectedPosition: Position? = null
    private var validMoves: List<Position> = emptyList()

    fun handleInput(ctx: KoolContext) {
        val input = ctx.inputMgr
        
        // Handle Right Click to deselect
        if (input.pointerPrimary.isRightButtonClicked) {
            clearSelection()
        }

        // Handle Left Click
        if (input.pointerPrimary.isLeftButtonClicked) {
            val ray = scene.mainCamera.computePickRay(input.pointerPos.x, input.pointerPos.y, scene.mainRenderPass.viewport)
            val rayTest = RayTest()
            
            // 1. Use actual board plane for intersection (including height)
            val boardPlaneNormal = Vec3f.Y_AXIS
            val boardPlanePoint = Vec3f(0f, 0f, 0f) // The top surface is at Y=0
            
            if (ray.intersectPlane(boardPlanePoint, boardPlaneNormal, rayTest)) {
                // 4. Check hit and distance
                if (rayTest.hit && rayTest.hitDistance > 0f) {
                    val hitPos = ray.at(rayTest.hitDistance, Vec3f())
                    
                    // 9. Check if hit is inside board boundaries
                    if (!boardView.isInsideBoard(hitPos)) {
                        // Clicked outside board - clear selection if not clicking on UI (simplified)
                        clearSelection()
                        return
                    }

                    val boardPos = boardView.getPositionFromWorld(hitPos)
                    if (boardPos != null) {
                        onSquareClicked(boardPos)
                    }
                }
            }
        }
    }

    private fun onSquareClicked(pos: Position) {
        val currentSelected = selectedPosition
        
        if (currentSelected == null) {
            // No piece selected, try to select one
            val piece = board.getPieceAt(pos)
            if (piece != null && piece.color == board.turn) {
                selectedPosition = pos
                validMoves = board.getValidMoves(pos)
                boardView.highlightMoves(selectedPosition, validMoves)
                logD { "Selected piece at $pos" }
            } else if (piece != null) {
                logD { "Cannot select opponent's piece at $pos" }
            } else {
                logD { "Clicked empty square at $pos" }
            }
        } else {
            // Piece already selected, try to move or change selection
            if (pos == currentSelected) {
                clearSelection()
            } else if (validMoves.contains(pos)) {
                // Move piece
                if (board.movePiece(currentSelected, pos)) {
                    // 7. Update view and state
                    boardView.updatePieces()
                    clearSelection()
                    logD { "Moved piece to $pos. Turn: ${board.turn}" }
                    
                    // Here we could trigger animations or sound effects
                }
            } else {
                // Try to select another piece of same color
                val piece = board.getPieceAt(pos)
                if (piece != null && piece.color == board.turn) {
                    selectedPosition = pos
                    validMoves = board.getValidMoves(pos)
                    boardView.highlightMoves(selectedPosition, validMoves)
                    logD { "Changed selection to $pos" }
                } else {
                    // Clicked on invalid square or opponent's piece - clear selection
                    clearSelection()
                }
            }
        }
    }

    private fun clearSelection() {
        selectedPosition = null
        validMoves = emptyList()
        boardView.highlightMoves(null, emptyList())
    }
}
