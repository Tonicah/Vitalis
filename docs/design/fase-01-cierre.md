# Vitalis · Cierre de la fase 01 — Correcciones 42–43

**Estado: especificación aprobada por Tonicah el 18/12/2026; implementación y regresión automática completadas. Tonicah comunicó la corrección visual y la creación del archivo independiente; 43-B implementada y pendiente de comprobación en partida.**

[Resultados y protocolo](regresion.md#correcciones-4243) · [Configuración y recuperación](contagios.md#configuración-de-alimentos).

Rama: `vitalis/fase-01-idiomas`, [PR #2](https://github.com/Tonicah/Vitalis/pull/2). Mantener Vitalis 0.5.3, Minecraft 1.21.1, NeoForge 21.1.268 y Java 21. Leer [AGENTS.md](../../AGENTS.md), [ROADMAP.md](../../ROADMAP.md), [equipamiento 01-B](fase-01-equipamiento.md) y [regresión](regresion.md#validación-individual-tras-01-b). No fusionar con main, iniciar la fase 02, modificar README sin petición ni implementar la propuesta de selector de sorteos del DEBUG, descartada por Tonicah.

## 42 · Geometría del vestuario

En la prueba 83, con la skin Slim, Tonicah observó problemas de cobertura en los laterales de las piernas y de solapamiento entre prendas. Las botas presentan el defecto incluso sin pantalones. El traje biológico también deja piel visible en el lateral de la pierna y presenta uniones defectuosas. Las capturas muestran además posibles intersecciones en cuello/hombros, cintura y puños; aislar cada pieza para identificar su causa real.

- Corregir anchura, profundidad, posición y geometría (incluidos UV o textura solo si son la causa) de pantalones térmicos y botas impermeables/de vadeo; la bota debe cubrir tanto la piel como el pantalón, sin parpadeos, con el aspecto de pantalón metido dentro de la caña.
- Ajustar las uniones entre bufanda y chaquetas, y entre torso, pantalones y botas biológicos; revisar puños, tobillos y cualquier pieza afectada por el mismo problema. El traje biológico debe cubrir el cuerpo en las zonas correspondientes de cada pieza, tanto por separado como en conjunto.
- Mantener la estética aprobada, paleta, malla, pompón y visor. No cambiar protecciones, desgaste, durabilidad, recetas, identificadores, estadísticas ni comportamiento de las ranuras. Curios sigue siendo opcional.
- Verificar Steve/Classic y Alex/Slim, piezas combinadas y aisladas, primera y tercera persona, caminar, agacharse, nadar y girar la cabeza; probar con armadura vanilla y visibilidad Curios activada/desactivada. No afirmar que el modelo es correcto en juego solo porque compile.
- Añadir comprobaciones automáticas deterministas donde la geometría y los recursos puedan verificarse sin cliente. Repetir el test 83 en Minecraft; Tonicah realizará la validación visual.

## 43 · Separación de la configuración alimentaria

Crear `config/vitalis-food.json` como fuente única de configuración de alimentos. Trasladar las categorías por ID (`foodCategories`) y las reglas alimentarias (`food`, probabilidades, selectores por ID/etiqueta, excepciones y condiciones de mod) actualmente en `vitalis-acquisition.json`. Mantener las reglas de adquisición no alimentaria, los ajustes TOML generales, las estaciones y los perfiles de ropa donde corresponden.

- En una instalación limpia, generar ambos JSON con sus ámbitos respectivos. No duplicar reglas activas entre ellos.
- En una instalación anterior, migrar automáticamente los alimentos existentes, incluyendo categorías personalizadas, probabilidades, selectores y condiciones de Farmer's Delight. Respetar la semántica de `balanceProfile` y `migrateLegacyBalance`: no volver a migrar perfiles ya equilibrados ni aplicar dos veces los factores. No perder modificaciones de usuario ni sobrescribir un archivo independiente ya existente.
- Si existe un `vitalis-food.json` válido, aplicar únicamente sus reglas alimentarias. Conservar evidencia recuperable de las antiguas entradas si se retiran del JSON de adquisición; solo limpiar esas claves después de crear y validar correctamente el nuevo archivo. Salvaguardar versiones originales antes de modificar archivos existentes. Si hay un error de escritura o formato, conservar los datos, emitir un diagnóstico útil y evitar migraciones parciales o fallback silencioso con reglas contradictorias.
- Mantener prioridades vigentes: ID personalizado, reglas explícitas, integradas, etiquetas Vitalis y etiquetas comunes. Respetar alimentos al 0 % o sin clasificar (sin reemplazar el último sorteo), compatibilidad opcional con Farmer's Delight y Serene Seasons, multiplicadores y funcionamiento DEBUG actual.
- No rebalancear. Valores base actuales: seguro 0 %, pescado crudo 2 %, carne cruda 4 %, pollo crudo 8 %, contaminado 50 %, podrido 80 %. Los valores personalizados prevalecen según las reglas vigentes y los modificadores estacionales se mantienen fuera del consumo desde 43-C.
- Actualizar los archivos de ejemplo y la documentación sobre ubicación, formato, migración, precedencia, reinicio y recuperación ante errores. No añadir una configuración de nutrición ni nuevas funcionalidades.
- Probar determinísticamente instalación limpia, migración de perfiles antiguos/personalizados, nueva fuente presente, validación de errores, idempotencia tras reiniciar, conservación de reglas no alimentarias, prioridad y ausencia de doble cómputo. Mantener toda cobertura anterior.

## 43-B · Formato simplificado de la configuración alimentaria

**Aprobado por Tonicah tras comprobar la creación de `vitalis-food.json` el 18/12/2026. Implementada.** [Regresión 43-B](regresion.md#mejora-43-b). Es un refinamiento de 43, no la mejora 44 de DEBUG (descartada). El archivo de la mejora 43 exportaba las reglas internas. El formato habitual de 43-B es el siguiente.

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

Ejemplo de personalización de `customFoods` (IDs y categorías):

```json
{
  "minecraft:chicken": "safe",
  "ejemplo:carne_cruda": "raw_meat",
  "farmersdelight:bacon": "raw_meat"
}
```

- El mod conserva internamente las clasificaciones, excepciones, etiquetas y reglas predeterminadas de Minecraft, Farmer's Delight y las etiquetas comunes/Vitalis. No volcarlas al archivo de usuario. Resolver las clasificaciones predeterminadas con las probabilidades de `categories`; cambiar una categoría debe afectar sus alimentos sin enumerarlos individualmente. `safe` conserva la semántica de riesgo cero y sin sorteo. Las demás probabilidades se validan en 0–1.
- `customFoods` asigna una categoría por ID completo, incluso para mods que aún no estén instalados. Tiene prioridad sobre reglas integradas y etiquetas, como el anterior `foodCategories`. Conservar la compatibilidad opcional, los modificadores de Serene Seasons en las vías no alimentarias y el comportamiento actual de los sorteos y DEBUG.
- No perder probabilidades individuales, selectores por etiquetas ni condiciones de mod configurados por usuarios en `food`. Conservar solo las excepciones realmente personalizadas mediante un apartado avanzado opcional, por ejemplo `advancedRules` con las reglas explícitas compatibles anteriores; no generarlo en instalaciones sin excepciones. Preservar su precedencia y orden: ID categorizado personalizado, excepciones explícitas por ID/etiqueta, reglas integradas y etiquetas. Los detalles de representación y metadatos de versión pueden ajustarse técnicamente sin aumentar la complejidad del archivo normal o cambiar su comportamiento.
- Migrar desde los formatos anteriores, tanto el JSON independiente creado por 43 como el combinado anterior. Identificar las reglas de fábrica con sus perfiles históricos y conservar el significado de `balanceProfile` y la política de migración existente; no interpretar las reglas estándar copiadas como personalizaciones ni aplicar ajustes dos veces. Una regla personalizada que no pueda representarse por categoría debe permanecer como excepción avanzada. Priorizar la conservación ante ambigüedad. Guardar copia recuperable del archivo antes de migrar; validar antes de reemplazarlo, no sobrescribir configuraciones simplificadas válidas y hacer la migración idempotente.
- Mantener las probabilidades base, multiplicadores, prioridades, compatibilidades y el resultado de las reglas previas para configuraciones sin cambios. No rebalancear, tocar el DEBUG, los modelos o la adquisición ajena a la comida. No añadir nutrientes, interfaz nueva ni otros sistemas.
- Documentar el formato con ejemplos de cambio de categoría, asignación de alimentos y edición de excepciones avanzadas; mantener la guía de migración y recuperación. Añadir regresión determinista de la configuración limpia/simplificada, modificación de categoría aplicada a varios alimentos, IDs y etiquetas, migración de reglas de fábrica y personalizadas, archivos inválidos, reinicios y compatibilidad con los dos formatos antiguos. Comparar decisiones efectivas antes/después, incluyendo reglas de Farmer's Delight y alimentos seguros/sin clasificar. Ejecutar la batería completa y registrar Build y recuento reales.

## 43-C · Riesgo alimentario independiente de la estación

La vía de consumo conserva la probabilidad configurada y el multiplicador global. La estación no interviene en ese sorteo. Se conservan las tablas de gastroenteritis y los demás riesgos estacionales. [Guía de alimentos](contagios.md#configuración-de-alimentos).

## 43-D · Configuración de equipamiento

El [formato simplificado](fase-01-equipamiento.md#formato-simplificado-de-43-d) separa `maxProtection`, `clothing`, `customEquipment` y `customTags`. Solo las prendas de `clothing` se desgastan por prevención de forma predeterminada. Se permiten excepciones mediante `wearOnPrevention`. La conversión de perfiles antiguos comprueba su equivalencia y guarda copia antes de sustituir el archivo. [Resultados y pruebas 90–95](regresion.md#mejoras-43-c-y-43-d).

## Criterios de entrega

1. Auditar únicamente las pruebas y archivos relevantes; conservar la batería de regresión. Ejecutar `bash gradlew build` y comprobar que `:test` ejecuta la suite completa, sin omisiones; si se reutiliza indebidamente la caché, repetir con `--rerun-tasks`. Registrar recuento y referencias reales.
2. Mantener adquisición natural desactivada de fábrica, internacionalización es_es/en_us y dependencias opcionales. No añadir comentarios en el código.
3. Actualizar [regresión](regresion.md), [ROADMAP](../../ROADMAP.md) y PR #2 con lo implementado y lo pendiente. No cerrar los supuestos manuales aún sin verificar ni declarar la fase 01 completamente validada antes de repetir la prueba visual y la migración.
4. Devolver resumen y build para que Tonicah compruebe en Minecraft. El JAR solo se entrega si se solicita. Multijugador (46–48 y 89) permanece aplazado.
