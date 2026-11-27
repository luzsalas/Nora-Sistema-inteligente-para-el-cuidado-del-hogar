package com.nora.app.ui;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Lifecycle;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nora.app.MainActivity;
import com.nora.app.R;
import com.nora.app.data.DatosPrueba;
import com.nora.app.model.Alerta;
import com.nora.app.model.Contacto;
import com.nora.app.model.Sensor;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MonitorSensores {

    // CAMBIA TU_IP por la direccion IPv4 de la laptop
    private static final String DIRECCION = "http://192.168.100.15:8000/estado";

    private static final String CANAL = "nora_alertas";
    private static final long ENTRE_AVISOS = 60000; // 1 minuto

    // Numeros de ejemplo: nunca se les manda SMS (podrian ser de desconocidos)
    private static final List<String> DE_EJEMPLO = Arrays.asList(
            "6691234567", "6697654321", "6691112233", "6694445566");

    private final MainActivity activity;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean activo;
    private boolean puertaAntes, estufaAntes;
    private long ultimoPuerta = -ENTRE_AVISOS, ultimoEstufa = -ENTRE_AVISOS;

    public MonitorSensores(MainActivity activity) {
        this.activity = activity;
        if (Build.VERSION.SDK_INT >= 26) {
            activity.getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel(CANAL, "Alertas NORA", NotificationManager.IMPORTANCE_HIGH));
        }
        List<String> permisos = new ArrayList<>();
        permisos.add(Manifest.permission.SEND_SMS);
        if (Build.VERSION.SDK_INT >= 33) permisos.add(Manifest.permission.POST_NOTIFICATIONS);
        ActivityCompat.requestPermissions(activity, permisos.toArray(new String[0]), 1);
    }

    public void iniciar() {
        activo = true;
        consultar();
    }

    public void detener() {
        activo = false;
        handler.removeCallbacksAndMessages(null);
    }

    private void consultar() {
        new Thread(() -> {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(DIRECCION).openConnection();
                con.setConnectTimeout(3000);
                con.setReadTimeout(3000);
                try (BufferedReader r = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                    JSONObject o = new JSONObject(r.readLine());
                    handler.post(() -> revisar(o));
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // La siguiente consulta se programa hasta que termina esta
                handler.postDelayed(() -> { if (activo) consultar(); }, 2000);
            }
        }).start();
    }

    private void revisar(JSONObject o) {
        if (!activo) return;
        boolean puerta = o.optBoolean("puerta");
        boolean estufa = o.optBoolean("estufa");

        Sensor sTemp = DatosPrueba.getSensores().get(0);
        if (!o.isNull("temp")) {
            sTemp.setValor(o.optDouble("temp") + " \u00b0C");
            sTemp.setUltimaLectura("Actualizado ahora");
        }
        sTemp.setEstado(estufa ? Sensor.Estado.ALERTA : Sensor.Estado.NORMAL);
        Sensor sPuerta = DatosPrueba.getSensores().get(2);
        sPuerta.setValor(puerta ? "Abierta" : "Sin alerta");
        sPuerta.setEstado(puerta ? Sensor.Estado.ALERTA : Sensor.Estado.NORMAL);
        sPuerta.setUltimaLectura("Actualizado ahora");

        long ahora = SystemClock.elapsedRealtime();
        if (puerta && !puertaAntes && ahora - ultimoPuerta >= ENTRE_AVISOS) {
            ultimoPuerta = ahora;
            avisar(1, "Puerta abierta", "La puerta principal se quedo abierta.");
        }
        if (estufa && !estufaAntes && ahora - ultimoEstufa >= ENTRE_AVISOS) {
            ultimoEstufa = ahora;
            avisar(2, "Temperatura alta", "Temperatura alta en la estufa.");
        }
        puertaAntes = puerta;
        estufaAntes = estufa;
    }

    private boolean tienePermiso(String permiso) {
        return ContextCompat.checkSelfPermission(activity, permiso) == PackageManager.PERMISSION_GRANTED;
    }

    private void avisar(int id, String titulo, String mensaje) {
        DatosPrueba.getAlertas().add(0, new Alerta(titulo, mensaje,
                Alerta.Nivel.ALTO, "Hoy, justo ahora", true));
        notificar(id, titulo, mensaje);
        enviarSms("NORA: " + mensaje + " Por favor revisa.");

        if (activity.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            activity.refrescarPantalla();
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(titulo)
                    .setMessage(mensaje)
                    .setPositiveButton("Entendido", null)
                    .show();
        }
    }

    private void notificar(int id, String titulo, String mensaje) {
        PendingIntent abrir = PendingIntent.getActivity(activity, 0,
                new Intent(activity, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder n = new NotificationCompat.Builder(activity, CANAL)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(abrir)
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(id, n.build());
    }

    private void enviarSms(String texto) {
        if (!tienePermiso(Manifest.permission.SEND_SMS)) {
            Toast.makeText(activity, "Falta permiso para enviar SMS", Toast.LENGTH_LONG).show();
            return;
        }
        List<Contacto> guardados = new ArrayList<>();
        ContactosStorage.cargar(activity, guardados);
        int enviados = 0;
        for (Contacto c : guardados) {
            String numero = c.getTelefono().replaceAll("[^0-9+]", "");
            if (!c.isRecibeAlertas() || c.isEmergencia() || numero.length() < 10
                    || DE_EJEMPLO.contains(numero)) continue;
            try {
                SmsManager.getDefault().sendTextMessage(numero, null, texto, null, null);
                enviados++;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Toast.makeText(activity, "SMS enviados a " + enviados + " contacto(s)", Toast.LENGTH_LONG).show();
    }
}
