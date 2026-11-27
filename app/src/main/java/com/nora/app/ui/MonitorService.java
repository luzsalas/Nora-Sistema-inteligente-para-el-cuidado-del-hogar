package com.nora.app.ui;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.telephony.SmsManager;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.media.AudioAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class MonitorService extends Service {

    // Cambia la IP si cambias de red
    private static final String DIRECCION = "http://192.168.100.15:8000/estado";
    private static final String CANAL_ALERTAS = "nora_alertas";
    private static final String CANAL_SERVICIO = "nora_servicio";
    private static final long ENTRE_SMS = 60000;

    /** La pantalla se registra aqui para redibujarse cuando algo cambia. */
    public static Runnable alCambiar;

    private static Alerta alertaPuerta, alertaEstufa;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean activo;
    private long ultimoSmsPuerta = -ENTRE_SMS, ultimoSmsEstufa = -ENTRE_SMS;
    private String resumenAnterior = "";
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                    CANAL_ALERTAS, "Alertas NORA", NotificationManager.IMPORTANCE_HIGH));
            nm.createNotificationChannel(new NotificationChannel(
                    CANAL_SERVICIO, "NORA vigilando", NotificationManager.IMPORTANCE_LOW));
        }
        startForeground(100, new NotificationCompat.Builder(this, CANAL_SERVICIO)
                .setSmallIcon(R.drawable.ic_shield)
                .setContentTitle("NORA esta vigilando")
                .setContentIntent(abrirApp())
                .setOngoing(true)
                .build());

        // Mantienen la conexion con la pantalla apagada
        wakeLock = ((PowerManager) getSystemService(POWER_SERVICE))
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nora:monitor");
        wakeLock.acquire();
        wifiLock = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE))
                .createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "nora:wifi");
        wifiLock.acquire();

        ContactosStorage.cargar(this, DatosPrueba.getFamiliares());
        activo = true;
        consultar();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        activo = false;
        vibrar(false);
        handler.removeCallbacksAndMessages(null);
        if (wakeLock.isHeld()) wakeLock.release();
        if (wifiLock.isHeld()) wifiLock.release();
        super.onDestroy();
    }

    private void consultar() {
        new Thread(() -> {
            JSONObject datos = null;
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(DIRECCION).openConnection();
                con.setConnectTimeout(3000);
                con.setReadTimeout(3000);
                try (BufferedReader r = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                    datos = new JSONObject(r.readLine());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            final JSONObject resultado = datos;
            handler.post(() -> {
                if (!activo) return;
                revisar(resultado);
                handler.postDelayed(this::consultar, 2000);
            });
        }).start();
    }

    private void revisar(JSONObject o) {
        // Sensores: 0 = temperatura, 1 = puerta, 2 = Arduino
        Sensor sTemp = DatosPrueba.getSensores().get(0);
        Sensor sPuerta = DatosPrueba.getSensores().get(1);
        Sensor sArduino = DatosPrueba.getSensores().get(2);

        if (o == null) {
            // Sin conexion: se conservan las alertas, no sabemos si ya se resolvieron

            for (Sensor s : DatosPrueba.getSensores()) {
                s.setConectado(false);
                s.setEstado(Sensor.Estado.SIN_CONEXION);
                s.setValor("--");
                s.setUltimaLectura("sin datos");
            }
            vibrar(false);
            avisarPantalla("sin conexion");
            return;
        }

        boolean puerta = o.optBoolean("puerta");
        boolean estufa = o.optBoolean("estufa");

        for (Sensor s : DatosPrueba.getSensores()) {
            s.setConectado(true);
            s.setUltimaLectura("ahora");
        }
        sTemp.setValor(o.isNull("temp") ? "--" : o.optDouble("temp") + " \u00b0C");
        sTemp.setEstado(estufa ? Sensor.Estado.ALERTA : Sensor.Estado.NORMAL);
        sPuerta.setValor(puerta ? "Abierta" : "Sin alerta");
        sPuerta.setEstado(puerta ? Sensor.Estado.ALERTA : Sensor.Estado.NORMAL);
        sArduino.setValor("En linea");
        sArduino.setEstado(Sensor.Estado.NORMAL);

        long ahora = SystemClock.elapsedRealtime();

        if (puerta && alertaPuerta == null) {
            alertaPuerta = crear(1, "Puerta abierta", "La puerta principal se quedo abierta.");
            if (ahora - ultimoSmsPuerta >= ENTRE_SMS) {
                ultimoSmsPuerta = ahora;
                enviarSms("NORA: La puerta se quedo abierta. Por favor revisa.");
            }
        } else if (!puerta && alertaPuerta != null) {
            quitar(1, alertaPuerta);
            alertaPuerta = null;
        }

        if (estufa && alertaEstufa == null) {
            alertaEstufa = crear(2, "Temperatura alta", "Temperatura alta en la estufa.");
            if (ahora - ultimoSmsEstufa >= ENTRE_SMS) {
                ultimoSmsEstufa = ahora;
                enviarSms("NORA: Temperatura alta en la estufa. Por favor revisa.");
            }
        } else if (!estufa && alertaEstufa != null) {
            quitar(2, alertaEstufa);
            alertaEstufa = null;
        }

        vibrar(alertaPuerta != null || alertaEstufa != null);
        avisarPantalla(sTemp.getValor() + puerta + estufa);
    }

    /** Solo redibuja la pantalla cuando cambia algo. */
    private void avisarPantalla(String resumen) {
        if (resumen.equals(resumenAnterior)) return;
        resumenAnterior = resumen;
        if (alCambiar != null) alCambiar.run();
    }

    private PendingIntent abrirApp() {
        return PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE);
    }

    private Alerta crear(int id, String titulo, String mensaje) {
        String hora = new SimpleDateFormat("'Hoy', hh:mm a", new Locale("es", "MX")).format(new Date());
        Alerta alerta = new Alerta(titulo, mensaje, Alerta.Nivel.ALTO, hora, true);
        DatosPrueba.getAlertas().add(0, alerta);

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(id, new NotificationCompat.Builder(this, CANAL_ALERTAS)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(abrirApp())
                .setAutoCancel(true)
                .build());
        return alerta;
    }

    private void quitar(int id, Alerta alerta) {
        DatosPrueba.getAlertas().remove(alerta);
        ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).cancel(id);
    }

    private void enviarSms(String texto) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) return;
        List<Contacto> guardados = new ArrayList<>();
        ContactosStorage.cargar(this, guardados);
        for (Contacto c : guardados) {
            String numero = c.getTelefono().replaceAll("[^0-9+]", "");
            if (!c.isRecibeAlertas() || c.isEmergencia() || numero.length() < 10) continue;
            try {
                SmsManager.getDefault().sendTextMessage(numero, null, texto, null, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private boolean vibrando;

    private void vibrar(boolean activar) {
        if (activar == vibrando) return;
        vibrando = activar;
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (!activar) {
            v.cancel();
            return;
        }
        long[] patron = {0, 800, 600};   // vibra 0.8 s, pausa 0.6 s
        AudioAttributes alarma = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM).build();
        if (Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createWaveform(patron, 0), alarma);
        } else {
            v.vibrate(patron, 0, alarma);
        }
    }
}