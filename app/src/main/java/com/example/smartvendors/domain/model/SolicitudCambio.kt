
package com.example.smartvendors.domain.model

data class SolicitudCambio(
    val id: String = "",
    val uid: String = "",
    val pedidoId: String = "",
    val productId: Int = 0,
    val tituloProducto: String = "",
    val cantidad: Int = 1,
    val tipo: String = "",
    val motivo: String = "",
    val descripcion: String = "",
    val imagenEvidencia: String = "",
    val estado: String = "Pendiente",
    val fecha: Long = 0L
)
