# Vitalis 0.4.1

Minecraft Java 1.21.1 · NeoForge 21.1.268 · Java 21. Sustituye el JAR antiguo en cliente y servidor. Usa un mundo de pruebas y guarda el inventario antes de probar casos graves.

## Pruebas manuales

En la pestaña Vitalis hay 26 casos individuales. Clic derecho al aire activa un caso para tu personaje y sustituye el anterior. En supervivencia combina un papel con una pluma para el catálogo. Agáchate y haz clic derecho para avanzar por la lista. Suelta la tecla de agacharse y haz clic derecho para activar. El primer caso es Fiebre del pantano.

Papel con palo da la ficha clínica. Clic derecho muestra nivel, tiempo y modificadores. Agáchate y haz clic derecho con la ficha para cancelar. Se mantienen los tres casos de papel con tierra, roca o pedernal. La leche no borra el temporizador. Solo avanza durante el juego.

## Riesgo en supervivencia

En vitalis-server.toml del servidor o del mundo, lethalCases = true permite daño directo. Ponlo en false para desactivarlo antes de iniciar las pruebas. symptomSounds y symptomParticles controlan los sonidos y las partículas que pueden percibir otros jugadores. Los tres ajustes se activan por defecto.

Cada prueba dura 135 segundos a 20 TPS. Inicio de 45 s, fase aguda de 60 s y recuperación de 30 s. Algunos casos alternan crisis y alivio. Los niveles I a V representan gravedad jugable. El 0 indica ausencia de síntomas. Neumonía, apendicitis, peste, malaria, gripe de 1918 y algunos casos de COVID o gripe complicada alcanzan el nivel V cuando quedan 45 s. Tras 5 s de aviso hay cinco pulsos de 6 puntos de daño mágico cada dos segundos. Creativo y espectador quedan exentos de estos pulsos. Desactivar el daño no elimina las penalizaciones ni protege de peligros del mundo.

La gripe, la gripe de 1918 y la COVID pueden añadir neumonía secundaria. Los porcentajes y la evolución son reglas ficticias de juego. La peste reduce hasta 6 corazones de capacidad máxima. Recuperar la capacidad no rellena los corazones. La penalización de curación afecta a todas las fuentes de curación que generan LivingHealEvent.

## Microscopio

Clic derecho con la mano vacía, enfoca con la rueda y selecciona las tres figuras con doble núcleo. Arrastra para explorar. El puzle es independiente del diagnóstico.

## Alcance

Prototipo sin contagio automático, recetas de medicamentos ni cirugías. Las señales reutilizan sonidos y partículas del juego. No modifica la skin. Compila con ./gradlew build o gradlew.bat build en Windows.

## Texturas de inventario

Los modelos de objeto usan PNG transparentes de 32 × 32 en `assets/vitalis/textures/item`. El microscopio conserva su modelo de bloque al colocarlo. Las muestras usan vidrio tintado, tapas metálicas y etiquetas de papel. Los efectos de estado siguen usando sus propios iconos. Cada nuevo objeto debe incluir su textura de inventario con el mismo identificador que su modelo.
