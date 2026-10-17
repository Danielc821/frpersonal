package com.example.frpbypass.diagnostics;

import java.util.Locale;

/** Pure formatting helpers shared by the diagnostic UI and unit tests. */
public final class DeviceDiagnostics {
    private DeviceDiagnostics() {
        // Utility class.
    }

    public static String getDeviceSummary(
            String manufacturer,
            String brand,
            String model,
            String device,
            String androidRelease,
            int sdkInt,
            boolean usbHostSupported) {
        return "Fabricante: " + safe(manufacturer) + "\n"
                + "Marca: " + safe(brand) + "\n"
                + "Modelo: " + safe(model) + "\n"
                + "Identificador de dispositivo: " + safe(device) + "\n"
                + "Android: " + safe(androidRelease) + " (API " + sdkInt + ")\n"
                + "USB host/OTG declarado: " + (usbHostSupported ? "sí" : "no detectado");
    }

    public static String formatUsbDevice(
            String deviceName,
            int vendorId,
            int productId,
            int deviceClass,
            int deviceSubclass) {
        return String.format(Locale.ROOT,
                "Nombre: %s | VID: 0x%04X (%d) | PID: 0x%04X (%d) | Clase: %d | Subclase: %d",
                safe(deviceName), vendorId & 0xFFFF, vendorId & 0xFFFF,
                productId & 0xFFFF, productId & 0xFFFF, deviceClass, deviceSubclass);
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "No disponible" : value.trim();
    }
}
