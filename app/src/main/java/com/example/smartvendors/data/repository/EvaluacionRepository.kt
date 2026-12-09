
package com.example.smartvendors.data.repository

import com.example.smartvendors.domain.model.Capacitacion
import com.example.smartvendors.domain.model.Evaluacion
import com.example.smartvendors.domain.model.PreguntaEvaluacion

class EvaluacionRepository {

    fun obtenerEvaluaciones(
        capacitaciones: List<Capacitacion>
    ): List<Evaluacion> {

        val evaluacionesBase = listOf(

            // 1. CONOCIMIENTO DE PRODUCTOS COSMETICOS
            Evaluacion(
                titulo = "Conocimiento de productos cosméticos",
                preguntas = listOf(
                    pregunta(
                        "p1",
                        "¿Por qué es importante conocer las características de un producto cosmético?",
                        listOf(
                            "Para recomendarlo correctamente",
                            "Para aumentar su precio",
                            "Para evitar explicar sus beneficios",
                            "Para venderlo sin conocerlo"
                        ),
                        0,
                        "Conocer el producto permite brindar recomendaciones adecuadas."
                    ),
                    pregunta(
                        "p2",
                        "¿Qué información debemos revisar antes de recomendar un cosmético?",
                        listOf(
                            "Únicamente su precio",
                            "Sus ingredientes, beneficios e indicaciones",
                            "Solamente su presentación",
                            "El color de su envase"
                        ),
                        1,
                        "Los ingredientes, beneficios e indicaciones permiten recomendar responsablemente."
                    ),
                    pregunta(
                        "p3",
                        "¿Qué significa que un producto sea hipoalergénico?",
                        listOf(
                            "Que funciona para todas las enfermedades",
                            "Que no necesita pruebas",
                            "Que está formulado para reducir el riesgo de reacciones alérgicas",
                            "Que no contiene ingredientes"
                        ),
                        2,
                        "Los productos hipoalergénicos buscan reducir el riesgo de reacciones alérgicas."
                    ),
                    pregunta(
                        "p4",
                        "¿Qué debemos hacer si un cliente presenta dudas sobre un ingrediente?",
                        listOf(
                            "Inventar una respuesta",
                            "Ignorar la consulta",
                            "Asegurar que no produce ningún efecto",
                            "Consultar la información oficial del producto"
                        ),
                        3,
                        "La información oficial permite responder con responsabilidad."
                    ),
                    pregunta(
                        "p5",
                        "¿Por qué es importante respetar las indicaciones de uso de un cosmético?",
                        listOf(
                            "Para evitar un uso inadecuado del producto",
                            "Para consumirlo más rápido",
                            "Para modificar sus ingredientes",
                            "Para eliminar su fecha de vencimiento"
                        ),
                        0,
                        "Las indicaciones ayudan a utilizar el producto correctamente."
                    )
                )
            ),

            // 2. TECNICAS DE VENTA DE PRODUCTOS DE BELLEZA
            Evaluacion(
                titulo = "Técnicas de venta de productos de belleza",
                preguntas = listOf(
                    pregunta(
                        "p1",
                        "¿Cuál es el primer paso para realizar una venta efectiva?",
                        listOf(
                            "Ofrecer descuentos inmediatamente",
                            "Identificar las necesidades del cliente",
                            "Mostrar todos los productos",
                            "Solicitar el pago"
                        ),
                        1,
                        "Identificar las necesidades permite ofrecer productos adecuados."
                    ),
                    pregunta(
                        "p2",
                        "¿Qué permite conocer las características de un producto?",
                        listOf(
                            "Evitar hablar con el cliente",
                            "Reducir el catálogo",
                            "Explicar correctamente sus beneficios",
                            "Aumentar el precio"
                        ),
                        2,
                        "Conocer el producto permite comunicar sus beneficios."
                    ),
                    pregunta(
                        "p3",
                        "¿Qué se debe hacer ante una objeción del cliente?",
                        listOf(
                            "Escuchar y responder con argumentos",
                            "Ignorar al cliente",
                            "Finalizar la conversación",
                            "Insistir sin escuchar"
                        ),
                        0,
                        "Escuchar permite comprender y resolver las dudas."
                    ),
                    pregunta(
                        "p4",
                        "¿Qué ayuda a generar confianza durante una venta?",
                        listOf(
                            "Prometer resultados imposibles",
                            "Presionar al comprador",
                            "Ocultar información",
                            "Brindar información clara y honesta"
                        ),
                        3,
                        "La transparencia fortalece la confianza del cliente."
                    ),
                    pregunta(
                        "p5",
                        "¿Qué acción favorece una futura compra?",
                        listOf(
                            "No volver a contactar al cliente",
                            "Realizar seguimiento y brindar atención",
                            "Evitar resolver reclamos",
                            "Enviar mensajes constantemente"
                        ),
                        1,
                        "El seguimiento ayuda a fidelizar al cliente."
                    )
                )
            ),

            // 3. VENTAS POR REDES SOCIALES
            Evaluacion(
                titulo = "Ventas por redes sociales",
                preguntas = listOf(
                    pregunta(
                        "p1",
                        "¿Cuál es una ventaja de utilizar redes sociales para vender?",
                        listOf(
                            "Impedir la comunicación con clientes",
                            "Eliminar la necesidad de mostrar productos",
                            "Llegar a más personas y promocionar productos",
                            "Evitar recibir consultas"
                        ),
                        2,
                        "Las redes sociales permiten ampliar el alcance comercial."
                    ),
                    pregunta(
                        "p2",
                        "¿Qué característica debe tener una publicación comercial?",
                        listOf(
                            "Imágenes claras y descripción atractiva",
                            "Información incompleta",
                            "Precios incorrectos",
                            "Fotografías de baja calidad"
                        ),
                        0,
                        "Una publicación clara ayuda a captar la atención."
                    ),
                    pregunta(
                        "p3",
                        "¿Cómo debemos responder los mensajes de potenciales clientes?",
                        listOf(
                            "Cuando tengamos tiempo, sin importar la demora",
                            "Con respuestas claras y oportunas",
                            "Ignorando las preguntas",
                            "Enviando mensajes sin relación"
                        ),
                        1,
                        "La atención oportuna mejora la experiencia del cliente."
                    ),
                    pregunta(
                        "p4",
                        "¿Qué contenido puede generar mayor interés en los productos?",
                        listOf(
                            "Publicaciones sin información",
                            "Mensajes repetidos",
                            "Imágenes que no corresponden al producto",
                            "Demostraciones y beneficios del producto"
                        ),
                        3,
                        "Las demostraciones permiten mostrar características y beneficios."
                    ),
                    pregunta(
                        "p5",
                        "¿Qué debemos hacer para proteger la confianza de los clientes en redes sociales?",
                        listOf(
                            "Compartir sus datos públicamente",
                            "Publicar información falsa",
                            "Proteger sus datos y brindar información verídica",
                            "Prometer entregas que no podemos cumplir"
                        ),
                        2,
                        "La privacidad y la honestidad son fundamentales."
                    )
                )
            ),

            // 4. TECNICAS DE CIERRE DE VENTAS
            Evaluacion(
                titulo = "Técnicas de cierre de ventas",
                preguntas = listOf(
                    pregunta(
                        "p1",
                        "¿Qué indica que un cliente podría estar listo para comprar?",
                        listOf(
                            "Que pregunta por las formas de pago",
                            "Que evita toda conversación",
                            "Que rechaza el producto",
                            "Que no muestra interés"
                        ),
                        0,
                        "Consultar las formas de pago puede indicar intención de compra."
                    ),
                    pregunta(
                        "p2",
                        "¿Qué es una técnica de cierre de ventas?",
                        listOf(
                            "Una estrategia para evitar vender",
                            "Una acción que facilita concretar la compra",
                            "Una forma de ocultar información",
                            "Una estrategia para aumentar artificialmente el precio"
                        ),
                        1,
                        "Las técnicas de cierre ayudan a concretar una venta."
                    ),
                    pregunta(
                        "p3",
                        "¿Cómo debemos actuar cuando el cliente tiene una última duda?",
                        listOf(
                            "Presionarlo para comprar",
                            "Cambiar de tema",
                            "Resolver su duda con información clara",
                            "Finalizar la conversación"
                        ),
                        2,
                        "Resolver las dudas permite que el cliente tome una decisión informada."
                    ),
                    pregunta(
                        "p4",
                        "¿Qué caracteriza un cierre de venta efectivo?",
                        listOf(
                            "Obligar al cliente a comprar",
                            "Ocultar las condiciones de venta",
                            "Ignorar las necesidades del cliente",
                            "Facilitar la decisión respetando su voluntad"
                        ),
                        3,
                        "Un buen cierre respeta la decisión del comprador."
                    ),
                    pregunta(
                        "p5",
                        "¿Qué se debe hacer después de concretar una venta?",
                        listOf(
                            "Confirmar el pedido y las condiciones de entrega",
                            "Ignorar al comprador",
                            "Eliminar el registro de la venta",
                            "Evitar brindar comprobantes"
                        ),
                        0,
                        "Confirmar el pedido evita confusiones y mejora el servicio."
                    )
                )
            ),

            // 5. ATENCION AL CLIENTE Y FIDELIZACION
            Evaluacion(
                titulo = "Atención al cliente y fidelización",
                preguntas = listOf(
                    pregunta(
                        "p1",
                        "¿Qué significa brindar una buena atención al cliente?",
                        listOf(
                            "Vender sin escuchar",
                            "Atender únicamente a clientes frecuentes",
                            "Comprender sus necesidades y ofrecer soluciones",
                            "Evitar responder consultas"
                        ),
                        2,
                        "Una buena atención busca comprender y resolver las necesidades."
                    ),
                    pregunta(
                        "p2",
                        "¿Qué es la fidelización de clientes?",
                        listOf(
                            "Lograr que los clientes vuelvan a comprar",
                            "Conseguir una única compra",
                            "Evitar el contacto posterior",
                            "Aumentar los precios constantemente"
                        ),
                        0,
                        "La fidelización busca mantener relaciones duraderas con los clientes."
                    ),
                    pregunta(
                        "p3",
                        "¿Cómo debemos actuar ante un reclamo?",
                        listOf(
                            "Discutir con el cliente",
                            "Escuchar, comprender y buscar una solución",
                            "Ignorar el problema",
                            "Culpar al comprador"
                        ),
                        1,
                        "Escuchar y resolver los reclamos mejora la experiencia."
                    ),
                    pregunta(
                        "p4",
                        "¿Qué demuestra la escucha activa?",
                        listOf(
                            "Interrumpir constantemente",
                            "Responder sin prestar atención",
                            "Cambiar de tema",
                            "Prestar atención y comprender lo que comunica el cliente"
                        ),
                        3,
                        "La escucha activa permite comprender las necesidades del cliente."
                    ),
                    pregunta(
                        "p5",
                        "¿Qué acción contribuye a mantener una buena relación con el cliente?",
                        listOf(
                            "Contactarlo únicamente para cobrar",
                            "Ignorar sus consultas",
                            "Realizar seguimiento y ofrecer atención personalizada",
                            "Enviar publicidad sin su consentimiento"
                        ),
                        2,
                        "El seguimiento personalizado fortalece la relación comercial."
                    )
                )
            )
        )

        // Asociar cada evaluación con el ID real de Firestore.
        return evaluacionesBase.mapNotNull { evaluacion ->
            val capacitacion = capacitaciones.find {
                it.titulo.trim().equals(
                    evaluacion.titulo.trim(),
                    ignoreCase = true
                )
            }

            capacitacion?.let {
                evaluacion.copy(
                    id = "eval_${it.id}",
                    capacitacionId = it.id
                )
            }
        }
    }

    private fun pregunta(
        id: String,
        enunciado: String,
        opciones: List<String>,
        respuestaCorrecta: Int,
        explicacion: String
    ): PreguntaEvaluacion {
        return PreguntaEvaluacion(
            id = id,
            enunciado = enunciado,
            opciones = opciones,
            respuestaCorrecta = respuestaCorrecta,
            explicacion = explicacion
        )
    }
}
