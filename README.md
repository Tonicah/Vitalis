# Vitalis · 0.3.1

Microscopio interactivo para Minecraft Java 1.21.1, NeoForge 21.1.268 y Java 21.

Sustituye el JAR anterior en mods. El bloque conserva su identificador.
Para obtenerlo con comandos usa `/give @s vitalis:microscope`. Colócalo y haz clic derecho con la mano vacía.

- Ajusta el enfoque con la rueda o el deslizador. Busca figuras con dos núcleos y pulsa sobre ellas. Las marcadas quedan doradas.
- Usa 4× para orientarte, 10× para buscar y 40× para observar los detalles. El aumento se aplica respecto al centro del ocular.
- Arrastra la muestra para explorarla. Centrar muestra restablece su posición. Tras localizar las tres anomalías, Nueva muestra genera otro reto.
- Esc o X cierran la interfaz. El progreso es local y se reinicia al cerrar.

Esta versión incluye una muestra ficticia de Sculk. Quedan pendientes otras muestras, recetas y progreso compartido.

## Desarrollo

Con JDK 21, ejecuta `./gradlew runClient` o `./gradlew build`. En Windows utiliza `.\\gradlew.bat`. Las pruebas de JUnit cubren el puzle y el desplazamiento del ocular. El JAR se genera en build/libs y GitHub Actions lo publica como artefacto.

Basado en [NeoForge MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle). Consulta TEMPLATE_LICENSE.txt.

## Casos clínicos de prueba

Los casos funcionan en supervivencia y creativo. Obtén los objetos en la pestaña Vitalis o con las recetas de prueba. Haz clic derecho al aire con el caso para iniciarlo sobre tu personaje. Otro caso reemplaza al anterior. Usa la ficha con clic derecho para consultar el estado, o agáchate al usarla para borrar el caso. Pasa a supervivencia para probar el minado.

| Caso | Atributo reducido |
| --- | --- |
| Fiebre del pantano | Velocidad de movimiento |
| Corrupción de Sculk | Velocidad de minado |
| Cristalización del End | Velocidad de ataque |

A 20 ticks por segundo, el inicio dura 45 s (−10 %), la fase aguda 60 s (−30 %) y la recuperación 30 s (−5 %). El tiempo solo avanza mientras juegas. Al terminar desaparece el modificador. Los casos se guardan por jugador en el servidor. Todavía no hay contagio natural ni medicamentos. El puzle del microscopio es independiente.

El microscopio abre al 82 % del espacio disponible. Los botones − y + ajustan el tamaño entre 62 % y 97 % durante la sesión.

## Pruebas en supervivencia

Combina un papel con un ingrediente en la cuadrícula del inventario, en cualquier orden.

| Ingrediente | Resultado |
| --- | --- |
| Palo | Ficha clínica |
| Tierra | Fiebre del pantano |
| Roca (cobblestone) | Corrupción de Sculk |
| Pedernal | Cristalización del End |

El icono de estado muestra el tiempo total de enfermedad. La ficha consulta el modificador de Vitalis aplicado al jugador. El temporizador del caso controla el icono, que reaparece si se elimina con leche mientras el caso sigue activo. Usa la ficha agachado para terminar la prueba. Los objetos son reutilizables.
