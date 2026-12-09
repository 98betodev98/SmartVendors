package com.example.smartvendors.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProgresoCapacitacionRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun marcarComoCompletada(
        capacitacionId: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("No hay una consultora autenticada")
                )

            val datos = hashMapOf(
                "capacitacionId" to capacitacionId,
                "completada" to true,
                "fechaCompletado" to System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(uid)
                .collection("progresoCapacitaciones")
                .document(capacitacionId)
                .set(datos)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerCapacitacionesCompletadas(): Result<List<String>> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("No hay una consultora autenticada")
                )

            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("progresoCapacitaciones")
                .whereEqualTo("completada", true)
                .get()
                .await()

            val ids = snapshot.documents.mapNotNull { document ->
                document.getString("capacitacionId")
            }

            Result.success(ids)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}