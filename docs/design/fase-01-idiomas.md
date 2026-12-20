# Fase 01 · Comandos e internacionalización (mejoras 31–32)

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Aprobado el 17/12/2026. Partir de main integrado (PR #1 cerrado), en la rama vitalis/fase-01-idiomas. Leer AGENTS.md y ROADMAP.md. No iniciar fase 02 ni cambiar equilibrado, versión 0.5.3 o estado predeterminado de adquisición natural. No fusionar sin aprobación.

## MEJORA-31 · Comandos en inglés

Cambiar los nombres canónicos y argumentos de Brigadier, manteniendo el comportamiento y permiso 2:

| Antes | Después |
| --- | --- |
| infectar | infect |
| curar | cure |
| consultar | status |
| inmunidad | immunity |
| recuperar | recover |
| complicacion | complication |

Argumentos visibles: player, disease, seconds, grade, phase (y demás nombres en inglés). Fases: incubation, initial, acute. Ejemplo: /vitalis infect @s cold 300 3 acute. Mantener los IDs de enfermedades y sus sugerencias. No confundir cure (cancelación) con recover (recuperación normal). Mantener todas las validaciones, opcionales, permisos, límites y efectos actuales. No traducir sintaxis según idioma del jugador. Revisar referencias existentes; si conservar alias españoles temporalmente resulta necesario para compatibilidad con automatizaciones, documentar la propuesta y no introducirlos sin aprobación. Actualizar ejemplos vigentes y pruebas de Brigadier; conservar registro histórico cuando corresponda.

## MEJORA-32 · Internacionalización y DEBUG

Ya existen assets/vitalis/lang/es_es.json y en_us.json con 87 claves coincidentes. Reutilizar el sistema nativo, no crear un traductor propio ni añadir otros idiomas. Conservar las traducciones inglesas existentes; español es idioma prioritario de diseño y el inglés de respaldo nativo debe ser válido. No ampliar el alcance a traducción de documentación ni a otros idiomas.

Diagnóstico: DebugMonitor.java compone cadenas con chosen.id, id, c.id y complication; DebugPayload transporta texto plano y DebugOverlay.java usa Component.literal. Así se ven IDs en inglés incluso con Minecraft en español. Mantener IDs canónicos en datos, guardados, comandos, red y cálculos; resolver nombres visibles mediante claves existentes effect.vitalis.<id> en el cliente. Revisar las cuatro pestañas, casos naturales, frascos, complicaciones, inmunidades, riesgos, candidatos, última evaluación, sorteo y contagio. Evitar sustituciones globales de texto que puedan alterar otros campos o coloreado. Mantener diferenciación de estados, precisión, barras, formato, posición, escala, opacidad, paginación, controles y comportamiento en chat, pausa e inventario.

Centralizar textos visibles restantes mediante componentes traducibles y parámetros, incluida la interfaz DEBUG, mensajes de comandos, fichas y otras interfaces pertinentes; auditar primero y reutilizar lo que ya funciona. No traducir IDs, configuración, registros técnicos o sintaxis de comandos. Las traducciones del jugador deben resolverse en su cliente, no en el idioma del servidor; conservar la caché y evitar operaciones por fotograma, paquetes adicionales por tick o dependencias. Revisar invalidación de caché al cambiar idioma. Si modificar el formato del payload resulta necesario, conservar límites, permisos y aislamiento y documentar el cambio; no rediseñar el sistema de adquisición.

## Verificación y documentación

Auditar únicamente código y pruebas relacionados. Ejecutar referencia y batería completa conforme a AGENTS.md, incluyendo build con Java 21 y :test efectivamente ejecutada. Añadir regresión determinista para árbol de comandos en inglés, argumentos/fases, validaciones y permisos cuando sea viable, paridad de claves y parámetros, resolución de nombres de enfermedades sin perder IDs y presentación DEBUG (separar lógica comprobable de renderizado). No debilitar las 48 pruebas existentes. Protocolo de validación manual: probar ambos idiomas, casos/complicaciones/inmunidades/sorteos, cambio de idioma, barras, colores y las cuatro pestañas; comprobar comandos y sugerencias, y registrar límites de pruebas de multijugador. Validación individual cerrada posteriormente; las comprobaciones en multijugador permanecen pospuestas.

Actualizar AGENTS.md con regla permanente de usar claves traducibles para textos visibles, mantener es_es y en_us sincronizados, no añadir idiomas sin aprobación y consultar recursos de traducción solo si el cambio los afecta. Actualizar ROADMAP, documentación técnica y ejemplos de README afectados por la nueva sintaxis, sin alterar su diseño ni incorporar cambios visuales de otra rama. Abrir un PR nuevo hacia main, no reutilizar el PR #1 cerrado. Informar cobertura real, fallos y pendientes manuales. No escribir comentarios en código ni entregar JAR salvo petición.
