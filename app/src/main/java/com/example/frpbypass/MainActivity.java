package com.example.frpbypass;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView statusTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Diseñar interfaz programática para evitar errores binarios XML de AAPT2
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(50, 50, 50, 50);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView titleTextView = new TextView(this);
        titleTextView.setText("FRP Bypass Utility");
        titleTextView.setTextSize(24);
        titleTextView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = 40;
        rootLayout.addView(titleTextView, titleParams);

        statusTextView = new TextView(this);
        statusTextView.setText("Estado: Listo. Conecte un dispositivo.");
        statusTextView.setTextSize(16);
        statusTextView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.bottomMargin = 50;
        rootLayout.addView(statusTextView, statusParams);

        // Inyectar Botones de marcas de forma dinámica
        addButton(rootLayout, "Verificar ADB / Conexión USB", "Buscando dispositivos USB/ADB...");
        addButton(rootLayout, "Bypass Protocolo Samsung (AT/MTP)", "Ejecutando secuencia AT en Samsung...");
        addButton(rootLayout, "Bypass Protocolo Xiaomi (Sideload)", "Ejecutando protocolo Mi Assistant...");
        addButton(rootLayout, "Bypass Protocolo Motorola (Moto E6)", "Iniciando bypass dedicado Moto E6 Series...");

        setContentView(rootLayout);
    }

    private void addButton(LinearLayout parent, String text, final String actionMsg) {
        Button button = new Button(this);
        button.setText(text);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 20;
        button.setOnClickListener(v -> {
            if (statusTextView != null) {
                statusTextView.setText("Estado: " + actionMsg);
            }
            Toast.makeText(MainActivity.this, actionMsg, Toast.LENGTH_SHORT).show();
        });
        parent.addView(button, params);
    }
}
