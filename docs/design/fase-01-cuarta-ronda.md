# Fase 01 — Cuarta ronda: legibilidad, síntomas y regresión

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Trabajar en vitalis/fase-01, PR #1. Leer AGENTS.md. Base de referencia de la tercera ronda: 0c53d54. No modificar código fuera del alcance, no introducir nuevas dependencias obligatorias, no equilibrar todavía las probabilidades, duraciones ni grados, no incrementar versión ni fusionar con main.

## Estado de validación manual

Se completaron las 12 comprobaciones previstas en solitario de la tercera ronda. Los resultados se registran como validación manual, no como pruebas automáticas ni certificación exhaustiva:
- BUG-09: DEBUG en chat, pausa e inventario, retirada/recogida y alternancia de activación.
- BUG-10: el último sorteo se actualiza y el último contagio efectivo permanece después de cancelar y realizar nuevas evaluaciones. Las omisiones no borran el último sorteo real.
- BUG-11/12/13: identificadores canónicos, cuenta atrás de protección e inmunidades específicas o ninguna.
- BUG-14: persistencia del efecto visual de conjuntivitis en chat, pausa e inventario.
- BUG-15: contador minero, intensidad, multiplicadores, próxima caducidad y pausa por límite.
- MEJORA-16: equipo biológico y mascarilla combinados; riesgo 2,25% sin equipo, 0,05625% con conjunto y máscara básica; confirmación de 0,1125% con el conjunto sin máscara. Reparto acordado 80/50/50, total 95%. No se ha comprobado exhaustivamente la durabilidad de cada pieza nueva ni todas las combinaciones.
- MEJORA-17: recuperación administrativa con inmunidad y protección. Caducidad de inmunidad mediante comando confirmada.
- MEJORA-18: ranura head de Curios disponible sin configuración manual.
- BUG-20: conjuntivitis general y gastroenteritis alimentaria coexistentes; se oyen aspiración nasal y arcadas. La conjuntivitis conserva únicamente SNIFF según el diseño aprobado: no añadir sonido de roce ocular.
- MEJORA-21: complicación forzada de cold en fase aguda sin plaza adicional, identificada como administrativa; prueba de otitis confirmada. La sinusitis comparte sonidos con cold, por lo que la alternancia exacta no fue distinguible auditivamente.
- Reinfección natural después de caducar la inmunidad: prueba manual completada.

Las pruebas de servidor dedicado y multijugador (46–48 de la primera batería) se aplazan explícitamente a una de las últimas etapas del desarrollo. No bloquear el inicio de la fase 02 por esas pruebas, pero conservarlas como pendientes, sin afirmar compatibilidad multijugador validada. Otras combinaciones de mods, perfiles no comprobados y condiciones especiales siguen pendientes según la especificación original.

## MEJORA-24 — Legibilidad del DEBUG

Reorganizar las cuatro pestañas (General, Riesgos, Enfermedades, Sorteos) verticalmente, con encabezados, separadores y una variable por línea o fila alineada. Preferir un panel más largo y legible a párrafos compactos. Ajustar a espacio disponible y paginar sin cortes; mantener posición, escala, opacidad, navegación, permisos y comportamiento en interfaces ya validados. Conservar los tres registros de Sorteos: última evaluación (incluidas omisiones), último sorteo real y último contagio efectivo; no recuperar un historial múltiple.

Ejemplo orientativo, no datos simulados:
- Última evaluación: hora, origen, estado, motivo, procesamiento si existe.
- Último sorteo: hora, origen, resultado, enfermedad seleccionada si existe, probabilidad base y final, azar, procesamiento. Factores relevantes en filas propias (densidad, estación, global, protección, etc.). Diferenciar valores conjuntos y por candidato; no atribuir un factor a una enfermedad que no corresponde.
- Último contagio: hora, origen, fuente, enfermedad, gravedad, incubación, duración, probabilidad y azar si corresponde. Mantener el desglose de intervalos ponderados en detalle/páginas adicionales, sin ocultar información necesaria para interpretar una prevención.
- Riesgos: equipo por pieza, cobertura por vía/trigger, porcentajes normales, actividad minera y profundidad separados, muestras históricas identificadas como tales.
- Enfermedades: caso, origen, grado, fase, tiempo, complicación, inmunidades y protecciones con etiquetas claras.

Eliminar notación científica visible (1E+1%, 5E+1%, etc.) y decimales excesivos del azar. Usar porcentajes normales, hasta cuatro decimales por defecto, sin presentar un valor positivo minúsculo como cero (usar precisión adicional o indicar <0,0001%); si el redondeo oculta una comparación decisiva, conservar precisión en el detalle. Solo formato, no modificar los números reales ni la decisión de los sorteos. Encabezados dorados, nombres blancos, números azules, enfermedades moradas, positivos rojos, negativos verdes y omitidos grises. No añadir cálculos de riesgo, escaneos o envíos por tick; reutilizar datos ya generados.

## MEJORA-25 — Síntomas sonoros compartidos

Actualmente se alternan los casos y complicaciones sin prioridad por gravedad, con temporizadores separados. Se comprobó la coexistencia de síntomas distintos, pero cold y sinusitis comparten SNEEZE y SNIFF: su coincidencia no debe duplicar la cadencia del mismo síntoma. Mantener un único estado/cadencia efectiva por síntoma compartido mientras coincidan, y conservar los sonidos exclusivos (p. ej. COUGH de cold, RING/MUFFLE de otitis). No eliminar todos los sonidos comunes ni silenciar una complicación cuyo perfil sea un subconjunto del principal. No crear un segundo disparo del mismo síntoma por cada caso ni multiplicar la cadencia al agregar perfiles idénticos. Evitar repeticiones por cambio de fase o fin de un caso; respetar los intervalos 30–120 s, separación mínima global existente, privacidad, volumen, espectador, incubación y asintomáticos. Mantener alternancia/fairness de sonidos distintos, sin prioridad por gravedad y sin bloquear sonidos exclusivos. Si los perfiles son idénticos, compartir emisiones en lugar de exigir alternancia artificial. Reutilizar planificador existente y datos acotados; no realizar escaneos nuevos. No alterar otros perfiles sonoros ni frascos sin necesidad.

## MEJORA-26 — Mareo sin textura de portal

En la prueba cold + otitis se aprecia la textura morada del portal durante el episodio de mareo. Quitar únicamente esa superposición cuando la causa es Vitalis, conservando la distorsión nativa/intermitente de 80 ticks, intensidad, opciones de accesibilidad y ausencia de efectos de poción nuevos. Mantener comportamiento normal de portales y efectos vanilla ajenos a Vitalis, incluso si coinciden. No añadir shaders de posprocesado, dependencias gráficas ni mecanismos costosos. Investigar primero si la separación es segura en Minecraft 1.21.1; si no es viable sin comprometer estabilidad/compatibilidad, documentar limitación y presentar una alternativa sencilla antes de cambiar el comportamiento.

## REGRESIÓN — Prioridad permanente

Auditar las pruebas automáticas existentes y su cobertura real. Reutilizarlas; añadir pruebas de regresión deterministas para invariantes importantes y para los cambios de esta ronda. No duplicar pruebas que ya cubran el mismo caso, no eliminar ni debilitar aserciones. No forzar grandes refactorizaciones solo para conseguir cobertura; si una parte depende del servidor real, usar una prueba de integración apropiada cuando sea viable o registrarla en un protocolo manual. Evitar esperas reales, aleatoriedad sin semilla/control y dependencias externas.

Cobertura prioritaria (no darla por hecha sin comprobar las pruebas):
- Sorteos ponderados con RNG controlado: límites, selección, protección, resultado negativo/positivo, inmunidad, vías habilitadas/deshabilitadas, sin duplicar decisiones; conservar probabilidades configuradas y valores originales.
- Protección: máscara básica y avanzada solo respiratoria (malaria no afectada); conjunto biológico multiplicativo 95%, combinación con máscara en riesgo respiratorio; desgaste solo al impedir un contagio y de piezas contribuyentes.
- Minería: ventana móvil de 120 s, caducidad individual, máximo 61, profundidad/actividad y continuidad del registro al pausarse adquisición.
- Casos: plazas general/alimentaria independientes, incubación reserva plaza, duplicados, pausa/reanudación y complicación secundaria sin ocupar otra plaza.
- Ciclo: incubación, fases, gravedad/asintomáticos, recuperación natural con inmunidad/protección, cancelación administrativa sin ellas, expiración y elegibilidad posterior; persistencia y temporizadores cuando sea comprobable.
- Complicaciones: multiplicador, desactivación, una sola decisión, objetivo compatible, exclusión de asintomáticos, no duplicación; no cambiar probabilidades ni factores.
- Sonidos: coexistencia de casos independientes, alternancia de complicaciones de perfiles distintos, deduplicación de perfiles solapados/idénticos, conservación de exclusivos y ausencia de bloqueo, cadencia y separación; conjuntivitis solo SNIFF, frascos de un sonido sin error.
- DEBUG: omisiones no sobrescriben último sorteo/contagio, cancelación no borra el último contagio, comandos y complicaciones no simulan contagio efectivo; porcentajes legibles y sin alterar cálculo. Permisos y aislamiento cuando sea viable.
- Perfiles visuales: combinación de efectos y ausencia en asintomáticos; no afirmar que el renderizado o la percepción del audio se han probado automáticamente si no existe una prueba que lo haga.

Ejecutar pruebas existentes como referencia antes de modificar, si es posible. Al acabar ejecutar bash gradlew build y verificar que GitHub Actions ejecuta realmente las pruebas (sin omitir la tarea test). Una prueba fallida bloquea la aceptación del cambio; informar de fallos previos, nuevas pruebas, resultados y cobertura que queda manual. No cambiar configuración de protección de ramas ni hacer merge por iniciativa propia.

Crear un protocolo de regresión manual breve en docs/design/ que incluya instalación/build, reproducción de casos, checks de adquisición, protección, coexistencia, cancelación/recuperación, DEBUG/interfaces, guardado y carga de mundo, y pruebas específicas del cambio. Registrar versión/commit, entorno, pasos y resultado observado. Añadir sección aparte de multijugador aplazado (persistencia al desconectar, contagio presintomático donde corresponda, permisos, privacidad, sincronización y rendimiento); no marcarla superada. El objetivo es no repetir toda la batería de 50 pruebas con cada modificación.

## Propuestas pendientes de confirmación, no implementar por defecto

- MEJORA-22/23: comandos administrativos para seleccionar gravedad al infectar y avanzar a una fase concreta. Una vez aprobados, diseñarlos con permisos 2, validación de parámetros y reutilización de transiciones reales, sin otorgar ventajas a jugadores normales ni falsificar el registro de contagios. No confundir avance de pruebas con recuperación natural.
- Multiplicador de complicación según gravedad: propuesta sin aprobación definitiva. No cambiar las probabilidades de complicación en esta ronda; abordar en el futuro equilibrado si se aprueba.
- No añadir desenfoque real, texturas nuevas para conjuntivitis, medicamentos ni nutrición en esta ronda.

## Entrega

Implementar únicamente MEJORA-24/25/26 y consolidación de regresión. Priorizar pruebas deterministas de lógica y cambios acotados. Actualizar documentación técnica, protocolo de pruebas, ROADMAP y PR #1 según resultados reales. README solo por petición expresa. No escribir comentarios en código nuevo/modificado. No fusionar, publicar ni incrementar 0.5.3. Realizar validación visual y sonora en Minecraft; la batería multijugador se aplaza. El próximo trabajo tras comprobar esta ronda es el equilibrado de la fase 01, separado de las correcciones.
