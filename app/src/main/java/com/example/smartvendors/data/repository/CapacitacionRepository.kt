
package com.example.smartvendors.data.repository
import com.example.smartvendors.domain.model.Capacitacion
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CapacitacionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun obtenerCapacitaciones(): Result<List<Capacitacion>> {
        return try {
            val snapshot = firestore.collection("capacitaciones")
                .whereEqualTo("activa", true)
                .get()
                .await()

            val capacitaciones = snapshot.documents.map { document ->
                Capacitacion(
                    id = document.id,
                    titulo = document.getString("titulo") ?: "",
                    descripcion = document.getString("descripcion") ?: "",
                    imagen = document.getString("imagen") ?: "",
                    contenido = document.getString("contenido") ?: "",
                    duracion = document.getString("duracion") ?: "",
                    categoria = document.getString("categoria") ?: "",
                    activa = document.getBoolean("activa") ?: true
                )
            }

            Result.success(capacitaciones)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
