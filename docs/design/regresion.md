# Regresión de Vitalis · fase 01

## Cierre de la fase 01

**Completada el 18/12/2026 · Vitalis 0.5.3 · [PR #2](https://github.com/Tonicah/Vitalis/pull/2)**

| Comprobación | Resultado |
| --- | --- |
| Compilación y regresión de referencia en `ba0e2a9` | [Build #147](https://github.com/Tonicah/Vitalis/actions/runs/50245270162) ejecutó `bash gradlew build` con Java 21 y la tarea `:test`. 95 superadas, 0 fallidas y 0 omitidas. |
| Partida individual | Superadas las comprobaciones restantes, incluidos los modelos Classic y Slim, las integraciones y la migración de configuraciones. |
| Servidor dedicado y multijugador | Pospuestos: pruebas 46–48 y 89 y verificación de efectos en red. No bloquean la fase 02. |
| Alimentación y equipamiento | Superadas las pruebas 90–95 de estaciones, reglas personalizadas, copias, reinicios y desgaste. |

**Estado actualizado el 20/12/2026.** Validación manual individual completada según el cierre, con vestuario, alimentación y efectos visuales verificados. Las pruebas específicas de servidor dedicado y multijugador quedan pospuestas hasta una etapa más avanzada. Esta aclaración sustituye cualquier indicación anterior de que estaban superadas. Se conserva el historial de cada ronda y sus limitaciones; no constituye una ejecución nueva ni certificación exhaustiva. La adquisición natural sigue desactivada de fábrica.

## Registro de ejecución

Anotar por sesión la fecha, versión y commit, Minecraft, NeoForge, Java, mods y configuración, modo de juego, pasos, resultado esperado y observado, evidencia y estado (pasa, falla o pendiente). Repetir el recorrido básico y los apartados afectados por el cambio. Reservar la batería extensa para hitos.

## Mejoras 43-C y 43-D

18/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21. GitHub Actions ejecutó `bash gradlew build` con `:test` sin omisiones.

| Revisión | Ejecución | Resultado |
| --- | --- | --- |
| 863ab90 · Referencia | [#142](https://github.com/Tonicah/Vitalis/actions/runs/50242983717) | 89/89 |
| 49b092b · Riesgos y perfiles | [Rama #144](https://github.com/Tonicah/Vitalis/actions/runs/50244978007) y [PR #145](https://github.com/Tonicah/Vitalis/actions/runs/50244984337) | 95/95 en cada ejecución |

Se compararon los nombres con la referencia. Las 89 pruebas previas siguen presentes. La comprobación de conservación del archivo antiguo verifica ahora los bytes de la copia y la estabilidad del archivo convertido. Se añaden seis casos en `PreventionConfigTest`.

- Dos de cálculo cubren cuatro estaciones y ausencia de estación, reglas alimentarias, multiplicador global y conservación de los factores de las demás vías.
- Cuatro de configuración cubren equivalencia de los 17 perfiles de fábrica, desgaste por sección y excepciones tras codificar y decodificar, migración personalizada con dos reinicios y rechazo de la conversión de archivos inválidos o mixtos. No se ha ejecutado un cliente de Minecraft ni una conexión de red real.

### Últimas comprobaciones manuales

Usar una copia de la partida. Guardar los JSON originales. Anotar Build, versiones de los mods, configuración y capturas. Activar la adquisición únicamente en la copia, con multiplicador global 1, sin inmunidad de prueba y con plaza libre. Para las comprobaciones de desgaste usar objetos sin encantamientos. Registrar cada resultado por separado.

| Prueba superada | Acción | Resultado esperado |
| --- | --- | --- |
| 90 · Estaciones | Con Serene Seasons, comer pollo crudo en primavera, verano, otoño e invierno. Verificar la estación activa antes de cada intento y recuperar la elegibilidad si se produce un caso. | Con las reglas de fábrica, 8 % en cada intento. Comparar la probabilidad en DEBUG, no el número de casos. No aparece un factor de estación en ese sorteo. |
| 91 · Otras vías | Comparar una misma exposición ambiental con factor estacional distinto en verano e invierno, igualando equipo, bioma y demás factores. Repetir el consumo sin Serene Seasons. | La vía ambiental conserva su factor y el pollo sigue al 8 %. |
| 92 · Alimentos | En la copia, probar una asignación personalizada, beicon de Farmer's Delight con la integración activa, una manzana y un comestible sin clasificación. | Se respetan los valores personalizados y el 4 % del beicon de fábrica. Los dos últimos conservan el sorteo previo. |
| 93 · Migración | Partir de un archivo antiguo con límite personalizado, una prenda, un ID externo y una etiqueta. Guardar un original para comparar, arrancar y reiniciar dos veces. | Copia idéntica al original, una sola conversión, cuatro secciones, porcentajes y excepciones intactos. Verificar también el arranque limpio en otra copia. |
| 94 · Desgaste predeterminado | Con gorro de lana y peto de cuero, observar una prevención por frío en DEBUG. Comparar durabilidad antes y después. | Solo el gorro pierde un uso cuando contribuye. Caminar o recibir una evaluación sin prevención no causa este desgaste. |
| 95 · Excepciones | Poner `wearOnPrevention` en falso para el gorro y verdadero para el peto. Reiniciar y repetir. Probar una etiqueta con un objeto sin perfil exacto y después con uno que sí lo tenga. | Solo se desgasta el peto al contribuir. El ID prevalece sobre la etiqueta. El perfil del cliente coincide con el servidor. |

Restaurar las opciones de la copia al terminar. Las comprobaciones individuales anteriores quedaron confirmadas en el cierre.

## Mejora 43-B

18/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21. GitHub Actions ejecutó `bash gradlew build` y la tarea `:test` en cada revisión, sin omisiones.

| Revisión | Ejecución | Resultado |
| --- | --- | --- |
| 0497b42 · Referencia | [#136](https://github.com/Tonicah/Vitalis/actions/runs/50241942763) | 83/83 |
| 4bce65d · Formato simplificado | [Rama #138](https://github.com/Tonicah/Vitalis/actions/runs/50242525286) y [PR #139](https://github.com/Tonicah/Vitalis/actions/runs/50242532592) | 88/88 |
| 643c6aa · Excepciones en perfiles anteriores | [Rama #140](https://github.com/Tonicah/Vitalis/actions/runs/50242832904) y [PR #141](https://github.com/Tonicah/Vitalis/actions/runs/50242838986) | 89/89 |

Se mantienen las 83 pruebas anteriores, adaptando el caso de coexistencia de archivos para comprobar las dos copias y la prioridad del independiente. Seis pruebas nuevas cubren el formato limpio, propagación de riesgos, coincidencias ordenadas con ambos valores de `migrateLegacyBalance`, reglas personalizadas o suprimidas, rechazo de archivos inválidos y excepciones iguales a un valor histórico. Se verifican las decisiones de selección de Farmer's Delight con la integración simulada, etiquetas y alimentos seguros o desconocidos.

**Validación individual completada y verificada.** Protocolo histórico: En una copia, anotar la regla efectiva de un alimento personalizado y uno de Farmer's Delight antes de actualizar. Comprobar la copia de seguridad y el [formato nuevo](contagios.md#configuración-de-alimentos). Reiniciar dos veces y comparar las reglas. Probar un cambio de `raw_meat` en dos alimentos y un ID asignado a `safe`. Confirmar que al comer un alimento seguro o sin clasificar se conserva el último sorteo. Validación alimentaria individual confirmada en la revisión del 20/12/2026.

## Correcciones 42–43

18/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · GitHub Actions. En las revisiones indicadas se ejecutó `bash gradlew build` con `:test` y sin omisiones.

| Revisión | Build | Resultado |
| --- | --- | --- |
| 1a46bbc · Referencia | [#127](https://github.com/Tonicah/Vitalis/actions/runs/50239170240) | 73/73 |
| c717359 · Vestuario | [#129](https://github.com/Tonicah/Vitalis/actions/runs/50239719919) | 76/76 |
| 4149eb0 · Ambas correcciones | [Rama #130](https://github.com/Tonicah/Vitalis/actions/runs/50239950876) y [PR #131](https://github.com/Tonicah/Vitalis/actions/runs/50239958467) | 83/83 en cada ejecución |

**42.** La pernera original iba de −2,1 a +1,9 en X. No cubría la capa exterior de la skin. Las dos piernas usan ahora cajas centradas, con una caña más ancha que la pernera y una suela que cubre su extremo. Se ajustaron también la bufanda, los cuellos, el torso, la capucha y los puños. Tres pruebas comprueban dimensiones de piernas, botas, mangas y guantes en ambos lados, incluidas las mangas Slim, y opacidad del atlas en las regiones de piernas. No se renderizan fotogramas.

**43.** Siete pruebas con archivos temporales cubren instalación limpia, perfiles antiguos con migración activada y desactivada, prioridades, reglas condicionales, copia del original, conservación de claves ajenas, archivo independiente previo, reinicios y rechazo de entradas inválidas. Se conserva la batería anterior de selección y sorteos. No se simularon fallos físicos de disco.

### Validación individual y protocolo histórico de las correcciones

En la ronda original se confirmó la corrección de prendas y la creación de `vitalis-food.json` con `balanceProfile: 2`, sin evidencia detallada de cada combinación ni de cada migración. Tras revisar el archivo se aprobó [43-B: formato simplificado](fase-01-cierre.md#43-b--formato-simplificado-de-la-configuración-alimentaria), implementado posteriormente. El vestuario, los modelos Classic y Slim y la configuración alimentaria se consideran verificados según el cierre y la revisión del 20/12/2026. Se conserva el protocolo histórico:

1. Repetir 83 en Classic y Slim. Aislar pantalones y cada bota, combinar ambos y revisar de lado y por detrás. Probar también el traje biológico por piezas y completo, y la bufanda con cada chaqueta. Comprobar cintura, cuello, hombros, puños, rodillas y suelas en primera y tercera persona, caminando, agachado, nadando y girando la cabeza. Repetir con armadura vanilla y visibilidad Curios activada y desactivada. Registrar capturas y versiones.
2. En una copia con JSON combinado, anotar una categoría propia, una probabilidad modificada y una regla condicional. Reiniciar dos veces. Verificar la copia, la separación de claves y el mismo resultado de selección en ambos arranques. Probar también con un archivo independiente previo y comprobar que permanece intacto. Seguir la [guía de recuperación](contagios.md#configuración-de-alimentos).
3. Las comprobaciones individuales restantes de 72–88 se cerraron según la validación manual comunicada. Las pruebas 46–48 y 89 se reservan para la batería específica de multijugador.

## Equipamiento 01-B

18/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · GitHub Actions · `bash gradlew build`

| Revisión | Resultado automático |
| --- | --- |
| [#117 · 64245d1](https://github.com/Tonicah/Vitalis/actions/runs/50228722272) | Referencia 65/65. |
| [#119 · b884f5b](https://github.com/Tonicah/Vitalis/actions/runs/50230409240) | Falló la compilación de RegressionTest por la nueva firma de Exposure. No se ejecutaron pruebas. |
| [#121 · d479273](https://github.com/Tonicah/Vitalis/actions/runs/50230532756) | Adaptada la construcción en la prueba sin cambiar sus aserciones. Build correcto y 71/71. |
| [#123 · 421313b](https://github.com/Tonicah/Vitalis/actions/runs/50230851798) | Build correcto. `:test` ejecutada, 73/73, cero omisiones. Avisos de API obsoleta en DebugOverlay y VisionOverlay. |

La batería comprueba los cuatro porcentajes de conjuntos, límites, clasificaciones, selección de contribuyentes, prioridad de máscaras, convivencia con el traje, perfiles externos y heredados, recursos de inventario y paridad de 335 claves. La revisión de datos contrastó las cantidades de las once recetas nuevas con el diseño. Ninguna de estas comprobaciones ejecuta una partida ni certifica que Curios cargue los datos o dibuje los modelos.

### Pruebas 79–89 · protocolo de Minecraft

Protocolo de la ronda original; consultar el cierre para el estado vigente. Conservar las pruebas 72–78 y los casos anteriores sin evidencia. Usar copias de mundo separadas, primero sin Curios y después con él. Anotar versión de Curios, resto de mods, idioma, configuración y captura de cada resultado. Usar supervivencia, permiso 2 y monitor DEBUG. Comprobar primero que una instalación limpia tiene la adquisición natural deshabilitada. Para los sorteos activarla solo en la copia, sin inmunidad de prueba ni protección temporal. Aislar una vía y una condición por vez, aumentar solo su probabilidad en la copia si hace falta y restaurar después. Un frasco o un comando de infección no sustituye al sorteo.

| N.º | Pasos y resultado esperado |
| --- | --- |
| 79 | Fabricar las 13 prendas con los materiales de [la tabla](fase-01-equipamiento.md#3-catálogo-básico-aprobado). Verificar iconos, durabilidad inicial, dos recetas antiguas y ausencia de bonificación de combate nueva. |
| 80 | Sin Curios, probar casco, rostro, torso, piernas y botas en armadura. La bufanda informa de que requiere Curios. Comparar mano, mochila y pieza equipada en DEBUG. |
| 81 | Con Curios, equipar las seis zonas y armadura normal a la vez. Comprobar que se mantienen otros accesorios y sus capacidades. Alternar cada ojo por separado y comprobar que la protección no cambia. Probar también el espacio cosmético sin prenda funcional. |
| 82 | Abrir una copia con mascarilla usada en head. Comparar ID, daño y cantidad antes y después de guardar y reconectar. Añadir otra en face y otra en casco. Solo cuenta face. Retirarla y comprobar que vuelve a contar head. |
| 83 | En tercera persona probar ambos tipos de brazos, giro de cabeza, caminar, agacharse y nadar. Revisar malla, pompón, bufanda, cañas, capucha, guantes, visor y unión entre pantalones y botas. Repetir con armadura y revisar primera persona. |
| 84 | Aislar calor, frío, lluvia e insectos. Comprobar respectivamente 74 %, 84,4 %, 83,75 % y 82,5 % por factor. Contrastar riesgos y corte con el mismo sorteo. Probar límite 70 % y restaurar 95 %. |
| 85 | En pantano, manglar y jungla distinguir malaria de fiebre del pantano. Repetir en agua fuera de pantano. Velo y chaqueta reducen insectos, vadeo reduce agua y pantano una sola vez. Mascarilla solo en respiratorio o minería. |
| 86 | Registrar durabilidad antes y después de fallo natural, adquisición y prevención. Solo la prevención descuenta un punto de cada participante. Combinar frío y lluvia, comprobar última prevención, rotura, guardado y reconexión. Caminar y recibir daño con ropa cotidiana no deben consumir usos. |
| 87 | Probar ID y dos etiquetas de un mod, objeto no dañable, desgaste externo apagado y encendido, ID ausente, perfil erróneo y archivo anterior personalizado. Reiniciar y comprobar prioridad, avisos, porcentajes y conservación de originales. |
| 88 | Alternar es_es y en_us. Revisar tooltips, cinco secciones de DEBUG, último riesgo y desgaste, Serene Seasons y Farmer’s Delight con y sin los mods. Repetir alimentación segura, inmunidad, minería y traje biológico. |
| 89 | En servidor dedicado con dos clientes, usar porcentajes distintos de la configuración local. Verificar que manda el servidor, cada observador ve los cambios de visibilidad y equipo, rotura y reconexión sin duplicaciones. Repetir sin Curios. No sustituye a 46–48. |

## Validación individual tras 01-B

18/12/2026 · Vitalis 0.5.3. Se registraron estos resultados en partida individual durante la ronda 72–88. El commit/JAR exacto y la versión de Curios no se registraron durante esta sesión. Referencia automática anterior: Build #123, 73/73; no constituye una nueva ejecución. Se distinguen las confirmaciones manuales, capturas y supuestos no comprobados. Los resultados de la ronda son históricos; consultar el estado actualizado en el cierre.

| Test | Resultado comunicado y alcance |
| --- | --- |
| 72 | Conforme con carga, inventarios, objetos y reconexión de la copia. No se detallaron avisos de registros ni todas las plazas antiguas. |
| 73 | Conforme con catálogo y pestaña creativa de 13 principales. No se documentó la reserva por comando ni la selección antigua por índice. |
| 74 | Confirmó el recorrido de cold agudo con sinusitis y otitis forzadas, ficha, DEBUG y recuperación. No quedó registrado el valor efectivo del multiplicador automático. |
| 75 | Confirmó funcionamiento alimentario con los alimentos de referencia. Se acordó separar el JSON de alimentos. No se documentó una prueba de conflicto explícito de ID/etiquetas ni alimento sin clasificar. |
| 76 | Confirmó los mensajes de muerte específicos y remitió a pruebas previas de muerte. No se repitió íntegramente el recorrido bilingüe, frasco y caso superviviente en esta revisión. El límite no letal es del asma, no de la neumonía. |
| 77 | Fotosensibilidad comprobada. No se registró una repetición de todos los niveles de luz ni del ajuste de intensidad. |
| 78 | Confirmación general de conservación de configuraciones; sin detalle de todos los perfiles antiguos y reservas. |
| 79 | Confirmó catálogo, iconos, recetas, fabricación, durabilidad y textos de las 13 prendas; los modelos vestidos se valoraron por separado. |
| 80 | Confirmó carga y funcionamiento sin Curios, alternativas vanilla, equipo y DEBUG. No se documentó específicamente la exclusión de la bufanda ni cada comparación con objetos transportados. |
| 81 | Confirmó seis ranuras, coexistencia con armadura, visibilidad, protección y ausencia de doble cómputo en el recorrido guiado. Falta evidencia del espacio cosmético y de otros accesorios. |
| 82 | Confirmó comprobación de mascarillas, equipamiento, durabilidad y 50/85 %. El caso detallado de prioridad entre face, head y casco y su persistencia no quedó documentado. |
| 83 | **Falló en esta ronda (corregido y verificado después).** Capturas de skin Slim: cobertura incompleta y solapamientos en pantalones, botas y traje biológico. Posibles intersecciones en cuello, puños y cintura. Corrección 42; repetir ambos tipos de modelo, combinaciones y animaciones. |
| 84 | **Parcial en esta ronda (cerrado después).** Capturas: chaqueta transpirable 60 %, gorro más bufanda más abrigo 79,2 %, impermeable 75 %, velo más chaqueta 82,5 %. No se completaron los conjuntos de calor, frío y lluvia ni el límite del 70 %. |
| 85 | Capturas en pantano, invierno, supervivencia: malaria 0,005 % antes y 0,000875 % con 82,5 % de insectos; fiebre del pantano 0,005 % antes y 0,002 % con botas de vadeo al 60 %; riesgo conjunto 0,0029 % redondeado con ambos. Mascarilla sola: 0 % de reducción frente a malaria y pantano. Diferenciación principal comprobada. Faltan manglar, jungla y agua fuera de pantano. |
| 86 | Confirmó desgaste al evitar malaria con velo y chaqueta tras elevar temporalmente la probabilidad en el JSON. No se documentaron negativos, contagio pese al equipo, rotura, reconexión o desgaste por combate. |
| 87 | Confirmó perfil externo por ID de peto de hierro al 60 % frente al frío, en DEBUG y tooltip, sin desgaste adicional configurado. Faltan prioridad entre etiquetas, objeto no dañable, errores y migración específica. |
| 88 | Confirmó inglés y español, nombres, descripciones y nueva sección Equipo. Integraciones y regresión detallada quedan en el protocolo anterior. |
| 89 | Aplazado junto con 46–48. |

Durante la sesión se indicó modificar temporalmente probabilidades de pantano/malaria, intervalos de escaneo y el perfil del peto de hierro. Se recordó restaurar originales; no se certificó que se restauraran. La propuesta de un selector de último sorteo por vía fue descartada: conservar DEBUG tal como está.

[Especificación de las correcciones 42–43](fase-01-cierre.md): geometría y separación alimentaria. No repetir pruebas ya confirmadas sin motivo; conservar y completar los supuestos no cubiertos cuando corresponda.

## Mejoras 39–41

18/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · GitHub Actions · `bash gradlew build`

| Revisión | Resultado automático |
| --- | --- |
| [cc673cc](https://github.com/Tonicah/Vitalis/actions/runs/50178559358) | Referencia 60/60 |
| [7b65c1d](https://github.com/Tonicah/Vitalis/actions/runs/50179822660) | 64/65. El escenario de cadencia pasó a usar sinusitis y la aspiración seguía disponible a los 32 s. |
| 9d840f2 | [Rama](https://github.com/Tonicah/Vitalis/actions/runs/50180046192) y [PR](https://github.com/Tonicah/Vitalis/actions/runs/50180061077) con 65/65 en cada ejecución. Tarea `:test` ejecutada, cero omisiones. |

La prueba aísla el estornudo y verifica que vuelve a estar disponible al segundo 33 tras emitirse al 3. Se comprueban prioridades por ID y etiqueta, reglas heredadas, categorías inválidas, omisiones sin perder el sorteo, 13 principales, 2 exclusivas y 8 reservas, retirada de tres IDs, limpieza NBT, complicaciones, pesos activos, atribución del pulso, cancelación, coexistencia, 297 claves bilingües y cálculo y transmisión codificada de la intensidad del velo. Las pruebas usan datos en memoria. No reproducen la carga de inventarios, el evento real de muerte ni el renderizado.

### Protocolo histórico de partida individual (72–78)

Protocolo histórico de la ronda 72–78; la validación individual quedó cerrada posteriormente.
Usar una copia, permiso 2 y el mismo JAR en cliente y servidor. Para comprobar adquisición, habilitarla solo en la prueba, en supervivencia, sin protecciones temporales.

| N.º | Pasos y resultado esperado |
| --- | --- |
| 72 | Abrir una copia anterior con casos, frascos y cofres. Registrar avisos de NeoForge. Verificar que no queda ninguna plaza huérfana ni se sustituyen IDs. Guardar y volver a entrar. |
| 73 | Recorrer catálogo y pestaña Vitalis. Contar 13 principales. Probar una reserva por `/give` y comprobar que la selección antigua muestra el nuevo ID antes de activar. |
| 74 | Forzar sinusitis y otitis en resfriados agudos separados, con multiplicador de complicación automática a cero. Comprobar ficha, DEBUG y liberación al recuperarse. |
| 75 | Clasificar un alimento instalado, superponer etiquetas y comprobar una sola regla en DEBUG. Probar un alimento seguro y otro sin clasificar. Debe conservarse el sorteo anterior. Repetir con Farmer’s Delight y estación activa. |
| 76 | Probar neumonía V junto con asma. Comprobar el mensaje en español e inglés, el caso superviviente y la protección. Repetir con muerte externa y con un frasco crítico. |
| 77 | Con `/vitalis infect @s migraine 300 4 acute`, alternar oscuridad, antorchas y sol. Verificar blanco sin rojo, alivio sin curación y ajuste de intensidad a cero. |
| 78 | Reiniciar con perfil anterior personalizado y revisar que se conservan los valores válidos, sin reactivar descartadas, reservas ni recaídas de estas. |

## Regresión automática de los ajustes 33–38

17/12/2026 · Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

- [Referencia 8a54cc9](https://github.com/Tonicah/Vitalis/actions/runs/50167804296) con 53/53. La [comparación con eecf8ad](https://github.com/Tonicah/Vitalis/compare/eecf8ad...8a54cc9) solo muestra tres documentos modificados tras la reversión.
- [f88a4ff](https://github.com/Tonicah/Vitalis/actions/runs/50168803773) pasó 60/60. Al reforzar la prueba de historial, [f050d6c](https://github.com/Tonicah/Vitalis/actions/runs/50169061156) pasó 59/60. La aserción exigía que tampoco cambiase el detalle del nuevo sorteo. Se corrigió para exigir el nuevo detalle y conservar íntegro el contagio anterior.
- [6c292f7 en la rama](https://github.com/Tonicah/Vitalis/actions/runs/50169251820) y [PR #2](https://github.com/Tonicah/Vitalis/actions/runs/50169264942) pasaron `bash gradlew build` con `:test` ejecutada, 60/60 en cada ejecución, sin fallos ni omisiones.

La batería comprueba los 20 valores alimentarios, la migración de perfiles y la exclusión, los cortes de riesgo, el argumento booleano, el bloqueo de positivos frente a negativos y prevención, la copia NBT, el historial, los colores, la escala del estornudo, los límites del daño y la selección del pulso en ambos órdenes. Se mantiene la paridad de 297 claves y sus parámetros. La selección de la escala se prueba en memoria. El renderizado, los eventos de daño reales y la persistencia en disco requieren partida.

## Validación individual 49–64

Resultados históricos anteriores a la reducción del catálogo y a los ajustes definitivos de alimentación.
17/12/2026, Vitalis 0.5.3, Build #89, eecf8ad. Se registraron 16/16 pruebas satisfactorias en un mundo individual. Los resultados son observaciones manuales, no medición exhaustiva ni nueva ejecución automatizada.

| Test | Resultado comunicado y alcance |
| --- | --- |
| 49–52 | Seis comandos ingleses, autocompletado de IDs/fases, infección con argumentos y rechazo de argumentos inválidos. |
| 53–54 | Cambio español/inglés británico (respaldo inglés), DEBUG, objetos e interfaces. No se probó cada idioma de Minecraft. |
| 55 | Intervalos 5 s de proximidad/entorno, 10 s espontáneo personalizado; repetición correcta. |
| 56 | Espontánea 0,033% en primavera por conjuntivitis ×2; sorteo negativo. |
| 57 | Manzana 0,05%, zanahoria 0,1%, pollo 8%, carne podrida 25%, ojo de araña 15%, cerdo y carne picada de Farmer's Delight 4%, cocinado sin sorteo. Ojo inicialmente excluido por gastroenteritis activa, no bug. |
| 58–59 | Resfriado de 100 s con sinusitis, recuperación e inmunidad; otitis forzada con una sola plaza, pausa general y alimentación activa. |
| 60–61 | Muerte externa conserva el caso; muerte directa por asma V termina solo el asma y conserva resfriado III, inmunidad anterior y protección de daño. Este resultado corresponde al comportamiento anterior a mejora 38. |
| 62 | Traje 80/50/50 y 95% conjunto; mascarillas 50% y 85%; migraña no afectada. No se midió desgaste. |
| 63 | Farmer's Delight activo, primavera/invierno, gripe ×3, bronquitis ×2,5, conjuntivitis ×0,5 en invierno. No se probaron todas las configuraciones de mods. |
| 64 | Efectos visuales de las cuatro enfermedades indicadas, desaparición al curar y compatibilidad básica con HUD/DEBUG, verificados en partida individual. |

## Validación individual 65–71

Resultados históricos; los porcentajes alimentarios se sustituyeron en 39–43-C.
17/12/2026 · Vitalis 0.5.3 · [Build #101](https://github.com/Tonicah/Vitalis/actions/runs/50169500059), `f00ed59`. Se registraron siete comprobaciones satisfactorias en partida individual. Resultados manuales declarados; no constituyen una ejecución automática nueva.

| Test | Resultado comunicado y alcance |
| --- | --- |
| 65 | Inmunidad absoluta activada en General y no adquisición al comer. No se confirmó por captura un positivo bloqueado ni persistencia, permisos o desgaste. |
| 66–67 | Carne cruda 2 %, pollo 4 %, ojo de araña 25 %, carne podrida 40 % y rollo de salmón de Farmer's Delight 1 % durante invierno (×0,5). Se observaron niveles bajo, moderado y crítico. Otros alimentos se probaron con resultado satisfactorio; no se documentaron todos los resultados ni el tramo alto. |
| 68 | Complicación: Sinusitis en morado, integrada en el caso de resfriado. Mensaje de resolución verificado. |
| 69 | Validación satisfactoria del tamaño reducido de las partículas del resfriado. No se midió la cadencia ni la cantidad. |
| 70 | Se verificó el comportamiento no letal de asma V en partida tras desactivar la regeneración. |
| 71 | Se verificó la muerte por neumonía conservando el asma y la protección al reaparecer. Se detectó un mensaje genérico de muerte mágica, pendiente de mejora 40. |

El [cambio 39–41](fase-01-catalogo.md) se comprueba por separado. Los casos sin evidencia o verificación específica no se consideran certificados; se conservan los recorridos detallados y las pruebas multijugador pospuestas.

## Repetición en Minecraft tras 33–38

Recorrido ampliado: parcialmente comprobado en 65–71; protocolo histórico anterior al cierre individual. Usar una partida de pruebas, permiso 2 y supervivencia. Para adquisición, habilitarla expresamente y esperar a que terminen las protecciones. Anotar temporada, multiplicadores, versión del perfil y mods.

1. Repetir 57 con perfil nuevo, anterior y personalizado. Verificar los porcentajes base de [33](fase-01-ajustes-finales.md), etiquetas y equivalentes de Farmer’s Delight. Al consumir fruta, verdura o platos cocinados, el último sorteo debe permanecer intacto. Comprobar la escala sobre la probabilidad final.
2. Probar `/vitalis testimmunity @s true` con un contagio previo en el historial y plaza libre. Distinguir negativo, prevención por equipo y positivo bloqueado. Revisar desgaste, inmunidades normales, plazas y comando manual. Reconectar y reaparecer, comprobar General y desactivar con `false`. Verificar rechazo sin permiso.
3. Repetir 58–59 en español e inglés. Seguir sinusitis hasta su resolución y comparar estornudos de resfriado, sinusitis aislada y ambos a la vez. Comprobar tamaño, color, cadencia y ausencia de duplicados.
4. Repetir 60–61 con daño crítico habilitado, sin regeneración ni protección temporal. Usar `/vitalis infect @s asthma 300 5 acute`. Esperar pulsos de hasta 6 cada 10 s sin bajar de 1. Comprobar muerte externa, luego simultaneidad con `/vitalis infect @s pneumonia 300 5 acute` en ambos órdenes. Solo debe haber un pulso y la muerte directa por neumonía debe conservar el asma. Comprobar la protección al reaparecer.

Las pruebas 46–48 de servidor dedicado y multijugador siguen pospuestas.

## Idiomas y comandos

Vitalis 0.5.3 · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · 17/12/2026

El [Build de partida](https://github.com/Tonicah/Vitalis/actions/runs/50141401737) reutilizó `:test`. La [referencia b8b3405](https://github.com/Tonicah/Vitalis/actions/runs/49948208569) ejecutó 48/48 con los mismos fuentes, recursos y pruebas. Entre las dos revisiones solo cambió documentación.

[79425d2](https://github.com/Tonicah/Vitalis/actions/runs/50144461621) pasó `bash gradlew build` con `:test` ejecutada, 53/53 sin fallos ni omisiones. Se adaptaron las aserciones de sintaxis e historial y se añadieron cinco pruebas. Tras reutilizar los componentes del microscopio, [6657558](https://github.com/Tonicah/Vitalis/actions/runs/50144707649) volvió a ejecutar 53/53 sin fallos ni omisiones. Persisten los avisos de API obsoleta de NeoForge en el registro de capas.

- Brigadier comprueba el árbol, los niveles de permiso 1 y 2, argumentos opcionales, límites de inmunidad, sugerencias de los 26 IDs y fases válidas e inválidas. No se ejecutan acciones sobre un jugador real.
- Los dos JSON contienen 293 claves con los mismos parámetros. Se comprueban las claves de fase y de las 26 enfermedades, el nombre del resfriado en los dos idiomas, la distinción entre un ID técnico y un nombre traducible, colores y corte por filas. No se mide cobertura de líneas ni se simula el renderizado.

**Validación en Minecraft · protocolo histórico de ambos idiomas (cerrada en solitario)**

1. Comprobar el valor de fábrica `enableNaturalAcquisition = false`. Con permiso 2, probar Tab tras `/vitalis`, el jugador, la enfermedad y el grado. Ejecutar `/vitalis infect @s cold 300 3 acute`. Comprobar mensajes de éxito y error, duplicados, grado 6 y una fase inválida. Comparar `/vitalis cure @s` con `/vitalis recover @s cold` en casos distintos. Consultar `/vitalis status @s` antes y después de `/vitalis immunity @s cold 60`.
2. Revisar General, Riesgos, Enfermedades y Sorteos. Probar frasco, caso natural, complicación, inmunidad, equipo y barras. Para observar candidatos, omisiones, prevención y último contagio, usar un mundo de prueba con adquisición habilitada temporalmente. Seguir los pasos de [evolución](contagios.md#pruebas-de-evolución-con-permiso-2).
3. Cambiar entre Español (España) e English (US) sin retirar el monitor. Verificar traducción inmediata de las filas y del historial, colores, porcentajes, posición, escala, opacidad y navegación. Abrir chat, pausa e inventario y verificar que se dibuja una vez. Desactivar o retirar el monitor y comprobar que desaparece.
4. Revisar ficha, catálogo, avisos de frascos y microscopio, incluidos el enfoque, el recuento y la nueva muestra. Comprobar que los textos caben en la interfaz.

Las comprobaciones individuales se cerraron posteriormente. Las pruebas 46–48 de servidor dedicado y multijugador se mantienen pospuestas, incluida la comprobación de dos clientes con idiomas distintos y la privacidad del monitor.

## Equilibrado y mejoras 27–30 · 17/12/2026

Java 21, Minecraft 1.21.1, NeoForge 21.1.268 y Vitalis 0.5.3. GitHub Actions ejecutó `bash gradlew build` con `:test` y generó el JAR. Recuento de resultados JUnit del trabajo Build, sin reutilizar `:test`.

| Revisión | Resultado | Alcance |
| --- | --- | --- |
| [1b09c71 · #72](https://github.com/Tonicah/Vitalis/actions/runs/49946524821) | 36/36 | Referencia anterior al equilibrado |
| [f193f30 · #74](https://github.com/Tonicah/Vitalis/actions/runs/49947920822) | 47/47 | 36 conservadas con la suma actualizada y 11 nuevas |
| [b8b3405 · #76](https://github.com/Tonicah/Vitalis/actions/runs/49948208569) | 48/48 | Añadido el árbol de argumentos de Brigadier. Cero fallos y cero omisiones |

**Cobertura efectiva de las 12 pruebas nuevas**

- Reglas de las 26 enfermedades, distribución por categoría, incubación, duración nominal, inmunidades, pesos espontáneos, proximidad, entorno, minería, comida, precisión y cortes diminutos con protección. Intervalos antiguos y personalizados, lectura de perfil explícito y exclusión de migración. El perfil anterior cargado en memoria produce las mismas reglas que el nuevo. Se usan recursos y configuración en memoria, sin abrir la instalación del jugador.
- Sintaxis de Brigadier desde el argumento enfermedad, con y sin opcionales, y rechazo de números inválidos. En el motor se prueban variación con semilla fija, plazos mínimos, inicio directo, grados restringidos, plazas, una sola decisión de complicación, escala y saturación. La suite previa cubre desactivación y asintomáticos.
- Finalización del principal crónico y de un caso con secundaria, identidad de estado ajeno, coexistencia, historial, inmunidad, recaída y plazo tras reaparecer en NBT. Se invoca la lógica de finalización directamente. No se genera un evento de muerte real.
- Cálculo de barras, nombres y formato de estados de integración. No se cargan los mods opcionales ni se dibuja el HUD. No se mide cobertura de líneas, rendimiento o incidencia real en partida.

### Protocolo histórico de validación individual (27–30)

Protocolo histórico anterior al cierre individual; véase el estado actualizado al inicio del registro.
1. En copias separadas usa reglas nuevas y [anteriores](contagios.md#actualizar-una-instalación-anterior) con un ajuste propio. Verifica los originales, el registro 5/5, un intervalo personalizado y la exclusión de migración. Habilita la adquisición solo en la copia. Sin modificadores y con las doce candidatas elegibles, comprueba 0,03 % espontáneo. Revisa equipo, profundidad, comida y pausas por plaza.
2. Prueba los [cuatro formatos del comando](contagios.md#pruebas-de-evolución-con-permiso-2), sugerencias, permiso insuficiente, duplicado, fase desconocida y grado V en cold. Con 300 s en agudo comprueba 225 s hasta recuperación, sin segundo sorteo ni falso contagio. Guarda, carga y compara plazos. Observa ambas barras crecer con los segundos restantes en descenso.
3. En supervivencia con daño crítico y simultaneidad activados, inicia neumonía V aguda y otro caso leve. Deja que el pulso resulte fatal. Comprueba el otro caso, historial, ausencia de nueva inmunidad y de protección general, y 120 s de protección de daño. Repite con neumonía secundaria, muerte externa tras un pulso no fatal, frasco y tótem. Solo la muerte natural directa debe terminar un caso.
4. En General prueba ambos mods ausentes, presentes y desactivados, con adquisición global apagada y encendida. Cambia de estación, bioma y dimensión excluida. Si hay una API incompatible comprueba el estado de error. Revisa legibilidad, páginas, chat y pausa.

## Partida individual · cuarta ronda

Se registraron seis comprobaciones satisfactorias de la revisión anterior: cuatro pestañas, estornudos y tos con cold + sinusitis, sonidos diferenciados con cold + otitis, mareo sin textura morada, portal vanilla funcional y 324 s conservados al guardar y cargar. No se midió la cadencia exacta. En esa ronda quedaron sin detalle otros supuestos del recorrido, incluidos desgaste, náusea simultánea, perfiles y combinaciones opcionales. Consultar el cierre para el estado actualizado.

1. Compilar con Java 21 y `bash gradlew build`. Comprobar la ejecución de `test`. Instalar solo el JAR de esa revisión en una copia del mundo con Minecraft 1.21.1 y NeoForge 21.1.268. Guardar la configuración previa. Usar permiso 2, activar `enableNaturalAcquisition` para la prueba y pasar a supervivencia. Esperar a que venza la protección de bienvenida.
2. Obtener `/give @s vitalis:debug_monitor`. Recorrer las cuatro secciones y sus páginas con Inicio, Fin, Re Pág y Av Pág. Cambiar escala, posición, opacidad y tamaño de ventana. Verificar filas, colores, porcentajes y ausencia de recortes o duplicados en chat, pausa e inventario. Alternar y retirar el monitor al final, pues termina la sesión.
3. Probar una vía activa y después desactivada. Observar una tirada natural, una omisión y un contagio. Contrastar el azar con el intervalo y el corte del candidato. Comparar sin equipo, con traje y con mascarilla. Verificar que malaria ignora la mascarilla. Anotar durabilidad antes y después de una prevención y de una negativa normal, incluidas las piezas de Curios si está instalado.
4. Combinar un caso general con gastroenteritis por alimento. Observar la reserva en incubación, la pausa de cada plaza y la reanudación. Bajo tierra, romper bloques válidos durante la pausa y comprobar su caducidad individual a los 120 s. Guardar y volver a cargar con casos activos. Comparar fases, tiempos, inmunidades y contador.
5. Cancelar con la ficha o `/vitalis cure @s` y comprobar que no añade inmunidad ni borra el último contagio de la sesión. En otro caso usar `/vitalis recover @s` y verificar protección e inmunidad. Comprobar con `/vitalis status @s` y repetir tras caducar ambas. Distinguir la recuperación natural de la administrativa.
6. Usar `/vitalis infect @s cold` y esperar una fase aguda sintomática sin complicación. Ejecutar `/vitalis complication @s sinusitis`. Cronometrar estornudos y aspiraciones sin cadencia doble, conservar tos y observar la transición a recuperación. Repetir con otitis, comprobar alternancia y acúfenos. Verificar sinusitis junto con gastroenteritis y la cadencia compartida del estornudo. Comandos y complicaciones no deben sustituir el último contagio.
7. Con otitis en primera persona, comprobar mareo de 80 ticks sin textura morada. Comparar con un portal real y náusea vanilla, por separado y durante el episodio. Probar escala de distorsión cero y parcial, pausa, cambio de cámara y fin del caso. Restaurar la configuración.

## Servidor dedicado y multijugador · pospuestos

Pruebas 46–48 y 89 pospuestas hasta una etapa más avanzada del mod. La batería específica comprobará con dos jugadores persistencia al desconectar, contagio presintomático solo en perfiles compatibles, permisos y aislamiento de DEBUG, efectos visuales y sonoros en red, privacidad del audio, sincronización, equipamiento y rendimiento. Registrar mods y perfiles utilizados. La compatibilidad multijugador no se considera validada; los efectos en partida individual sí están comprobados. El aplazamiento no bloquea la fase 02.

## Evidencia automática · 0.5.3

Referencia [05f0d15](https://github.com/Tonicah/Vitalis/actions/runs/49927199782) correcta en Java 21 con `bash gradlew build` y ejecución de `test`. El registro anterior no enumeraba casos. Se conservaron las 20 pruebas existentes y se habilitó el listado de resultados de JUnit. No se mide porcentaje de líneas ni cobertura del cliente o servidor completos.

La primera ampliación no compiló las pruebas por faltar Minecraft y NeoForge en su classpath. Se reutilizó el de compilación del mod. En [b8b841e](https://github.com/Tonicah/Vitalis/actions/runs/49928600070), 32 de 33 pasaron. La ventana minera contaba el segundo 120 como válido porque los tiempos se guardan desplazados una unidad. Se excluyó el límite vencido y se corrigió la cuenta atrás sin variar la configuración. En d74abde pasaron las 35 pruebas, sin omisiones, tanto en [rama](https://github.com/Tonicah/Vitalis/actions/runs/49928875472) como en [PR](https://github.com/Tonicah/Vitalis/actions/runs/49928884034). La revisión siguiente añade el solapamiento parcial de bronquitis y neumonía. Consultar el [PR #1](https://github.com/Tonicah/Vitalis/pull/1) para el resultado de la última revisión.

| Área | Comprobación automática | Límite |
| --- | --- | --- |
| Sorteos y equipo | Límites, normalización, mismo azar, vectores intactos, reglas integradas, máscaras, traje, malaria, selección de piezas para desgaste y omisiones por configuración | Faltan inventario real, daño de objetos, entidades y todas las combinaciones de vías y mods |
| Minería y ciclo | 61 muestras, expiración individual, registro con plaza llena, umbrales, incubación, dos plazas, duplicados, fases, cancelación, recuperación, inmunidad, elegibilidad y copia NBT | El reloj se avanza en memoria. Faltan eventos reales, escritura en disco, reconexión y distribución estadística de gravedad |
| Complicaciones | Desactivación, multiplicador cero y doble, exclusión de objetivo ocupado, sorteo controlado, decisión de asintomático y secundaria sin plaza extra | No se ejecutan comandos ni permisos reales |
| Audio | Perfiles, recursos, pausas, turno de caso independiente, complicación, separación global, coincidencia idéntica y subconjunto, conservación de exclusivos y cambio de propietario | Se comprueban decisiones y metadatos. Quedan reproducción, volumen, espectador, frasco en partida y privacidad efectiva |
| DEBUG y visión | Sesiones independientes, omisiones, cancelación, administración, complicación, precisión, combinación de perfiles, codificación y grado cero | No se dibuja el HUD ni se ejecutan portales, shaders o transporte de red |
| Otras suites conservadas | Condiciones, gestos, recursos de cara e inventario y puzle | No equivalen a una partida |

Las [12 comprobaciones individuales registradas](fase-01-cuarta-ronda.md) corresponden a la tercera ronda. No certifican los cambios de esta revisión.
