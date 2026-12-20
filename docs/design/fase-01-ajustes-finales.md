# Fase 01 · Ajustes finales (33–38)

> **Documento histórico de la fase 01.** Los requisitos y resultados corresponden a su ronda. Para el estado vigente (validación individual completada y multijugador pospuesto), consultar el [registro de cierre](regresion.md#cierre-de-la-fase-01).

Especificación de las decisiones aprobadas del 17/12/2026 y de las pruebas individuales 49–64. Implementadas en 0.5.3. [Resultados automáticos y validación en Minecraft](regresion.md#cierre-de-la-fase-01). La adquisición natural sigue desactivada de fábrica.

- 33: cocinado, fruta y verdura 0%; pescado crudo 2%; carne cruda 4%; pollo 8%; ojo de araña 50%; carne podrida 80%. Aplicar a selectores y Farmer's Delight equivalentes. Migración en memoria de valores de fábrica de los perfiles anteriores; conservar personalizaciones y opción de exclusión.
- 34: /vitalis testimmunity <player> <enabled>, permiso 2. Estado por jugador, desactivado inicialmente; indicador General. El NBT del jugador conserva el estado al desconectar y reaparecer hasta desactivarlo expresamente. Mantener elegibilidad, sorteos, probabilidades, equipo y desgaste previo; bloquear solamente el inicio del caso natural que habría ocurrido. No alterar historial de infección, recaídas, inmunidad ni comandos manuales. Un positivo bloqueado se distingue del negativo y del último contagio. No equivale a quitar inmunidades normales o plazas ocupadas.
- 35: escala alimentaria independiente, bajo <2%, moderado 2–<5%, alto 5–<15%, crítico >=15%, aplicada a la probabilidad final. Alimentos sin riesgo no realizan sorteo. Los cortes son decisión técnica inicial para validar.
- 36: Complicación: Sinusitis / Complicación resuelta: Sinusitis. Activa morada, resuelta gris, sin signo +. Ambos idiomas.
- 37: partícula de estornudo del resfriado al 40% del tamaño anterior, conservar color, frecuencia, cantidad y agrupación de síntomas; no cambiar el estornudo de otras enfermedades cuando no haya resfriado.
- 38: asma crítica aguda mantiene pulso máximo de 6 puntos cada 10 s, limitado a un punto de salud restante; no causa muerte. Mantener daño de los demás casos y atribución de muerte; si coexisten varios críticos agudos, el primer caso distinto del asma en el orden estable de síntomas emite el único pulso. Comprobar daño externo y que solo la neumonía fatal elimina su caso.

DEBUG conserva los identificadores técnicos de configuración, como `chest` y `ENVIRONMENT`. Los textos y las enfermedades se traducen en el cliente. El [equipamiento](fase-01-equipamiento.md) se amplió en la fase 01-B.
