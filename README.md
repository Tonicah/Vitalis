![Vitalis · Medicina y exploración en Minecraft 1.21.1](docs/Vitalis.png)

<p align="center">
  <strong>Vitalis 0.4.4</strong> · Minecraft Java 1.21.1 · NeoForge 21.1.268 · Java 21<br>
  <a href="#primeros-pasos">Primeros pasos</a> · <a href="#los-26-frascos">Guía de frascos</a> · <a href="#microscopio">Microscopio</a> · <a href="#servidor">Servidor</a> · <a href="#instalación">Instalación</a>
</p>

**¿Cuánto tardas en romper un bloque cuando tienes corrupción de Sculk?** Prueba uno de los 26 casos de Vitalis, consulta tu ficha y observa cómo cambian tus habilidades. Si juegas en compañía, otros jugadores pueden ver las gotas de sudor y escuchar los síntomas de tu personaje.

> [!WARNING]
> **Algunos casos pueden matar a tu personaje en supervivencia.** Antes de empezar, prepara una ficha clínica. Para cancelar la prueba, agáchate y haz clic derecho al aire con la ficha en la mano.

## Primeros pasos

Abre la pestaña **Vitalis** en creativo o combina los ingredientes en cualquier orden en la cuadrícula de supervivencia.

| Objeto | Cómo conseguirlo | Cómo se usa |
| :--- | :--- | :--- |
| ![Ficha](src/main/resources/assets/vitalis/textures/item/chart.png) **Ficha clínica** | Papel + palo | Clic derecho para ver gravedad, tiempo y penalizaciones. Agáchate al usarla para cancelar. |
| ![Catálogo](src/main/resources/assets/vitalis/textures/item/catalog.png) **Catálogo de pruebas** | Papel + pluma | Agáchate y haz clic derecho para pasar al caso siguiente. Suelta la tecla de agacharte y haz clic derecho para activarlo. |
| ![Frasco](src/main/resources/assets/vitalis/textures/item/case_sculk.png) **Frasco de prueba** | Pestaña Vitalis o recetas de abajo | Clic derecho al aire para activar el caso en tu personaje. Sustituye la prueba anterior. |
| ![Microscopio](src/main/resources/assets/vitalis/textures/item/microscope.png) **Microscopio** | Creativo o `/give @s vitalis:microscope` | Colócalo y haz clic derecho con la mano vacía para observar la muestra. |

**Tu primera prueba.** Combina papel y roca (`cobblestone`) para obtener la corrupción de Sculk. En supervivencia, usa el frasco y compara cuánto tardas en picar piedra con la misma herramienta al inicio y tras 45 segundos. Consulta la ficha para ver cuánto ha bajado tu velocidad de minado.

También puedes combinar papel con tierra para la fiebre del pantano o con pedernal para la cristalización del End. Los objetos de prueba son reutilizables.

## Los 26 frascos

Cada frasco **activa una enfermedad**. El vidrio, la tapa y el dibujo de la etiqueta ayudan a distinguir las muestras. En esta versión, la gravedad se consulta en la ficha clínica. El símbolo de una cruz tampoco indica que el frasco sea un remedio.

<p align="center">
  <a href="docs/Vitalis-frascos.png"><img src="docs/Vitalis-frascos.png" width="600" alt="Guía numerada de las 26 muestras de Vitalis. Los nombres y efectos se detallan en la tabla siguiente."></a>
</p>

<details>
<summary><strong>Consultar los 26 casos y sus penalizaciones en el orden de la imagen</strong></summary>

Los porcentajes indican la reducción máxima de cada atributo durante el caso principal. Un guion indica que ese atributo no se reduce directamente. La columna de curación incluye todas las fuentes que pasan por el evento de curación del juego.

| N.º | Caso | Movimiento | Minado | Vel. de ataque | Curación |
| ---: | :--- | ---: | ---: | ---: | ---: |
| 01 | Anemia ferropénica | 15 % | — | 15 % | 15 % |
| 02 | Apendicitis | 40 % | 20 % | 20 % | 55 % |
| 03 | Artritis reumatoide | 15 % | 30 % | 25 % | — |
| 04 | Asma | 25 % | 10 % | — | — |
| 05 | Bronquitis aguda | 10 % | 20 % | — | — |
| 06 | Varicela | 10 % | 15 % | — | — |
| 07 | Resfriado común | 5 % | — | — | — |
| 08 | Conjuntivitis | — | 8 % | 5 % | — |
| 09 | COVID-19 | 30 % | 25 % | 10 % | 30 % |
| 10 | Cristalización del End | — | — | 30 % | — |
| 11 | Gripe | 20 % | 20 % | 15 % | — |
| 12 | Gripe española de 1918 | 40 % | 50 % | 35 % | 80 % |
| 13 | Gastroenteritis | 10 % | — | — | 20 % |
| 14 | Gota | 35 % | — | — | — |
| 15 | Hipotiroidismo | 10 % | 15 % | — | — |
| 16 | Malaria | 30 % | 20 % | 20 % | 60 % |
| 17 | Enfermedad de Ménière | 25 % | 10 % | — | — |
| 18 | Migraña | — | 25 % | 15 % | — |
| 19 | Otitis media | — | 10 % | 10 % | — |
| 20 | Peste bubónica | 45 % | 30 % | 40 % | 100 % |
| 21 | Neumonía | 35 % | 30 % | 20 % | 65 % |
| 22 | Corrupción de Sculk | — | 30 % | — | — |
| 23 | Herpes zóster | 15 % | 15 % | 10 % | — |
| 24 | Sinusitis | — | 10 % | — | — |
| 25 | Cálculos renales | 35 % | 25 % | 10 % | — |
| 26 | Fiebre del pantano | 30 % | — | — | — |

- **Peste bubónica** puede reducir hasta seis corazones de vida máxima. Al recuperar la capacidad, los corazones quedan por rellenar.
- **Gripe, gripe de 1918 y COVID-19** pueden añadir una neumonía secundaria. Algunos casos de COVID-19 son asintomáticos.
- **Gastroenteritis** acelera el agotamiento. Algunos síntomas respiratorios interrumpen el sprint.

</details>

## Evolución de una prueba

A 20 ticks por segundo, cada prueba dura **2 min 15 s** de juego. El reloj se detiene al desconectarte. La leche puede quitar el icono temporalmente, pero el caso sigue activo.

| Inicio · 45 s | Fase aguda · 60 s | Recuperación · 30 s |
| :--- | :--- | :--- |
| Aparecen las primeras penalizaciones. | Los síntomas alcanzan su máxima intensidad o alternan entre crisis y alivio. | Las penalizaciones disminuyen y se retiran al terminar. |

La ficha indica **0** si no hay síntomas y **I–V** según la gravedad. Con el daño activado, el nivel V da cinco segundos de aviso antes de la primera pérdida de vida.

<details>
<summary><strong>Qué casos pueden alcanzar el nivel V</strong></summary>

Neumonía, apendicitis, peste bubónica, malaria, gripe de 1918 y algunos casos de COVID-19 o gripe complicada. El periodo crítico comienza cuando quedan 45 segundos. En supervivencia, el juego puede aplicar cinco pulsos de seis puntos de daño mágico, separados por dos segundos. Creativo y espectador quedan exentos de esos pulsos.

</details>

## Microscopio

**Encuentra las tres figuras con doble núcleo en una muestra de Sculk.** Empieza con 4× para orientarte, arrastra la muestra hasta que el objetivo quede en el centro y cambia a 10× o 40× para verlo de cerca.

Ajusta el enfoque con la rueda del ratón y haz clic en las anomalías. Las que aciertes quedarán doradas. Usa **Centrar muestra** si te pierdes y **− / +** para cambiar el tamaño de la ventana. Al cerrar el ocular se reinicia el puzle.

El microscopio funciona como minijuego independiente. En la versión actual los casos se activan manualmente. El diagnóstico mediante muestras, los contagios automáticos, los remedios y las cirugías siguen en desarrollo.

## Sonidos de los síntomas

La versión 0.4.4 incorpora 24 tomas para 14 síntomas y conserva las dos arcadas. Cuando hay varias tomas de un síntoma, Minecraft elige una al azar con la misma probabilidad. [Grabaciones y créditos](src/main/resources/VITALIS-SOUNDS.txt).

Cada caso tiene una combinación de dos o tres señales. El primer sonido aparece a los tres segundos si hay síntomas. El resfriado empieza con un estornudo, la bronquitis con tos profunda y el asma con un silbido. Los episodios sin síntomas permanecen en silencio.

Las señales físicas se escuchan hasta a 12 bloques. Solo el jugador afectado oye sus latidos, el zumbido, la presión de oído y el eco de Sculk. Activa los subtítulos de Minecraft para identificar los sonidos. El volumen individual depende de la categoría de jugadores.

En la gastroenteritis se sortea desde el principio entre ruido de estómago, jadeo y arcada sin repetir el último tipo. Cada arcada usa al azar una de dos grabaciones humanas con el mismo peso. El intervalo se calcula al sonar cada síntoma y se conserva aunque cambie la fase.

Cada pausa entre sonidos se sortea entre 30 y 120 segundos de juego inclusive, con la misma probabilidad para cada segundo en todas las fases. Una prueba completa con síntomas continuos tendrá entre 2 y 5 sonidos. Si aparece neumonía secundaria, los siguientes sonidos pasan al perfil respiratorio.

[Créditos de las grabaciones y licencias](src/main/resources/VITALIS-SOUNDS.txt)

## Servidor

Edita `vitalis-server.toml` en la configuración del mundo o del servidor. Los tres interruptores vienen activados. El ajuste adicional de volumen `symptomVolume` acepta valores de 0.0 a 1.0 y empieza en 0.75.

| Opción | Qué cambia al ponerla en `false` |
| :--- | :--- |
| `lethalCases` | Desactiva los pulsos de daño crítico. Se mantienen las penalizaciones y los riesgos del entorno. |
| `symptomSounds` | Silencia los sonidos de los síntomas. |
| `symptomParticles` | Oculta las gotas de sudor y las demás partículas de síntomas. |

## Instalación

1. Abre la última [compilación correcta de Vitalis 0.4.4](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml?query=branch%3Amain+is%3Asuccess) con una cuenta que tenga acceso al repositorio. Descarga el archivo **Vitalis** de la sección *Artifacts* y descomprime el ZIP.
2. Con el juego cerrado, sustituye la versión anterior por `vitalis-0.4.4.jar` en la carpeta `mods`. Para multijugador, instala la misma versión en el servidor y en los clientes.
3. Inicia Minecraft con NeoForge y busca la pestaña **Vitalis** en creativo.

Si el artefacto ha caducado, consulta las [compilaciones disponibles](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml) o compila el código con JDK 21.

<details>
<summary><strong>Compilación y recursos para desarrollo</strong></summary>

Ejecuta `./gradlew build` o `.\gradlew.bat build` en Windows. El JAR se genera en `build/libs`. Para iniciar el cliente de desarrollo, usa `./gradlew runClient`.

Los [objetos de inventario](src/main/resources/assets/vitalis/textures/item) tienen texturas PNG transparentes de 32 × 32 y los [efectos de estado](src/main/resources/assets/vitalis/textures/mob_effect) usan sus propios iconos. Cada objeto nuevo necesita una textura con el mismo identificador que su modelo. La curación se modifica mediante `LivingHealEvent`.

</details>

---

<p align="center"><strong>Vitalis · Un proyecto de Tonicah</strong><br>Las fases y penalizaciones son reglas de juego ficticias.</p>
