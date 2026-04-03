package com.chess3d.render

import de.fabmax.kool.scene.Group
import de.fabmax.kool.scene.Model
import de.fabmax.kool.scene.scene
import de.fabmax.kool.scene.colorMesh
import de.fabmax.kool.util.Color
import de.fabmax.kool.math.Vec3f
import com.chess3d.logic.Board
import com.chess3d.logic.Position
import com.chess3d.logic.PieceType
import com.chess3d.logic.PieceColor
import de.fabmax.kool.modules.ksl.KslPbrShader

class BoardView(val board: Board, val modelLoader: PieceModelLoader) : Group() {
    private val pieceModels = mutableMapOf<Position, Model>()
    private val boardGroup = Group()
    private val piecesGroup = Group()
    private val highlightGroup = Group()

    val tileSize = 1.0f
    val boardOffset = -3.5f * tileSize
    val boardHeight = 0.05f

    init {
        addNode(boardGroup)
        addNode(piecesGroup)
        addNode(highlightGroup)
        
        createBoard()
        updatePieces()
    }

    private fun createBoard() {
        boardGroup.apply {
            for (x in 0..7) {
                for (y in 0..7) {
                    val color = if ((x + y) % 2 == 0) Color.WHITE else Color.BLACK
                    colorMesh {
                        generate {
                            cube {
                                size.set(tileSize, boardHeight * 2, tileSize)
                                origin.set(boardOffset + x * tileSize, -boardHeight, boardOffset + y * tileSize)
                                centered()
                            }
                        }
                        shader = KslPbrShader {
                            albedo {
                                uniformColor(color)
                            }
                        }
                    }
                }
            }
        }
    }

    fun updatePieces() {
        piecesGroup.clear()
        pieceModels.clear()
        
        for (x in 0..7) {
            for (y in 0..7) {
                val pos = Position(x, y)
                val piece = board.getPieceAt(pos)
                if (piece != null) {
                    val model = modelLoader.createPieceModel(piece.type, piece.color)
                    model.transform.setIdentity()
                    model.transform.translate(boardOffset + x * tileSize, 0f, boardOffset + y * tileSize)
                    // Scale model appropriately if needed
                    model.transform.scale(0.8f)
                    
                    piecesGroup.addNode(model)
                    pieceModels[pos] = model
                }
            }
        }
    }

    fun highlightMoves(selected: Position?, validMoves: List<Position>) {
        highlightGroup.clear()
        
        // Highlight selected piece
        selected?.let { pos ->
            createHighlight(pos, Color.YELLOW.withAlpha(0.6f))
        }
        
        // Highlight valid moves
        validMoves.forEach { pos ->
            val isCapture = board.getPieceAt(pos) != null
            val highlightColor = if (isCapture) Color.RED.withAlpha(0.4f) else Color.GREEN.withAlpha(0.4f)
            createHighlight(pos, highlightColor)
        }
    }

    private fun createHighlight(pos: Position, color: Color) {
        highlightGroup.colorMesh {
            generate {
                cube {
                    size.set(tileSize * 0.95f, 0.02f, tileSize * 0.95f)
                    origin.set(boardOffset + pos.x * tileSize, 0.01f, boardOffset + pos.y * tileSize)
                    centered()
                }
            }
            shader = KslPbrShader {
                albedo {
                    uniformColor(color)
                }
                // Ensure highlight is visible over the board
                pipeline {
                    depthTest = de.fabmax.kool.pipeline.DepthCompareOp.LESS_EQUAL
                }
            }
        }
    }

    fun isInsideBoard(worldPos: Vec3f): Boolean {
        // Transform world position to local board coordinates if board is transformed
        // For now, board is at origin, so we check boundaries directly
        val halfSize = 4.0f * tileSize
        return worldPos.x >= -halfSize && worldPos.x <= halfSize &&
               worldPos.z >= -halfSize && worldPos.z <= halfSize
    }

    fun getPositionFromWorld(worldPos: Vec3f): Position? {
        val x = Math.round((worldPos.x - boardOffset) / tileSize).toInt()
        val y = Math.round((worldPos.z - boardOffset) / tileSize).toInt()
        val pos = Position(x, y)
        return if (pos.isValid()) pos else null
    }
}
