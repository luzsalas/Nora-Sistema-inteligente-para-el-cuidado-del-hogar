package com.nora.app.data;

import com.nora.app.R;
import com.nora.app.model.Alerta;
import com.nora.app.model.Contacto;
import com.nora.app.model.Sensor;

import java.util.ArrayList;
import java.util.List;

/**
 * Datos de prueba para que la app no se vea vacía.
 * Más adelante se reemplazan por datos reales (ESP32 / Firebase / API).
 */
public final class DatosPrueba {

    private static List<Sensor> sensores;
    private static List<Alerta> alertas;
    private static List<Contacto> familiares;
    private static List<Contacto> emergencias;
    private static boolean alertaSimulada;

    static {
        reiniciar();
    }

    private DatosPrueba() { }

    public static void reiniciar() {
        alertaSimulada = false;

        sensores = new ArrayList<>();
        sensores.add(new Sensor("Temperatura", "Estufa", R.drawable.ic_thermostat,
                "--", "sin datos", Sensor.Estado.SIN_CONEXION, false));
        sensores.add(new Sensor("Puerta", "Entrada principal", R.drawable.ic_door,
                "--", "sin datos", Sensor.Estado.SIN_CONEXION, false));
        sensores.add(new Sensor("Arduino UNO", "Central del hogar", R.drawable.ic_wifi,
                "--", "sin datos", Sensor.Estado.SIN_CONEXION, false));

        alertas = new ArrayList<>();
        familiares = new ArrayList<>();

        emergencias = new ArrayList<>();
        emergencias.add(new Contacto("Emergencias", "Policía, bomberos y ambulancia", "911", false, true));
        emergencias.add(new Contacto("Cruz Roja", "Ambulancia", "065", false, true));
    }

    /** El modo demo se quito: las alertas vienen de los sensores. */
    public static void simularAlerta() { }

    public static boolean isAlertaSimulada() {
        return alertaSimulada;
    }

    public static int contarAlertasActivas() {
        int total = 0;
        for (Alerta a : alertas) {
            if (a.isActiva()) {
                total++;
            }
        }
        return total;
    }

    public static int contarSensoresConectados() {
        int total = 0;
        for (Sensor s : sensores) {
            if (s.isConectado()) {
                total++;
            }
        }
        return total;
    }

    public static int contarContactosConAlertas() {
        int total = 0;
        for (Contacto c : familiares) {
            if (c.isRecibeAlertas()) {
                total++;
            }
        }
        return total;
    }

    public static List<Sensor> getSensores() { return sensores; }
    public static List<Alerta> getAlertas() { return alertas; }
    public static List<Contacto> getFamiliares() { return familiares; }
    public static List<Contacto> getEmergencias() { return emergencias; }
}
