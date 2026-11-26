package it.ioon.bancamovilboro.all_rewards.data

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import it.ioon.bancamovilboro.all_rewards.model.RewardCategory
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.network.createBoroHttpClient
import it.ioon.bancamovilboro.network.devApiBasesToTry

class AllRewardsApiService {

    suspend fun getRewards(): List<RewardProduct> {
        val client = createBoroHttpClient()
        try {
            val allProducts = mutableListOf<RewardProduct>()
            var offset = 0
            val pageSize = 200

            while (true) {
                val response =
                    requestProductosPage(
                        client = client,
                        offset = offset,
                        limit = pageSize,
                    ) ?: throw Exception("No se pudo conectar al catálogo de recompensas")

                if (!response.status.isSuccess()) {
                    throw Exception("Error al cargar productos (${response.status.value})")
                }

                val body: RecompensasProductosResponse = response.body()
                allProducts.addAll(body.items.map { it.toRewardProduct() })

                if (body.items.isEmpty() || offset + body.limit >= body.total) {
                    break
                }

                offset += body.limit
            }

            if (allProducts.isEmpty()) {
                throw Exception("El catálogo de recompensas está vacío")
            }

            return allProducts
        } finally {
            client.close()
        }
    }

    suspend fun getCategories(): List<RewardCategory> {
        val client = createBoroHttpClient()
        try {
            val response =
                requestCategorias(client)
                    ?: throw Exception("No se pudo conectar al catálogo de recompensas")

            if (!response.status.isSuccess()) {
                return emptyList()
            }

            val body: RecompensasCategoriasResponse = response.body()
            return body.items.map { it.toRewardCategory() }
        } catch (_: Exception) {
            return emptyList()
        } finally {
            client.close()
        }
    }

    private suspend fun requestProductosPage(
        client: io.ktor.client.HttpClient,
        offset: Int,
        limit: Int,
    ): HttpResponse? {
        var lastError: Throwable? = null

        for (base in devApiBasesToTry()) {
            try {
                val response =
                    client.get("$base/api/recompensas/productos") {
                        url {
                            parameters.append("offset", offset.toString())
                            parameters.append("limit", limit.toString())
                        }
                    }
                if (response.status.value in 300..399) {
                    lastError = Exception("Redirect ${response.status.value}")
                    continue
                }
                return response
            } catch (t: Throwable) {
                lastError = t
            }
        }

        if (lastError != null) {
            throw lastError
        }

        return null
    }

    private suspend fun requestCategorias(client: io.ktor.client.HttpClient): HttpResponse? {
        var lastError: Throwable? = null

        for (base in devApiBasesToTry()) {
            try {
                val response = client.get("$base/api/recompensas/categorias")
                if (response.status.value in 300..399) {
                    lastError = Exception("Redirect ${response.status.value}")
                    continue
                }
                return response
            } catch (t: Throwable) {
                lastError = t
            }
        }

        if (lastError != null) {
            throw lastError
        }

        return null
    }
}
