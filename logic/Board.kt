package com.chess3d.logic

enum class PieceColor {
    WHITE, BLACK;
    fun opposite() = if (this == WHITE) BLACK else WHITE
}

enum class PieceType {
    PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
}

data class Piece(val type: PieceType, val color: PieceColor)

data class Position(val x: Int, val y: Int) {
    fun isValid() = x in 0..7 && y in 0..7
}

class Board {
    private val grid: Array<Array<Piece?>> = Array(8) { arrayOfNulls<Piece>(8) }
    var turn: PieceColor = PieceColor.WHITE
        private set

    init {
        setupBoard()
    }

    private fun setupBoard() {
        // Setup White pieces
        grid[0][0] = Piece(PieceType.ROOK, PieceColor.WHITE)
        grid[7][0] = Piece(PieceType.ROOK, PieceColor.WHITE)
        grid[1][0] = Piece(PieceType.KNIGHT, PieceColor.WHITE)
        grid[6][0] = Piece(PieceType.KNIGHT, PieceColor.WHITE)
        grid[2][0] = Piece(PieceType.BISHOP, PieceColor.WHITE)
        grid[5][0] = Piece(PieceType.BISHOP, PieceColor.WHITE)
        grid[3][0] = Piece(PieceType.QUEEN, PieceColor.WHITE)
        grid[4][0] = Piece(PieceType.KING, PieceColor.WHITE)
        for (i in 0..7) grid[i][1] = Piece(PieceType.PAWN, PieceColor.WHITE)

        // Setup Black pieces
        grid[0][7] = Piece(PieceType.ROOK, PieceColor.BLACK)
        grid[7][7] = Piece(PieceType.ROOK, PieceColor.BLACK)
        grid[1][7] = Piece(PieceType.KNIGHT, PieceColor.BLACK)
        grid[6][7] = Piece(PieceType.KNIGHT, PieceColor.BLACK)
        grid[2][7] = Piece(PieceType.BISHOP, PieceColor.BLACK)
        grid[5][7] = Piece(PieceType.BISHOP, PieceColor.BLACK)
        grid[3][7] = Piece(PieceType.QUEEN, PieceColor.BLACK)
        grid[4][7] = Piece(PieceType.KING, PieceColor.BLACK)
        for (i in 0..7) grid[i][6] = Piece(PieceType.PAWN, PieceColor.BLACK)
    }

    fun getPieceAt(pos: Position): Piece? = if (pos.isValid()) grid[pos.x][pos.y] else null

    fun movePiece(from: Position, to: Position): Boolean {
        val piece = getPieceAt(from) ?: return false
        if (piece.color != turn) return false
        
        // Basic check: destination cannot have own piece
        val targetPiece = getPieceAt(to)
        if (targetPiece?.color == piece.color) return false

        // In a real implementation, you'd check piece-specific movement rules here
        // For simplicity, we just move it if it's within board and not own piece
        grid[to.x][to.y] = piece
        grid[from.x][from.y] = null
        turn = turn.opposite()
        return true
    }

    fun getValidMoves(from: Position): List<Position> {
        val piece = getPieceAt(from) ?: return emptyList()
        val moves = mutableListOf<Position>()
        
        // Very simplified: check all squares (not optimized, but functional for demo)
        for (x in 0..7) {
            for (y in 0..7) {
                val to = Position(x, y)
                if (canMove(from, to)) moves.add(to)
            }
        }
        return moves
    }

    private fun canMove(from: Position, to: Position): Boolean {
        val piece = getPieceAt(from) ?: return false
        if (from == to) return false
        val target = getPieceAt(to)
        if (target?.color == piece.color) return false
        
        // Implement piece-specific movement rules here
        // For now, allow any move that is not to own piece
        return true
    }
}
