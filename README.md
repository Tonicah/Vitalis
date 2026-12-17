<div align="center">

![Vitalis · Medicina y exploración en Minecraft](docs/Vitalis.png)

**Minecraft Java 1.21.1** ・ **NeoForge 21.1.268** ・ **Java 21** ・ **Vitalis 0.5.3**

[Instalación](docs/guia.md#instalación) · [Primeros pasos](docs/guia.md#primeros-pasos) · [Los 26 frascos](docs/guia.md#los-26-frascos) · [Hoja de ruta](#hoja-de-ruta)

</div>

¿Qué cambia si bajas a la mina con bronquitis? En Vitalis, los síntomas pueden afectar al ritmo de minado, al movimiento, al ataque y a la curación. Puedes reconocerlos por el sonido, las marcas en la cara y gestos como la tos o los temblores.

## En la mesa de laboratorio

| | Disponible en 0.5.3 | Para probarlo |
| :---: | :--- | :--- |
| <img src="src/main/resources/assets/vitalis/textures/item/catalog.png" width="32" alt=""> | **Catálogo** | Escoge una de las 26 enfermedades desde la pestaña Vitalis de creativo. |
| <img src="src/main/resources/assets/vitalis/textures/item/case_sculk.png" width="32" alt=""> | **Frascos reutilizables** | Observa cómo evolucionan los síntomas durante 2 min y 15 s. |
| <img src="src/main/resources/assets/vitalis/textures/item/chart.png" width="32" alt=""> | **Ficha clínica** | Consulta el grado y las penalizaciones. Úsala agachado para terminar la prueba. |
| <img src="src/main/resources/assets/vitalis/textures/item/microscope.png" width="32" alt=""> | **[Microscopio de Sculk](docs/guia.md#microscopio)** | Enfoca a 4×, 10× y 40× para encontrar anomalías. El puzle aún es independiente del diagnóstico. |

## Fase 01 · En pruebas

> [!IMPORTANT]
> Estas funciones están implementadas en el [PR #1](https://github.com/Tonicah/Vitalis/pull/1). La adquisición natural viene **desactivada por defecto** hasta completar la validación en Minecraft. [Actualizar una partida anterior](docs/design/contagios.md#actualizar-una-instalación-anterior).

| Sudor · fiebre | Visión empañada · conjuntivitis | Niebla · peste crítica |
| :---: | :---: | :---: |
| ![Gotas en los laterales](docs/efectos/fiebre.png) | ![Velo rosado periférico](docs/efectos/conjuntivitis.png) | ![Visibilidad reducida](docs/efectos/fase-critica.png) |

Vistas ilustrativas en primera persona. Ajusta `firstPersonSymptomIntensity` entre 0 y 1 en `config/vitalis-vision-client.toml`.

- **Exposición y prevención.** Mobs, jugadores, clima, minería, comida y aparición espontánea. Puedes reducir riesgos con mascarillas, traje biológico, cuero, descanso y refugio.
- **Evolución.** Incubación silenciosa, cinco grados, complicaciones, recaídas e inmunidad. Los casos se pausan al desconectarte.
- **Novedades.** Riesgos recalibrados para evaluaciones cada 5 s. Una muerte directa termina solo el caso responsable. El [monitor DEBUG](docs/design/contagios.md#monitor-de-desarrollo) muestra progreso e integraciones. Prueba el comando de operador `/vitalis infectar @s cold 300 3 agudo`.

### Integraciones opcionales

| Serene Seasons | Farmer’s Delight | Curios |
| :--- | :--- | :--- |
| Modifica el riesgo según la estación aplicable. | Distingue ingredientes crudos y platos preparados mediante reglas y etiquetas. | Admite mascarillas en ranuras compatibles. |

<div align="center">

## Hoja de ruta

**0.5.3 · Frascos y laboratorio disponibles**

</div>

<p align="center">
  <img src="docs/roadmap/fase-01.svg" width="260" alt="Fase 01 · Contagios y prevención · En validación">
  <img src="docs/roadmap/fase-02.svg" width="260" alt="Fase 02 · Tratamientos y vacunas · Planificada">
  <img src="docs/roadmap/fase-03.svg" width="260" alt="Fase 03 · Diagnóstico · Planificada">
  <img src="docs/roadmap/fase-04.svg" width="260" alt="Fase 04 · Cirugías · Planificada">
  <img src="docs/roadmap/fase-05.svg" width="260" alt="Fase 05 · Maquinaria de Create · Planificada">
  <img src="docs/roadmap/fase-06.svg" width="260" alt="Fase 06 · Nutrición y variedad · Planificada">
</p>

<div align="center">

[Hoja de ruta completa](ROADMAP.md) · [Reglas del servidor](docs/design/contagios.md) · [Regresión](docs/design/regresion.md) · [Desarrollo](AGENTS.md)

</div>
