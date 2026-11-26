package it.ioon.bancamovilboro.all_rewards.data

import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.canasta_basica_de_alimentos
import bancamovilboro.composeapp.generated.resources.tarjeta_de_regalo_cafe
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct

/** Catálogo local de respaldo cuando el API no está disponible. */
object AllRewardsCatalog {

    fun products(): List<RewardProduct> =
        listOf(
            RewardProduct(
                id = "1",
                title = "Canasta Básica de Alimentos",
                categorySlug = "alimentos-y-bebidas",
                categoryName = "Alimentos",
                points = 1500,
                imageRes = Res.drawable.canasta_basica_de_alimentos,
                isAvailable = true,
                description =
                    "Canasta completa con productos de primera necesidad incluyendo arroz, frijoles, aceite, azúcar, sal y más artículos básicos para tu hogar.",
                stockUnits = 15,
                termsAndConditions =
                    listOf(
                        "Válido por 30 días desde el canje",
                        "No reembolsable",
                        "Sujeto a disponibilidad",
                        "Retiro en puntos autorizados",
                    ),
            ),
            RewardProduct(
                id = "2",
                title = "Tarjeta de Regalo Café",
                categorySlug = "entretenimiento",
                categoryName = "Entretenimiento",
                points = 2500,
                imageRes = Res.drawable.tarjeta_de_regalo_cafe,
                isAvailable = true,
            ),
            RewardProduct(
                id = "3",
                title = "Descuento en Tecnología",
                categorySlug = "tecnologia",
                categoryName = "Tecnología",
                points = 10000,
                imageRes = Res.drawable.tarjeta_de_regalo_cafe,
                isAvailable = true,
            ),
            RewardProduct(
                id = "4",
                title = "Kit de Limpieza Premium",
                categorySlug = "hogar",
                categoryName = "Hogar",
                points = 3500,
                imageRes = Res.drawable.canasta_basica_de_alimentos,
                isAvailable = true,
            ),
            RewardProduct(
                id = "5",
                title = "Cupón Restaurant",
                categorySlug = "gastronomia",
                categoryName = "Gastronomía",
                points = 6000,
                imageRes = Res.drawable.tarjeta_de_regalo_cafe,
                isAvailable = true,
            ),
            RewardProduct(
                id = "6",
                title = "Suscripción Streaming 3 meses",
                categorySlug = "entretenimiento",
                categoryName = "Entretenimiento",
                points = 8000,
                imageRes = Res.drawable.tarjeta_de_regalo_cafe,
                isAvailable = false,
            ),
        )
}
