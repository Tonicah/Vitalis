![Vitalis · Medicina y exploración en Minecraft](docs/Vitalis.png)

**Vitalis 0.5.3** · Minecraft Java 1.21.1 · NeoForge 21.1.268 · Java 21

| Explorar el proyecto | Empezar a jugar |
| :--- | :--- |
| [Qué incluye Vitalis](#qué-incluye-vitalis) | [Instalación](docs/guia.md#instalación) |
| [Novedades de la fase 01](#novedades-de-la-fase-01) | [Primeros pasos](docs/guia.md#primeros-pasos) |
| [Efectos en primera persona](#efectos-en-primera-persona) | [Microscopio](docs/guia.md#microscopio) |
| [Hoja de ruta](#hoja-de-ruta) | [Los 26 frascos](docs/guia.md#los-26-frascos) |
| [Desarrollo](#desarrollo) | [Ajustes del servidor](docs/guia.md#servidor) |

## Qué incluye Vitalis

Disponible en **0.5.3**.

| | Función | Qué puedes hacer |
| :---: | :--- | :--- |
| ![Frasco de Sculk](src/main/resources/assets/vitalis/textures/item/case_sculk.png) | **26 enfermedades y frascos** | Activar pruebas reutilizables de 2 min 15 s, con inicio, fase aguda y recuperación. |
| ![Ficha clínica](src/main/resources/assets/vitalis/textures/item/chart.png) | **Ficha clínica** | Consultar gravedad, tiempo restante y penalizaciones, o cancelar la prueba al usarla agachado. |
| ![Catálogo](src/main/resources/assets/vitalis/textures/item/catalog.png) | **Catálogo y pestaña Vitalis** | Elegir un caso desde el catálogo y encontrar los objetos del mod en creativo. |
| ![Microscopio](src/main/resources/assets/vitalis/textures/item/microscope.png) | **Microscopio de Sculk** | Buscar anomalías en un puzle independiente con enfoque y aumentos de 4×, 10× y 40×. |

- **Síntomas en multijugador.** Sonidos, partículas, marcas faciales y tres gestos visibles de tos, temblores y dolor abdominal.
- **Efectos jugables.** Cambios en movimiento, minado, ataque y curación según el caso. El servidor permite ajustar el daño crítico, el audio y los efectos visuales.

## Novedades de la fase 01

**Implementada y compilada en el [PR #1](https://github.com/Tonicah/Vitalis/pull/1).** La adquisición natural viene desactivada por defecto mientras se valida en Minecraft.

| Sistema | Qué añade |
| :--- | :--- |
| **Adquisición y contagio** | Exposición a mobs y jugadores contagiosos, riesgo por densidad, entorno, minería, alimentos y aparición espontánea. |
| **Evolución** | Incubación silenciosa, gravedad y duración variables, complicaciones, inmunidad y límites configurables de casos simultáneos. |
| **Prevención** | Mascarillas y traje biológico fabricables, protección con cuero, descanso y refugio de la lluvia. |
| **Compatibilidad opcional** | Serene Seasons cambia el riesgo según la estación. Farmer’s Delight distingue ingredientes crudos, sushi y platos preparados. Curios admite mascarillas en ranuras compatibles. |
| **Servidor** | Evaluaciones escalonadas, reglas TOML y JSON y comandos de administración. Los casos naturales y la inmunidad persisten tras morir. El tiempo se pausa al desconectarse. |

Los frascos siguen disponibles para activar casos manualmente. Queda por comprobar en Minecraft el contagio entre jugadores, la carga cerca de granjas, la persistencia, el desgaste del equipo y las interacciones con mods opcionales y estructuras móviles de Aeronautics.

[Reglas y decisiones de la fase 01](docs/design/contagios.md) · [Compilación y pruebas](https://github.com/Tonicah/Vitalis/actions/runs/49767705805)

## Efectos en primera persona

Vistas ilustrativas de los efectos incluidos en el [PR #1](https://github.com/Tonicah/Vitalis/pull/1). También se pueden activar con los frascos de prueba. La mira y la barra de objetos quedan despejadas.

| Fiebre | Conjuntivitis | Fase crítica de peste bubónica |
| :---: | :---: | :---: |
| ![Gotas pixeladas en los laterales](docs/efectos/fiebre.png) | ![Velo rosado en los bordes](docs/efectos/conjuntivitis.png) | ![Niebla gris carbón que oculta el fondo](docs/efectos/fase-critica.png) |
| Gotas de sudor que resbalan por los lados con gripe o fiebre del pantano. | Velo rosado que simula la visión empañada en los bordes. | La niebla conserva la visión cercana y oculta progresivamente lo que queda a distancia. |

Puedes bajar la intensidad o desactivar los efectos en `config/vitalis-vision-client.toml` con `firstPersonSymptomIntensity` (de 0 a 1).

## Hoja de ruta

```mermaid
flowchart TD
    A["0.5.3 · Disponible<br/>26 casos, síntomas y microscopio"]
    B["Fase 01 · Implementada en el PR<br/>Adquisición, contagios y prevención"]
    C["Pruebas en Minecraft"]
    D["Fase 02 · Medicamentos, tratamientos y vacunas"]
    E["Fase 03 · Diagnóstico"]
    F["Fase 04 · Cirugías"]
    G["Fase 05 · Integración con Create"]
    H["Fase 06 · Alimentación variada y nutrición"]
    A --> B --> C --> D --> E --> F --> G --> H
    style A fill:#103c40,stroke:#57e4ca,color:#effffc
    style B fill:#243c56,stroke:#79bdf0,color:#f2f8ff
    style C fill:#514222,stroke:#efc674,color:#fff8df
```

[Ver los hitos y las decisiones del proyecto](ROADMAP.md)

## Desarrollo

El código nuevo o modificado debe escribirse sin comentarios (incluidos Javadoc y código comentado). Las explicaciones se mantienen en la documentación externa. Consulta [AGENTS.md](AGENTS.md) para las normas de desarrollo.
