package com.example.sofrehyar

import com.example.sofrehyar.core.network.IngredientDto
import com.example.sofrehyar.core.network.PantryPatchRequestDto
import com.example.sofrehyar.core.network.PantryRequestDto
import com.example.sofrehyar.core.network.PantryResponseItemDto
import com.example.sofrehyar.ui.pantry.ExpiryStatus
import com.example.sofrehyar.ui.pantry.expiryStatusFor
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PantryContractTest {

    private val gson = GsonBuilder().serializeNulls().create()

    @Test
    fun testPantryRequestDtoSerialization() {
        val request = PantryRequestDto(
            ingredientId = 6,
            quantity = 2.0,
            unit = "عدد",
            expiryDate = "2026-11-10"
        )
        val json = gson.toJson(request)
        assertTrue(json.contains("\"ingredient_id\":6"))
        assertTrue(json.contains("\"quantity\":2.0"))
        assertTrue(json.contains("\"unit\":\"عدد\""))
        assertTrue(json.contains("\"expiry_date\":\"2026-11-10\""))
    }

    @Test
    fun testPantryPatchRequestDtoSerializationOmitsNulls() {
        val patch = PantryPatchRequestDto(
            quantity = 3.0,
            unit = "عدد",
            expiryDate = "2026-11-12"
        )
        val json = gson.toJson(patch)
        assertTrue(json.contains("\"quantity\":3.0"))
        assertTrue(json.contains("\"unit\":\"عدد\""))
        assertTrue(json.contains("\"expiry_date\":\"2026-11-12\""))

        val partialPatch = PantryPatchRequestDto(quantity = 5.0)
        val partialJson = gson.toJson(partialPatch)
        assertTrue(partialJson.contains("\"quantity\":5.0"))
        assertFalse(partialJson.contains("\"unit\""))
        assertFalse(partialJson.contains("\"expiry_date\""))
    }

    @Test
    fun testPantryPatchRequestDtoExplicitNullExpiryDate() {
        val patch = PantryPatchRequestDto(
            quantity = 2.0,
            unit = "عدد",
            expiryDate = null,
            includeNullExpiryDate = true
        )
        val json = gson.toJson(patch)
        assertTrue(json.contains("\"quantity\":2.0"))
        assertTrue(json.contains("\"unit\":\"عدد\""))
        assertTrue(json.contains("\"expiry_date\":null"))
    }

    @Test
    fun testPantryResponseItemDtoDeserialization() {
        val serverJson = """
            {
              "id": 1,
              "ingredient_id": 6,
              "quantity": 2.0,
              "unit": "عدد",
              "expiry_date": "2026-11-10",
              "created_at": "2026-11-04T10:00:00",
              "ingredient": {
                "id": 6,
                "name": "گوجه فرنگی",
                "category": "سبزیجات",
                "default_unit": "عدد"
              }
            }
        """.trimIndent()

        val item = gson.fromJson(serverJson, PantryResponseItemDto::class.java)
        assertEquals(1L, item.id)
        assertEquals(6, item.ingredientId)
        assertEquals(2.0, item.quantity, 0.001)
        assertEquals("عدد", item.unit)
        assertEquals("2026-11-10", item.expiryDate)
        assertEquals("گوجه فرنگی", item.ingredient?.name)
        assertEquals("سبزیجات", item.ingredient?.category)
        assertEquals("عدد", item.ingredient?.defaultUnit)
    }

    @Test
    fun testIngredientSearchDeserialization() {
        val searchJson = """
            [
              {
                "id": 1,
                "name": "گوجه فرنگی",
                "category": "سبزیجات",
                "default_unit": "عدد"
              }
            ]
        """.trimIndent()

        val list = gson.fromJson(searchJson, Array<IngredientDto>::class.java)
        assertEquals(1, list.size)
        assertEquals(1, list[0].id)
        assertEquals("گوجه فرنگی", list[0].name)
        assertEquals("سبزیجات", list[0].category)
        assertEquals("عدد", list[0].defaultUnit)
    }

    @Test
    fun testExpiryStatusThresholds() {
        assertEquals(ExpiryStatus.None, expiryStatusFor(null))
        assertEquals(ExpiryStatus.Expired, expiryStatusFor(-3))
        assertEquals(ExpiryStatus.Urgent, expiryStatusFor(0))
        assertEquals(ExpiryStatus.Urgent, expiryStatusFor(6))
        assertEquals(ExpiryStatus.Warning, expiryStatusFor(7))
        assertEquals(ExpiryStatus.Warning, expiryStatusFor(14))
        assertEquals(ExpiryStatus.Safe, expiryStatusFor(15))
        assertEquals(ExpiryStatus.Safe, expiryStatusFor(60))
    }
}
