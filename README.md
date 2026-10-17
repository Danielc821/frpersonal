# FR Personal — Android Device Diagnostics

Aplicación Android Java para diagnóstico local de dispositivos, periféricos USB y conectividad, con orientación para recuperación autorizada.

## Entorno objetivo

- Android 7.0 (API 24) o posterior.
- Aplicación ejecutada directamente en el teléfono; no requiere PC para abrir la interfaz y consultar la información local.
- El acceso a periféricos depende de la compatibilidad USB host/OTG del teléfono, el cable/adaptador y los permisos concedidos por Android.
- Termux, ADB Shell y Shizuku/rish son entornos separados. La aplicación no hereda sus permisos ni puede enumerar automáticamente sus sesiones externas.

## Funciones implementadas

- Información básica de fabricante, marca, modelo, dispositivo y versión Android.
- Enumeración de dispositivos USB visibles a través de Android UsbManager.
- Resumen de transportes de red y de la capacidad de Internet validada por Android.
- Generación y compartición de un informe de diagnóstico en texto.
- Orientación para procedimientos oficiales de recuperación y explicación de límites de ADB/Shizuku.
- Pruebas unitarias de formato de diagnóstico y de identificación USB.

## Límites importantes

- Enumerar un dispositivo USB no significa que la aplicación tenga permiso para intercambiar datos con él.
- Una aplicación Android ordinaria no puede consultar por su cuenta los dispositivos conectados a una sesión ADB externa de Termux.
- La presencia de Shizuku no concede root ni elimina las restricciones de SELinux o de Android.
- No incluye mecanismos para eludir FRP, saltarse la verificación de cuenta o retirar protecciones antirrestablecimiento.

## Compilación

Con JDK 17 y Android SDK configurado:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

El workflow de GitHub Actions ejecuta estas validaciones y publica APK de depuración y lanzamiento como artefactos. El APK de lanzamiento generado por este workflow no está firmado para distribución.

## Permisos

No se solicita `WRITE_SECURE_SETTINGS`, acceso a Internet ni acceso a almacenamiento. La aplicación usa las APIs locales de Android para información del dispositivo, USB y conectividad.
