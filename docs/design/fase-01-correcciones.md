# Fase 01 — Correcciones finales y monitor de desarrollo

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Especificación aprobada tras las primeras pruebas en Minecraft. Implementar en `vitalis/fase-01` (PR #1), respetando AGENTS.md.

## Correcciones visuales

- Eliminar las partículas de corazones generadas por todas las enfermedades, sin afectar a las partículas normales de Minecraft.
- Aumentar tamaño, opacidad y visibilidad de las gotas de sudor.
- Intensificar la visión empañada de conjuntivitis (mayor opacidad y extensión moderada hacia el centro).
- Mantener despejadas la mira y la barra de objetos.
- Adelantar la reducción de visibilidad de la peste bubónica y graduarla según gravedad; transiciones suaves al empeorar y recuperarse.
- Añadir mareo reutilizando la distorsión visual de náusea de Minecraft: 4 segundos (80 ticks), intensidad moderada, episodios intermitentes con frecuencia dependiente de gravedad. Sin aplicar un efecto de estado independiente, sin iconos HUD/inventario ni partículas de poción. Respetar accesibilidad.

## Distribución de efectos

Vincular efectos a perfiles sintomáticos reutilizables, no a implementaciones independientes por enfermedad. Activar solo cuando corresponda al síntoma; los casos asintomáticos no generan efectos visuales.

| Enfermedad | Sudor | Mareo | Visión empañada | Visibilidad reducida |
|---|---|---|---|---|
| Anemia ferropénica | No | Sí | No | Grave |
| Apendicitis | Sí | No | No | No |
| Artritis reumatoide | No | No | No | No |
| Asma | No | No | No | Crítica |
| Bronquitis aguda | Sí | No | No | No |
| Varicela | Sí | No | No | No |
| Resfriado común | No | No | No | No |
| Conjuntivitis | No | No | Sí | No |
| COVID-19 | Sí | No | No | Grave |
| Cristalización del End | No | No | Sí | Grave |
| Gripe | Sí | No | No | No |
| Gripe española de 1918 | Sí | No | No | Grave |
| Gastroenteritis | Sí | Sí | No | No |
| Gota | No | No | No | No |
| Hipotiroidismo | No | No | No | No |
| Malaria | Sí | Sí | No | Grave |
| Enfermedad de Ménière | No | Sí | No | No |
| Migraña | No | No | Sí | No |
| Otitis media | No | Sí | No | No |
| Peste bubónica | Sí | No | No | Progresiva |
| Neumonía | Sí | No | No | Grave |
| Corrupción de Sculk | No | No | No | Progresiva |
| Herpes zóster | No | No | No | No |
| Sinusitis | No | No | No | No |
| Cálculos renales | Sí | No | No | No |
| Fiebre del pantano | Sí | No | No | No |

Distancia de visión efectiva propuesta (ajustable tras pruebas):

| Gravedad | Progresiva | Grave | Crítica |
|---|---|---|---|
| I | 100 % | 100 % | 100 % |
| II | 75 % | 100 % | 100 % |
| III | 50 % | 100 % | 100 % |
| IV | 25 % | 60 % | 100 % |
| V | 10 % | 30 % | 30 % |

No cambiar distancia de renderizado ni carga de chunks. Gestionar coexistencia de enfermedades sin duplicar efectos ni acumular intensidades excesivas. Renderizado cliente, sin shaders pesados ni paquetes por tick.

## Monitor de desarrollo — DEBUG

Nuevo objeto de creativo, identificador propuesto `vitalis:debug_monitor`, restringido a administradores por defecto. Con el objeto en inventario, HUD lateral en tiempo real; clic derecho para activar/desactivar. Mostrar exclusivamente información real del servidor.

### Estado general

- Adquisición natural activa/inactiva y tiempo hasta próxima evaluación programada.
- Enfermedades activas y en incubación, gravedad, fase, tiempo restante, complicaciones.
- Inmunidades, duración y protecciones activas.

### Peligrosidad

Mostrar factores y niveles bajo/moderado/alto/crítico derivados de las reglas reales, sin inventar probabilidades ni alterar el contagio:
- Proximidad, cantidad, tipos y distancias relevantes de mobs; densidad de entidades y jugadores contagiosos.
- Actividad minera y bloques relevantes.
- Bioma, lluvia y exposición ambiental.
- Estación si Serene Seasons está instalado.
- Riesgo alimentario, incluido Farmer's Delight.
- Riesgo espontáneo.
- Equipamiento de protección y reducción efectiva del riesgo.

### Evaluaciones y sorteos

Historial de las últimas 10 evaluaciones reales: hora, enfermedad, origen del riesgo, probabilidad base, modificadores, probabilidad final, valor aleatorio obtenido, resultado positivo/negativo, motivo de omisión, inicio de incubación, sorteos de complicaciones y tiempo de procesamiento. Distinguir evaluación negativa, pendiente de realizar y omitida. Verde para negativo, rojo para positivo, amarillo para omitido, azul para información general.

### Arquitectura y rendimiento

- Servidor autoritativo; verificar permisos en servidor.
- No realizar búsquedas adicionales de entidades ni sorteos independientes; instrumentar evaluaciones existentes, sin interferir en su resultado.
- No generar registros de depuración sin observadores activos.
- Historial limitado; agrupar eventos y actualizar HUD aproximadamente cada segundo, sin paquetes por tick.
- Transmitir datos solo a jugadores autorizados con monitor activo; mantener compatibilidad multijugador y no añadir dependencias obligatorias.
- Los datos no disponibles se indican como tales; no inventar valores.

## Entrega

No escribir comentarios en código nuevo o modificado. Mantener alcance, compilar y ejecutar pruebas correspondientes. Actualizar documentación técnica y ROADMAP según estado real; no modificar README sin petición expresa. Mantener PR #1 abierto, no fusionar con main ni incrementar todavía versión. Informar de cambios, pruebas automáticas y validación manual pendiente. Los valores visuales y frecuencia exacta de mareos se ajustarán tras pruebas.
