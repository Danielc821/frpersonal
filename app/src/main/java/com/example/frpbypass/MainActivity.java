package com.example.frpbypass;

import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.frpbypass.diagnostics.DeviceDiagnostics;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private LinearLayout content;
    private TextView statusView;
    private TextView deviceView;
    private TextView usbView;
    private TextView networkView;
    private TextView reportView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildInterface();
        refreshDiagnostics();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) {
            refreshDiagnostics();
        }
    }

    private void buildInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        content.setPadding(padding, padding, padding, padding);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            title.setAccessibilityHeading(true);
        }
        content.addView(title, matchWrap());
        addSpace(8);

        TextView subtitle = new TextView(this);
        subtitle.setText("Diagnóstico local · USB · conectividad · recuperación autorizada");
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, matchWrap());
        addSpace(18);

        statusView = addSection("Estado");
        deviceView = addSection("Información del dispositivo");
        usbView = addSection("USB conectado");
        networkView = addSection("Conectividad");
        reportView = addSection("Alcance y permisos");

        addButton("Actualizar diagnóstico", v -> refreshDiagnostics());
        addButton("Compartir informe de diagnóstico", v -> shareReport());
        addButton("Guía de recuperación oficial", v -> showRecoveryGuidance());
        addButton("Qué puede hacer ADB / Shizuku", v -> showShellGuidance());

        TextView footer = new TextView(this);
        footer.setText("Esta herramienta informa de capacidades detectables desde Android. No garantiza acceso ADB ni permisos de sistema.");
        footer.setTextSize(12);
        footer.setPadding(0, dp(16), 0, dp(8));
        content.addView(footer, matchWrap());

        setContentView(scroll);
    }

    private TextView addSection(String heading) {
        TextView label = new TextView(this);
        label.setText(heading);
        label.setTextSize(18);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        label.setPadding(0, dp(14), 0, dp(4));
        content.addView(label, matchWrap());

        TextView value = new TextView(this);
        value.setText("Sin datos.");
        value.setTextSize(14);
        value.setTextIsSelectable(true);
        value.setPadding(dp(12), dp(10), dp(12), dp(10));
        content.addView(value, matchWrap());
        return value;
    }

    private void addButton(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(8);
        content.addView(button, params);
    }

    private void addSpace(int dp) {
        View spacer = new View(this);
        content.addView(spacer, new LinearLayout.LayoutParams(1, dp(dp)));
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void refreshDiagnostics() {
        if (statusView == null) {
            return;
        }

        statusView.setText("Diagnóstico actualizado: " + timestamp());

        deviceView.setText(DeviceDiagnostics.getDeviceSummary(
                Build.MANUFACTURER, Build.BRAND, Build.MODEL, Build.DEVICE,
                Build.VERSION.RELEASE, Build.VERSION.SDK_INT,
                getPackageManager().hasSystemFeature("android.hardware.usb.host")));

        usbView.setText(getUsbSummary());
        networkView.setText(getNetworkSummary());
        reportView.setText("Modo: diagnóstico local.\n"
                + "ADB: esta aplicación no puede enumerar por sí sola los dispositivos de la sesión ADB de Termux.\n"
                + "Shizuku/rish: se ejecutan fuera del proceso normal de esta aplicación y conservan sus propias restricciones.\n"
                + "Permisos: no se solicita WRITE_SECURE_SETTINGS ni se presume acceso root.");
    }

    private String getUsbSummary() {
        UsbManager manager = (UsbManager) getSystemService(Context.USB_SERVICE);
        if (manager == null) {
            return "El servicio USB no está disponible en este dispositivo.";
        }
        Map<String, UsbDevice> devices = manager.getDeviceList();
        if (devices == null || devices.isEmpty()) {
            return "No se detectan periféricos USB conectados al teléfono como host. "
                    + "Comprueba el adaptador OTG, el cable y que el otro equipo admita el modo requerido.";
        }

        StringBuilder result = new StringBuilder();
        result.append("Dispositivos detectados: ").append(devices.size()).append("\n");
        for (UsbDevice device : devices.values()) {
            result.append(DeviceDiagnostics.formatUsbDevice(
                    device.getDeviceName(), device.getVendorId(), device.getProductId(),
                    device.getDeviceClass(), device.getDeviceSubclass()));
            result.append("\n");
        }
        result.append("La enumeración no implica que se haya concedido permiso para transferir datos.");
        return result.toString();
    }

    private String getNetworkSummary() {
        ConnectivityManager manager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return "El servicio de conectividad no está disponible.";
        }
        Network active = manager.getActiveNetwork();
        if (active == null) {
            return "No hay una red activa detectada.";
        }
        NetworkCapabilities caps = manager.getNetworkCapabilities(active);
        if (caps == null) {
            return "Hay una red activa, pero Android no expone sus capacidades en este momento.";
        }

        StringBuilder result = new StringBuilder("Red activa: ");
        boolean any = false;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            result.append("Wi-Fi");
            any = true;
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            appendSeparator(result, any);
            result.append("datos móviles");
            any = true;
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            appendSeparator(result, any);
            result.append("Ethernet");
            any = true;
        }
        if (!any) {
            result.append("otro transporte o transporte no identificado");
        }
        result.append("\nInternet validado por Android: ")
                .append(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ? "sí" : "no confirmado");
        return result.toString();
    }

    private void appendSeparator(StringBuilder builder, boolean needed) {
        if (needed) {
            builder.append(", ");
        }
    }

    private String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    private String createReport() {
        return "FR Personal - Informe de diagnóstico\n"
                + "Fecha: " + timestamp() + "\n\n"
                + "== Dispositivo ==\n" + deviceView.getText() + "\n\n"
                + "== USB ==\n" + usbView.getText() + "\n\n"
                + "== Conectividad ==\n" + networkView.getText() + "\n\n"
                + "== Alcance y permisos ==\n" + reportView.getText() + "\n\n"
                + "Este informe contiene información técnica local. Revísalo antes de compartirlo.";
    }

    private void shareReport() {
        refreshDiagnostics();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Informe de diagnóstico FR Personal");
        intent.putExtra(Intent.EXTRA_TEXT, createReport());
        try {
            startActivity(Intent.createChooser(intent, "Compartir informe"));
        } catch (android.content.ActivityNotFoundException exception) {
            Toast.makeText(this, "No hay una aplicación disponible para compartir el informe.", Toast.LENGTH_LONG).show();
        }
    }

    private void showRecoveryGuidance() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Recuperación autorizada")
                .setMessage("1. Identifica el fabricante y el modelo exacto.\n"
                        + "2. Usa el restablecimiento y las instrucciones oficiales del fabricante.\n"
                        + "3. Si aparece la protección antirrestablecimiento (FRP), inicia sesión con la cuenta Google previamente sincronizada o utiliza el proceso oficial de recuperación de cuenta.\n"
                        + "4. Si el dispositivo pertenece a una organización, contacta al administrador autorizado.\n\n"
                        + "Esta aplicación no elimina FRP ni evita la verificación de propiedad.")
                .setPositiveButton("Entendido", null)
                .show();
    }

    private void showShellGuidance() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("ADB, Termux y Shizuku")
                .setMessage("Termux, adb shell y rish son contextos distintos. La disponibilidad de un comando depende del usuario efectivo, SELinux, versión de Android y permisos concedidos.\n\n"
                        + "Esta aplicación Android no puede asumir que tiene acceso al shell ni inspeccionar automáticamente las sesiones externas de Termux. Ejecuta los diagnósticos de shell en la sesión correspondiente y revisa el resultado antes de actuar.")
                .setPositiveButton("Entendido", null)
                .show();
    }
}