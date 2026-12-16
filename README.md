![Vitalis · Medicina y exploración en Minecraft](docs/Vitalis.png)

**Vitalis 0.5.3** · Minecraft Java 1.21.1 · NeoForge 21.1.268 · Java 21

[Instalación](docs/guia.md#instalación) · [Primeros pasos](docs/guia.md#primeros-pasos) · [26 frascos](docs/guia.md#los-26-frascos) · [Microscopio](docs/guia.md#microscopio) · [Servidor](docs/guia.md#servidor)

## Hoja de ruta

```mermaid
flowchart TD
    A["✓ 0.5.3 · Ya disponible<br/>26 enfermedades, síntomas y microscopio"]
    B["01 · Adquisición, contagios y prevención<br/>Diseño aprobado · Implementación pendiente<br/>Serene Seasons + Farmer's Delight (opcionales)"]
    C["02 · Medicamentos, tratamientos y vacunas"]
    D["03 · Diagnóstico con el microscopio"]
    E["04 · Cirugías"]
    F["05 · Integración con Create"]
    G["06 · Alimentación variada y nutrición<br/>Compatibilidad con Farmer's Delight"]
    A -.-> B --> C --> D --> E --> F --> G
    style A fill:#103c40,stroke:#57e4ca,color:#effffc
```

[Ver el plan y las decisiones del proyecto](ROADMAP.md) · [Diseño de contagios y prevención](docs/design/contagios.md)

La fase 01 tiene el diseño acordado, pero todavía no está implementada. El orden de las etapas posteriores es provisional.

## Desarrollo

El código nuevo o modificado debe escribirse sin comentarios (incluidos Javadoc y código comentado). Las explicaciones se mantienen en la documentación externa. Consulta [AGENTS.md](AGENTS.md) para las normas de desarrollo.
