
package com.example.smartvendors.data.repository

import com.example.smartvendors.domain.model.SolicitudCambio
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SolicitudCambioRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun registrarSolicitud(
        uid: String,
        pedidoId: String,
        productId: Int,
        tituloProducto: String,
        cantidad: Int,
        tipo: String,
        motivo: String,
        descripcion: String,
        imagenEvidencia: String = ""
    ): Result<String> {
        return try {
            if (uid.isBlank() || pedidoId.isBlank()) {
                return Result.failure(
                    Exception("Usuario o pedido no válido")
                )
            }

            val solicitud = hashMapOf(
                "uid" to uid,
                "pedidoId" to pedidoId,
                "productId" to productId,
                "tituloProducto" to tituloProducto,
                "cantidad" to cantidad,
                "tipo" to tipo,
                "motivo" to motivo,
                "descripcion" to descripcion,
                "imagenEvidencia" to imagenEvidencia,
                "estado" to "Pendiente",
                "fecha" to System.currentTimeMillis()
            )

            val document = db.collection("users")
                .document(uid)
                .collection("solicitudes_cambios")
                .document()

            document.set(solicitud).await()

            Result.success(document.id)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerSolicitudes(
        uid: String
    ): Result<List<SolicitudCambio>> {
        return try {
            if (uid.isBlank()) {
                return Result.failure(Exception("Usuario no válido"))
            }

            val snapshot = db.collection("users")
                .document(uid)
                .collection("solicitudes_cambios")
                .get()
                .await()

            val solicitudes = snapshot.documents.mapNotNull { document ->
                try {
                    SolicitudCambio(
                        id = document.id,
                        uid = document.getString("uid") ?: uid,
                        pedidoId = document.getString("pedidoId") ?: "",
                        productId = (document.get("productId") as? Number)?.toInt() ?: 0,
                        tituloProducto = document.getString("tituloProducto") ?: "",
                        cantidad = (document.get("cantidad") as? Number)?.toInt() ?: 1,
                        tipo = document.getString("tipo") ?: "",
                        motivo = document.getString("motivo") ?: "",
                        descripcion = document.getString("descripcion") ?: "",
                        imagenEvidencia = document.getString("imagenEvidencia") ?: "",
                        estado = document.getString("estado") ?: "Pendiente",
                        fecha = document.getLong("fecha") ?: 0L
                    )
                } catch (e: Exception) {
                    null
                }
            }.sortedByDescending { it.fecha }

            Result.success(solicitudes)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
