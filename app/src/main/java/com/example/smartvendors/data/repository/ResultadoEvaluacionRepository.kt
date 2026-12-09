
package com.example.smartvendors.data.repository

import com.example.smartvendors.domain.model.ResultadoEvaluacion
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ResultadoEvaluacionRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val coleccion = firestore.collection("resultados_evaluaciones")

    // Guardar el resultado de una evaluación
    suspend fun guardarResultado(
        resultado: ResultadoEvaluacion
    ): Result<String> {

        return try {
            val usuario = auth.currentUser
                ?: throw Exception("No hay una sesión iniciada.")

            val documento = coleccion.document()

            val nuevoResultado = resultado.copy(
                id = documento.id,
                usuarioId = usuario.uid,
                aprobado = resultado.puntaje >= 12,
                fecha = Timestamp.now()
            )

            documento.set(nuevoResultado).await()

            Result.success(documento.id)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener el historial de evaluaciones del usuario actual
    suspend fun obtenerResultados(): Result<List<ResultadoEvaluacion>> {

        return try {
            val usuario = auth.currentUser
                ?: throw Exception("No hay una sesión iniciada.")

            val snapshot = coleccion
                .whereEqualTo("usuarioId", usuario.uid)
                .get()
                .await()

            val resultados = snapshot.documents.mapNotNull { documento ->
                documento.toObject(ResultadoEvaluacion::class.java)
                    ?.copy(id = documento.id)
            }.sortedByDescending {
                it.fecha?.toDate()?.time ?: 0L
            }

            Result.success(resultados)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
