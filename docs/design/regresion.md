# Regresión de Vitalis · fase 01

## Registro de ejecución

Anotar por sesión la fecha, versión y commit, Minecraft, NeoForge, Java, mods y configuración, modo de juego, pasos, resultado esperado y observado, evidencia y estado (pasa, falla o pendiente). Repetir el recorrido básico y los apartados afectados por el cambio. Reservar la batería extensa para hitos.

## Partida individual · cuarta ronda pendiente

1. Compilar con Java 21 y `bash gradlew build`. Comprobar la ejecución de `test`. Instalar solo el JAR de esa revisión en una copia del mundo con Minecraft 1.21.1 y NeoForge 21.1.268. Guardar la configuración previa. Usar permiso 2, activar `enableNaturalAcquisition` para la prueba y pasar a supervivencia. Esperar a que venza la protección de bienvenida.
2. Obtener `/give @s vitalis:debug_monitor`. Recorrer las cuatro secciones y sus páginas con Inicio, Fin, Re Pág y Av Pág. Cambiar escala, posición, opacidad y tamaño de ventana. Verificar filas, colores, porcentajes y ausencia de recortes o duplicados en chat, pausa e inventario. Alternar y retirar el monitor al final, pues termina la sesión.
3. Probar una vía activa y después desactivada. Observar una tirada natural, una omisión y un contagio. Contrastar el azar con el intervalo y el corte del candidato. Comparar sin equipo, con traje y con mascarilla. Verificar que malaria ignora la mascarilla. Anotar durabilidad antes y después de una prevención y de una negativa normal, incluidas las piezas de Curios si está instalado.
4. Combinar un caso general con gastroenteritis por alimento. Observar la reserva en incubación, la pausa de cada plaza y la reanudación. Bajo tierra, romper bloques válidos durante la pausa y comprobar su caducidad individual a los 120 s. Guardar y volver a cargar con casos activos. Comparar fases, tiempos, inmunidades y contador.
5. Cancelar con la ficha o `/vitalis curar @s` y comprobar que no añade inmunidad ni borra el último contagio de la sesión. En otro caso usar `/vitalis recuperar @s` y verificar protección e inmunidad. Comprobar con `/vitalis consultar @s` y repetir tras caducar ambas. Distinguir la recuperación natural de la administrativa.
6. Usar `/vitalis infectar @s cold` y esperar una fase aguda sintomática sin complicación. Ejecutar `/vitalis complicacion @s sinusitis`. Cronometrar estornudos y aspiraciones sin cadencia doble, conservar tos y observar la transición a recuperación. Repetir con otitis, comprobar alternancia y acúfenos. Verificar conjuntivitis con gastroenteritis y el frasco de conjuntivitis de un solo sonido. Comandos y complicaciones no deben sustituir el último contagio.
7. Con otitis en primera persona, comprobar mareo de 80 ticks sin textura morada. Comparar con un portal real y náusea vanilla, por separado y durante el episodio. Probar escala de distorsión cero y parcial, pausa, cambio de cámara y fin del caso. Restaurar la configuración.

## Servidor dedicado y multijugador · aplazados

Pruebas 46–48 pendientes. Usar dos jugadores para comprobar persistencia al desconectar, contagio presintomático solo en perfiles compatibles, permisos y aislamiento de DEBUG, privacidad del audio, sincronización y rendimiento. Registrar mods y perfiles utilizados. No se ha validado esta compatibilidad. El aplazamiento no bloquea la fase 02.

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

Las [12 comprobaciones individuales comunicadas por Tonicah](fase-01-cuarta-ronda.md) corresponden a la tercera ronda. No certifican los cambios de esta revisión.
