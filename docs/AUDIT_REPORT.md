# Informe de auditoría y cambios — FR Personal

## Estado

La revisión y los cambios descritos en este informe se incorporaron a la rama `main`. La ejecución de GitHub Actions debe consultarse para confirmar los resultados de compilación y pruebas; no se debe interpretar el push como una validación exitosa.

## Alcance

Aplicación Android Java para diagnóstico local en el propio teléfono, periféricos USB y conectividad, con orientación para recuperación autorizada. El entorno operativo del usuario incluye Termux, ADB Shell y Shizuku/rish, que conservan identidades y permisos separados.

## Hallazgos previos

1. Los botones de Samsung, Xiaomi y Motorola solo actualizaban el texto de estado y mostraban un Toast; no ejecutaban operaciones de diagnóstico.
2. No existía enumeración real de dispositivos USB desde la aplicación.
3. El manifiesto declaraba `WRITE_SECURE_SETTINGS`, permiso privilegiado que no se obtiene por declararlo.
4. `gradle.properties` contenía opciones de Kotlin/KAPT/Compose no utilizadas por el código Java visible y una supresión de SDK incoherente.
5. La vista XML existía, pero MainActivity construía la interfaz en código; el recurso no se utilizaba.
6. El script `scripts/detect-device` usaba `lsusb`, que no se garantiza en Termux y no detecta por sí solo los dispositivos USB accesibles por la API Android.

## Cambios incorporados

- Reemplazo de los botones simulados por diagnóstico local, enumeración USB, estado de red, informe compartible y guía de recuperación autorizada.
- Clase de formato de diagnóstico aislada para facilitar pruebas unitarias.
- Pruebas unitarias para información del dispositivo, valores ausentes y formato VID/PID.
- Retirada de permisos innecesarios y de `WRITE_SECURE_SETTINGS`.
- Limpieza de la configuración Gradle obsoleta.
- Workflow CI con validación del wrapper, sintaxis del script, pruebas unitarias, Android lint, compilaciones debug/release y artefactos.
- Script `scripts/detect-device` adaptado para revisar las propiedades Android disponibles, comprobar si `adb` y `rish` están en PATH y listar los dispositivos visibles por el servidor ADB local. No ejecuta rish automáticamente.
- Documentación de uso, alcance y límites.

## Límites funcionales y de validación

- Enumerar un dispositivo USB no significa que la aplicación tenga permiso para intercambiar datos con él.
- Una aplicación Android ordinaria no puede consultar por sí sola los dispositivos conectados a una sesión ADB externa de Termux.
- La presencia de Shizuku no concede root ni elimina las restricciones de SELinux o Android.
- La aplicación no incluye mecanismos para eludir FRP, saltarse la verificación de cuenta o retirar protecciones antirrestablecimiento.
- La compilación en CI no sustituye una prueba física con el teléfono, adaptador OTG y dispositivo externo.
- El APK release generado por CI es unsigned y no está listo para distribución directa.

## Validación final

Registrar aquí el resultado real del workflow de GitHub Actions asociado al commit final, incluidas pruebas, lint, debug/release y disponibilidad de artefactos.
