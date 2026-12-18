# Guía de Vitalis

[Volver al índice](../README.md) · [Hoja de ruta](../ROADMAP.md)

**¿Cuánto tardas en romper un bloque cuando tienes corrupción de Sculk?** Prueba una de las 13 enfermedades principales de Vitalis, consulta tu ficha y observa cómo cambian tus habilidades. Si juegas en compañía, otros jugadores pueden ver las gotas de sudor y escuchar los síntomas de tu personaje.

> [!WARNING]
> **Algunos casos pueden matar a tu personaje en supervivencia.** Antes de empezar, prepara una ficha clínica. Para cancelar la prueba, agáchate y haz clic derecho al aire con la ficha en la mano.

## Primeros pasos

Abre la pestaña **Vitalis** en creativo o combina los ingredientes en cualquier orden en la cuadrícula de supervivencia.

| Objeto | Cómo conseguirlo | Cómo se usa |
| :--- | :--- | :--- |
| ![Ficha](../src/main/resources/assets/vitalis/textures/item/chart.png) **Ficha clínica** | Papel + palo | Clic derecho para ver gravedad, tiempo y penalizaciones. Agáchate al usarla para cancelar. |
| ![Catálogo](../src/main/resources/assets/vitalis/textures/item/catalog.png) **Catálogo de pruebas** | Papel + pluma | Agáchate y haz clic derecho para pasar al caso siguiente. Suelta la tecla de agacharte y haz clic derecho para activarlo. |
| ![Frasco](../src/main/resources/assets/vitalis/textures/item/case_sculk.png) **Frasco de prueba** | Pestaña Vitalis o recetas de abajo | Clic derecho al aire para activar el caso en tu personaje. Sustituye la prueba anterior. |
| ![Microscopio](../src/main/resources/assets/vitalis/textures/item/microscope.png) **Microscopio** | Creativo o `/give @s vitalis:microscope` | Colócalo y haz clic derecho con la mano vacía para observar la muestra. |

**Tu primera prueba.** Combina papel y roca (`cobblestone`) para obtener la corrupción de Sculk. En supervivencia, usa el frasco y compara cuánto tardas en picar piedra con la misma herramienta al inicio y tras 45 segundos. Consulta la ficha para ver cuánto ha bajado tu velocidad de minado.

También puedes combinar papel con tierra para la fiebre del pantano o con pedernal para la cristalización del End. Los objetos de prueba son reutilizables.

## Catálogo de enfermedades

Cada frasco **activa una enfermedad**. El vidrio, la tapa y el dibujo de la etiqueta ayudan a distinguir las muestras. En esta versión, la gravedad se consulta en la ficha clínica. El símbolo de una cruz tampoco indica que el frasco sea un remedio.

**13 enfermedades principales y 2 complicaciones exclusivas.** El resfriado puede causar sinusitis u otitis media. La neumonía también puede aparecer por sí sola o como complicación de gripe o bronquitis. Las complicaciones comparten la plaza del caso principal.

Con migraña, la luz intensa acentúa un velo blanco en primera persona. Busca un lugar oscuro para aliviarlo mientras sigue el curso del caso. Puedes graduarlo con `firstPersonSymptomIntensity`.

<details>
<summary><strong>Ver los 13 frascos y sus penalizaciones</strong></summary>

Los porcentajes indican la reducción máxima de cada atributo durante el caso principal. Un guion indica que ese atributo no se reduce directamente. La columna de curación incluye todas las fuentes que pasan por el evento de curación del juego.

| Frasco | Caso | Movimiento | Minado | Vel. de ataque | Curación |
| ---: | :--- | ---: | ---: | ---: | ---: |
| ![asthma](../src/main/resources/assets/vitalis/textures/item/case_asthma.png) | Asma | 25 % | 10 % | — | — |
| ![bronchitis](../src/main/resources/assets/vitalis/textures/item/case_bronchitis.png) | Bronquitis aguda | 10 % | 20 % | — | — |
| ![chickenpox](../src/main/resources/assets/vitalis/textures/item/case_chickenpox.png) | Varicela | 10 % | 15 % | — | — |
| ![cold](../src/main/resources/assets/vitalis/textures/item/case_cold.png) | Resfriado común | 5 % | — | — | — |
| ![end](../src/main/resources/assets/vitalis/textures/item/case_end.png) | Cristalización del End | — | — | 30 % | — |
| ![flu](../src/main/resources/assets/vitalis/textures/item/case_flu.png) | Gripe | 20 % | 20 % | 15 % | — |
| ![gastroenteritis](../src/main/resources/assets/vitalis/textures/item/case_gastroenteritis.png) | Gastroenteritis | 10 % | — | — | 20 % |
| ![malaria](../src/main/resources/assets/vitalis/textures/item/case_malaria.png) | Malaria | 30 % | 20 % | 20 % | 60 % |
| ![migraine](../src/main/resources/assets/vitalis/textures/item/case_migraine.png) | Migraña | — | 25 % | 15 % | — |
| ![plague](../src/main/resources/assets/vitalis/textures/item/case_plague.png) | Peste bubónica | 45 % | 30 % | 40 % | 100 % |
| ![pneumonia](../src/main/resources/assets/vitalis/textures/item/case_pneumonia.png) | Neumonía | 35 % | 30 % | 20 % | 65 % |
| ![sculk](../src/main/resources/assets/vitalis/textures/item/case_sculk.png) | Corrupción de Sculk | — | 30 % | — | — |
| ![swamp](../src/main/resources/assets/vitalis/textures/item/case_swamp.png) | Fiebre del pantano | 30 % | — | — | — |

- **Peste bubónica** puede reducir hasta seis corazones de vida máxima. Al recuperar la capacidad, los corazones quedan por rellenar.
- **Gripe** puede añadir una neumonía secundaria durante la prueba.
- **Gastroenteritis** acelera el agotamiento. Algunos síntomas respiratorios interrumpen el sprint.

</details>

**Desarrollo y partidas antiguas.** Los operadores conservan los frascos de las dos complicaciones y las [ocho reservas](design/fase-01-catalogo.md#reservar-para-próximas-fases) mediante `/give`, por ejemplo `/give @s vitalis:case_otitis`. Para probar la complicación real, usa `/vitalis complication @s otitis` durante un resfriado agudo compatible. Antes de actualizar, [prueba una copia](design/contagios.md#actualizar-una-instalación-anterior).

## Evolución de una prueba

A 20 ticks por segundo, cada prueba dura **2 min 15 s** de juego. El reloj se detiene al desconectarte. La leche puede quitar el icono temporalmente, pero el caso sigue activo.

| Inicio · 45 s | Fase aguda · 60 s | Recuperación · 30 s |
| :--- | :--- | :--- |
| Aparecen las primeras penalizaciones. | Los síntomas alcanzan su máxima intensidad o alternan entre crisis y alivio. | Las penalizaciones disminuyen y se retiran al terminar. |

La ficha indica **0** si no hay síntomas y **I–V** según la gravedad. Con el daño activado, el nivel V da cinco segundos de aviso antes de la primera pérdida de vida.

<details>
<summary><strong>Qué casos pueden alcanzar el nivel V</strong></summary>

Neumonía, peste bubónica, malaria y gripe complicada entre los frascos del catálogo. El periodo crítico comienza cuando quedan 45 segundos. En supervivencia, el juego puede aplicar cinco pulsos de seis puntos de daño mágico, separados por dos segundos. Creativo y espectador quedan exentos de esos pulsos.

</details>

## Microscopio

**Encuentra las tres figuras con doble núcleo en una muestra de Sculk.** Empieza con 4× para orientarte, arrastra la muestra hasta que el objetivo quede en el centro y cambia a 10× o 40× para verlo de cerca.

Ajusta el enfoque con la rueda del ratón y haz clic en las anomalías. Las que aciertes quedarán doradas. Usa **Centrar muestra** si te pierdes y **− / +** para cambiar el tamaño de la ventana. Al cerrar el ocular se reinicia el puzle.

El microscopio funciona como minijuego independiente. En la versión actual los casos se activan manualmente. El diagnóstico mediante muestras, los contagios automáticos, los remedios y las cirugías figuran en la [hoja de ruta](../ROADMAP.md).

## Sonidos de los síntomas

Vitalis incluye 24 tomas para 14 síntomas, dos arcadas y tres variantes de acúfeno. Cuando hay varias tomas de un síntoma, Minecraft elige una al azar con la misma probabilidad. [Grabaciones y créditos](../src/main/resources/VITALIS-SOUNDS.txt).

Cada caso tiene una combinación de dos o tres señales. El primer sonido aparece a los tres segundos si hay síntomas. El resfriado empieza con un estornudo, la bronquitis con tos profunda y el asma con un silbido. Los episodios sin síntomas permanecen en silencio.

Las señales físicas se escuchan hasta a 12 bloques. Solo el jugador afectado oye sus latidos, el zumbido, la presión de oído y el eco de Sculk. Activa los subtítulos de Minecraft para identificar los sonidos. El volumen individual depende de la categoría de jugadores.

En la gastroenteritis se sortea desde el principio entre ruido de estómago, jadeo y arcada sin repetir el último tipo. Cada arcada usa al azar una de dos grabaciones humanas con el mismo peso. El intervalo se calcula al sonar cada síntoma y se conserva aunque cambie la fase.

Cada pausa entre sonidos se sortea entre 30 y 120 segundos de juego inclusive, con la misma probabilidad para cada segundo en todas las fases. Una prueba completa con síntomas continuos tendrá entre 2 y 5 sonidos. Si aparece neumonía secundaria, los siguientes sonidos pasan al perfil respiratorio.

[Créditos de las grabaciones y licencias](../src/main/resources/VITALIS-SOUNDS.txt)

## Servidor

Edita `vitalis-server.toml` en la configuración del mundo o del servidor. Los cuatro interruptores vienen activados. El ajuste adicional de volumen `symptomVolume` acepta valores de 0.0 a 1.0 y empieza en 0.75.

| Opción | Qué cambia al ponerla en `false` |
| :--- | :--- |
| `lethalCases` | Desactiva los pulsos de daño crítico. Se mantienen las penalizaciones y los riesgos del entorno. |
| `symptomSounds` | Silencia los sonidos de los síntomas. |
| `symptomParticles` | Oculta las partículas y las marcas faciales. |
| `symptomGestures` | Desactiva los gestos de tos, temblores y dolor abdominal. |

## Instalación

1. Abre la última [compilación correcta de Vitalis](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml?query=branch%3Amain+is%3Asuccess) con una cuenta que tenga acceso al repositorio. Descarga el archivo **Vitalis** de la sección *Artifacts* y descomprime el ZIP.
2. Con el juego cerrado, sustituye la versión anterior por `vitalis-<versión>.jar` en la carpeta `mods`. Para multijugador, instala la misma versión en el servidor y en los clientes.
3. Inicia Minecraft con NeoForge y busca la pestaña **Vitalis** en creativo.

Si el artefacto ha caducado, consulta las [compilaciones disponibles](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml) o compila el código con JDK 21.

<details>
<summary><strong>Compilación y recursos para desarrollo</strong></summary>

Ejecuta `./gradlew build` o `.\gradlew.bat build` en Windows. El JAR se genera en `build/libs`. Para iniciar el cliente de desarrollo, usa `./gradlew runClient`.

Los [objetos de inventario](../src/main/resources/assets/vitalis/textures/item) tienen texturas PNG transparentes de 32 × 32 y los [efectos de estado](../src/main/resources/assets/vitalis/textures/mob_effect) usan sus propios iconos. Cada objeto nuevo necesita una textura con el mismo identificador que su modelo. La curación se modifica mediante `LivingHealEvent`.

</details>

---

<p align="center"><strong>Vitalis · Un proyecto de Tonicah</strong><br>Las fases y penalizaciones son reglas de juego ficticias.</p>
