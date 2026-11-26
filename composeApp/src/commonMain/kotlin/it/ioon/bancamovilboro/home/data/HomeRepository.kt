package it.ioon.bancamovilboro.home.data

import it.ioon.bancamovilboro.home.model.HomeData

class HomeRepository(
    private val apiService: HomeApiService = HomeApiService()
) {

    /**
     * Carga todos los datos necesarios para la pantalla Home.
     * @return [Result.success] con [HomeData] o [Result.failure] con la excepción
     */
    suspend fun loadHomeData(userId: String): Result<HomeData> {
        return try {
            val data = apiService.getHomeData(userId)
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
