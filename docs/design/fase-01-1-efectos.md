# Fase 1.1 · Refinamiento de efectos visuales en primera persona

Diseño acordado el 26/12/2026. Implementación y validación pendientes. Complementamos la fase 01 antes de abordar medicamentos, tratamientos y vacunas (02). Reforzamos la percepción de los síntomas existentes para incentivar el tratamiento, sin convertir las molestias en una experiencia injugable. No implementamos medicamentos en esta fase.

## Criterio transversal de animación

Las únicas animaciones corporales nuevas en primera persona serán gestos de llevar la mano secundaria a la cara (tos, estornudo y puente de la nariz). No animaremos manos hacia abdomen u oído, temblores de manos/brazos ni rigidez animada de brazos. Conservamos los gestos existentes en tercera persona y los efectos de cámara, pantalla, sonido y transformación visual acordados. Reutilizamos el gesto de tos en tercera persona para estornudos; sincronizamos sonido, gesto y cámara sin desequipar objetos. Resolver posteriormente la compatibilidad con objetos en mano secundaria, incluido el escudo.

## Catálogo

| Afección | Diseño |
|---|---|
| Asma | Conservar el perfil de crisis respiratoria y visión de túnel. Durante la crisis, mostrar las burbujas de oxígeno del HUD de Minecraft, con agotamiento gradual dependiente del grado; al agotarse, comenzar daño progresivo. Véase el diseño específico de asma. |
| Bronquitis aguda | Sacudidas claras hacia abajo al toser, recuperación y posible segundo golpe; desenfoque 2–3 s y mano a la cara. Sin túnel ni taquicardia nuevos. |
| Varicela | Mantener efectos actuales. Ajuste de equilibrio separado: objetivo de contagio acumulado del 80 % tras 1–2 min de proximidad entre jugadores sin protección ni inmunidad. |
| Resfriado común | Sacudida brusca y cierre breve de ojos al estornudar; gesto de mano a la cara en tos y estornudo. Sin desenfoque prolongado. |
| Gripe | Escalofríos de 5–8 s, temblor de cámara y desenfoque intermitente; gesto de tos. |
| Neumonía | Visión de túnel progresiva y recuperación lenta, desenfoque y gesto de tos. |
| Gastroenteritis | Náuseas de 8–10 s con balanceo y desenfoque; arcadas con inclinación hacia abajo. Vómito estilizado con sacudidas de cámara y partículas discretas; en tercera persona encorvarse y bajar la cabeza. Opción de configuración para desactivar la representación del vómito en ambas vistas, conservando náuseas y arcadas. Sin gesto abdominal nuevo en primera persona. |
| Migraña | Deslumbramiento intenso según iluminación, alivio en oscuridad y desenfoque pulsátil 6–10 s. En episodios graves, dos variantes: oscurecimiento de media pantalla o manchas en el lado derecho. Sin nueva enfermedad de cefalea en racimos ni sacudidas. |
| Malaria | Ataques de 10–15 s con temblor intenso de cámara, desenfoque intermitente y oscurecimiento progresivo en casos graves; recuperación parcial entre episodios. |
| Peste bubónica | Deterioro visual persistente, pérdida de enfoque y debilidad. Desvanecimiento solo en grado V: cámara inestable, caída y negro con recuperación gradual; en tercera persona tambaleo, desplome y breve permanencia en suelo. |
| Fiebre del pantano | Escalofríos de 5–8 s y desenfoque creciente con gravedad. Sin túnel ni desmayo. No añadir temblor de manos; concretar si se requiere temblor de cámara al implementar. |
| Corrupción de Sculk | Transformación corporal por etapas, vetas azuladas y pulsos visuales; pérdida gradual de visión en etapas avanzadas y rastro de bloques Sculk únicamente sobre bloques convertibles, evitando dañar construcciones. Muerte al 100 % de corrupción. |
| Cristalización del End | Formaciones cristalinas violetas progresivas en manos y brazos como cambio visual, no animación de rigidez; visión turbia y fragmentos como cristal agrietado en etapas avanzadas. |
| Sinusitis | Desenfoque 4–6 s, mano secundaria al puente de la nariz y gesto de estornudo. Sin pérdida de visión nueva. |
| Otitis media | Mareos, inclinación lateral y desenfoque 6–8 s según gravedad; silenciar el ambiente en el oído afectado dejando únicamente el acúfeno, con audición normal en el otro. Sin gesto de mano al oído. |

Conjuntivitis, COVID-19 y gripe española siguen eliminadas. No reactivar perfiles reservados.

## Asma: crisis respiratoria e inhalador

- Al comenzar una crisis, mostrar el indicador de oxígeno con las burbujas habituales de Minecraft, incluso fuera del agua.
- Las burbujas disminuyen progresivamente, nunca de forma instantánea. Solo aparecen en grados III, IV y V; los grados I y II conservan síntomas respiratorios sin pérdida de oxígeno.
- Mientras quede oxígeno, el indicador sirve de aviso y margen de reacción. Al agotarse, comienza la pérdida gradual de vida por falta de aire.
- El inhalador interrumpe la crisis y detiene el daño asociado. Su implementación como medicamento corresponde a la fase 02.
- Valores iniciales aprobados y configurables: crisis de 5, 10, 25, 30 y 35 segundos en grados I a V respectivamente. Agotamiento del oxígeno en grados III, IV y V tras 20, 15 y 10 segundos respectivamente. Daño tras agotamiento: un corazón (2 puntos de salud) cada 2 segundos. Intervalo entre crisis: 120–240 segundos. Recuperación del oxígeno entre crisis.
- Pendiente de validar el equilibrio en juego, la coexistencia con la respiración bajo el agua y el comportamiento antes de disponer del inhalador.
- Validar que la crisis y el daño cesan correctamente y que la fase 1.1 no depende de un medicamento aún no implementado.

## Configuración de tiempos y efectos

Expondremos en la configuración los tiempos de las nuevas animaciones y efectos de la fase 1.1 para permitir su ajuste manual sin recompilar el mod. Los valores acordados en el catálogo servirán de referencia inicial.

- Duración de gestos de mano a la cara y efectos de cámara, desenfoque, oscurecimiento, náuseas, escalofríos y desvanecimiento, según corresponda a cada afección.
- Duración, intervalo entre episodios y recuperación de los efectos nuevos cuando sean aplicables.
- Asma: tiempo de agotamiento del oxígeno configurable independientemente para cada grado III–V, manteniendo por defecto una reducción progresivamente más rápida con la gravedad.
- Transformaciones de Sculk y End: tiempos de progresión de las etapas cuando correspondan.

Decisión aprobada: integrar los parámetros en la configuración existente, sin crear otro archivo. Organizar por enfermedad, con nombres descriptivos y estructura común; expresar tiempos en segundos y probabilidades en porcentajes de 0 a 100. Documentar cada parámetro y su valor predeterminado, indicando cuándo se evalúa cada probabilidad. Validar rangos y conservar valores predeterminados. Adaptar la estructura técnica al formato existente durante la implementación. No modificar configuraciones ni código en esta revisión documental.

## Pendiente de implementación y validación

- [ ] Concretar parámetros no cerrados, etapas de corrupción, frecuencia y recuperación de episodios, compatibilidad de renderizado y mezcla estéreo.
- [ ] Implementar efectos y gestos compartidos, configuración del vómito y ajuste de contagio de varicela.
- [ ] Incorporar comandos de reproducción inmediata de efectos según [AGENTS.md](../../AGENTS.md#pruebas-visuales-inmediatas).
- [ ] Validar en Minecraft primera y tercera persona, objetos equipados, gravedad, recuperación, sonido por canal y protección de construcciones; revisar regresiones y sincronización multijugador.
- [ ] Actualizar documentación de juego y estado de la fase tras comprobar resultados.

No se ha modificado código ni versión. La fase 02 permanece pendiente.
