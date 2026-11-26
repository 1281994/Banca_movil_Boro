package it.ioon.bancamovilboro.all_rewards.data

import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.canasta_basica_de_alimentos
import it.ioon.bancamovilboro.all_rewards.model.RewardCategory
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import kotlinx.serialization.Serializable

@Serializable
data class RecompensasProductosResponse(
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
    val items: List<RecompensaProductoDto> = emptyList(),
)

@Serializable
data class RecompensaProductoDto(
    val id: String,
    val title: String,
    val slug: String = "",
    val description: String = "",
    val category_slug: String = "",
    val category_name: String = "",
    val points: Int = 0,
    val price_cordobas: Double = 0.0,
    val image_url: String? = null,
    val permalink: String? = null,
    val is_available: Boolean = true,
)

@Serializable
data class RecompensasCategoriasResponse(
    val items: List<RecompensaCategoriaDto> = emptyList(),
)

@Serializable
data class RecompensaCategoriaDto(
    val id: Int = 0,
    val name: String = "",
    val slug: String = "",
    val count: Int = 0,
)

fun RecompensaProductoDto.toRewardProduct(): RewardProduct =
    RewardProduct(
        id = id,
        title = title,
        categorySlug = category_slug,
        categoryName = category_name,
        points = points,
        imageUrl = image_url?.takeIf { it.isNotBlank() },
        imageRes = if (image_url.isNullOrBlank()) Res.drawable.canasta_basica_de_alimentos else null,
        isAvailable = is_available,
        description = description,
        stockUnits = if (is_available) 1 else 0,
        termsAndConditions =
            listOf(
                "Válido según disponibilidad en TapTap Shopping",
                "El canje está sujeto a verificación de puntos",
                "Los puntos se descontarán al confirmar el canje",
            ),
    )

fun RecompensaCategoriaDto.toRewardCategory(): RewardCategory =
    RewardCategory(
        slug = slug,
        name = name,
        count = count,
    )
