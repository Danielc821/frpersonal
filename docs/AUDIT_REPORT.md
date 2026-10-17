# Informe de auditoría y cambios — FR Personal

## Estado

Los cambios están incorporados a `main`. Las pruebas unitarias de la primera ejecución de CI terminaron correctamente; esa ejecución se canceló durante Android Lint por un nuevo push. El resultado final de CI debe verificarse en la ejecución asociada al commit más reciente.

## Hallazgos previos

1. Los botones de Samsung, Xiaomi y Motorola solo cambiaban el estado y mostraban un Toast; no ejecutaban diagnósticos.
2. No existía enumeración USB real desde la aplicación.
3. El manifiesto declaraba `WRITE_SECURE_SETTINGS`, pero declararlo no concede ese permiso privilegiado.
4. `gradle.properties` contenía opciones Kotlin/KAPT/Compose que no corresponden al código Java visible.
5. Existía un layout XML que no utilizaba MainActivity.
6. El script de detección dependía de `lsusb`, no garantizado en Termux.
7. El atributo `package` del manifiesto estaba duplicado respecto al namespace Gradle.

## Cambios incorporados

- Panel funcional de diagnóstico local: información del dispositivo, enumeración USB, conectividad e informe de texto compartible.
- Guía de recuperación autorizada y explicación de las diferencias entre la aplicación Android, Termux, ADB Shell y Shizuku/rish.
- Retirada de permisos innecesarios, incluido `WRITE_SECURE_SETTINGS`, y eliminación de declaraciones USB heredadas que no se usaban.
- Corrección del manifiesto y del nombre visible de la aplicación.
- Clase de formato de diagnóstico y cuatro pruebas unitarias para información del dispositivo, valores ausentes y formato VID/PID.
- Limpieza de la configuración Gradle obsoleta.
- Workflow con validación del wrapper, comprobación sintáctica del script, pruebas unitarias, Android Lint, compilaciones debug/release y carga de artefactos.
- Script Termux que informa de propiedades Android disponibles, detecta si `adb` y `rish` están en PATH y consulta la lista del servidor ADB local. No inicia rish ni ejecuta comandos privilegiados automáticamente.
- README con requisitos, funciones y límites.

## Límites funcionales

- La aplicación enumera periféricos USB mediante Android UsbManager. Detectarlos no concede automáticamente permiso para intercambiar datos ni permite controlar cualquier dispositivo.
- Una app Android normal no puede inspeccionar por sí sola la sesión ADB externa de Termux.
- Shizuku no equivale a root y conserva restricciones de Android/SELinux.
- No se incluyen mecanismos para eludir FRP ni evitar la verificación de cuenta.
- CI no sustituye las pruebas físicas con el teléfono, adaptador OTG y dispositivo externo.
- El APK release del workflow es unsigned; no está firmado para distribución.

## Validación

Registrar el resultado del workflow asociado al commit final: pruebas, lint, builds y artefactos. Hasta confirmar su conclusión, no declarar el pipeline completo como exitoso.
