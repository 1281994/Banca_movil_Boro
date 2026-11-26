package it.ioon.bancamovilboro.support.data

import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.autenticacion
import bancamovilboro.composeapp.generated.resources.chat
import bancamovilboro.composeapp.generated.resources.configuracion
import bancamovilboro.composeapp.generated.resources.correo
import bancamovilboro.composeapp.generated.resources.cuenta_seguridad
import bancamovilboro.composeapp.generated.resources.gift
import bancamovilboro.composeapp.generated.resources.home
import bancamovilboro.composeapp.generated.resources.notificaciones
import bancamovilboro.composeapp.generated.resources.pagos
import bancamovilboro.composeapp.generated.resources.prestamos
import bancamovilboro.composeapp.generated.resources.puntos
import bancamovilboro.composeapp.generated.resources.telefono_blue
import it.ioon.bancamovilboro.support.model.*

object SupportRepository {

    val contactOptions =
        listOf(
            ContactOption(
                title = "WhatsApp",
                subtitle = " ${SupportContacts.PHONE_DISPLAY}",
                buttonText = "Iniciar Chat",
                icon = Res.drawable.chat,
                type = SupportContactType.WHATSAPP,
                contactValue = SupportContacts.WHATSAPP_PHONE_DIGITS,
            ),
            ContactOption(
                title = "Llamada Telefónica",
                subtitle = SupportContacts.PHONE_DISPLAY,
                buttonText = "Llamar",
                icon = Res.drawable.telefono_blue,
                type = SupportContactType.PHONE,
                contactValue = SupportContacts.PHONE_E164,
            ),
            ContactOption(
                title = "Correo Electrónico",
                subtitle = SupportContacts.EMAIL,
                buttonText = "Enviar Email",
                icon = Res.drawable.correo,
                type = SupportContactType.EMAIL,
                contactValue = SupportContacts.EMAIL,
            ),
        )

    val schedule =
        SupportSchedule(
            weekdayRange = "Lunes - Viernes",
            weekdayHours = "8:00 AM - 6:00 PM",
            saturdayRange = "Sábados",
            saturdayHours = "9:00 AM - 1:00 PM",
            sundayRange = "Domingos",
            sundayStatus = "Cerrado",
        )

    val faqCategories =
        listOf(
            FAQCategory("loans", "Préstamos", 4, Res.drawable.prestamos),
            FAQCategory("loyalty", "Puntos de Lealtad", 8, Res.drawable.puntos),
            FAQCategory("payments", "Pagos", 6, Res.drawable.pagos),
            FAQCategory("security", "Cuenta y Seguridad", 7, Res.drawable.cuenta_seguridad),
        )

    fun faqCategoryById(categoryId: String): FAQCategory? =
        faqCategories.find { it.id == categoryId }

    fun faqItemsForCategory(categoryId: String): List<SupportFaqItem> =
        when (categoryId) {
            "loans" -> loanFaqItems
            "loyalty" -> loyaltyFaqItems
            "payments" -> paymentsFaqItems
            "security" -> securityFaqItems
            else -> emptyList()
        }

    val loanFaqItems =
        listOf(
            SupportFaqItem(
                id = "loan-1",
                number = 1,
                question = "¿Cuáles son los requisitos para solicitar un préstamo?",
                answer =
                    "Ser mayor de edad, tener un negocio activo, presentar cédula vigente y referencias personales. No pedimos garantías complicadas.",
            ),
            SupportFaqItem(
                id = "loan-2",
                number = 2,
                question = "¿En cuánto tiempo aprueban un préstamo?",
                answer =
                    "En menos de 24 horas. Nuestro proceso es ágil porque sabemos que tu tiempo es valioso.",
            ),
            SupportFaqItem(
                id = "loan-3",
                number = 3,
                question = "¿Qué montos y plazos de financiamiento ofrecen?",
                answer =
                    "Ofrecemos montos desde C\$5,000 hasta C\$100,000, con plazos flexibles adaptados a tus posibilidades.",
            ),
            SupportFaqItem(
                id = "loan-4",
                number = 4,
                question = "¿Puedo pagar mi préstamo antes del plazo sin penalización?",
                answer =
                    "Sí, podés adelantar cuotas o cancelar el préstamo completo antes del plazo sin ningún tipo de penalización ni recargo extra.",
            ),
        )

    val loyaltyFaqItems =
        listOf(
            SupportFaqItem(
                id = "loyalty-1",
                number = 1,
                question = "¿Cómo gano puntos B'ORO?",
                answer =
                    "Acumulás puntos al mantener tus créditos al día y cumplir con tus pagos. Cada abono puntual suma a tu saldo de lealtad.",
            ),
            SupportFaqItem(
                id = "loyalty-2",
                number = 2,
                question = "¿Qué niveles de lealtad existen?",
                answer =
                    "Existen cuatro niveles: Clásica, Gold, Black y VIP. Cada uno desbloquea más beneficios según tus puntos acumulados.",
            ),
            SupportFaqItem(
                id = "loyalty-3",
                number = 3,
                question = "¿Dónde veo mis puntos actuales?",
                answer =
                    "En la pestaña Inicio verás tus tarjetas de nivel con el saldo, y en la pestaña Puntos encontrás el detalle y el historial.",
            ),
            SupportFaqItem(
                id = "loyalty-4",
                number = 4,
                question = "¿Pierdo puntos si me atraso en un pago?",
                answer =
                    "Los pagos vencidos o cancelados pueden afectar tu progreso. Revisá la sección Puntos para ver movimientos que impactan tu saldo.",
            ),
            SupportFaqItem(
                id = "loyalty-5",
                number = 5,
                question = "¿Cómo subo de nivel?",
                answer =
                    "Acumulá puntos con pagos puntuales. En Inicio, tocá tu tarjeta de nivel para ver cuánto te falta para el siguiente.",
            ),
            SupportFaqItem(
                id = "loyalty-6",
                number = 6,
                question = "¿Para qué sirven los puntos?",
                answer =
                    "Podés canjearlos por productos del catálogo de recompensas disponible en Inicio o en la sección de Recompensas.",
            ),
            SupportFaqItem(
                id = "loyalty-7",
                number = 7,
                question = "¿Los puntos vencen?",
                answer =
                    "Tu saldo se mantiene activo mientras tengas créditos vigentes con B'ORO. Consultá el detalle de tu nivel para más información.",
            ),
            SupportFaqItem(
                id = "loyalty-8",
                number = 8,
                question = "¿Qué es el proceso de lealtad?",
                answer =
                    "Es el camino de niveles y beneficios que recorrés según tu comportamiento de pago. Desde Inicio podés ver el detalle de cada etapa.",
            ),
        )

    val paymentsFaqItems =
        listOf(
            SupportFaqItem(
                id = "payments-1",
                number = 1,
                question = "¿Dónde veo mis últimos pagos?",
                answer =
                    "En Inicio aparece un resumen de tus últimos abonos. Para el historial completo, entrá a Menú → Historial de Pagos.",
            ),
            SupportFaqItem(
                id = "payments-2",
                number = 2,
                question = "¿Qué información muestra cada pago?",
                answer =
                    "Verás el monto, la fecha, la descripción del crédito y el estado del abono (aplicado, pendiente o rechazado).",
            ),
            SupportFaqItem(
                id = "payments-3",
                number = 3,
                question = "¿Cómo sé si un pago fue exitoso?",
                answer =
                    "Los pagos aplicados aparecen con estado confirmado en tu historial. Si hay un problema, el estado lo indicará.",
            ),
            SupportFaqItem(
                id = "payments-4",
                number = 4,
                question = "¿Puedo pagar antes de la fecha de vencimiento?",
                answer =
                    "Sí, podés adelantar cuotas sin penalización. Esto también puede ayudarte a mantener o mejorar tus puntos de lealtad.",
            ),
            SupportFaqItem(
                id = "payments-5",
                number = 5,
                question = "¿Recibo notificación cuando se registra un pago?",
                answer =
                    "Sí, las notificaciones importantes de tu cuenta aparecen en la campana de Inicio.",
            ),
            SupportFaqItem(
                id = "payments-6",
                number = 6,
                question = "¿Qué hago si un pago no se refleja?",
                answer =
                    "Contactanos por Whassp, llamada o correo desde Ayuda y Soporte. Indicá la fecha y el monto del abono.",
            ),
        )

    val securityFaqItems =
        listOf(
            SupportFaqItem(
                id = "security-1",
                number = 1,
                question = "¿Puedo cambiar mi contraseña desde la app?",
                answer =
                    "No. Por seguridad, la contraseña no se puede editar ni actualizar en la aplicación. Si necesitás un cambio o la olvidaste, comunicate con nuestro equipo de soporte por Whassp, llamada o correo desde Ayuda y Soporte.",
            ),
            SupportFaqItem(
                id = "security-2",
                number = 2,
                question = "¿Puedo usar huella o rostro para entrar?",
                answer =
                    "Sí. Activá la biometría en Menú → Configuración. La próxima vez que abras la app podrás usarla para iniciar sesión.",
            ),
            SupportFaqItem(
                id = "security-3",
                number = 3,
                question = "¿Es seguro guardar mi sesión en el dispositivo?",
                answer =
                    "La app protege tu acceso con contraseña y, si lo activás, autenticación biométrica. No compartas tu dispositivo desbloqueado.",
            ),
            SupportFaqItem(
                id = "security-4",
                number = 4,
                question = "¿Cómo cierro sesión?",
                answer =
                    "Al final del Menú encontrás la opción Cerrar sesión. Úsala si prestás tu teléfono o cambiás de dispositivo.",
            ),
            SupportFaqItem(
                id = "security-5",
                number = 5,
                question = "¿Quién puede ver mis datos personales?",
                answer =
                    "Solo vos, desde tu perfil en la app (solo lectura). B'ORO protege tu información conforme a nuestras políticas de privacidad.",
            ),
            SupportFaqItem(
                id = "security-6",
                number = 6,
                question = "¿Qué hago si olvidé mi contraseña?",
                answer =
                    "No podés recuperarla ni restablecerla desde la app. Debes comunicarte con soporte por Whassp, llamada o correo en Ayuda y Soporte para que te asistan con el acceso a tu cuenta.",
            ),
            SupportFaqItem(
                id = "security-7",
                number = 7,
                question = "¿Puedo editar mis datos de perfil?",
                answer =
                    "No. El perfil es solo de consulta: muestra los datos del cliente registrados en B'ORO. No se permiten cambios desde la app porque podrían afectar los datos ya registrados cuando solicitan su crédito. Si algún dato es incorrecto, contactá a soporte.",
            ),
        )

    val appUsageGuideSections =
        listOf(
            AppUsageGuideSection(
                id = "guide-inicio",
                title = "Inicio",
                summary =
                    "Es tu pantalla principal al entrar. Aquí ves un resumen de tu cuenta y lo más importante del día.",
                highlights =
                    listOf(
                        "Saludo personalizado con tu nombre.",
                        "Tarjetas de nivel B'ORO (Clásica, Gold, Black y VIP) con tus puntos.",
                        "Toca una tarjeta para ver el detalle del proceso de lealtad.",
                        "Recompensas disponibles; «Ver todas» abre el catálogo completo.",
                        "Últimos pagos y acceso rápido al historial.",
                        "Campana de notificaciones y acceso a tu perfil.",
                    ),
                icon = Res.drawable.home,
            ),
            AppUsageGuideSection(
                id = "guide-puntos",
                title = "Puntos",
                summary =
                    "Consulta tu saldo de puntos, cómo avanzas de nivel y el historial de movimientos.",
                highlights =
                    listOf(
                        "Barra de progreso hacia el siguiente nivel B'ORO.",
                        "Historial de puntos ganados por tus créditos.",
                        "Pagos cancelados que pueden afectar tus puntos.",
                        "Detalle de cada movimiento al seleccionarlo.",
                    ),
                icon = Res.drawable.puntos,
            ),
            AppUsageGuideSection(
                id = "guide-menu",
                title = "Menú",
                summary =
                    "Accede a tu perfil, préstamos, pagos, soporte y configuración desde la barra inferior.",
                highlights =
                    listOf(
                        "Perfil: consulta tus datos de cliente (solo lectura).",
                        "Mis préstamos: estado de tus créditos activos.",
                        "Solicitar préstamo: inicia una nueva solicitud.",
                        "Historial de pagos: revisa todos tus abonos.",
                        "Ayuda y soporte: contacto, horarios y preguntas frecuentes.",
                        "Configuración: modo oscuro, biometría y preferencias.",
                        "Cerrar sesión al final del menú.",
                    ),
                icon = Res.drawable.configuracion,
            ),
            AppUsageGuideSection(
                id = "guide-recompensas",
                title = "Recompensas",
                summary =
                    "Canjea tus puntos por productos del catálogo B'ORO.",
                highlights =
                    listOf(
                        "Explora el catálogo desde Inicio o desde Puntos.",
                        "Cada producto muestra puntos necesarios y descripción.",
                        "Abre el detalle para ver más información antes de canjear.",
                    ),
                icon = Res.drawable.gift,
            ),
            AppUsageGuideSection(
                id = "guide-prestamos",
                title = "Préstamos y pagos",
                summary =
                    "Gestiona tus créditos y lleva el control de tus pagos.",
                highlights =
                    listOf(
                        "Mis préstamos: montos, cuotas y estado de cada crédito.",
                        "Historial de pagos: fechas, montos y estado de cada abono.",
                        "Solicitar préstamo: formulario para una nueva solicitud.",
                    ),
                icon = Res.drawable.prestamos,
            ),
            AppUsageGuideSection(
                id = "guide-notificaciones",
                title = "Notificaciones",
                summary =
                    "Mantente al día con avisos importantes de tu cuenta.",
                highlights =
                    listOf(
                        "Abre la campana desde Inicio para ver tus notificaciones.",
                        "Revisa alertas de pagos, puntos y novedades de B'ORO.",
                    ),
                icon = Res.drawable.notificaciones,
            ),
            AppUsageGuideSection(
                id = "guide-soporte",
                title = "Ayuda y soporte",
                summary =
                    "Resuelve dudas y contacta al equipo de atención.",
                highlights =
                    listOf(
                        "Whassp, llamada telefónica y correo electrónico.",
                        "Horario de atención de lunes a sábado.",
                        "Preguntas frecuentes sobre préstamos y más.",
                        "Centro de recursos: esta guía de uso de la app.",
                    ),
                icon = Res.drawable.chat,
            ),
            AppUsageGuideSection(
                id = "guide-seguridad",
                title = "Inicio de sesión y seguridad",
                summary =
                    "Accede de forma segura y protege tu cuenta.",
                highlights =
                    listOf(
                        "Ingresa con tu usuario y contraseña.",
                        "Activa el inicio con huella o rostro en Configuración.",
                        "Al volver a abrir la app, podés usar biometría si la activaste.",
                    ),
                icon = Res.drawable.autenticacion,
            ),
        )
}
