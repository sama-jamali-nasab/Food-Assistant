package com.example.sofrehyar.core.network

import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

data class PantryRequestDto(
    @SerializedName("ingredient_id") val ingredientId: Int,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit") val unit: String,
    @SerializedName("expiry_date") val expiryDate: String?
)

@JsonAdapter(PantryPatchRequestSerializer::class)
data class PantryPatchRequestDto(
    @SerializedName("quantity") val quantity: Double? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("expiry_date") val expiryDate: String? = null,
    @Transient val includeNullExpiryDate: Boolean = false
)

class PantryPatchRequestSerializer : JsonSerializer<PantryPatchRequestDto> {
    override fun serialize(
        src: PantryPatchRequestDto,
        typeOfSrc: Type,
        context: JsonSerializationContext
    ): JsonElement {
        val obj = JsonObject()
        src.quantity?.let { obj.addProperty("quantity", it) }
        src.unit?.let { obj.addProperty("unit", it) }
        when {
            src.expiryDate != null -> obj.addProperty("expiry_date", src.expiryDate)
            src.includeNullExpiryDate -> obj.add("expiry_date", JsonNull.INSTANCE)
        }
        return obj
    }
}

data class IngredientDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String? = null,
    @SerializedName("default_unit") val defaultUnit: String? = null
)

data class PantryResponseItemDto(
    @SerializedName("id") val id: Long,
    @SerializedName("ingredient_id") val ingredientId: Int?,
    @SerializedName("ingredient") val ingredient: IngredientDto?,
    @SerializedName("name") val name: String?,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit") val unit: String,
    @SerializedName("expiry_date") val expiryDate: String?,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("days_left") val daysLeft: Int? = null
)
