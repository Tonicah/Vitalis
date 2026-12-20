# Fase 01 · Compatibilidad, mensajes de muerte y catálogo (39–41)

Decisiones aprobadas del 17/12/2026, posteriores a las comprobaciones individuales 65–71. **Implementado en el PR #2.** [Configuración alimentaria](contagios.md#clasificación-por-id) · [Migración de partidas](contagios.md#actualizar-una-instalación-anterior) · [Resultados y validación final](regresion.md#cierre-de-la-fase-01).

## 39 · Compatibilidad alimentaria universal y configurable

En la mejora 39 se reutilizó `config/vitalis-acquisition.json` (la fuente alimentaria definitiva desde 43 es `config/vitalis-food.json`) y los selectores por ID y etiqueta que ya existían: no duplicar el motor de riesgos. Incorporar una clasificación explícita personalizable por ID de objeto, aplicable a cualquier mod sin dependencias obligatorias. Permitir que los creadores de modpacks añadan alimentos desconocidos o sobrescriban los conocidos, asignándoles una categoría. Los siguientes nombres son los identificadores admitidos para la configuración:

| Categoría | Riesgo base |
| --- | ---: |
| `safe` | 0 % |
| `raw_fish` | 2 % |
| `raw_meat` | 4 % |
| `raw_poultry` | 8 % |
| `contaminated_food` | 50 % |
| `rotten_food` | 80 % |

Prioridad: clasificación o regla explícita personalizada > reglas específicas integradas por ID > etiquetas de Vitalis ampliables con datapacks > etiquetas comunes de NeoForge > alimento no clasificado (0 %). Resolver una sola regla; no sumar riesgos por pertenecer a varias etiquetas. Conservar probabilidades y reglas personalizadas anteriores, las excepciones de Farmer's Delight y, en la revisión histórica de 39, los modificadores estacionales. Desde 43-C, el consumo es independiente de la estación. Validar IDs, categorías y coexistencia con selectores anteriores; un ID configurado no convierte un objeto en comestible. Usar, por ejemplo, `otro_mod:venison` como `raw_meat` sin exigir que el mod esté instalado.

La evaluación sigue realizándose al finalizar el consumo, sin nuevos escaneos periódicos. DEBUG debe distinguir la procedencia de la regla (configuración personalizada, etiqueta propia/común, regla integrada, integración Farmer's Delight o sin clasificar). Los alimentos con riesgo cero siguen sin sorteo ni alteración del último sorteo válido. Si se muestra la clasificación de un alimento sin riesgo, hacerlo sin fabricar un sorteo.

## 40 · Mensajes de muerte por enfermedad

Sustituir el mensaje genérico de daño mágico por uno que identifique la enfermedad que realmente provocó la muerte, con textos traducibles en español e inglés (p. ej. «El jugador ha fallecido a causa de una neumonía»). Mensajes coherentes con el diagnóstico o complicación real, sin variantes aleatorias inconexas ni referencias a enfermedades que el caso no incluye. Reutilizar la atribución de muerte existente; no atribuir muertes externas ni modificar el comportamiento de otros daños, el límite no letal del asma, las inmunidades, los casos coexistentes o la protección al reaparecer.

## 41 · Catálogo de enfermedades

Reducir el catálogo jugable inicial a **13 enfermedades principales y 2 complicaciones exclusivas**, 15 afecciones activas en total. Las tres descartadas se eliminan definitivamente del contenido; las ocho reservadas se conservan para futuras fases. No añadir enfermedades nuevas en esta tarea.

| Enfermedad principal | ID |
| --- | --- |
| Resfriado común | `cold` |
| Gripe | `flu` |
| Bronquitis aguda | `bronchitis` |
| Neumonía | `pneumonia` |
| Asma | `asthma` |
| Migraña | `migraine` |
| Gastroenteritis | `gastroenteritis` |
| Varicela | `chickenpox` |
| Malaria | `malaria` |
| Peste bubónica | `plague` |
| Corrupción de Sculk | `sculk` |
| Cristalización del End | `end` |
| Fiebre del pantano | `swamp` |

### Complicaciones exclusivas

- Sinusitis (`sinusitis`).
- Otitis media (`otitis`).

No deben adquirirse naturalmente como casos independientes. Conservar sus perfiles y recursos jugables, diagnóstico y activación mediante el comando de complicación con el caso principal compatible. La neumonía continúa siendo un caso principal y una posible complicación. Mantener el acceso a pruebas de desarrollo sin presentar estas complicaciones como enfermedades principales del catálogo normal.

### Eliminar definitivamente

- COVID-19 (`covid`).
- Gripe española de 1918 (`flu1918`).
- Conjuntivitis (`conjunctivitis`).

Retirar los registros de enfermedad, efectos, frascos, recetas, reglas de adquisición y transmisión, sugerencias de comandos, referencias a complicaciones, traducciones y recursos exclusivos que dejen de utilizarse. No retirar recursos compartidos ni el efecto visual que se reutilizará para migraña. Conservar el historial de Git. No mantenerlas como enfermedades desactivadas.

### Reservar para próximas fases

| Enfermedad | ID | Reconsiderar en |
| --- | --- | --- |
| Anemia ferropénica | `anemia` | 06 · Nutrición |
| Gota | `gout` | 06 · Nutrición |
| Apendicitis | `appendicitis` | 04 · Cirugías |
| Cálculos renales | `stones` | 03–04 · Diagnóstico y cirugía |
| Hipotiroidismo | `hypothyroidism` | 03 · Diagnóstico |
| Artritis reumatoide | `arthritis` | 02 · Tratamientos |
| Herpes zóster | `shingles` | 02 · Tratamientos e historial de varicela |
| Enfermedad de Ménière | `meniere` | Reevaluar frente a la otitis |

No participar en adquisición natural ni recaídas nuevas; los perfiles reservados no se muestran en el catálogo jugable ni en la pestaña creativa normal. Se conservan las referencias históricas en documentación y los recursos de desarrollo. Conservar registros, código, frascos y recursos para desarrollo y compatibilidad. Separar explícitamente el acceso de pruebas del catálogo jugable; no implica que deban volver todas obligatoriamente.

### Migraña y sensibilidad a la luz

Reutilizar el velo de primera persona de la conjuntivitis con tono **blanco**, sin rojizo. En oscuridad la visión queda prácticamente normal, con luz moderada el velo es ligero y con luz intensa más pronunciado; la gravedad del caso modula la intensidad. Buscar refugio poco iluminado alivia el síntoma visual, no cura inmediatamente el caso. Mantener los demás síntomas de migraña y el ajuste de intensidad del cliente. Sin shaders ni posprocesado adicional; reutilizar el renderizado existente y no añadir escaneos de servidor.

### Compatibilidad y alcance

- Mantener los identificadores de las enfermedades conservadas. Gestionar los estados guardados y objetos retirados de instalaciones anteriores sin fallar al cargar un mundo, bloquear plazas, regenerar casos eliminados o aplicar una enfermedad distinta silenciosamente. Probar en una copia de la partida; documentar qué ocurre con los frascos retirados y los casos antiguos.
- Las configuraciones personalizadas de IDs válidos siguen vigentes; las referencias obsoletas de perfiles antiguos deben tratarse de forma segura sin desactivar por error todas las adquisiciones. No recalcular automáticamente las probabilidades restantes para compensar los casos retirados sin acordar el equilibrado.
- Actualizar los recuentos de catálogo, guía, traducciones, especificación de contagios, ROADMAP y PR cuando el cambio esté realmente implementado. Mantener comandos en inglés y mensajes traducibles.
- Reutilizar la regresión existente: probar prioridades alimentarias y compatibilidad de reglas, atribución de muerte externa/directa, permanencia de otros casos, listas de 13+2, exclusión de 8 reservadas y 3 eliminadas, migración de configuraciones/estados, complicaciones vigentes, paridad de traducciones y cálculo de intensidad visual. La comprobación de renderizado y carga real corresponde a Minecraft.
- No ampliar aún el equipamiento. La diferenciación de malaria y fiebre del pantano, y los nuevos equipos, se definirán en el diseño de 01-B.

[Registro de pruebas](regresion.md) · [Ajustes 33–38](fase-01-ajustes-finales.md) · [Hoja de ruta](../../ROADMAP.md)
