package it.ioon.bancamovilboro.network

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory

object BoroCoilImageLoader {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        val appContext = context.applicationContext
        return instance
            ?: synchronized(this) {
                instance
                    ?: ImageLoader.Builder(appContext)
                        .components {
                            add(OkHttpNetworkFetcherFactory())
                        }
                        .build()
                        .also { instance = it }
            }
    }
}
