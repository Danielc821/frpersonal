# Informe de auditoría y cambios — FR Personal

## Alcance

Auditoría inicial del repositorio `Danielc821/frpersonal` y correcciones dirigidas a convertir la interfaz simulada en una herramienta de diagnóstico local para Android, compatible con el trabajo del usuario desde el teléfono.

## Hallazgos previos

1. Los botones de Samsung, Xiaomi y Motorola solo actualizaban el texto de estado y mostraban un Toast; no ejecutaban operaciones de diagnóstico.
2. No existía enumeración real de dispositivos USB desde la aplicación.
3. El manifiesto declaraba `WRITE_SECURE_SETTINGS`, permiso privilegiado que no se obtiene por declararlo.
4. `gradle.properties` contenía opciones de Kotlin/KAPT/Compose no utilizadas por el código Java visible y una supresión de SDK incoherente.
5. La vista XML existía, pero MainActivity construía la interfaz en código; el recurso no se utilizaba.
6. El script `scripts/detect-device` usaba `lsusb`, que no se garantiza en Termux y no detecta por sí solo los dispositivos USB accesibles por la API Android.

## Cambios preparados

- Sustituir botones de bypass simulados por diagnóstico local, enumeración USB, estado de red, informe compartible y guía de recuperación autorizada.
- Añadir una clase de formato de diagnóstico aislada para poder probarla con JUnit.
- Añadir pruebas unitarias para información del dispositivo, valores ausentes y formato VID/PID.
- Retirar permisos innecesarios y la declaración de escritura de ajustes seguros.
- Limpiar la configuración Gradle obsoleta.
- Actualizar CI para ejecutar pruebas, lint, compilación debug/release y publicar los APK como artefactos.
- Añadir documentación de funciones, límites y pasos de compilación.

## Límites de validación

La compilación en CI verifica código y empaquetado, no el comportamiento físico con cada adaptador OTG o dispositivo. Es necesaria una prueba en el teléfono objetivo para verificar detección USB real. El APK release de CI es unsigned. No se incluyen mecanismos de elusión de FRP o de verificación de cuenta.

## Pendiente de validación en GitHub Actions

El resultado final debe confirmarse después del push, comprobando el estado del workflow de la nueva revisión. No declarar la CI como satisfactoria hasta que GitHub Actions termine en verde.
