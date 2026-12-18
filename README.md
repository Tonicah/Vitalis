<div align="center">

![Vitalis · Medicina y exploración en Minecraft](docs/Vitalis.png)

### La supervivencia va más allá de los corazones.

Un mod de enfermedades, prevención y medicina para Minecraft Java.

![Vitalis](https://img.shields.io/badge/Vitalis-0.5.3-238b78?style=flat-square)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-568b36?style=flat-square)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.268-d97732?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-4778a8?style=flat-square)
![Regresión](https://img.shields.io/badge/Regresi%C3%B3n-95%2F95-238b78?style=flat-square)

**[Descargar compilación](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml?query=branch%3Amain+is%3Asuccess)** · **[Guía de juego](docs/guia.md)** · **[Hoja de ruta](#hoja-de-ruta)**

</div>

---

## Una nueva dimensión de la supervivencia

El frío, la lluvia, los alimentos y las criaturas pueden convertirse en factores de riesgo. Una enfermedad puede alterar la velocidad de minado, el movimiento, el combate o la recuperación. Preparar una expedición también significa elegir la protección adecuada.

| 🧬 Enfermedades | 🧥 Prevención | 🧪 Laboratorio |
| :---: | :---: | :---: |
| **13** enfermedades principales | **13** prendas protectoras | **3** aumentos de microscopio |
| 2 complicaciones exclusivas | 6 zonas de equipamiento | 4× · 10× · 40× |

## Exploración y síntomas

| Fiebre | Migraña | Peste crítica |
| :---: | :---: | :---: |
| ![Sudor en primera persona](docs/efectos/fiebre.png) | <img src="src/main/resources/assets/vitalis/textures/item/case_migraine.png" width="64" alt="Frasco de migraña"> | ![Niebla en primera persona](docs/efectos/fase-critica.png) |
| Gotas de sudor | Fotosensibilidad | Visibilidad reducida |

- Adquisición por proximidad, ambiente, minería, alimentación y aparición espontánea.
- Incubación, cinco grados de gravedad, complicaciones, recuperación e inmunidad.
- Sonidos, partículas, marcas faciales y gestos de tos, temblores y dolor abdominal.
- Persistencia de los casos y compatibilidad con multijugador.

> [!NOTE]
> La adquisición natural está implementada, pero permanece desactivada por defecto. Consulta la [configuración del servidor](docs/design/contagios.md) para habilitarla. Los efectos visuales se pueden graduar mediante `firstPersonSymptomIntensity`.

## Equipamiento de prevención

| Zona | Equipamiento |
| :--- | :--- |
| Cabeza | Sombrero de paja y gorro de lana |
| Rostro | Mascarillas básica y avanzada, velo antimosquitos |
| Cuello | Bufanda de lana |
| Torso | Chaqueta transpirable, abrigo, impermeable y chaqueta antimosquitos |
| Piernas | Pantalones térmicos |
| Pies | Botas impermeables y botas de vadeo |

Las prendas reducen riesgos específicos y pueden desgastarse al prevenir una adquisición. Curios permite utilizar ranuras independientes; sin él se conservan las alternativas vanilla compatibles.

**[Catálogo de prendas, recetas y protecciones](docs/design/fase-01-equipamiento.md)**

## En la mesa de laboratorio

| Objeto | Función |
| :--- | :--- |
| <img src="src/main/resources/assets/vitalis/textures/item/catalog.png" width="32" alt=""> **Catálogo** | Selección de enfermedades de prueba. |
| <img src="src/main/resources/assets/vitalis/textures/item/case_sculk.png" width="32" alt=""> **Frascos reutilizables** | Activación manual de casos y observación de síntomas. |
| <img src="src/main/resources/assets/vitalis/textures/item/chart.png" width="32" alt=""> **Ficha clínica** | Consulta de gravedad y penalizaciones; cancelación de pruebas. |
| <img src="src/main/resources/assets/vitalis/textures/item/microscope.png" width="32" alt=""> **Microscopio** | Puzle de identificación de anomalías de Sculk, todavía independiente del diagnóstico. |

<details>
<summary><strong>Ver catálogo de enfermedades</strong></summary>

| Enfermedades | Enfermedades |
| :--- | :--- |
| ![Asma](src/main/resources/assets/vitalis/textures/item/case_asthma.png) Asma | ![Bronquitis](src/main/resources/assets/vitalis/textures/item/case_bronchitis.png) Bronquitis aguda |
| ![Varicela](src/main/resources/assets/vitalis/textures/item/case_chickenpox.png) Varicela | ![Resfriado](src/main/resources/assets/vitalis/textures/item/case_cold.png) Resfriado común |
| ![Gripe](src/main/resources/assets/vitalis/textures/item/case_flu.png) Gripe | ![Neumonía](src/main/resources/assets/vitalis/textures/item/case_pneumonia.png) Neumonía |
| ![Gastroenteritis](src/main/resources/assets/vitalis/textures/item/case_gastroenteritis.png) Gastroenteritis | ![Migraña](src/main/resources/assets/vitalis/textures/item/case_migraine.png) Migraña |
| ![Malaria](src/main/resources/assets/vitalis/textures/item/case_malaria.png) Malaria | ![Peste](src/main/resources/assets/vitalis/textures/item/case_plague.png) Peste bubónica |
| ![Pantano](src/main/resources/assets/vitalis/textures/item/case_swamp.png) Fiebre del pantano | ![Sculk](src/main/resources/assets/vitalis/textures/item/case_sculk.png) Corrupción de Sculk |
| ![End](src/main/resources/assets/vitalis/textures/item/case_end.png) Cristalización del End | |

Complicaciones exclusivas: sinusitis y otitis media. La neumonía también puede aparecer como complicación.

[Penalizaciones y detalles](docs/guia.md#catálogo-de-enfermedades)

</details>

## Compatibilidad y personalización

| Integración opcional | Función |
| :--- | :--- |
| **Serene Seasons** | Riesgos ambientales según la estación; sin multiplicadores estacionales en alimentación. |
| **Farmer's Delight** | Clasificación de ingredientes y platos mediante reglas alimentarias. |
| **Curios** | Seis zonas de vestimenta independientes de la armadura. |

Configuración de alimentos y equipamiento mediante `vitalis-food.json` y `vitalis-clothing.json`. Se admiten perfiles personalizados y objetos de otros mods, con migración de formatos anteriores y copia de seguridad.

[Configuración de alimentos](docs/design/contagios.md#configuración-de-alimentos) · [Configuración de equipamiento](docs/design/fase-01-equipamiento.md#formato-simplificado-de-43-d)

## Instalación

1. Descargar el artefacto **Vitalis** de una [compilación correcta de main](https://github.com/Tonicah/Vitalis/actions/workflows/build.yml?query=branch%3Amain+is%3Asuccess) y descomprimirlo.
2. Colocar el JAR en la carpeta `mods` de Minecraft 1.21.1 con NeoForge. En multijugador, utilizar la misma versión en clientes y servidor.
3. Iniciar el juego y abrir la pestaña Vitalis en creativo.

[Instrucciones completas](docs/guia.md#instalación)

## Hoja de ruta

```mermaid
flowchart TD
    A["✓ 01 · Adquisición, contagios y prevención"] --> B["02 · Medicamentos, tratamientos y vacunas"]
    B --> C["03 · Diagnóstico"]
    C --> D["04 · Cirugías interactivas"]
    D --> E["05 · Integración con Create"]
    E --> F["06 · Alimentación variada y nutrición"]
    classDef done fill:#164c45,stroke:#74ddae,color:#ffffff
    classDef next fill:#354d64,stroke:#8ab9e5,color:#ffffff
    classDef future fill:#293745,stroke:#8098aa,color:#e7edf4
    class A done
    class B next
    class C,D,E,F future
```

**Fase 01 completada · 18/12/2026.** Fase 02 planificada, sin iniciar.

[Hoja de ruta detallada](ROADMAP.md)

## Desarrollo y calidad

| Validación de cierre | Resultado |
| :--- | :--- |
| Regresión automática | 95/95 superadas |
| Compilación Java 21 | Correcta |
| Validación manual en Minecraft | Superada |
| Servidor dedicado y multijugador | Superados |

```bash
./gradlew build
```

En Windows: `gradlew.bat build`. El JAR se genera en `build/libs`.

[Regresión](docs/design/regresion.md#cierre-de-la-fase-01) · [Build de cierre](https://github.com/Tonicah/Vitalis/actions/runs/50247073335) · [Normas de desarrollo](AGENTS.md) · [Motor de adquisición y DEBUG](docs/design/contagios.md)

---

<div align="center">

**VITALIS · Medicina y exploración**

Español · English

Las enfermedades, protecciones y tratamientos representan mecánicas ficticias de juego.

</div>
