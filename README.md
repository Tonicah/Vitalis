# Vitalis · 0.2.0

Microscopio interactivo para Minecraft Java 1.21.1, NeoForge 21.1.268 y Java 21.

Sustituye el JAR anterior en mods. El bloque conserva el identificador de 0.1.0.
Para obtenerlo con comandos usa `/give @s vitalis:microscope`. Colócalo y haz clic derecho con la mano vacía.

- Ajusta el enfoque con la rueda o el deslizador. Busca figuras con dos núcleos y pulsa sobre ellas. Las marcadas quedan doradas.
- Usa 4× para orientarte, 10× para buscar y 40× para observar los detalles. El aumento se aplica respecto al centro del ocular.
- Arrastra la muestra para explorarla. Centrar muestra restablece su posición. Tras localizar las tres anomalías, Nueva muestra genera otro reto.
- Esc o X cierran la interfaz. El progreso es local y se reinicia al cerrar.

Esta versión incluye una muestra ficticia de Sculk. Quedan pendientes otras muestras, recetas y progreso compartido.

## Desarrollo

Con JDK 21, ejecuta `./gradlew runClient` o `./gradlew build`. En Windows utiliza `.\\gradlew.bat`. Las pruebas de JUnit cubren el puzle y el desplazamiento del ocular. El JAR se genera en build/libs y GitHub Actions lo publica como artefacto.

Basado en [NeoForge MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle). Consulta TEMPLATE_LICENSE.txt.
