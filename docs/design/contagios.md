# Vitalis · Diseño de adquisición y prevención

[Fase 01 completada](regresion.md#cierre-de-la-fase-01) el 18/12/2026. La adquisición natural sigue deshabilitada por defecto. Valores iniciales ajustables; son reglas ficticias de juego, no recomendaciones médicas.

## Motor común y configuración
- Servidor autoritativo; supervivencia solamente para adquisición natural. Conservamos los frascos de prueba (135 s).
- Comprobación de proximidad y ambiente cada 5 s de juego, escalonada entre jugadores; espontánea cada 5 s; alimentos al finalizar el consumo. No escanear chunks, guardar patógenos en mobs ni enviar datos cada tick.
- TOML para interruptores, intervalos, radios, límites y multiplicadores globales; JSON para enfermedades, probabilidades, etiquetas de entidades/biomas/alimentos/equipos, duración, gravedad, complicaciones e inmunidad. Precargar y validar reglas; valores no negativos y probabilidades acotadas. Integraciones opcionales.
- Un sorteo de adquisición por evaluación de cada vía, con resultados mutuamente excluyentes (incluido no enfermar). Revalidar plazas e inmunidad antes de activar. No duplicar enfermedades. Si el total supera el 100 %, normalizar los pesos.

## Actualizar una instalación anterior

Probamos primero en una copia cerrada del mundo y su configuración. Al inicializar los datos antiguos de cada jugador, Vitalis libera las plazas de casos retirados, reservados o exclusivos que estuvieran como principales. Conserva los principales válidos y sus complicaciones vigentes. Descarta complicaciones obsoletas sin repetir la tirada, además de historiales e inmunidades de IDs eliminados y recaídas ajenas al catálogo. La selección antigua por índice requiere un clic para mostrar la nueva selección y otro para activarla. A partir de ahí guarda el ID.

Los frascos de COVID-19, gripe de 1918 y conjuntivitis pierden su registro, sin sustitución. NeoForge puede avisar de registros ausentes y descartar esos objetos. No se garantiza su recuperación al guardar. Comprobamos inventarios y cofres en la copia. Los perfiles de migración históricos se usan solo como referencia. Las tres claves retiradas se ignoran también con la migración de equilibrio desactivada, sin reescribir el archivo del usuario.


1. Cerramos el mundo o servidor. Guardamos copias de `config/vitalis-acquisition.json`, de `config/vitalis-food.json` si existe y del `vitalis-acquisition.toml` activo del servidor, incluido el del mundo si hay una configuración específica. Conservamos una copia del mundo antes de probar.
2. Al arrancar, `migrateLegacyBalance = true` interpreta los intervalos antiguos de 60 y 300 s como 5 s cada uno. Otros intervalos se respetan por separado. El registro indica los intervalos efectivos. El interruptor de adquisición se conserva.
3. En un JSON sin `balanceProfile`, el servidor compara con el [perfil anterior](../../src/main/resources/migration/pre-balance.json) en memoria. Actualiza solo valores coincidentes de rareza, enfermedad (incluidos vectores completos), alimentos por lista de selectores y condición de mod, y entorno por disparador y ubicaciones. Respeta las reglas añadidas o con selectores distintos. Si la incubación personalizada impide acortar una duración, conserva la duración. La separación de alimentos conserva el original en una copia `.bak`.
4. Si elegimos a propósito algún valor idéntico al antiguo, es indistinguible del predeterminado. Para fijarlo, copiamos a mano los demás cambios del [perfil actual](../../src/main/resources/vitalis-acquisition.json) y añadimos `"balanceProfile": 2` en la raíz para excluir ese JSON de la migración. Revisamos `rarity`, `player`, `spontaneous`, `duration`, `stages`, `severity`, `immunity`, `environment[].chances` y, en el [archivo de alimentos](../../src/main/resources/vitalis-food.json), `categories` y las excepciones de `advancedRules`. En TOML escribimos los valores deseados de `exposureSeconds` y `spontaneousSeconds`. Para mantener los valores originales de ambos perfiles, usamos `migrateLegacyBalance = false`. No dividimos de nuevo las cifras ya migradas. Con el perfil 1 se comparan solo los alimentos con el [perfil alimentario anterior](../../src/main/resources/migration/pre-food-balance.json). Se conservan las probabilidades distintas de las de fábrica y los selectores personalizados.
5. Reiniciamos y comprobamos el registro y las próximas evaluaciones en DEBUG. Con todos los candidatos disponibles y sin modificadores, la base espontánea suma 0,0222 %. Para volver atrás, restauramos las copias con el mundo cerrado y desactivamos la migración si mantenemos este JAR.

## Proximidad (mobs y jugadores)
- Radio 5 bloques. Una consulta localizada compartida por jugador cada 5 segundos de forma predeterminada. Contar mobs compatibles y elegir UN mob aleatorio, no uno por tipo; elegir una enfermedad elegible asociada y realizar un único sorteo de adquisición. No almacenar portadores. Pacíficos y hostiles transmiten por proximidad, sin requerir ataque.
- Densidad: 1 ×1; 2–5 ×1,25; 6–10 ×1,5; 11–20 ×2; 21–30 ×2,5; 31–50 ×3; >50 ×4.
- Probabilidad base por rareza: muy común 0,05 %, común 0,03 %, poco común 0,015 %, rara 0,005 %, muy rara 0,001 %. Los pesos individuales de transmisión entre jugadores también se han dividido entre 100.
- Asociaciones iniciales: aldeanos (resfriado, gripe, varicela); comerciante (resfriado, gripe, bronquitis); gallinas, cerdos y vacas (gastroenteritis); murciélagos (bronquitis); zombis y arañas (peste bubónica); endermen (cristalización); warden (Sculk). Ajustar rarezas por enfermedad/entidad. Ataques como vía adicional propuesta, no requisito; confirmar antes de añadir.
- Jugadores: misma lógica, pero solo fuentes realmente infectadas y en fase contagiosa; contar infectados y seleccionar uno, reutilizando la consulta. Contagio presintomático configurable por enfermedad. Sin datos médicos de mobs. Definiremos si los sorteos de mobs y jugadores se unifican o son independientes (preferimos uno total si buscamos limitar la frecuencia).

## Ambiente
Un sorteo ambiental cada 5 s por defecto, sin escaneo de bloques. Las reglas usan posición, bioma, etiquetas, temperatura, dimensión, lluvia local y equipo. Riesgos base por oportunidad en porcentaje del conjunto elegible, antes de modificadores.

| Templado | Calor | Lluvia, agua o selva (cada uno) | Frío o End (cada uno) | Pantano | Deep Dark |
| --- | --- | --- | --- | --- | --- |
| 0,005 % | 0,01 % | 0,02 % | 0,03 % | 0,04 % | 0,05 % |

Usamos la detección nativa de lluvia en posición, no la lluvia global; el techo protege. Verificaremos la nieve y los tejados de Aeronautics.
- Minería: sin escaneo; profundidad y exposición al cielo, bioma y contador de roturas de roca/mineral por evento; ventana móvil `miningWindowSeconds` de 120 s por defecto, independiente de `exposureSeconds`. Se conservan las 61 roturas válidas más recientes con su segundo de juego. Cada evento se registra una sola vez y puede contribuir a varias evaluaciones dentro de su ventana. El contador se satura en 61 y sigue renovando los tiempos. El contador antiguo sin fechas se descarta. 0 bloques = permanencia; 1–20 ligera; 21–60 moderada; >60 intensa. Riesgo reducido en base subterránea, normal explorando, mayor minando. Profundidad: Y>32 ×0; 0<Y≤32 ×0,5; -32<Y≤0 ×1; -48<Y≤-32 ×1,5; Y≤-48 ×2. Bronquitis 0,03 %, neumonía 0,005 %, asma con predisposición 0,04 %. Sculk solo cuenta una vez en Deep Dark. A Y −50 con actividad intensa, bronquitis pasa a 0,12 % y a 0,06 % con mascarilla básica antes de otros ajustes. La minería automatizada queda pospuesta a la [fase 05 · Create](../../ROADMAP.md#próximas-etapas); se estudiará cómo incorporar la actividad de maquinaria cercana al jugador sin escaneos periódicos de bloques. No se modifica la minería manual. Silicosis y polución futuras.

## Serene Seasons (opcional)
GlitchCore es dependencia de Serene Seasons, no imponerlos para ejecutar Vitalis. Consultar estación mediante API compatible (verificar versión NeoForge 1.21.1); caché por dimensión activa/minuto; sin mod o estación aplicable, ×1. Aplicar a vías correspondientes.
| Enfermedad | Primavera | Verano | Otoño | Invierno |
|---|---:|---:|---:|---:|
| Resfriado | 1 | 0,5 | 1,5 | 3 |
| Gripe | 1 | 0,5 | 2 | 3 |
| Bronquitis | 1 | 0,5 | 1,5 | 2,5 |
| Neumonía | 1 | 0,5 | 1,5 | 2 |
| Gastroenteritis (excepto consumo) | 1 | 2 | 1 | 0,5 |
| Malaria | 1,5 | 3 | 1 | 0,25 |
| Fiebre del pantano | 1,5 | 3 | 1 | 0,25 |

## Aparición espontánea
Una tirada ponderada cada 5 s, con opción de no enfermar. Los cinco pesos activos son migraña 0,009 %, resfriado 0,006 %, gripe 0,005 %, bronquitis 0,002 % y asma 0,0002 %. Suman 0,0222 % sin redistribuir pesos. En 720 oportunidades elegibles sin modificadores, 1 − (1 − 0,000222)⁷²⁰ ≈ 14,77 %. Es una estimación teórica. Cambiar el intervalo no reescala los pesos. Se conservan descanso, estaciones y plazos de recaída.

## Alimentos · compatibilidad opcional con Farmer's Delight
Al terminar de comer se evalúa el riesgo base de gastroenteritis. Los cocinados, las frutas y las verduras tienen riesgo cero y omiten el sorteo. Para el pescado crudo es del 2 %, para la carne cruda del 4 %, para el pollo crudo del 8 %, para el ojo de araña del 50 % y para la carne podrida del 80 %. Reglas específicas prevalecen sobre genéricas. Desde 43-C la comida conserva el mismo riesgo en las cuatro estaciones. La gastroenteritis por otras vías mantiene su perfil estacional. Compatibilidad explícita con Farmer's Delight y sus complementos mediante etiquetas y excepciones JSON para ingredientes crudos, cocinados y platos preparados (incluido sushi cuando corresponda). Verificar identificadores y etiquetas reales en las versiones instaladas; sin Farmer's Delight, conservar las reglas vanilla. No requerir el mod ni una API específica si bastan las etiquetas. Reutilizar estas clasificaciones en la futura fase de nutrición, con perfiles configurables de nutrientes por alimento. Sin caducidad, lavado ni datos por objeto. Anemia, gota, hipotiroidismo y cálculos por hábitos se reservan para sistemas futuros.

### Configuración de alimentos

Con el mundo o servidor cerrado, editamos [vitalis-food.json](../../src/main/resources/vitalis-food.json) en `config/`. Reiniciamos para cargar los cambios. El archivo nuevo contiene solo las seis probabilidades y nuestras asignaciones por ID. El catálogo de Minecraft, Farmer's Delight y las etiquetas permanece dentro del mod.

```json
{
  "categories": {
    "safe": 0.0,
    "raw_fish": 0.02,
    "raw_meat": 0.04,
    "raw_poultry": 0.08,
    "contaminated_food": 0.5,
    "rotten_food": 0.8
  },
  "customFoods": {}
}
```

Por ejemplo, cambiar `"raw_meat": 0.04` a `"raw_meat": 0.06` sube del 4 % al 6 % el riesgo base de la ternera, el conejo, el beicon de Farmer's Delight y los alimentos asignados a esa categoría. Usamos números de 0 a 1. `safe` debe valer 0. El multiplicador global del TOML sigue activo. Con valor 1, el pollo crudo tiene un riesgo del 8 % tanto en verano como en invierno.

**Excepciones avanzadas.** Para fijar una probabilidad individual, añadimos el siguiente campo junto a `customFoods`, separándolo con una coma. Si ya existe, añadimos la entrada a su lista. El ejemplo aplica el 13 % a un ID y una etiqueta solo cuando la integración está activa. Usamos `false` para quitar esa condición.

```json
{
  "advancedRules": [
    {"items": ["otro_mod:trucha", "#otro_mod:pescado_crudo"], "chance": 0.13, "farmersDelight": true}
  ]
}
```

**Actualización.** El archivo independiente tiene prioridad sobre los alimentos del JSON combinado. Antes de reemplazar un archivo antiguo, Vitalis valida el resultado y guarda una copia con sufijo `.<número>.bak`. Convierte `foodCategories` en `customFoods` y solo exporta excepciones de `food` a `advancedRules`. Si se eliminaron, reemplazaron o reordenaron reglas, conserva la secuencia mediante `ruleOrder`. Dejamos ese campo intacto. Un archivo simplificado válido se lee sin reescribirlo.

Los perfiles antiguos pueden conservar `balanceProfile`. Con `migrateLegacyBalance = true`, `legacy` aplica en memoria las equivalencias del perfil sin versión y `1` las del ajuste alimentario anterior. Con `false` se conservan los valores históricos. El perfil actual no requiere esa clave. Un reinicio no acumula factores.

**Recuperación.** Ante un error se suspenden las adquisiciones nuevas. Consultamos el registro, detenemos el servidor y conservamos los archivos. Corregimos el formato o los permisos. Para repetir la conversión del archivo independiente, restauramos su copia como `vitalis-food.json`. Para extraer de nuevo desde el general, apartamos el independiente y restauramos la copia combinada como `vitalis-acquisition.json`. Reiniciamos y comprobamos la selección de reglas.

### Clasificación por ID

Editamos este campo en la raíz de `config/vitalis-food.json` y reiniciamos el servidor. Conservamos las demás reglas.

```json
{
  "customFoods": {
    "otro_mod:venison": "raw_meat",
    "minecraft:chicken": "safe"
  }
}
```

Usamos IDs completos en minúsculas aunque el mod aún no esté instalado. El evento de consumo exige el componente de alimento. Las categorías son `safe` (0 %), `raw_fish` (2 %), `raw_meat` (4 %), `raw_poultry` (8 %), `contaminated_food` (50 %) y `rotten_food` (80 %). Un ID mal formado o una categoría inválida hacen fallar la validación del archivo. Consultamos el registro si DEBUG indica reglas inválidas.

Se elige una sola coincidencia en este orden.

1. ID de `customFoods`.
2. Excepciones de `advancedRules`, primero ID y luego etiqueta.
3. IDs integrados, incluidas las excepciones habilitadas de Farmer's Delight.
4. Etiqueta `#vitalis:cooked_food` y etiquetas de categoría de Vitalis, en orden `safe`, `rotten_food`, `contaminated_food`, `raw_poultry`, `raw_fish`, `raw_meat`. Ejemplo de datapack en `data/vitalis/tags/item/raw_meat.json`.
5. Etiquetas comunes `#c:foods/…`. En igualdad de prioridad gana la primera regla del archivo.

DEBUG indica el último alimento y el origen de la regla. Un alimento sin clasificar o al 0 % no sustituye el último sorteo. En la vía alimentaria, la estación no interviene en el cálculo ni figura como multiplicador del intento. Las reglas de elegibilidad, inmunidad y plazas siguen vigentes.

## Incubación, duración y simultaneidad
- Incubación silenciosa: resfriado 1–3 min; gripe 2–5; gastroenteritis 30–120 s; varicela 3–5; malaria 4–8; peste 2–4; Sculk 1–4; End 2–5; no infecciosas 0–2 min de latencia. Sortear una vez. No revelar nombre/icono diagnóstico durante incubación; síntomas progresivos después. Diagnóstico instrumental futuro.
- Duraciones nominales con incubación y variación configurable de ±20 %. Leves 10–15 min, moderadas 20–30, crisis crónicas 10–20 y graves 35–45. El tiempo posterior a incubación se reparte en inicio, aguda y recuperación con pesos 1/3/1. Inicio y recuperación se truncan con mínimo de un segundo y el resto va a aguda. Los casos guardados conservan sus plazos. Dormir no cura.
- allowSimultaneousDiseases=false; maxSimultaneousDiseases=3 cuando se activa. Por defecto hay una plaza general y otra alimentaria (`maxFoodCases=1`). La segunda se reserva únicamente al adquirir por consumo. Una gastroenteritis por proximidad ocupa plaza general. Los comandos y los casos antiguos sin origen cuentan como generales. La incubación ocupa plaza desde el inicio. No se repite una misma enfermedad entre vías. Al llenarse las generales se suspenden proximidad, entorno, minería como vía de adquisición y aparición espontánea antes de buscar entidades. Se mantiene la ventana de roturas, la evolución y la transmisión. La comida solo se suspende por su propio cupo o por las restricciones comunes. Cada vía se reanuda en su próxima oportunidad al quedar libre. Las complicaciones quedan fuera del límite como parte del caso. Mantenemos los frascos de prueba separados.

## Inmunidad y prevención
- Protección general de 5 min tras recuperación. Inmunidad natural específica: resfriado 30 min, gripe 60, gastroenteritis 20, bronquitis 30, varicela 6 h efectivas (no permanente), malaria 15, peste 60, Sculk 10, End 10. Consultar expiración solo al evaluar adquisición; historial de varicela separado para futura reactivación de zóster. Pausar tiempo al desconectarse. Inmunidad y reinfección configurables.
- Vacunación futura: inmunidad artificial separada, temporal/permanente, reducción de riesgo o gravedad; diseñar en tratamientos.
- Mascarilla básica 50% y avanzada 85% de reducción respiratoria; casco cuero 10%, peto 20%, pantalones 10%, botas 10% frente al frío (botas también pantanos); traje biológico 95% ambiental. Configurar reglas y combinación de protecciones (no superar 100%). Curios opcional para mascarilla, trajes de otros mods mediante JSON. Desgaste únicamente al evitar un contagio: mismo valor aleatorio comparado con riesgo sin y con protección, sin segundo sorteo de infección; reparto de desgaste por definir. Dormir reduce riesgo de migraña, cocinar y techo protegen; sin higiene obligatoria.

## Evolución y persistencia
- Grados I–V (asintomático a crítico). Pesos porcentuales de leves 10/60/25/5/0, moderadas y crónicas 5/30/45/18/2, graves 2/13/40/35/10. Cuando V está excluido, su peso pasa a IV. [Duraciones y perfiles](fase-01-equilibrado.md#gravedad-duración-y-fases).
- Gripe o bronquitis → neumonía; resfriado → sinusitis/otitis; gastroenteritis → deshidratación futura; varicela → reactivación futura de zóster; Sculk → agravamiento. Mantener compatibilidad con complicaciones actuales.
- El mensaje traducible muestra la afección del pulso mortal, incluida la neumonía secundaria. Los frascos usan la misma atribución para el mensaje sin cerrar casos naturales. Se mantiene un único pulso de daño mágico de 6 puntos cada 10 s de juego. Lo emite el primer síntoma crítico agudo en el orden estable de casos, dando prioridad a otro caso crítico si coexiste con asma. El daño del asma se limita a un punto de salud restante; no mata directamente. Solo se finaliza su principal y la complicación si el evento de muerte de esa víctima corresponde al mismo golpe, no se cancela y la víctima queda muerta. Otros daños, incluidos frascos, conservan todos los casos. Se conserva el historial sin añadir inmunidad ni protección de recuperación. La recaída crónica se cuenta desde la muerte. Al reaparecer hay 120 s sin daño natural. El reloj se pausa sin conexión. Bienvenida de 600 s. Creativo y espectador exentos de adquisición natural.
- [Catálogo](fase-01-catalogo.md) de 13 principales, sinusitis y otitis exclusivas, y ocho reservas sin adquisición ni nuevas recaídas. Completar reglas por enfermedad (incluidas las no asignadas), pesos, valores restantes y pruebas antes de habilitar en supervivencia. Priorizar pruebas de límites, persistencia, configuración inválida, compatibilidad opcional, densidad y rendimiento real. No dar por implementado lo documentado.


## Decisiones de implementación

- El TOML del servidor se llama `vitalis-acquisition.toml`. El primer arranque genera `config/vitalis-acquisition.json` y `config/vitalis-food.json`. Reiniciamos el servidor tras editar cualquiera de los dos. Si un archivo es inválido, se detienen las adquisiciones nuevas y los casos guardados continúan con las reglas integradas.
- En cada ciclo se evalúan proximidad compartida, ambiente con minería y aparición espontánea en ese orden. El consumo se evalúa al finalizar el uso del alimento. Cada vía tiene como máximo un resultado. Si los pesos de una vía superan el 100%, se dividen por su suma. Si varias exposiciones ambientales proponen la misma enfermedad, se usa el mayor riesgo por enfermedad, incluido Sculk en Deep Dark.
- En frío, lluvia y pantano, los pesos de enfermedades comparten el porcentaje indicado para la exposición. El 0,01 % de calor se asigna a migraña mientras faltan nutrición e hidratación. La profundidad usa los cinco tramos acordados y la actividad de minería aplica ×0,25, ×1, ×1,5 y ×2. Los periodos de descanso tras dormir reducen la migraña durante diez minutos.
- La protección se multiplica por pieza y conserva el hueco del resultado original en el sorteo. Si evita el caso, cada pieza que contribuyó pierde un punto de durabilidad. Las máscaras y el traje se pueden fabricar y están en la pestaña de creativo. Peto, pantalones y botas biológicos tienen 256 usos por pieza y reducen entorno y minería en 80 %, 50 % y 50 %. El conjunto deja 0,20 × 0,50 × 0,50 = 5 % del riesgo. Al cargar el JSON antiguo se sustituye en memoria la regla original del peto al 95 % si faltan ambas piezas nuevas. El ajuste del peto no se escribe en disco. Las reglas personalizadas se mantienen. La mascarilla solo afecta a candidatos respiratorios, incluida la vía ambiental, y deja intacta malaria.
- Con Curios, los datos de Vitalis asignan a los jugadores la ranura compartida `head` con tamaño 1 y operación SET. Se conserva el tamaño superior que declare otro mod. Sin Curios se sigue usando el casco.
- Un caso principal ocupa plaza desde la incubación. Las complicaciones duran la fase aguda del caso principal y los casos crónicos conservan su predisposición entre crisis. Los frascos mantienen sus 135 segundos, sus propios efectos y su ficha de prueba. Mientras hay un frasco activo se muestran sus síntomas. Los relojes naturales siguen avanzando.
- Comandos de operador: `/vitalis infect <player> <disease>`, `/vitalis cure <player>`, `/vitalis status <player>` y `/vitalis immunity <player> <disease> <seconds>`. Infectar fuerza el caso respetando plazas y duplicados. Curar cancela los casos naturales, incluidas las incubaciones. Con permiso 2, agacharse y usar la ficha cancela a la vez todos los naturales y el frasco. Sin ese permiso solo termina el frasco. La cancelación limpia el estado del servidor y los síntomas sincronizados sin otorgar inmunidad ni protección de recuperación. Los nuevos casos conservan el historial y la predisposición previos para restaurarlos al cancelar. Para reiniciar de inmediato, usar `/vitalis infect @s <disease>`.
- Pruebas dentro de Minecraft: frascos, ficha e incubación silenciosa, contagio presintomático entre dos jugadores, densidad y carga con granjas, muerte/reconexión, daño tras reaparecer, comida y sushi, desgaste y ranuras opcionales, estaciones por dimensión, clima bajo techo, nieve y estructuras móviles de Aeronautics.


### Pruebas de evolución con permiso 2

La sintaxis es fija en inglés. Actualizamos las automatizaciones que usen nombres anteriores. No se registran alias. El autocompletado sugiere los mismos 23 identificadores de desarrollo en ambos idiomas. `/vitalis status @s` muestra los nombres traducidos y el tiempo de inmunidad restante en segundos. `/vitalis immunity @s cold 0` elimina la inmunidad efectiva al resfriado. Se admiten de 0 a 604800 segundos.

`/vitalis infect <player> <disease> [seconds] [grade] [phase]`

| Ejemplo | Resultado |
| --- | --- |
| `/vitalis infect @s cold` | Incubación, duración con variación y grado sorteados como antes. |
| `/vitalis infect @s cold 300` | 300 s exactos desde ahora, incluida la incubación. Grado aleatorio. |
| `/vitalis infect @s cold 300 3` | Grado III y fase de incubación por defecto. |
| `/vitalis infect @s cold 300 3 initial` | 60 s de inicio, 180 de aguda y 60 de recuperación. |
| `/vitalis infect @s cold 300 3 acute` | Decide la complicación una vez al ejecutar. 225 s de aguda y 75 de recuperación. |

Los argumentos son sucesivos. Se aceptan 1–107374182 s para que la conversión a ticks quepa en un entero. El grado visible 1–5 se guarda como 0–4 y debe tener peso positivo. Con duración explícita, `incubation` reserva al menos un segundo dentro del rango de la enfermedad y tres para las fases siguientes. Para resfriado el mínimo es 63 s. `initial` necesita tres segundos y `acute` dos. Las fases omitidas duran cero. Respeta plazas y duplicados. No registra contagio natural en DEBUG.


- `/vitalis recover @s [disease]` completa un caso principal por la ruta normal, con inmunidad si corresponde y protección de recuperación. Si hay varios, el identificador es obligatorio. Los síntomas se actualizan en el siguiente ciclo de un segundo. La ficha y `cure` siguen cancelando.
- En `vitalis-acquisition.toml`, `enableComplications = true` y `complicationMultiplier = 1.0` conservan las reglas. Cada peso JSON se multiplica por el factor global y por 0/0,5/1/2/3 según el grado I–V del principal y se limita a 1 antes del sorteo ponderado. Desactivar o usar 0 omite la decisión natural al entrar en fase aguda. Las complicaciones existentes siguen su evolución y las decisiones tomadas no se repiten al reactivar.
- `/vitalis complication @s sinusitis` usa el identificador de destino. Requiere un único caso compatible en fase aguda, sintomático y sin complicación. Para probarlo sin azar, ponemos el multiplicador a 0 antes de que `cold` alcance la fase aguda. También admite `otitis`, `pneumonia` con un origen compatible y `sculk` como agravamiento. No ocupa plaza ni sustituye un contagio en DEBUG.
- En cada actualización de síntomas, cada sonido natural se asigna al primer perfil activo que lo incluye, en el orden estable de los casos, sin ordenar por gravedad. Los perfiles idénticos o contenidos comparten emisiones. Por ejemplo, cold y sinusitis comparten SNEEZE y SNIFF y conservan COUGH. Si quedan sonidos propios en ambos perfiles, caso y complicación se turnan. Entre casos listos se atiende al más atrasado. Cada emisión guarda el próximo instante permitido para ese sonido en `cueClock` del jugador, acotado al catálogo. Se elige primero el sonido disponible con vencimiento más antiguo, con desempate aleatorio. Se conservan la espera inicial de 3 s, las pausas de 30–120 s y el mínimo global de 3 s. El gesto y la cara corresponden al dominante. Se agrupan partículas iguales y se mantienen las penalizaciones previas. El roce (RUB) sigue disponible para las demás enfermedades.

## Monitor de desarrollo

El protocolo de DEBUG pasa a la revisión 2. Usamos la misma compilación en servidor y cliente. El paquete privado conserva el canal, la cadencia y el límite de 32 000 caracteres. Si lo supera, se corta antes de una fila incompleta. Las cuatro secciones, filas y barras conservan sus separadores. El servidor marca cada campo traducible al construirlo, por ejemplo `~effect.vitalis.cold~`. El cliente resuelve la clave con Minecraft y aplica el color según la clave. Los identificadores de bloques, reglas, rutas y desencadenantes siguen siendo datos técnicos. No se buscan nombres dentro de esos campos.

El panel recompone las filas cuando cambia la instancia de idioma de Minecraft, el ancho o el contenido. Cambiar de idioma conserva los registros de la sesión. Los comandos, la ficha y el catálogo envían componentes traducibles. El microscopio usa recursos del cliente. El guardado y los cálculos conservan los identificadores canónicos.

General → Integraciones informa del servidor aunque la adquisición global esté apagada. Serene Seasons usa la caché por dimensión y distingue estación, exclusión local, ausencia, desactivación o error. Farmer’s Delight indica presencia y reglas disponibles, sin certificar artículos concretos. Los estados viajan en la actualización privada habitual. Las barras de incubación y fin avanzan de izquierda a derecha desde el inicio del caso. Las cifras cuentan segundos restantes y el grado figura en texto. Sin fecha de inicio guardada no se inventa el progreso.


En creativo o con `/give @s vitalis:debug_monitor`. Requiere permiso 2 en el servidor. Se activa al llevarlo en el inventario. Clic derecho alterna el HUD. Inicio / Fin recorren General, Riesgos, Enfermedades y Sorteos. Re Pág / Av Pág cambian de página. Se pueden reasignar en Controles → Vitalis · DEBUG. En `vitalis-vision-client.toml`, `debugScale` (0,5–3) es independiente de la escala GUI, `debugOpacity` (0,1–1) regula el fondo y `debugX` y `debugY` (0–1) sitúan el panel dentro del área disponible. Para observar la adquisición, la habilitamos en la configuración del servidor y pasamos a supervivencia. El monitor no salta la protección inicial ni fuerza tiradas. `/vitalis testimmunity <player> <enabled>` (permiso 2) impide materializar los contagios naturales positivos sin modificar sus sorteos. No cura casos ni modifica inmunidades, exclusiones o permisos. General muestra el estado, inicialmente desactivado. Se guarda en el NBT del jugador y persiste al reconectar y reaparecer. Usamos `/vitalis testimmunity @s false` al terminar. El equipo conserva su prevención y desgaste. Sorteos muestra positivo con prevención por inmunidad de pruebas y conserva el último contagio real.

El estornudo del resfriado usa el proveedor de partículas de Minecraft a escala 0,4 con el mismo color y la misma frecuencia. Si coincide con sinusitis, ambas comparten la emisión reducida. Sin resfriado, la sinusitis conserva el tamaño habitual.

Las complicaciones activas aparecen en morado y las resueltas en gris al comenzar la recuperación. El nombre se traduce en el cliente. Los identificadores de ranura (`chest`), origen (`ENVIRONMENT`), objetos y etiquetas se conservan para cotejarlos con la configuración.

- El servidor verifica permisos e inventario cada 20 ticks escalonados por UUID. Cada sesión privada conserva el último sorteo real y el último contagio adquirido, incluso tras cancelar o recuperar. Las omisiones indican el motivo sin consumir azar de infección. Comandos y complicaciones no sustituyen el contagio. Desactivar o retirar el monitor termina la sesión. No hay historial en disco.
- Las cuatro secciones usan filas ajustadas al ancho, encabezados dorados y hasta 40 filas por página según la altura. Los porcentajes muestran hasta cuatro decimales, con <0,0001% para positivos diminutos. Cuando redondear iguala el azar con un límite del intervalo se amplía la precisión en el detalle. El formato se aplica después de decidir el resultado.
- Sorteos muestra el resumen y después el detalle paginado con hora del servidor, fuente, pesos, intervalo original, corte de protección, azar en porcentaje y tiempo en µs. Riesgos distingue las muestras fechadas de los contadores actuales y muestra cobertura del equipo. Minería indica actividad, profundidad y caducidad del siguiente bloque entre los últimos 61. La exposición al cielo corresponde al último escaneo.
- El panel se dibuja una vez sobre chat, pausa e inventario sin navegar mientras están abiertos. Los síntomas permanecen en la capa de cámara bajo el HUD. La pausa real detiene la animación. Las enfermedades usan identificadores canónicos. Rojo indica positivo, verde negativo, gris omisión o ausencia, azul cifras y morado enfermedades.
- Enfermedades separa bienvenida, recuperación, protección de daño tras reaparecer, descanso e inmunidades individuales. Si la partida antigua solo guardó el plazo general, se muestra sin atribuirle origen.
- Peligrosidad clasifica la probabilidad final de la evaluación, condicionada al foco y candidato seleccionados en proximidad. Usa los umbrales de rareza del JSON: bajo por debajo de uncommon, moderado desde uncommon, alto desde common y crítico desde very_common. Con los valores iniciales los cortes son 0,015 %, 0,03 % y 0,05 %. Para alimentos se utilizan cortes independientes: 2%, 5% y 15%. No representa un riesgo acumulado.
- Cada candidato parte de la probabilidad de su regla. Se aplican los factores de actividad, descanso, densidad, configuración y estación que correspondan. Por enfermedad se toman máximos independientes antes y después del equipo. Las sumas se dividen por el máximo entre 1 y el peso total previo al equipo. La cabecera muestra riesgo conjunto antes y después de protección. El sorteo recorre los intervalos originales y puede quedar dentro de una zona protegida. No basta comparar el azar con el total reducido.
- Se muestran los equipos coincidentes y la reducción efectiva de cada evaluación. Curios, Farmer's Delight y Serene Seasons siguen siendo opcionales. Se reutilizan las entidades y los sorteos de la partida. No se guardan trazas en disco.

## Síntomas en primera persona

[Tabla de perfiles y distancias](fase-01-correcciones.md). La gravedad natural interna 0 es asintomática. Los grados 1–4 se muestran como II–V. En inicio se usa II, en fase aguda el grado completo y en recuperación I. Los frascos usan su escala I–V y su temporizador original. Cada componente toma el máximo de los casos sintomáticos. Solo se sincronizan cambios de perfil.

La migraña usa el canal alfa del velo en blanco. La intensidad objetivo es el grado dividido entre cinco por el cuadrado de la luz local normalizada en los ojos. El cliente interpola el cambio y aplica su ajuste de intensidad. El End mantiene su velo independiente. El empañado ocupa toda la pantalla detrás del HUD, con centro transparente y degradado periférico sin recortes. El cliente interpola opacidad y alcance relativo de la niebla sin tocar chunks. El mareo usa la distorsión nativa durante 80 ticks, con una pausa de 42 menos 6 segundos por grado (36 a 12 s). Respeta la intensidad de Vitalis y la escala de distorsión del juego. No añade efectos de estado. En NeoForge 21.1, `RenderGuiEvent.Pre` precede a CAMERA_OVERLAYS. Allí se restauran los dos valores de giro guardados antes del fotograma, manteniendo el giro del mundo y los valores originales de portal o náusea vanilla para el HUD. `RenderFrameEvent.Post` cubre fotogramas sin HUD. No se cancela ninguna capa. [Protocolo de regresión](regresion.md). Los efectos visuales están comprobados en partida individual. Su verificación en red queda pospuesta hasta la batería específica de multijugador.
