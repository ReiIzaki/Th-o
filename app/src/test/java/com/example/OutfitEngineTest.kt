package com.example

import com.example.data.FashionCatalog
import com.example.data.OutfitEngine
import com.example.model.BodyType
import com.example.model.StyleCategory
import com.example.model.formatCompactVnd
import com.example.model.formatVnd
import com.example.render3d.MannequinMeshFactory
import com.example.render3d.MeshBuilder
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class OutfitEngineTest {

    @Test
    fun `formatVnd formats Vietnamese currency with dots`() {
        assertEquals("1.500.000đ", formatVnd(1_500_000L))
        assertEquals("350.000đ", formatVnd(350_000L))
        assertEquals("1.5tr", formatCompactVnd(1_500_000L))
        assertEquals("450k", formatCompactVnd(450_000L))
    }

    @Test
    fun `recommendOutfits finds fitting looks for 900k budget`() {
        val results = OutfitEngine.recommendOutfits(
            budgetVnd = 900_000L,
            styleCategory = StyleCategory.ALL,
            bodyFilter = null
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.first().totalPriceVnd <= 900_000L)
    }

    @Test
    fun `all curated looks generate valid 3D meshes with in-bounds indices`() {
        for (look in FashionCatalog.curatedLooks) {
            for (bodyType in BodyType.entries) {
                val mesh = MannequinMeshFactory.buildMannequinScene(bodyType, look.items)
                assertTrue(mesh.vertices.isNotEmpty())
                assertTrue(mesh.indices.isNotEmpty())
                val vertexCount = mesh.vertices.size / MeshBuilder.FLOATS_PER_VERTEX
                assertTrue(vertexCount in 500..30000)
                for (index in mesh.indices) {
                    val idxInt = index.toInt() and 0xFFFF
                    assertTrue("Index $idxInt >= vertexCount $vertexCount", idxInt < vertexCount)
                }
            }
            val maleMesh = MannequinMeshFactory.buildMannequinScene(BodyType.MALE, look.items)
            val femaleMesh = MannequinMeshFactory.buildMannequinScene(BodyType.FEMALE, look.items)
            assertTrue(!maleMesh.vertices.contentEquals(femaleMesh.vertices))
        }
    }
}
