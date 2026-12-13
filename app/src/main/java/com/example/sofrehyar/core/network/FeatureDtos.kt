package com.example.sofrehyar.core.network

import com.google.gson.annotations.SerializedName

// OCR response: POST /pantry/{item_id}/scan-expiry
data class ExpiryScanResponseDto(
    @SerializedName("item_id") val itemId: Long,
    @SerializedName("ingredient_name") val ingredientName: String,
    @SerializedName("recognized_text") val recognizedText: String,
    @SerializedName("date_candidates") val dateCandidates: List<String> = emptyList(),
    @SerializedName("expiry_date") val expiryDate: String? = null,
    @SerializedName("message") val message: String? = null
)

data class ShoppingItemCreateDto(
    @SerializedName("name") val name: String,
    @SerializedName("quantity") val quantity: Double? = null,
    @SerializedName("unit") val unit: String? = null
)

data class ShoppingItemUpdateDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("quantity") val quantity: Double? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("is_checked") val isChecked: Boolean? = null
)

data class ShoppingItemDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("quantity") val quantity: Double? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("is_checked") val isChecked: Boolean,
    @SerializedName("source_recipe_id") val sourceRecipeId: Long? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class ShoppingFromRecipeRequestDto(
    @SerializedName("recipe_id") val recipeId: Long
)

data class ShoppingFromRecipeResponseDto(
    @SerializedName("added") val added: List<ShoppingItemDto>,
    @SerializedName("skipped") val skipped: List<String>
)

data class DeleteCheckedResponseDto(
    @SerializedName("deleted") val deleted: Int
)

data class NotificationDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("notification_type") val notificationType: String,
    @SerializedName("item_ids") val itemIds: List<Long> = emptyList(),
    @SerializedName("reference_date") val referenceDate: String,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String
)

data class NotificationListResponseDto(
    @SerializedName("unread_count") val unreadCount: Int,
    @SerializedName("items") val items: List<NotificationDto>
)

data class NotificationReadAllResponseDto(
    @SerializedName("updated") val updated: Int
)
