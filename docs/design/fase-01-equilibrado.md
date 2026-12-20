# Fase 01 — Equilibrado final y mejoras 27–30

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Estado: diseño aprobado el 17/12/2026, implementado en la rama (validación individual completada posteriormente; multijugador pospuesto). Rama vitalis/fase-01, PR #1. Leer AGENTS.md. No incrementar versión, fusionar ni empezar medicamentos.

## Referencia y validación de cuarta ronda

Build #67, c8f03e52: 36 pruebas automáticas aprobadas (20 existentes y 16 añadidas). Se registraron seis comprobaciones individuales satisfactorias: cuatro pestañas DEBUG, cold + sinusitis (estornudos y tos, sin medir cadencia exacta), cold + otitis (sonidos distintos), mareo sin textura morada, portal vanilla funcional y guardado/carga con 324 s restantes conservados. No implica validación exhaustiva de náusea vanilla simultánea, durabilidad de cada pieza, todos los perfiles o combinaciones opcionales. Multijugador/servidor dedicado aplazados expresamente, sin bloquear fase 02.

## Adquisición

Porcentajes humanos en este documento: dividir entre 100 para JSON (0,03% = 0.0003). No redondear durante el sorteo.
- TOML por defecto: exposureSeconds=5 y spontaneousSeconds=5, independientes y configurables. Alimentación solo al completar consumo. Mantener escalonamiento, consulta localizada compartida, orden, exclusiones, plazas y pausas. Minería sigue integrada en el sorteo ambiental; ventana de 120 s intacta.
- Mantener adquisición natural deshabilitada por defecto según la configuración aprobada. Conservar multiplicadores globales, estacionales, densidad, profundidad, actividad, descanso y protección. No introducir escalado automático por intervalo sin aprobación.

### Espontánea

Un sorteo ponderado, 0,03% base conjunto antes de modificadores.

| ID | % |
|---|---:|
| migraine | 0,009 |
| cold | 0,006 |
| flu | 0,005 |
| conjunctivitis | 0,003 |
| bronchitis | 0,002 |
| meniere | 0,002 |
| appendicitis | 0,001 |
| stones | 0,001 |
| gout | 0,0004 |
| hypothyroidism | 0,0002 |
| arthritis | 0,0002 |
| asthma | 0,0002 |

Resto 0. Riesgo base acumulado en 720 oportunidades (1 h) aproximadamente 19,43%, si siempre es elegible y sin modificadores.

### Proximidad

Dividir por 100 cada valor actual de rarity y disease.player (contagio de jugadores). Rarezas finales very_common=0,05%; common=0,03%; uncommon=0,015%; rare=0,005%; very_rare=0,001%. Mantener entidades, asociaciones, selección de un foco y un candidato elegible, radio 5, densidad (1 / 1,25 / 1,5 / 2 / 2,5 / 3 / 4) y contagio presintomático configurado. No sumar enfermedades de un foco.

### Ambiente y minería

Dividir por 100 cada probabilidad individual de environment.chances, incluido MINING. Conservar reparto por enfermedad, coincidencias mediante máximos y lógica de asma predispuesta. Totales de referencia antes de modificadores: templado 0,005%; calor 0,01%; lluvia 0,02%; agua 0,02%; selva 0,02%; frío 0,03%; End 0,03%; pantano 0,04%; Deep Dark 0,05%. Minería: bronchitis 0,03%; pneumonia 0,005%; asthma 0,04%. Mantener profundidad y actividad actuales; ejemplo bronchitis Y−50 con minería intensa: 0,12% antes de equipo/estación, 0,06% con máscara básica. No duplicar Sculk.

### Alimentación

Aplicar a todas las reglas equivalentes, incluidas etiquetas y Farmer's Delight; conservar excepciones y prioridad.

| Categoría | % |
|---|---:|
| Cocinado | 0 |
| Fruta | 0,05 |
| Verdura cruda | 0,1 |
| Pescado crudo | 2 |
| Carne cruda | 4 |
| Pollo crudo | 8 |
| Ojo de araña | 15 |
| Carne podrida | 25 |

## Gravedad, duración y fases

Distribuciones acordadas (grados visibles I asintomático, II leve, III moderado, IV grave, V crítico; interno 0–4):

| Categoría | I | II | III | IV | V |
|---|---:|---:|---:|---:|---:|
| Leve | 10 | 60 | 25 | 5 | 0 |
| Moderada | 5 | 30 | 45 | 18 | 2 |
| Grave | 2 | 13 | 40 | 35 | 10 |

Preservar restricciones preexistentes de grado V: si no estaba permitido, pasar su peso a IV. Mantener evolución visual por fase y frascos separados.

Clasificación acordada y concreción de duraciones nominales (segundos de juego, incluyendo incubación como en motor actual). Conservar valor previo si encaja en el rango aprobado; si no, aproximarlo al límite más cercano. Esta concreción técnica no fue elegida enfermedad por enfermedad.

| Categoría | IDs y duración nominal |
|---|---|
| Leves, 10–15 min | cold 900, conjunctivitis 900, sinusitis 900 |
| Moderadas, 20–30 min | flu 1800, bronchitis 1500, otitis 1500, gastroenteritis 1200, migraine 1800, anemia 1500, stones 1800, chickenpox 1500, shingles 1800, swamp 1500 |
| Moderadas crónicas, crisis 10–20 min | asthma 720, meniere 1200, hypothyroidism 1200, arthritis 1200, gout 1200 |
| Graves, 35–45 min | pneumonia 2400, covid 2400, flu1918 2400, plague 2400, malaria 2700, appendicitis 2700, sculk 2100, end 2100 |

Mantener incubación individual, variación ±20% aplicada a duración nominal (rangos no son límites duros), predisposición crónica y recaídas actuales. Tras incubación repartir tiempo restante 20/60/20 (stages [1,3,1]) con mínimos y redondeos seguros. No reajustar retroactivamente temporizadores de casos guardados.

## Complicaciones

Conservar pesos base y multiplicador global configurable; aplicar además factor por gravedad principal I=0, II=0,5, III=1, IV=2, V=3. Acotar cada probabilidad a 100% y mantener sorteo único ponderado y exclusiones actuales. Solo transición a aguda, no cada 5 s. Base: cold→sinusitis 8%, otitis 4%; flu y bronchitis→pneumonia 10%; covid→pneumonia 25%; flu1918→pneumonia 50%; sculk→agravamiento 15%. Ejemplos: cold IV 16%/8%, covid V 75%, flu1918 IV/V 100%. No dar grado V donde no estaba permitido. Complicación forzada conserva funcionamiento. Secundaria sin plaza extra, termina al empezar recuperación de principal.

## Inmunidad

Conservar valores salvo flu1918=3600 s y conjunctivitis=1200 s. Referencia: cold/bronchitis 1800, flu/covid/plague 3600, gastroenteritis 1200, chickenpox 21600, malaria 900, sculk/end 600. Resto sin cambios. Bienvenida 600 s; protección general de recuperación 300 s; tras reaparecer protección de daño 120 s. Pausar tiempo al salir del mundo.

## MEJORA-27 — Barras temporales DEBUG

Incubación y fin: ambas se llenan desde izquierda hacia derecha, vacías al inicio y llenas al terminar, con progreso del tiempo transcurrido. Cifras siguen indicando segundos restantes. Mantener colores, disposición, minería y resto de barras; no alterar relojes ni evolución.

## MEJORA-28 — Infección administrativa configurable

`/vitalis infectar <jugador> <enfermedad> [segundos] [grado] [fase]`, ejemplo `/vitalis infectar @s cold 300 3 agudo`. Compatibilidad con comando existente; argumentos opcionales sucesivos (si faltan, comportamiento habitual), permiso 2, sugerencias de IDs y fases incubacion, inicial, agudo. Segundos positivos representan tiempo restante total hasta curación desde fase elegida, sin variación si duración explícita. Grado I–V mapeado correctamente a 0–4; validar restricciones de enfermedad y parámetros incompatibles. Mantener orden de plazos y mínimos; rechazar duraciones que no permitan fases restantes. Reutilizar transiciones reales; iniciar en aguda debe permitir decisión única de complicación según configuración; no repetirla ni simular contagio natural en DEBUG. Mantener plazas, duplicados, historial y predisposición. Documentar ejemplos y semántica exacta, incluidos parámetros omitidos.

## MEJORA-29 — Muerte causada por enfermedad

Si daño fatal procede directamente de una enfermedad natural de Vitalis, finalizar exclusivamente caso principal responsable y su complicación, incluso si daño corresponde a complicación. Si muere por otra causa, conservar todos los casos. Con simultáneas, no curar las ajenas al daño fatal. Atribuir fuente al caso que realmente provocó daño, no inferir por síntomas, gravedad dominante, último caso o daño previo no fatal. Reutilizar mecanismos existentes; si no es posible distinguir causa fiablemente, informar limitación y no borrar casos arbitrariamente. No otorgar inmunidad por morir; conservar historial y predisposición crónica, finalizar crisis y mantener recaída válida. Mantener protección de daño al reaparecer 120 s. No añadir protección general de recuperación por muerte. Mantener cancelación/recuperación administrativa. No modificar frascos salvo lo necesario para no atribuir su daño a casos naturales.

## MEJORA-30 — Estado de integraciones opcionales en DEBUG

Añadir bloque Integraciones en pestaña General, con Serene Seasons y Farmer's Delight. Mostrar estado real del servidor: activo, no instalado, desactivado por configuración, no disponible/error de integración cuando proceda. Para Serene Seasons distinguir integración operativa de estación no aplicable en dimensión/bioma actual; mostrar estación efectiva si disponible. Farmer's Delight usa reglas de alimentos y detección de mod, no una conexión API: indicar integración habilitada y disponible, sin afirmar que cada alimento está verificado. Reutilizar OptionalExposureMods, configuración y caché de estaciones. No añadir dependencias, escaneos de registros/entidades, consultas por fotograma ni paquetes por tick. Mantener permisos, privacidad, paginación y formato del DEBUG. Diferenciar estado de integración de adquisición natural global desactivada. No cambiar comportamiento de las integraciones; solo información.

## Configuración existente y regresión

El JSON externo se copia solo si no existe; actualizar recurso integrado no cambia instalaciones anteriores. Proteger configuraciones personalizadas, no sobrescribirlas silenciosamente. Proporcionar ruta segura y explícita de actualización para JSON/TOML antiguos (copia de seguridad y valores a migrar); comprobar que instalación de prueba utiliza nuevos valores. Mantener personalizaciones y casos guardados. Revisar umbrales de peligrosidad DEBUG derivados de rarity para documentar nueva escala, sin modificar decisión de contagio.

Ejecutar referencia si es posible, reutilizar pruebas y añadir cobertura determinista:
- Valores JSON acordados, suma espontánea, intervalos y riesgos diminutos (límites positivo/negativo, protección y precisión DEBUG).
- Distribuciones de gravedad, restricción V, fases, duración explícita y aleatoria, inmunidades y complicación única con factor de grado y global, saturación, asintomático y desactivación.
- Comando anterior/nuevos argumentos, validación, permisos cuando viable, plazos ordenados, comienzo agudo y plazas.
- Progreso de barras si separable del render; dirección visual a validar en Minecraft.
- Muerte fatal por principal/complicación, otras causas, coexistencia, crónicas, ausencia de inmunidad, protección al reaparecer y persistencia. Registrar prueba manual cuando requiera evento real.
- Estados de integraciones presentes/ausentes/desactivadas/error y no aplicabilidad estacional cuando sea comprobable; verificar visualmente en Minecraft.
- Compatibilidad de configuración antigua y personalizada sin sobrescritura silenciosa.

Compilar, ejecutar batería completa, verificar recuento y ejecución real de test, informar resultados y cobertura efectiva. Actualizar contagios.md, regresion.md, ROADMAP y PR #1. No escribir comentarios en código. No afirmar que riesgos de juego han sido validados solo por pruebas unitarias. Validación individual final completada; mantener adquisición natural deshabilitada de fábrica. Multijugador aplazado como se acordó.
