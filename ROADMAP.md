<div align="center">

# Vitalis · Hoja de ruta

**0.5.3 · Frascos y laboratorio disponibles**

[Portada](README.md#hoja-de-ruta) · [Guía de juego](docs/guia.md) · [Pruebas pendientes](docs/design/regresion.md)

</div>

<p align="center">
  <img src="docs/roadmap/fase-01.svg" width="260" alt="Fase 01 · Contagios y prevención · En validación">
  <img src="docs/roadmap/fase-02.svg" width="260" alt="Fase 02 · Tratamientos y vacunas · Planificada">
  <img src="docs/roadmap/fase-03.svg" width="260" alt="Fase 03 · Diagnóstico · Planificada">
  <img src="docs/roadmap/fase-04.svg" width="260" alt="Fase 04 · Cirugías · Planificada">
  <img src="docs/roadmap/fase-05.svg" width="260" alt="Fase 05 · Maquinaria de Create · Planificada">
  <img src="docs/roadmap/fase-06.svg" width="260" alt="Fase 06 · Nutrición y variedad · Planificada">
</p>

## Disponible en 0.5.3

- [x] 26 enfermedades de activación manual, ficha clínica, catálogo y pestaña de creativo.
- [x] Microscopio con puzle de Sculk independiente del diagnóstico.
- [x] Sonidos, partículas, marcas faciales y tres gestos probados en el juego.

## Próximas etapas

- [ ] **01 · Adquisición, contagios y prevención.** Implementación en revisión. Activación natural deshabilitada por defecto hasta validar en Minecraft. [Especificación técnica](docs/design/contagios.md).
  - [x] Proximidad a mobs y jugadores, densidad, ambiente, minería y aparición espontánea.
  - [x] Riesgo alimentario y compatibilidad opcional con Farmer's Delight y Serene Seasons.
  - [x] Incubación, gravedad, complicaciones, simultaneidad, prevención, persistencia y comandos de administración.
  - [x] Perfiles visuales para los 26 casos, con sudor, empañado, mareos y niebla gradual según síntomas.
  - [x] Monitor DEBUG de administrador, con peligrosidad, última evaluación, último sorteo y último contagio. [Uso y criterios](docs/design/contagios.md#monitor-de-desarrollo).
  - [x] [Segunda ronda](docs/design/fase-01-segunda-ronda.md) · Cancelación de desarrollo, plazas por origen, pausa de escaneos, ventana minera, DEBUG por secciones y empañado a pantalla completa.
  - [x] [Tercera ronda](docs/design/fase-01-tercera-ronda.md) · Síntomas simultáneos, panel en inventario, protección por pieza, Curios head, recuperación y complicaciones configurables.
  - [x] Comprobados en partida individual la cancelación con ficha, las plazas independientes, la caducidad minera y el ciclo de cold con sinusitis e inmunidad.
  - [x] Tonicah comunicó las 12 comprobaciones individuales de la tercera ronda, incluida la reinfección. [Alcance y límites](docs/design/fase-01-cuarta-ronda.md).
  - [x] Cuarta ronda · DEBUG por filas, cadencia compartida y restauración del giro antes del HUD. [Regresión y protocolo](docs/design/regresion.md).
  - [x] Cuarta ronda en partida individual · cuatro pestañas, dos combinaciones de síntomas, mareo sin textura morada, portal vanilla y guardado con 324 s conservados.
  - [x] [Equilibrado y mejoras 27–30](docs/design/fase-01-equilibrado.md) · riesgos, evolución, inmunidad, barras, infección configurable, muerte directa e integraciones en DEBUG.
  - [x] [Migración en memoria](docs/design/contagios.md#actualizar-una-instalación-anterior) de perfiles anteriores y regresión automática.
  - [ ] Validación final de Tonicah en Minecraft · tiempos y riesgo efectivo, muerte, comandos, HUD, desgaste, perfiles, cámaras, náusea, shaders y mods opcionales. Mantener la adquisición natural desactivada de fábrica mientras tanto.
  - [ ] Aplazadas las pruebas 46–48 de servidor dedicado y multijugador. No bloquean iniciar la fase 02.
- [ ] **02 · Medicamentos, tratamientos y vacunas.** Asociar cada remedio con su efecto. Diseñar recetas, vacunación y protección artificial.
- [ ] **03 · Diagnóstico.** Conectar las muestras y el puzle del microscopio con la ficha clínica.
- [ ] **04 · Cirugías.** Diseñar la primera intervención interactiva.
- [ ] **05 · Create.** Explorar una centrifugadora mecánica para el laboratorio.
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
