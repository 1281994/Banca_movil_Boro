package it.ioon.bancamovilboro.all_rewards.model

import org.jetbrains.compose.resources.DrawableResource

data class RewardProduct(
    val id: String,
    val title: String,
    val categorySlug: String,
    val categoryName: String,
    val points: Int,
    val imageUrl: String? = null,
    val imageRes: DrawableResource? = null,
    val isAvailable: Boolean = true,
    val description: String = "",
    val stockUnits: Int = 0,
    val termsAndConditions: List<String> = emptyList(),
)

data class RewardCategory(
    val slug: String,
    val name: String,
    val count: Int = 0,
)
