
package com.example.smartvendors.data.remote

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiProductAnalysisService {

    private val model = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel(
        modelName = "gemini-3.5-flash-lite"
    )

    suspend fun analyzeProduct(
        title: String,
        category: String,
        description: String,
        price: Double,
        discount: Double,
        rating: Double,
        stock: Int
    ): Result<String> = withContext(Dispatchers.IO) {

        runCatching {

            val prompt = """
                Eres un experto en ventas de productos de belleza
                y asesor comercial de SmartVendors.

                Analiza el siguiente producto utilizando exclusivamente
                los datos proporcionados.

                PRODUCTO:
                Nombre: $title
                Categoría: $category
                Descripción: $description
                Precio: S/ $price
                Descuento: $discount%
                Valoración: $rating/5
                Stock disponible: $stock

                Genera un análisis en español con estos apartados:

                1. CARACTERÍSTICAS Y BENEFICIOS:
                Explica qué ofrece el producto sin inventar propiedades.

                2. CLIENTE POTENCIAL:
                Describe qué tipo de cliente podría interesarse.
                No afirmes resultados que no estén demostrados.

                3. ARGUMENTOS DE VENTA:
                Proporciona tres argumentos breves y persuasivos.

                4. MENSAJE PARA WHATSAPP:
                Redacta un mensaje comercial breve y atractivo.
                Incluye el precio únicamente si resulta pertinente.

                REGLAS:
                - No inventes características ni beneficios.
                - No prometas resultados médicos o terapéuticos.
                - No inventes disponibilidad.
                - Mantén un lenguaje profesional y comercial.
                - Responde únicamente en español.
            """.trimIndent()

            val response = model.generateContent(prompt)

            response.text
                ?.takeIf { it.isNotBlank() }
                ?: error("Gemini no generó el análisis del producto.")
        }
    }
}
