# Vitalis · 0.1.0

Prototipo para Minecraft Java 1.21.1, NeoForge 21.1.268 y JDK 21.

## Primera partida

1. Ejecuta `./gradlew runClient` (Windows PowerShell `.\gradlew.bat runClient`).
2. Crea un mundo con comandos y ejecuta `/give @s vitalis:microscope`.
3. Coloca el microscopio y haz clic derecho con la mano vacía.
4. Ajusta la rueda hasta distinguir los puntos. Marca las tres figuras con dos puntos. Otro clic genera un nuevo reto. Esc cierra el ocular.

La muestra de Sculk es ficticia. El reto es local y se reinicia al cerrar. Todavía no hay recetas, recompensas ni progreso compartido.

## Desarrollo

`./gradlew build` compila, comprueba 1000 partidas y genera el JAR en `build/libs`. En Windows usa `.\gradlew.bat build`. GitHub Actions incluye un flujo de compilación y descarga del artefacto. Falta verificar la integración en el juego.

Próximos hitos previstos para el servidor de dos jugadores

- Validar el progreso en el servidor y compartir el diario de descubrimientos.
- Añadir la corrupción del Sculk y un puzle de símbolos para desbloquear su remedio.
- Incorporar el monitor y una mesa de operaciones con retos cooperativos de precisión.

Basado en [NeoForge MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle). La licencia de la plantilla se conserva en TEMPLATE_LICENSE.txt.
