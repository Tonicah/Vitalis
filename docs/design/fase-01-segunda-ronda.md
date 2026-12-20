# Fase 01 — Segunda ronda de pruebas

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Implementar estas correcciones en la rama vitalis/fase-01, PR #1. Leer AGENTS.md. No reimplementar funcionalidades anteriores que ya funcionen. No equilibrar probabilidades todavía.

## BUG-08 — Prioridad: cancelación de casos
En supervivencia, agacharse y usar la ficha clínica elimina los síntomas durante aproximadamente un segundo, pero la enfermedad natural reaparece desde el mismo punto. Investigar y corregir la causa en el estado autoritativo del servidor. La cancelación debe retirar el caso seleccionado (o permitir cancelar todos para pruebas), incluidos incubación, síntomas, penalizaciones, efectos visuales y datos sincronizados, sin reaparecer por datos obsoletos. Mantener cancelación de frascos de prueba. Para casos naturales, restringir la cancelación a administradores o modo desarrollo autorizado en servidor; no permitir curación gratuita a jugadores normales. No conceder inmunidad por cancelación de desarrollo. Reanudar las evaluaciones cuando haya espacio disponible. Facilitar el reinicio inmediato de las pruebas, sin esperar 20 minutos.

## BUG-01/02/03 — Visión empañada
En migraña natural se observa una línea horizontal abrupta encima de la barra de objetos y una viñeta rojiza demasiado definida. Adaptar el overlay a toda la superficie de pantalla en cualquier resolución y escala GUI, renderizándolo detrás del HUD, sin cortes ni bordes abruptos; suavizar el degradado y revisar intensidad por gravedad/fase. Conservar estética pixel art y visibilidad de mira y hotbar. Verificar los demás overlays por el mismo problema.

## BUG-04 — Minería
Con evaluaciones cada 5 segundos el contador registra bloques, pero aparentemente no permite alcanzar el umbral de unos 60 bloques antes de reiniciarse. Confirmar comportamiento del código y separar ventana de acumulación minera del intervalo de evaluación. Propuesta inicial configurable: últimos 120 segundos, umbral existente (no cambiar probabilidades). Evitar contar dos veces la misma actividad por error o acumular indefinidamente; mantener memoria acotada. Mostrar contador, umbral y ventana en DEBUG.

## BUG-05 — Rediseño DEBUG
Panel lateral compacto con fondo semitransparente y cuatro secciones navegables por teclas configurables:
- General: estado de adquisición, límites, próximos escaneos.
- Riesgos: mobs, densidad, minería, bioma, lluvia, estaciones, alimentación y protección.
- Enfermedades: casos, gravedad, incubación, evolución, inmunidades.
- Sorteos: historial real de hasta 10 evaluaciones, probabilidades, modificadores, azar, resultados, motivos y tiempos de procesamiento.
Colores: azul para números y tiempos, verde para estado correcto/riesgo bajo/negativo, amarillo para moderado u omitido, naranja para alto, rojo para crítico/positivo, morado para enfermedades y complicaciones, gris para desactivado o N/D. Añadir barras de progreso de incubación, gravedad y acumulación minera cuando existan datos reales. Tamaño independiente de escala GUI, opacidad y posición regulables, preferencias persistentes del cliente, ajuste a resolución y paginación sin cortes ni desbordamientos. Mantener estética Minecraft/Create. No incrementar tráfico de red, no realizar búsquedas ni sorteos adicionales. No inventar métricas.

## BUG-06/07 — Límites y suspensión de escaneos
Separar límites configurables de casos generales y de origen alimentario (propuesta inicial 1 cada uno), permitiendo coexistencia; clasificar por vía real de adquisición, evitar duplicar una misma enfermedad y contar incubaciones para reservar plazas. Complicaciones secundarias independientes del límite. Al alcanzar el límite general suspender las evaluaciones de adquisición por proximidad, entorno, minería y aparición espontánea antes de cualquier búsqueda costosa; no generar registros repetitivos de omisión. Mantener registro minero acotado, evolución, complicaciones, síntomas, recuperación, inmunidad y capacidad de contagiar a otros jugadores. Evaluaciones alimentarias siguen habilitadas si hay plaza alimentaria; cuando se alcance ese límite suspender solo esa vía. Reanudar automáticamente cada vía al liberar plaza. DEBUG debe mostrar ambos contadores y estado activo/pausado, motivo y disponibilidad de próxima evaluación. No mostrar datos antiguos como actuales. Si la alimentación aún no está completa, preparar la separación sin desarrollar la fase de nutrición ni ampliar el alcance.

## Validación
Priorizar BUG-08 para desbloquear pruebas manuales. Compilar y ejecutar únicamente pruebas automáticas existentes relevantes, sin auditorías generales ni baterías nuevas innecesarias. La validación manual se realiza en Minecraft. Actualizar documentación técnica y ROADMAP según estado real, no README salvo petición expresa. Sin comentarios en código nuevo/modificado. No fusionar PR #1 ni incrementar versión. Resumir cambios, compilación y pendientes.
