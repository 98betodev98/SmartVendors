
package com.example.smartvendors.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartvendors.data.repository.ProductRepository

class ProductSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "ProductSyncWorker"
    }

    override suspend fun doWork(): Result {
        Log.i(TAG, "Iniciando sincronización del catálogo...")

        return try {
            val repository = ProductRepository(applicationContext)
            val result = repository.getProducts()

            result.fold(
                onSuccess = { products ->
                    Log.i(
                        TAG,
                        "Sincronización completada. Productos recibidos: ${products.size}"
                    )
                    Result.success()
                },
                onFailure = { error ->
                    Log.e(
                        TAG,
                        "Error al sincronizar: ${error.message}",
                        error
                    )
                    Result.retry()
                }
            )

        } catch (e: Exception) {
            Log.e(TAG, "Error inesperado en Worker", e)
            Result.retry()
        }
    }
}
