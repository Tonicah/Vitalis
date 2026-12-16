# Cómo trabajar en Vitalis

- Responde en español, de forma breve. En consultas de diseño, presenta opciones y espera la elección de Tonicah antes de implementarlas.
- Lee [ROADMAP.md](ROADMAP.md) para situarte. Comprueba la rama, los cambios locales y la versión en `gradle.properties`. Consulta solo los archivos relevantes para la tarea.
- Usa Java 21, Minecraft 1.21.1 y NeoForge 21.1.x. Mantén el estilo de Minecraft y Create, con pixel art legible y una paleta coherente.
- Prioriza el rendimiento y el multijugador. El servidor controla los casos. Separa el renderizado del cliente y evita enviar datos en cada tick.
- No escribas comentarios de ningún tipo en el código nuevo o modificado: ni comentarios de línea, ni de bloque, ni Javadoc, ni código comentado. Usa nombres claros y documenta las explicaciones en archivos Markdown externos. No elimines avisos legales o de licencia existentes ni modifiques archivos ajenos a la tarea para quitar comentarios.
- Agrupa los cambios acordados y sus pruebas. Evita modificar funciones ajenas a la tarea. Para cambios de código o recursos ejecuta `bash gradlew build` o comprueba el flujo Build de GitHub Actions. Distingue las pruebas automáticas de las realizadas en Minecraft.
- La regresión es obligatoria en cada modificación. Audita primero las pruebas existentes y ejecuta la referencia si es posible. Para cambios de comportamiento, añade o amplía casos deterministas que fallen si reaparece el fallo. Reutiliza las pruebas, sin duplicarlas, debilitarlas ni introducir esperas reales. Si una comprobación exige el juego, registra pasos y resultado en el [protocolo](docs/design/regresion.md). Para documentación pura comprueba enlaces y coherencia.
- Antes de aceptar cambios de código o recursos, comprueba el Build y que la tarea `test` ejecuta las pruebas. Si se omitió o se reutilizó la caché, ejecuta `bash gradlew build --rerun-tasks` cuando sea necesario. Un fallo bloquea la aceptación. Documenta referencia, revisión, cobertura efectiva, fallos y pendientes manuales por separado.
- Actualiza el repositorio y resume lo cambiado y lo pendiente de probar. Mantén el estado de ROADMAP.md al cerrar hitos. Las propuestas requieren confirmación.
- Actualiza README.md solo por petición expresa. Entrega el JAR solo si Tonicah lo solicita. Los cambios de documentación no requieren subir la versión del mod.
