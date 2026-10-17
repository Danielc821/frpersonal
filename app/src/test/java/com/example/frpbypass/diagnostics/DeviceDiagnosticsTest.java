package com.example.frpbypass.diagnostics;

import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class DeviceDiagnosticsTest {
    @Test
    public void deviceSummaryIncludesAndroidAndUsbHostStatus() {
        String summary = DeviceDiagnostics.getDeviceSummary(
                "HONOR", "HONOR", "TFY-LX3", "HNTFY-Q", "13", 33, true);

        assertTrue(summary.contains("TFY-LX3"));
        assertTrue(summary.contains("Android: 13 (API 33)"));
        assertTrue(summary.contains("USB host/OTG declarado: sí"));
    }

    @Test
    public void missingValuesAreReportedClearly() {
        String summary = DeviceDiagnostics.getDeviceSummary(
                null, "", null, "device", "13", 33, false);

        assertTrue(summary.contains("Fabricante: No disponible"));
        assertTrue(summary.contains("Modelo: No disponible"));
        assertTrue(summary.contains("USB host/OTG declarado: no detectado"));
    }

    @Test
    public void usbDeviceFormatsVendorAndProductAsHexAndDecimal() {
        String formatted = DeviceDiagnostics.formatUsbDevice("usb1", 0x04E8, 0x6860, 0, 0);

        assertTrue(formatted.contains("VID: 0x04E8 (1256)"));
        assertTrue(formatted.contains("PID: 0x6860 (26720)"));
        assertFalse(formatted.contains("VID: 0x4E9"));
    }

    @Test
    public void nullUsbNameIsHandled() {
        String formatted = DeviceDiagnostics.formatUsbDevice(null, 1, 2, 3, 4);
        assertTrue(formatted.contains("Nombre: No disponible"));
    }
}
