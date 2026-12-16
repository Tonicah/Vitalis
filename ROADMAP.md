# Vitalis · Hoja de ruta

[Mapa visual](README.md#hoja-de-ruta) · [Guía de juego](docs/guia.md)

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
  - [ ] Repetir 44 y 50 con audio simultáneo y secundario. Completar 45 con reinfección por sorteo. Probar los comandos, el nuevo traje y las interfaces.
  - [ ] Ajustar la visibilidad y la cadencia del mareo tras las pruebas. Validar permisos, retirada del monitor y aislamiento entre jugadores.
  - [ ] Validación en Minecraft con servidor dedicado, dos jugadores y combinaciones de mods opcionales. Comprobar los efectos con frascos y casos naturales, cambio de cámara y convivencia con shaders.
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
