# Vitalis · Hoja de ruta

[Mapa visual](README.md#hoja-de-ruta) · [Guía de juego](docs/guia.md)

## Disponible en 0.5.3

- [x] 13 enfermedades principales y 2 complicaciones exclusivas. Ocho perfiles reservados para desarrollo, ocultos en el catálogo jugable y la pestaña creativa normal.
- [x] Microscopio con puzle de Sculk independiente del diagnóstico.
- [x] Sonidos, partículas, marcas faciales y tres gestos probados en el juego.

## Fase completada

- [x] **01 · Adquisición, contagios y prevención.** Completada el 18/12/2026. [Registro de cierre](docs/design/regresion.md#cierre-de-la-fase-01). Activación natural deshabilitada por defecto. [Especificación técnica](docs/design/contagios.md).
  - [x] Proximidad a mobs y jugadores, densidad, ambiente, minería y aparición espontánea.
  - [x] Riesgo alimentario y compatibilidad opcional con Farmer's Delight y Serene Seasons.
  - [x] Incubación, gravedad, complicaciones, simultaneidad, prevención, persistencia y comandos de administración.
  - [x] Perfiles visuales por síntoma, con sudor, empañado, mareos y niebla gradual según síntomas.
  - [x] Monitor DEBUG de administrador, con peligrosidad, última evaluación, último sorteo y último contagio. [Uso y criterios](docs/design/contagios.md#monitor-de-desarrollo).
  - [x] [Segunda ronda](docs/design/fase-01-segunda-ronda.md) · Cancelación de desarrollo, plazas por origen, pausa de escaneos, ventana minera, DEBUG por secciones y empañado a pantalla completa.
  - [x] [Tercera ronda](docs/design/fase-01-tercera-ronda.md) · Síntomas simultáneos, panel en inventario, protección por pieza, Curios head, recuperación y complicaciones configurables.
  - [x] Comprobados en partida individual la cancelación con ficha, las plazas independientes, la caducidad minera y el ciclo de cold con sinusitis e inmunidad.
  - [x] Se completaron las 12 comprobaciones individuales de la tercera ronda, incluida la reinfección. [Alcance y límites](docs/design/fase-01-cuarta-ronda.md).
  - [x] Cuarta ronda · DEBUG por filas, cadencia compartida y restauración del giro antes del HUD. [Regresión y protocolo](docs/design/regresion.md).
  - [x] Cuarta ronda en partida individual · cuatro pestañas, dos combinaciones de síntomas, mareo sin textura morada, portal vanilla y guardado con 324 s conservados.
  - [x] [Equilibrado y mejoras 27–30](docs/design/fase-01-equilibrado.md) · riesgos, evolución, inmunidad, barras, infección configurable, muerte directa e integraciones en DEBUG.
  - [x] [Migración en memoria](docs/design/contagios.md#actualizar-una-instalación-anterior) de perfiles anteriores y regresión automática.
  - [x] [Mejoras 31–32](docs/design/fase-01-idiomas.md) · Comandos en inglés y textos en español e inglés para DEBUG, mensajes, fichas, catálogo y microscopio.
  - [x] 16/16 comprobaciones individuales superadas (49–64): idiomas, adquisición, evolución, muerte, equipamiento, integraciones y efectos visuales. [Registro y alcance](docs/design/regresion.md).
  - [x] [Mejoras 33–38](docs/design/fase-01-ajustes-finales.md) · Ajustes finales de alimentación, inmunidad de pruebas, DEBUG, partículas y daño del asma. Regresión automática de 60/60 pruebas superada.
  - [x] Siete comprobaciones individuales superadas (65–71) sobre los ajustes 33–38 en el Build #101. [Resultados de la ronda](docs/design/regresion.md).
  - [x] [Mejoras 39–41](docs/design/fase-01-catalogo.md) · Clasificación alimentaria configurable, mensajes de muerte y reducción del catálogo a 13 principales + 2 complicaciones exclusivas. Migraña fotosensible. [Regresión y validación](docs/design/regresion.md#mejoras-3941).
  - [x] **01-B · Implementación del [equipamiento de prevención](docs/design/fase-01-equipamiento.md).** 13 prendas, seis zonas, Curios opcional, alternativas vanilla, modelos, perfiles, desgaste y DEBUG. [Regresión automática](docs/design/regresion.md#equipamiento-01-b).
  - [x] Ronda individual 72–88: se detectaron defectos de geometría en 83 y se verificaron protección, desgaste, perfiles externos y traducciones en el alcance registrado. [Resultados de la ronda](docs/design/regresion.md#validación-individual-tras-01-b).
  - [x] [Correcciones 42–43](docs/design/fase-01-cierre.md) · Ajuste de perneras, botas, torso, cuello y mangas. Migración a [vitalis-food.json](docs/design/contagios.md#configuración-de-alimentos) con copia de seguridad. [83/83 pruebas automáticas](docs/design/regresion.md#correcciones-4243).
  - [x] Vestuario corregido y verificado; generación del archivo independiente comprobada. [Alcance de la comprobación](docs/design/regresion.md#correcciones-4243).
  - [x] [43-B · Configuración alimentaria simplificada](docs/design/contagios.md#configuración-de-alimentos). Seis riesgos, asignaciones por ID y excepciones opcionales. [Regresión automática](docs/design/regresion.md#mejora-43-b).
  - [x] [43-C · Riesgo alimentario sin factor estacional](docs/design/contagios.md#configuración-de-alimentos) y [43-D · Perfiles de equipamiento simplificados](docs/design/fase-01-equipamiento.md#formato-simplificado-de-43-d). Migración con copia y desgaste por sección. Regresión automática de 95/95.
  - [x] [Comprobaciones 90–95 en Minecraft](docs/design/regresion.md#últimas-comprobaciones-manuales) · Estaciones, alimentación personalizada, migración, reinicios y desgaste.
  - [x] Comprobaciones individuales restantes de 72–88, modelos Classic y Slim, configuración alimentaria y migración verificados en Minecraft. Efectos visuales comprobados en solitario.

## Validación pospuesta (no bloquea la fase 02)

- [ ] **Batería específica de servidor dedicado y multijugador** (46–48 y 89), cuando el mod esté más avanzado. Incluye efectos visuales y sonoros en red, contagio, sincronización, persistencia, permisos, privacidad y rendimiento. [Protocolo](docs/design/regresion.md#servidor-dedicado-y-multijugador--pospuestos).

## Próximas etapas

- [ ] **02 · Medicamentos, tratamientos y vacunas.** Asociar cada remedio con su efecto. Diseñar recetas, vacunación y protección artificial.
- [ ] **03 · Diagnóstico.** Conectar las muestras y el puzle del microscopio con la ficha clínica.
- [ ] **04 · Cirugías.** Diseñar la primera intervención interactiva.
- [ ] **05 · Create.** Explorar una centrifugadora mecánica para el laboratorio.
  - **Minería automatizada (pospuesta desde la fase 01).** Evaluar el riesgo respiratorio por actividad de maquinaria minera cercana al jugador, incluida la de Create, sin escaneos periódicos de bloques ni sobrecarga del servidor. Diseñar y validar la compatibilidad en esta fase.
- [ ] **06 · Alimentación variada.** Dar a cada alimento ventajas propias y premiar la combinación de distintos nutrientes.
  - **Compatibilidad opcional con Farmer's Delight y complementos.** Clasificar ingredientes y platos preparados mediante perfiles nutricionales configurables; validar sus etiquetas y excepciones.
  - **Escáner nutricional.** Mostrar con barras los niveles del jugador y el aporte de cada comida en proteínas, carbohidratos, lípidos, fibra, vitaminas y minerales.
  - **Etiquetas visuales.** Al pasar el cursor sobre un alimento, mostrar iconos y textos como «Rico en proteínas», «Rico en carbohidratos» o «Rico en lípidos».
  - **Variedad.** Para mantener todas las bonificaciones a la vez, el jugador tendrá que combinar alimentos con aportes complementarios.

## Decisiones para próximas sesiones

- Tanto los tubos como los botes activan casos de prueba. Su tamaño es estético.
- Las marcas se limitan a la cara. La varicela gustó. Las de anemia, gastroenteritis y Sculk se percibieron como sutiles y siguen sin cambios.
- Los únicos gestos aprobados son tos, temblores y dolor abdominal.
- Los sonidos empiezan a los 3 segundos si hay síntomas. Después se sortean pausas de 30 a 120 segundos. Los acúfenos son privados.
