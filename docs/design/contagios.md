# Vitalis · Diseño de adquisición y prevención

Estado: implementación en revisión. Adquisición natural deshabilitada por defecto hasta validar en Minecraft. Valores iniciales ajustables; son reglas ficticias de juego, no recomendaciones médicas.

## Motor común y configuración
- Servidor autoritativo; supervivencia solamente para adquisición natural. Conservar frascos de prueba (135 s).
- Comprobación de proximidad y ambiente cada 60 s de juego, escalonada entre jugadores; espontánea cada 300 s; alimentos al finalizar el consumo. No escanear chunks, guardar patógenos en mobs ni enviar datos cada tick.
- TOML para interruptores, intervalos, radios, límites y multiplicadores globales; JSON para enfermedades, probabilidades, etiquetas de entidades/biomas/alimentos/equipos, duración, gravedad, complicaciones e inmunidad. Precargar y validar reglas; valores no negativos y probabilidades acotadas. Integraciones opcionales.
- Un sorteo de adquisición por evaluación de cada vía, con resultados mutuamente excluyentes (incluido no enfermar). Revalidar plazas e inmunidad antes de activar. No duplicar enfermedades. Definir orden de evaluación y tratamiento de pesos que excedan 100% durante implementación.

## Proximidad (mobs y jugadores)
- Radio 5 bloques. Una consulta localizada compartida por jugador cada minuto. Contar mobs compatibles y elegir UN mob aleatorio, no uno por tipo; elegir una enfermedad elegible asociada y realizar un único sorteo de adquisición. No almacenar portadores. Pacíficos y hostiles transmiten por proximidad, sin requerir ataque.
- Densidad: 1 ×1; 2–5 ×1,25; 6–10 ×1,5; 11–20 ×2; 21–30 ×2,5; 31–50 ×3; >50 ×4.
- Probabilidad base por rareza: muy común 5%, común 3%, poco común 1,5%, rara 0,5%, muy rara 0,1%.
- Asociaciones iniciales: aldeanos (resfriado, gripe, COVID-19, varicela); comerciante (respiratorias, gripe de 1918); gallinas, cerdos y vacas (gastroenteritis); murciélagos (bronquitis); zombis y arañas (peste bubónica); endermen (cristalización); warden (Sculk). Ajustar rarezas por enfermedad/entidad. Ataques como vía adicional propuesta, no requisito; confirmar antes de añadir.
- Jugadores: misma lógica, pero solo fuentes realmente infectadas y en fase contagiosa; contar infectados y seleccionar uno, reutilizando la consulta. Contagio presintomático configurable por enfermedad. Sin datos médicos de mobs. Definir si los sorteos de mobs y jugadores se unifican o son independientes (preferir uno total si se busca limitar frecuencia).

## Ambiente
Un sorteo ambiental/minuto, sin escaneo de bloques. Consultar posición, bioma registrado, etiquetas, temperatura, dimensión, lluvia local y equipo; soportar biomas de mods por etiquetas y excepciones JSON, sin dependencia específica de Regions Unexplored. Valores base iniciales: pantano 4% (malaria/fiebre del pantano); tropical 2% (malaria); frío 3% (respiratorias); templado 0,5%; desierto 1% (riesgo nutricional/hidratación futuro; definir caso elegible); Deep Dark 5% (Sculk); End 3% (cristalización); lluvia directa 2% (respiratorias); inmersión 2% (gastroenteritis). Usar detección nativa de lluvia en posición, no lluvia global; techo protege. Verificar nieve y tejados de Aeronautics.
- Minería: sin escaneo; profundidad y exposición al cielo, bioma y contador de roturas de roca/mineral por evento; reiniciar contador cada minuto. 0 bloques = permanencia; 1–20 ligera; 21–60 moderada; >60 intensa. Riesgo reducido en base subterránea, normal explorando, mayor minando (multiplicadores de actividad por ajustar). Profundidad: Y>32 ×0; 0<Y≤32 ×0,5; -32<Y≤0 ×1; -48<Y≤-32 ×1,5; Y≤-48 ×2. Broncos: bronquitis 3%, neumonía 0,5%, crisis asmática 4% si predispuesto, Sculk 5% en Deep Dark (no duplicar). Mascarillas protegen. Minería automatizada pendiente. Silicosis y polución futuras.

## Serene Seasons (opcional)
GlitchCore es dependencia de Serene Seasons, no imponerlos para ejecutar Vitalis. Consultar estación mediante API compatible (verificar versión NeoForge 1.21.1); caché por dimensión activa/minuto; sin mod o estación aplicable, ×1. Aplicar a vías correspondientes.
| Enfermedad | Primavera | Verano | Otoño | Invierno |
|---|---:|---:|---:|---:|
| Resfriado | 1 | 0,5 | 1,5 | 3 |
| Gripe | 1 | 0,5 | 2 | 3 |
| Bronquitis | 1 | 0,5 | 1,5 | 2,5 |
| Neumonía | 1 | 0,5 | 1,5 | 2 |
| Gastroenteritis | 1 | 2 | 1 | 0,5 |
| Malaria | 1,5 | 3 | 1 | 0,25 |
| Conjuntivitis infecciosa | 2 | 1,5 | 1 | 0,5 |
| Fiebre del pantano | 1,5 | 3 | 1 | 0,25 |

## Aparición espontánea
Cada 5 minutos efectivos, un sorteo categórico ponderado con opción de no enfermar. Probabilidades iniciales: migraña 3%, resfriado 2%, gripe 1,5%, conjuntivitis 1%, bronquitis 0,5%, Ménière 0,5%, apendicitis 0,3%, cálculos renales 0,3%, gota 0,2%, hipotiroidismo 0,1%, artritis reumatoide 0,1%, asma 0,1% (suma 9,6%). Infecciones representan exposiciones no simuladas. Estacionalidad y descanso (migraña); futuros factores de nutrición, hidratación y contaminación. Asma: crisis en predispuestos; definir aparición inicial y persistencia de crónicas.

## Alimentos · compatibilidad opcional con Farmer's Delight
Al finalizar consumo, una tirada de gastroenteritis: cocinado 0%, fruta 0,5%, verdura cruda 1%, pescado crudo 4%, carne cruda 8%, pollo crudo 12%, ojo de araña 15%, carne podrida 25%. Reglas específicas prevalecen sobre genéricas. Multiplicador estacional de gastroenteritis. Compatibilidad explícita con Farmer's Delight y sus complementos mediante etiquetas y excepciones JSON para ingredientes crudos, cocinados y platos preparados (incluido sushi cuando corresponda). Verificar identificadores y etiquetas reales en las versiones instaladas; sin Farmer's Delight, conservar las reglas vanilla. No requerir el mod ni una API específica si bastan las etiquetas. Reutilizar estas clasificaciones en la futura fase de nutrición, con perfiles configurables de nutrientes por alimento. Sin caducidad, lavado ni datos por objeto. Anemia, gota, hipotiroidismo y cálculos por hábitos se reservan para sistemas futuros.

## Incubación, duración y simultaneidad
- Incubación silenciosa: resfriado 1–3 min; gripe 2–5; gastroenteritis 30–120 s; COVID 3–6 min; varicela 3–5; malaria 4–8; peste 2–4; Sculk 1–4; End 2–5; no infecciosas 0–2 min de latencia. Sortear una vez. No revelar nombre/icono diagnóstico durante incubación; síntomas progresivos después. Diagnóstico instrumental futuro.
- Duraciones orientativas totales (definir por enfermedad): leves 10–15 min; moderadas 20–30; graves 30–45; sobrenaturales 20–40; crónicas indefinidas con crisis; quirúrgicas según tratamiento/resolución. Variación ±20%, configurable. Ejemplo gripe 30 min: 5 incubación, 5 inicio, 15 aguda, 5 recuperación. Dormir no cura.
- allowSimultaneousDiseases=false; maxSimultaneousDiseases=3 cuando se activa. Por defecto una principal; incubación ocupa plaza; complicaciones fuera del límite como parte del caso. Mantener frascos de prueba separados.

## Inmunidad y prevención
- Protección general de 5 min tras recuperación. Inmunidad natural específica: resfriado 30 min, gripe 60, COVID 60, gastroenteritis 20, bronquitis 30, varicela 6 h efectivas (no permanente), malaria 15, peste 60, Sculk 10, End 10. Otras por definir. Consultar expiración solo al evaluar adquisición; historial de varicela separado para futura reactivación de zóster. Pausar tiempo al desconectarse. Inmunidad y reinfección configurables.
- Vacunación futura: inmunidad artificial separada, temporal/permanente, reducción de riesgo o gravedad; diseñar en tratamientos.
- Mascarilla básica 50% y avanzada 85% de reducción respiratoria; casco cuero 10%, peto 20%, pantalones 10%, botas 10% frente al frío (botas también pantanos); traje biológico 95% ambiental. Configurar reglas y combinación de protecciones (no superar 100%). Curios opcional para mascarilla, trajes de otros mods mediante JSON. Desgaste únicamente al evitar un contagio: mismo valor aleatorio comparado con riesgo sin y con protección, sin segundo sorteo de infección; reparto de desgaste por definir. Dormir reduce riesgo de migraña, cocinar y techo protegen; sin higiene obligatoria.

## Evolución y persistencia
- Distribución inicial de gravedad: asintomática 5%, leve 35%, moderada 40%, grave 15%, crítica 5%; ajustar por enfermedad y excluir grados no aplicables. Sortear evolución inicial; complicaciones en transición de fase (no cada tick).
- Gripe/COVID/bronquitis → neumonía; resfriado → sinusitis/otitis; gastroenteritis → deshidratación futura; varicela → reactivación futura de zóster; Sculk → agravamiento. Mantener compatibilidad con complicaciones actuales.
- Persistir casos e inmunidad tras muerte; 2 min sin daño de enfermedad tras reaparecer; evitar bucles de muerte. Pausar enfermedad, incubación e inmunidad al desconectar. Nuevos jugadores: 10 min de protección propuesta; comandos admin de infectar, curar, consultar y gestionar inmunidad (detalle pendiente). Creativo/espectador exentos de adquisición natural.
- No introducir nuevos casos fuera de los 26 sin acordarlo. Completar reglas por enfermedad (incluidas las no asignadas), pesos, valores restantes y pruebas antes de habilitar en supervivencia. Priorizar pruebas de límites, persistencia, configuración inválida, compatibilidad opcional, densidad y rendimiento real. No dar por implementado lo documentado.


## Decisiones de implementación

- El TOML del servidor se llama `vitalis-acquisition.toml`. Las reglas se copian a `config/vitalis-acquisition.json` al arrancar. Reiniciar el servidor tras editar el JSON. Si el archivo es inválido, se detienen las adquisiciones nuevas y los casos guardados continúan con las reglas integradas.
- En cada ciclo se evalúan proximidad compartida, ambiente con minería y aparición espontánea en ese orden. El consumo se evalúa al finalizar el uso del alimento. Cada vía tiene como máximo un resultado. Si los pesos de una vía superan el 100%, se dividen por su suma. Si varias exposiciones ambientales proponen la misma enfermedad, se usa el mayor riesgo por enfermedad, incluido Sculk en Deep Dark.
- En frío, lluvia y pantano, los pesos de enfermedades comparten el porcentaje indicado para la exposición. El 1% de calor se asigna a migraña mientras faltan nutrición e hidratación. La profundidad usa los cinco tramos acordados y la actividad de minería aplica ×0,25, ×1, ×1,5 y ×2. Los periodos de descanso tras dormir reducen la migraña durante diez minutos.
- La protección se multiplica por pieza y conserva el hueco del resultado original en el sorteo. Si evita el caso, cada pieza que contribuyó pierde un punto de durabilidad. Las máscaras y el traje se pueden fabricar y están en la pestaña de creativo. Curios reconoce las máscaras si existe una ranura de cabeza.
- Un caso principal ocupa plaza desde la incubación. Las complicaciones duran la fase aguda del caso principal y los casos crónicos conservan su predisposición entre crisis. Los frascos mantienen sus 135 segundos, sus propios efectos y su ficha de prueba. Mientras hay un frasco activo se muestran sus síntomas. Los relojes naturales siguen avanzando.
- Comandos de operador: `/vitalis infectar <jugador> <enfermedad>`, `/vitalis curar <jugador>`, `/vitalis consultar <jugador>` y `/vitalis inmunidad <jugador> <enfermedad> <segundos>`. Infectar fuerza el caso respetando plazas y duplicados. Curar termina los casos naturales activos y conserva el historial.
- Pruebas dentro de Minecraft: frascos, ficha e incubación silenciosa, contagio presintomático entre dos jugadores, densidad y carga con granjas, muerte/reconexión, daño tras reaparecer, comida y sushi, desgaste y ranuras opcionales, estaciones por dimensión, clima bajo techo, nieve y estructuras móviles de Aeronautics.


## Monitor de desarrollo

En creativo o con `/give @s vitalis:debug_monitor`. Requiere permiso 2 en el servidor. Se activa al llevarlo en el inventario. Clic derecho alterna el HUD y Re Pág / Av Pág cambia de página. Para observar adquisición, habilitarla en la configuración del servidor y pasar a supervivencia. El monitor no salta la protección inicial ni fuerza tiradas.

- El servidor comprueba inventario y permisos, actualiza cada 20 ticks escalonados por UUID y mantiene hasta diez evaluaciones en memoria por observador. Al desactivar se descarta la sesión. Los datos no se difunden a otros jugadores.
- El contador marca la próxima comprobación programada, incluso si terminará omitida. La comida se evalúa al consumir. Las muestras indican hora del servidor y se conservan hasta la siguiente evaluación de esa vía. N/D indica que falta una medición aplicable. La minería cuenta hasta 61 y muestra el último bloque contado mientras se observaba.
- Azul indica estado, amarillo omisión, verde negativo (incluida protección eficaz) y rojo positivo. El tiempo en µs incluye la instrumentación hasta registrar el resultado. Una vía sin peso elegible puede consumir la tirada original sin iniciar un caso.
- Peligrosidad clasifica la probabilidad final de la evaluación, condicionada al foco y candidato seleccionados en proximidad. Usa los umbrales de rareza del JSON: bajo por debajo de uncommon, moderado desde uncommon, alto desde common y crítico desde very_common. Con los valores iniciales los cortes son 1,5 %, 3 % y 5 %. No representa un riesgo acumulado.
- Cada candidato parte de la probabilidad de su regla. Se aplican los factores de actividad, descanso, densidad, configuración y estación que correspondan. Por enfermedad se toman máximos independientes antes y después del equipo. Las sumas se dividen por el máximo entre 1 y el peso total previo al equipo. La cabecera muestra riesgo conjunto antes y después de protección. El sorteo recorre los intervalos originales y puede quedar dentro de una zona protegida. No basta comparar el azar con el total reducido.
- Se muestran los equipos coincidentes y la reducción efectiva de cada evaluación. Curios, Farmer's Delight y Serene Seasons siguen siendo opcionales. Se reutilizan las entidades y los sorteos de la partida. No se guardan trazas en disco.

## Síntomas en primera persona

[Tabla de perfiles y distancias](fase-01-correcciones.md). La gravedad natural interna 0 es asintomática. Los grados 1–4 se muestran como II–V. En inicio se usa II, en fase aguda el grado completo y en recuperación I. Los frascos usan su escala I–V y su temporizador original. Cada componente toma el máximo de los casos sintomáticos. Solo se sincronizan cambios de perfil.

El cliente interpola opacidad y alcance relativo de la niebla sin tocar chunks. El mareo usa la distorsión nativa durante 80 ticks, con una pausa de 42 menos 6 segundos por grado (36 a 12 s). Respeta la intensidad de Vitalis y la escala de distorsión del juego. No añade efectos de estado. Quedan pendientes el ajuste visual y la comprobación en multijugador.
