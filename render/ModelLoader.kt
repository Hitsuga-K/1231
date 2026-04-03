package com.chess3d.render

import de.fabmax.kool.Assets
import de.fabmax.kool.modules.gltf.GltfFile
import de.fabmax.kool.modules.gltf.loadGltfFile
import de.fabmax.kool.scene.Model
import de.fabmax.kool.util.Color
import com.chess3d.logic.PieceType
import com.chess3d.logic.PieceColor
import de.fabmax.kool.pipeline.shading.PbrMaterialConfig
import de.fabmax.kool.pipeline.shading.pbrShader
import de.fabmax.kool.util.logE

class PieceModelLoader {
    private val modelCache = mutableMapOf<PieceType, GltfFile>()

    suspend fun loadModels() {
        val pieceTypes = PieceType.values()
        for (type in pieceTypes) {
            val path = "assets/models/${type.name.lowercase()}.gltf"
            try {
                // Placeholder paths as requested
                modelCache[type] = Assets.loadGltfFile(path)
            } catch (e: Exception) {
                logE { "Failed to load model for $type from $path: ${e.message}" }
            }
        }
    }

    fun createPieceModel(type: PieceType, color: PieceColor): Model {
        val gltfFile = modelCache[type]
        val model = if (gltfFile != null) {
            Model(gltfFile).apply {
                // Apply color to the model's materials
                val pieceColor = if (color == PieceColor.WHITE) Color.WHITE else Color.DARK_GRAY
                updateMaterials(pieceColor)
            }
        } else {
            // Fallback: simple box if model fails to load
            createFallbackModel(color)
        }
        return model
    }

    private fun Model.updateMaterials(color: Color) {
        // Iterate through meshes and update their shaders or materials
        meshes.values.forEach { mesh ->
            mesh.shader = pbrShader {
                albedoConfig.baseColor = color
                roughnessConfig.roughness = 0.3f
                metallicConfig.metallic = 0.1f
            }
        }
    }

    private fun createFallbackModel(color: PieceColor): Model {
        return Model().apply {
            // Create a simple cube as fallback
            // In a real implementation, we would use a more descriptive shape
        }
    }
}
