# Vitalis · Hoja de ruta

[Mapa visual](README.md#hoja-de-ruta) · [Guía de juego](docs/guia.md)

## Disponible en 0.5.3

- [x] Contamos con 13 enfermedades principales y 2 complicaciones exclusivas. Reservamos ocho perfiles para desarrollo, ocultos en el catálogo jugable y la pestaña creativa normal.
- [x] Disponemos de un microscopio con puzle de Sculk independiente del diagnóstico.
- [x] Probamos en el juego los sonidos, las partículas, las marcas faciales y los tres gestos.

## Fase completada

- [x] **01 · Adquisición, contagios y prevención.** Completamos esta fase el 18/12/2026. [Registro de cierre](docs/design/regresion.md#cierre-de-la-fase-01). Mantenemos la adquisición natural deshabilitada por defecto. [Especificación técnica](docs/design/contagios.md).
  - [x] Implementamos la adquisición por proximidad a mobs y jugadores, densidad, ambiente, minería y aparición espontánea.
  - [x] Incorporamos el riesgo alimentario y compatibilidad opcional con Farmer's Delight y Serene Seasons.
  - [x] Implementamos la incubación, gravedad, complicaciones, simultaneidad, prevención, persistencia y comandos de administración.
  - [x] Añadimos perfiles visuales por síntoma, con sudor, empañado, mareos y niebla gradual según síntomas.
  - [x] Implementamos el monitor DEBUG de administrador, con peligrosidad, última evaluación, último sorteo y último contagio. [Uso y criterios](docs/design/contagios.md#monitor-de-desarrollo).
  - [x] [Segunda ronda](docs/design/fase-01-segunda-ronda.md) · Incorporamos la cancelación de desarrollo, plazas por origen, pausa de escaneos, ventana minera, DEBUG por secciones y empañado a pantalla completa.
  - [x] [Tercera ronda](docs/design/fase-01-tercera-ronda.md) · Incorporamos síntomas simultáneos, panel en inventario, protección por pieza, Curios head, recuperación y complicaciones configurables.
  - [x] Comprobamos en partida individual la cancelación con ficha, las plazas independientes, la caducidad minera y el ciclo de cold con sinusitis e inmunidad.
  - [x] Completamos las 12 comprobaciones individuales de la tercera ronda, incluida la reinfección. [Alcance y límites](docs/design/fase-01-cuarta-ronda.md).
  - [x] Cuarta ronda · Mejoramos DEBUG por filas, cadencia compartida y restauración del giro antes del HUD. [Regresión y protocolo](docs/design/regresion.md).
  - [x] Cuarta ronda en partida individual · Comprobamos cuatro pestañas, dos combinaciones de síntomas, mareo sin textura morada, portal vanilla y guardado con 324 s conservados.
  - [x] [Equilibrado y mejoras 27–30](docs/design/fase-01-equilibrado.md) · Equilibramos los riesgos y ajustamos la evolución, la inmunidad, las barras, la infección configurable, la muerte directa y las integraciones en DEBUG.
  - [x] Completamos la [migración en memoria](docs/design/contagios.md#actualizar-una-instalación-anterior) de perfiles anteriores y la regresión automática.
  - [x] [Mejoras 31–32](docs/design/fase-01-idiomas.md) · Incorporamos comandos en inglés y textos en español e inglés para DEBUG, mensajes, fichas, catálogo y microscopio.
  - [x] Superamos 16/16 comprobaciones individuales (49–64): idiomas, adquisición, evolución, muerte, equipamiento, integraciones y efectos visuales. [Registro y alcance](docs/design/regresion.md).
  - [x] [Mejoras 33–38](docs/design/fase-01-ajustes-finales.md) · Completamos los ajustes finales de alimentación, inmunidad de pruebas, DEBUG, partículas y daño del asma. Superamos 60/60 pruebas de regresión automática.
  - [x] Superamos siete comprobaciones individuales (65–71) sobre los ajustes 33–38 en el Build #101. [Resultados de la ronda](docs/design/regresion.md).
  - [x] [Mejoras 39–41](docs/design/fase-01-catalogo.md) · Incorporamos una clasificación alimentaria configurable, mensajes de muerte y reducción del catálogo a 13 principales + 2 complicaciones exclusivas. Añadimos fotosensibilidad a la migraña. [Regresión y validación](docs/design/regresion.md#mejoras-3941).
  - [x] **01-B · Implementación del [equipamiento de prevención](docs/design/fase-01-equipamiento.md).** Implementamos 13 prendas, seis zonas, Curios opcional, alternativas vanilla, modelos, perfiles, desgaste y DEBUG. [Regresión automática](docs/design/regresion.md#equipamiento-01-b).
  - [x] Ronda individual 72–88: detectamos defectos de geometría en 83 y verificamos protección, desgaste, perfiles externos y traducciones en el alcance registrado. [Resultados de la ronda](docs/design/regresion.md#validación-individual-tras-01-b).
  - [x] [Correcciones 42–43](docs/design/fase-01-cierre.md) · Ajustamos perneras, botas, torso, cuello y mangas. Migramos a [vitalis-food.json](docs/design/contagios.md#configuración-de-alimentos) con copia de seguridad. [83/83 pruebas automáticas](docs/design/regresion.md#correcciones-4243).
  - [x] Corregimos y verificamos el vestuario; comprobamos la generación del archivo independiente. [Alcance de la comprobación](docs/design/regresion.md#correcciones-4243).
  - [x] [43-B · Configuración alimentaria simplificada](docs/design/contagios.md#configuración-de-alimentos). Simplificamos la configuración con seis categorías de riesgo, asignaciones por ID y excepciones opcionales. [Regresión automática](docs/design/regresion.md#mejora-43-b).
  - [x] [43-C · Riesgo alimentario sin factor estacional](docs/design/contagios.md#configuración-de-alimentos) y [43-D · Perfiles de equipamiento simplificados](docs/design/fase-01-equipamiento.md#formato-simplificado-de-43-d). Implementamos la migración con copia y el desgaste por sección. Superamos 95/95 pruebas de regresión automática.
  - [x] [Comprobaciones 90–95 en Minecraft](docs/design/regresion.md#últimas-comprobaciones-manuales) · Verificamos las estaciones, la alimentación personalizada, la migración, los reinicios y el desgaste.
  - [x] Verificamos en Minecraft las comprobaciones individuales restantes de 72–88, los modelos Classic y Slim, la configuración alimentaria y la migración. Comprobamos los efectos visuales en solitario.

## Validación pospuesta (no bloquea la fase 02)

- [ ] **Batería específica de servidor dedicado y multijugador** (46–48 y 89). La realizaremos cuando el mod esté más avanzado. Comprobaremos efectos visuales y sonoros en red, contagio, sincronización, persistencia, permisos, privacidad y rendimiento. [Protocolo](docs/design/regresion.md#servidor-dedicado-y-multijugador--pospuestos).

## Próximas etapas

- [ ] **01.1 · Refinamiento de efectos visuales en primera persona.** [Diseño acordado](docs/design/fase-01-1-efectos.md). Revisamos las 13 enfermedades y 2 complicaciones; limitamos las nuevas animaciones corporales en primera persona a gestos de mano a la cara. Implementación y validación pendientes, antes de la fase 02.

- [ ] **02 · Medicamentos, tratamientos y vacunas.** Asociaremos cada remedio con su efecto. Diseñaremos recetas, vacunación y protección artificial.
- [ ] **03 · Diagnóstico.** Conectaremos las muestras y el puzle del microscopio con la ficha clínica.
- [ ] **04 · Cirugías.** Diseñaremos la primera intervención interactiva.
- [ ] **05 · Create.** Exploraremos una centrifugadora mecánica para el laboratorio.
  - **Minería automatizada (pospuesta desde la fase 01).** Evaluaremos el riesgo respiratorio por actividad de maquinaria minera cercana al jugador, incluida la de Create, sin escaneos periódicos de bloques ni sobrecarga del servidor. Diseñaremos y validaremos la compatibilidad en esta fase.
- [ ] **06 · Alimentación variada.** Daremos a cada alimento ventajas propias y premiaremos la combinación de distintos nutrientes.
  - **Compatibilidad opcional con Farmer's Delight y complementos.** Clasificaremos ingredientes y platos preparados mediante perfiles nutricionales configurables; validaremos sus etiquetas y excepciones.
  - **Escáner nutricional.** Mostraremos con barras los niveles del jugador y el aporte de cada comida en proteínas, carbohidratos, lípidos, fibra, vitaminas y minerales.
  - **Etiquetas visuales.** Al pasar el cursor sobre un alimento, mostraremos iconos y textos como «Rico en proteínas», «Rico en carbohidratos» o «Rico en lípidos».
  - **Variedad.** Estableceremos que el jugador deba combinar alimentos con aportes complementarios para mantener todas las bonificaciones a la vez.

## Decisiones para próximas sesiones

- Mantenemos los tubos y los botes como activadores de casos de prueba. Su tamaño es estético.
- Limitamos las marcas a la cara. Nos convencieron las de varicela. Mantenemos sin cambios las de anemia, gastroenteritis y Sculk, que percibimos como sutiles.
- Conservamos los gestos existentes en tercera persona. Para las nuevas animaciones corporales en primera persona aplicaremos exclusivamente el criterio de mano a la cara definido en la fase 01.1.
- Mantenemos el inicio de los sonidos a los 3 segundos si hay síntomas, con pausas aleatorias de 30 a 120 segundos y acúfenos privados.
