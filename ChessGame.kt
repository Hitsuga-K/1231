package com.chess3d

import de.fabmax.kool.KoolApplication
import de.fabmax.kool.KoolContext
import de.fabmax.kool.scene.Scene
import de.fabmax.kool.scene.orbitCamera
import de.fabmax.kool.scene.lighting
import de.fabmax.kool.util.Color
import de.fabmax.kool.math.Vec3f
import com.chess3d.logic.Board
import com.chess3d.render.BoardView
import com.chess3d.render.PieceModelLoader
import com.chess3d.input.ChessInputHandler
import de.fabmax.kool.KoolSystem

class ChessGame {
    private val board = Board()
    private val modelLoader = PieceModelLoader()
    private lateinit var boardView: BoardView
    private lateinit var inputHandler: ChessInputHandler

    fun run() {
        KoolApplication { ctx ->
            // Load models asynchronously before starting the scene
            ctx.launch {
                modelLoader.loadModels()
                
                ctx.scenes += createScene(ctx)
            }
        }
    }

    private fun createScene(ctx: KoolContext): Scene {
        return scene {
            // Setup camera
            orbitCamera {
                setRotation(45f, -30f)
                setDistance(10f)
            }

            // Setup lighting
            lighting {
                singleLight {
                    setupDirectional(Vec3f(-1f, -1f, -1f))
                    color = Color.WHITE
                }
            }

            // Create board view
            boardView = BoardView(board, modelLoader)
            addNode(boardView)

            // Setup input handler
            inputHandler = ChessInputHandler(board, boardView, this)
            
            // Main game loop
            onUpdate {
                inputHandler.handleInput(ctx)
            }
        }
    }
}

fun main() {
    ChessGame().run()
}
