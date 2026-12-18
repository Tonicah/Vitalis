# Vitalis · Fase 01-B — Equipamiento de prevención

**Estado: implementada la fase 01-B en el PR #2. Validación en Minecraft pendiente.**

Rama de trabajo: `vitalis/fase-01-idiomas`, PR #2. Mantener la versión y la adquisición natural deshabilitada de fábrica. No fusionar con main ni iniciar la fase 02. Leer [AGENTS.md](../../AGENTS.md) y consultar solo los archivos de código y pruebas relacionados con este bloque. [Hoja de ruta](../../ROADMAP.md) · [Catálogo vigente](fase-01-catalogo.md) · [Motor de adquisición](contagios.md) · [Protocolo de regresión](regresion.md).

## Uso de esta revisión

En el primer arranque, el servidor crea `config/vitalis-clothing.json`. Reiniciar después de editarlo. Se envían los perfiles al cliente al entrar. No hay escaneos adicionales. La quinta sección del monitor muestra equipo, reducciones por factor, última comparación de riesgos de entorno o proximidad y desgaste observado en la última prevención de la sesión. Inicio/Fin cambian de sección y Re Pág/Av Pág desplazan el contenido.

- Curios utiliza `head`, `face`, `necklace`, `body`, `legs` y `feet`. Las máscaras antiguas permanecen en `head` con su daño y cantidad. Se lee primero la ranura específica, después la heredada y por último la vanilla. El ojo controla el dibujo incluso cuando hay una segunda máscara. La pieza suplente no suma protección. El traje biológico conserva sus ranuras de armadura y reglas propias.
- Los perfiles exactos prevalecen. Si hay varias etiquetas, gana la primera por ID en orden lexicográfico. Escribirlas sin `#`. Un perfil que cubra más de un factor activo usa su porcentaje mayor una sola vez. Las reducciones de distintas piezas se multiplican y se aplica el límite global al intento. Por eso el desglose por factor y la reducción neta del intento pueden diferir.
- La malaria ambiental usa insectos. La fiebre del pantano mantiene sus zonas y añade el factor agua al estar en ella. La exposición general por inmersión sigue su propia tabla. Las vías respiratorias ambientales pueden coincidir con lluvia o frío. Minería usa su factor propio.
- La configuración de adquisición anterior queda intacta. Al crear el archivo, las reglas originales de mascarillas y cuero se trasladan a perfiles de ropa. Si se habían modificado o eliminado, se omite su plantilla para mantener la personalización. Las reglas heredadas restantes se consultan solo si no existe un perfil en el archivo nuevo. Para pasar una de ellas a ropa, crear su perfil explícito. Los objetos externos solo pierden usos por prevención con `wearOnPrevention: true` y si admiten daño.
- Los porcentajes de cada factor admiten 0–100 y el límite admite 0 hasta menos de 100. Un límite inválido vuelve a 95. Un perfil inválido se omite con aviso. Un archivo ilegible no se sobrescribe. Los identificadores ausentes se conservan para futuras instalaciones.

[Pruebas, resultados y pendientes](regresion.md#equipamiento-01-b)

## 1. Objetivo y alcance

Crear un sistema de vestimenta extensible que reduzca los riesgos de adquisición sin obligar a reservar numerosas casillas del inventario ni sustituir la armadura de combate cuando Curios esté instalado. No otorgar protección por llevar un objeto guardado. La vestimenta protege frente a riesgos concretos, no cura enfermedades ni equivale a inmunidad.

En esta entrega: catálogo básico, recetas, equipamiento, visibilidad, protecciones, desgaste, compatibilidad configurable, diferenciación entre malaria y fiebre del pantano y feedback al jugador. El traje biológico conserva sus mecánicas actuales; su revisión es visual. No crear un sistema textil, armarios, percheros, conjuntos guardados ni equipamiento especializado nuevo de Sculk o End en este bloque.

## 2. Ranuras y presentación

| Ranura funcional | Ejemplos |
| --- | --- |
| Cabeza | Sombreros, gorros, capuchas |
| Rostro | Mascarillas, respiradores, velos |
| Cuello | Bufandas, pañuelos |
| Torso | Chaquetas, abrigos, impermeables |
| Piernas | Pantalones |
| Pies | Botas |

- Con Curios instalado, habilitar automáticamente las seis ranuras de vestimenta de modo que no sustituyan las cuatro ranuras de armadura de Minecraft. Respetar las ranuras y objetos de otros mods y no duplicar capacidades arbitrariamente.
- Curios sigue siendo opcional. Sin él, las prendas compatibles pueden equiparse en las ranuras vanilla correspondientes (cabeza/rostro en casco, torso en peto, piernas en pantalones y pies en botas). No inventar una ranura vanilla para el cuello; si una prenda no dispone de ranura compatible, informar de que necesita Curios. Conservar el uso anterior de las mascarillas en el casco.
- Compatibilidad con partidas anteriores: las mascarillas que se encuentren en la ranura Curios head preexistente no deben desaparecer, duplicarse ni dejar de proteger al actualizar. Evitar el doble cómputo de una misma pieza y la acumulación de dos mascarillas por la coexistencia de ranuras antigua y nueva. Verificar los datos existentes y definir la migración concreta antes de modificar registros.
- Cada ranura Curios permite mostrar u ocultar su prenda de manera independiente. Ocultarla no la desequipa ni altera protección o desgaste. Respetar visibilidad en multijugador y la representación de la armadura normal. Las prendas de Vitalis deben incluir representación vestida además del icono de inventario; utilizar pixel art coherente con Minecraft. Los objetos externos conservan su propio sistema de renderizado, sin fabricar modelos automáticamente.
- Diseñar registros, etiquetas y perfiles de protección para poder ampliar el vestuario sin reescribir el cálculo de adquisición.

## 3. Catálogo básico aprobado

Trece prendas, incluidas las dos mascarillas ya existentes. Los porcentajes expresan reducción del riesgo de Vitalis y los valores son configurables. Materiales vanilla, sin crear ingredientes intermedios ni imponer Create. Conservar las recetas e identificadores existentes de las mascarillas.

| Prenda | Ranura | Factor | Protección | Durabilidad | Ingredientes |
| --- | --- | --- | ---: | ---: | --- |
| Sombrero de paja | Cabeza | Calor | 35 % | 12 | 5 trigo + 2 hilo |
| Gorro de lana | Cabeza | Frío | 35 % | 12 | 3 lana + 2 hilo |
| Mascarilla básica | Rostro | Respiratorio y minería | 50 % | Actual | Receta actual |
| Mascarilla avanzada | Rostro | Respiratorio y minería | 85 % | Actual | Receta actual |
| Velo protector antimosquitos | Rostro | Insectos | 50 % | 8 | 6 hilo |
| Bufanda de lana | Cuello | Frío | 20 % | 12 | 2 lana + 2 hilo |
| Chaqueta transpirable | Torso | Calor | 60 % | 20 | 4 lana + 3 hilo |
| Abrigo de invierno | Torso | Frío | 60 % | 20 | 6 lana + 2 cuero |
| Impermeable | Torso | Lluvia | 75 % | 24 | 5 cuero + 3 bolas de slime |
| Chaqueta antimosquitos | Torso | Insectos | 65 % | 20 | 3 lana + 6 hilo |
| Pantalones térmicos | Piernas | Frío | 25 % | 20 | 5 lana + 2 hilo |
| Botas impermeables | Pies | Lluvia | 35 % | 32 | 4 cuero + 2 bolas de slime |
| Botas de vadeo | Pies | Agua y pantano | 60 % | 32 | 6 cuero + 3 bolas de slime |

- Elegir patrones de mesa de trabajo sencillos y reconocibles, manteniendo las cantidades acordadas. Usar etiquetas de materiales vanilla cuando sean adecuadas (por ejemplo, lana). Las recetas están diseñadas para poder cambiar posteriormente si se añaden textiles especializados.
- Referencia artística aprobada: lámina «VITALIS · Vestuario inicial» (adjuntada por Tonicah a la conversación de implementación). Utilizarla para diseñar los modelos 3D vestibles, sus texturas pixel art y los iconos de inventario; no tratar la lámina como una textura ni extraer de ella recortes para los objetos. Crear recursos originales adecuados a la geometría y resolución de Minecraft, con siluetas y paletas coherentes. La lámina es una guía estética; no sustituye las protecciones, recetas ni demás reglas de esta especificación.
- El gorro de lana es burdeos, de punto, con borde doblado y **pompón visible en la parte superior**, tanto en el modelo como en el icono. Esta corrección prevalece sobre la lámina general.
- Estética antimosquitos: velo con malla alrededor del rostro y chaqueta clara inspirados en la ropa de apicultura. Son prendas de protección contra insectos dentro de la ficción de Vitalis, no nuevas entidades ni una recomendación real de prevención.
- Botas de vadeo: goma impermeable y caña alta. Diferenciarlas visualmente de las botas impermeables normales.
- Las prendas cotidianas no deben convertir el equipamiento especializado o una armadura de combate en algo obligatorio. No introducir estadísticas de combate adicionales para la ropa por defecto.
- Traje biológico: referencia visual de traje NBQ amarillo con capucha, visor oscuro, respirador, guantes negros y botas oscuras. Mantener el comportamiento y protección existentes, sin añadir filtros, descontaminación ni un nuevo sistema de contaminación. Las mascarillas existentes siguen siendo el recurso principal frente al contagio respiratorio. No aumentar sus porcentajes de forma automática; reevaluar en pruebas si fuera necesario.

## 4. Configuración separada y compatibilidad universal

Crear `config/vitalis-clothing.json`, independiente de la configuración de adquisición y alimentación. Debe contener perfiles por identificador de objeto y por etiqueta, incluidos objetos de Minecraft y de otros mods. Los usuarios podrán modificar perfiles originales de Vitalis, añadir prendas y armaduras manualmente y decidir frente a qué factores protegen y si sufren desgaste. No exigir integración individual con cada mod.

### Formato simplificado de 43-D

El [archivo de fábrica](../../src/main/resources/vitalis-clothing.json) conserva las 13 prendas de Vitalis, las cuatro piezas de cuero y el límite del 95 %. En `clothing` se admite el nombre corto o el ID completo de Vitalis. En `customEquipment` y `customTags` usa IDs completos. Introduce cada porcentaje directamente en el perfil.

Este ejemplo parcial muestra las dos excepciones posibles de desgaste. Conserva las demás entradas al editar tu archivo.

```json
{
  "maxProtection": 95,
  "clothing": {
    "wool_hat": { "cold": 35 },
    "wool_scarf": { "cold": 20, "wearOnPrevention": false }
  },
  "customEquipment": {
    "minecraft:leather_chestplate": { "cold": 20 },
    "examplemod:explorer_jacket": { "cold": 40, "rain": 65, "wearOnPrevention": true }
  },
  "customTags": {
    "examplemod:rainwear": { "rain": 35 }
  }
}
```

El gorro y la chaqueta del ejemplo pueden perder un uso al evitar una adquisición. La bufanda, el peto de cuero y la etiqueta de lluvia protegen sin desgaste preventivo. El valor implícito de `wearOnPrevention` es `true` en `clothing` y `false` en las otras dos secciones. El desgaste normal del juego permanece intacto. Para evitar ambigüedades, asigna cada ID a una sola sección.

**Migración y recuperación.** Al iniciar, el servidor lee `items` y `tags` antiguos, extrae los factores de `protection` y conserva los valores de desgaste que difieran del nuevo valor predeterminado. Compara los perfiles efectivos, guarda el original en `vitalis-clothing.json.<número>.bak`, verifica el archivo temporal y sustituye el anterior de forma atómica. No repone entradas eliminadas. El archivo simplificado se lee sin reescribirlo.

Si el original contiene errores o formatos mezclados, comprueba los avisos del registro. Se conserva el archivo sin convertir. Para recuperar la versión previa, detén el servidor, aparta el archivo actual, restaura la copia con el nombre `vitalis-clothing.json` y vuelve a arrancar. Comprueba los perfiles antes de eliminar las copias.

El ejemplo ilustra la edición por usuarios, no establece nuevos valores por defecto para objetos vanilla o de terceros. Identificadores de factores acordados para los perfiles:

| ID | Riesgo |
| --- | --- |
| `heat` | Calor |
| `cold` | Frío |
| `rain` | Lluvia |
| `water` | Exposición al agua |
| `insects` | Exposición a insectos |
| `swamp` | Condiciones del pantano |
| `respiratory` | Contagio respiratorio |
| `mining` | Exposición durante la minería |
| `sculk` | Corrupción de Sculk |
| `end` | Cristalización del End |

- Resolver factores a partir de las vías y condiciones del motor existente, no crear un segundo motor de enfermedad ni introducir nuevos escaneos periódicos.
- Proteger solo cuando el objeto esté equipado efectivamente en una ranura Curios válida o de armadura vanilla, no en inventario, mano ni ranura cosmética.
- Evitar aplicar varias veces el mismo perfil al coincidir ID y etiquetas o al detectar el mismo objeto por varios mecanismos. Una regla explícita de objeto tiene prioridad sobre etiquetas; definir selección estable para etiquetas coincidentes, sin sumar perfiles por coincidencia accidental. Los porcentajes de distintos factores de un mismo perfil son independientes.
- Reutilizar o migrar de forma compatible las reglas de protección previas que correspondan a la ropa, sin sobrescribir configuraciones personalizadas ni generar dos fuentes de protección. Conservar configuraciones preexistentes y documentar el proceso.
- Admitir IDs de mods no instalados sin fallos; ignorar durante el juego entradas inválidas o no disponibles con diagnóstico útil. Validar porcentajes, factores y límites. No tratar una entrada de configuración como una orden para equipar un objeto en cualquier ranura.
- Criterio técnico conservador: para objetos externos, no provocar desgaste adicional si no se ha habilitado expresamente; si no son dañables, no consumir ni destruir objetos arbitrariamente. La ropa de Vitalis usa su durabilidad y las reglas de desgaste acordadas.

## 5. Cálculo de protección y desgaste

Combinar de forma multiplicativa las protecciones de varias prendas que actúen sobre el mismo factor:

`reducción = 1 - producto(1 - protecciónIndividual)`, usando fracciones en el cálculo interno.

Aplicar un límite configurable de protección efectiva, por defecto 95 %, sin conceder inmunidad absoluta. Ejemplos sin otros modificadores ni cambios de configuración:

- Calor (sombrero 35 % + chaqueta 60 %): 74 %.
- Frío (gorro 35 % + bufanda 20 % + abrigo 60 % + pantalones 25 %): 84,4 %.
- Lluvia (impermeable 75 % + botas 35 %): 83,75 %.
- Insectos (velo 50 % + chaqueta 65 %): 82,5 %.

Mantener las probabilidades base, intervalos, densidad, modificadores ambientales/estacionales, plazas e inmunidades ya equilibrados. No incrementar frecuencias para producir desgaste. Una mascarilla no protege frente a malaria; no aplicar un factor de protección a una vía que no le corresponde. Agua, lluvia, pantano y otros factores no son automáticamente equivalentes.

Utilizar el mismo valor aleatorio del intento para comparar el riesgo sin protección y con la protección efectiva, tal como se acordó para prevención anteriormente. Si el intento fracasa gracias a la protección:

- **Desgastar un punto todas las prendas que contribuyan a bloquear el factor pertinente**, no elegir solamente una.
- Ejemplo: adquirir una enfermedad por frío se evitó gracias al gorro, bufanda, abrigo y pantalones térmicos; las cuatro piezas pierden un punto. No desgastar mascarilla, impermeable u otra pieza ajena al cálculo.
- Si intervienen varios factores, cada objeto participante pierde como máximo un punto por intento evitado, aunque su perfil contemple varios de ellos.
- No desgastar al fallar el sorteo sin ayuda de la protección, al infectarse, al caminar, correr, combatir, permanecer bajo lluvia o simplemente llevar puesta la ropa. Conservar el comportamiento vanilla del daño de combate cuando corresponda a armadura ajena; Vitalis no añade desgaste ambiental periódico.
- Resolver en servidor, sincronizar cambios necesarios y respetar las reglas de rotura y guardado de objetos. La durabilidad indica cuántas adquisiciones evitadas puede ayudar a bloquear una prenda antes de agotarse, no los segundos de uso.

## 6. Malaria y fiebre del pantano

- **Malaria:** asociar su exposición ambiental a insectos en zonas de riesgo. Proteger con velo y chaqueta antimosquitos. No añadir entidades mosquito, IA ni simulación adicional. No otorgar protección frente a malaria mediante mascarillas respiratorias.
- **Fiebre del pantano:** asociar su exposición a condiciones del pantano y del agua en ese contexto; proteger con botas de vadeo. No confundirla con malaria ni convertir toda agua del mundo en riesgo de fiebre del pantano.
- Mantener las enfermedades, perfiles y demás fuentes de adquisición vigentes. Ajustar la clasificación de los riesgos necesaria para diferenciar estos dos factores, sin rebalancear de manera general todos los casos ni introducir enfermedades nuevas.
- Reutilizar la lógica y los modificadores de adquisición actuales, sin escaneos extra ni dependencias de otros mods.

## 7. Información y traducciones

- Tooltip de prendas: protección por factor, durabilidad efectiva y ranura cuando corresponda. Aplicarlo también a objetos externos con perfil configurado; no inventar durabilidad para objetos que no la tengan. Mostrar valores configurados reales, no números fijos en textos.
- Ampliar el monitor DEBUG existente con una sección de equipamiento: prendas equipadas, factores activos, porcentajes combinados efectivos, riesgo antes/después de aplicar la protección y prendas desgastadas en el último intento evitado. No fabricar evaluaciones, sorteos o daños que no existieron, ni introducir escaneos nuevos solo para mostrar datos. Mantener las secciones y convenios de DEBUG vigentes.
- Textos visibles traducibles, `es_es.json` y `en_us.json` sincronizados; conservar identificadores técnicos y comandos en inglés. No añadir idiomas nuevos.
- Cliente a cargo de representación y textos localizados; servidor a cargo de equipamiento efectivo, configuración, protección y desgaste.

## 8. Regresión y validación

Consultar solo las pruebas relevantes y reutilizar la infraestructura existente. Añadir o ampliar pruebas deterministas para:

- Reglas de configuración y prioridad por ID/etiqueta, perfiles de terceros, entradas ausentes/erróneas y conservación de configuraciones de partidas anteriores.
- Las seis ranuras y alternativas vanilla sin Curios; equiparse frente a simplemente transportar, máscara anterior y prevención de doble cómputo.
- Cálculos multiplicativos, límite configurable, separación por factor y por vía de adquisición, ejemplos numéricos de los cuatro conjuntos.
- Mismo sorteo con y sin protección; desgaste de todas las piezas que participaron, no de las piezas ajenas; un punto máximo por pieza en un intento, no desgaste espontáneo, protección y desgaste externo configurable.
- Separación malaria/insectos y fiebre del pantano/agua/pantano; mascarilla no protege contra malaria; conservar alimentación segura, inmunidades y resto de adquisición.
- Paridad de claves/parámetros de idiomas, recetas/registro del catálogo y coherencia de DEBUG y tooltips.

Ejecutar la regresión automática completa y el Build antes de aceptar cambios funcionales, comprobando que `test` ejecuta las pruebas; resumir resultados y errores sin copiar logs completos. Registrar pendientes y pruebas en Minecraft por separado en [regresion.md](regresion.md). Validar en juego las recetas, modelos, coexistencia ropa/armadura, visibilidad por ranura, cambios de equipo, persistencia al guardar y volver a entrar, Durabilidad/DEBUG y alternativas sin Curios. Verificar visibilidad y sincronización en multijugador cuando se pueda realizar la prueba correspondiente; no darla por superada solo por compilar.

## 9. Ampliaciones reservadas (no implementar ahora)

- Armario y perchero de ropa: almacenamiento y cambio manual rápido de conjuntos completos, visualización de prendas y decoración.
- Conjuntos y mejoras mediante recetas que combinen protecciones (abrigo impermeable, chaqueta tropical, botas de expedición, etc.), variantes estéticas y colores.
- Materiales textiles intermedios y una posible integración con Create para fabricación automatizada.
- Equipamiento nuevo especializado de Sculk, End y laboratorios (filtros y descontaminación).

No crear estas funcionalidades adelantadas. La arquitectura de las prendas debe facilitar ampliarlas posteriormente.

## 10. Criterios de ejecución

Implementar como un bloque coherente en una conversación de desarrollo nueva, partiendo de esta especificación aprobada. Mantener los acuerdos previos de Vitalis, su catálogo vigente, PR y rama de trabajo. No actualizar README ni entregar JAR salvo petición expresa. Cualquier cambio de alcance, receta, equilibrio o protección no acordado requiere confirmación de Tonicah; los detalles técnicos orientativos anteriores se pueden adaptar a la implementación existente sin cambiar el comportamiento acordado. Actualizar el estado del ROADMAP y el protocolo de regresión cuando la implementación y sus comprobaciones hayan ocurrido realmente.
