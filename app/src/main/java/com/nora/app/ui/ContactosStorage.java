package com.nora.app.ui;

import android.content.Context;
import android.content.SharedPreferences;

import com.nora.app.model.Contacto;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ContactosStorage {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("nora", Context.MODE_PRIVATE);
    }

    public static void guardar(Context c, List<Contacto> lista) {
        JSONArray array = new JSONArray();
        try {
            for (Contacto x : lista) {
                JSONObject o = new JSONObject();
                o.put("nombre", x.getNombre());
                o.put("parentesco", x.getParentesco());
                o.put("telefono", x.getTelefono());
                o.put("alertas", x.isRecibeAlertas());
                o.put("emergencia", x.isEmergencia());
                array.put(o);
            }
            prefs(c).edit().putString("familiares", array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void cargar(Context c, List<Contacto> lista) {
        String texto = prefs(c).getString("familiares", null);
        if (texto == null) return; // primera vez: se quedan los de prueba
        try {
            JSONArray array = new JSONArray(texto);
            List<Contacto> guardados = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                // Descarta los contactos de ejemplo que se hayan guardado antes
                if (java.util.Arrays.asList("6691234567", "6697654321",
                        "6691112233", "6694445566").contains(o.getString("telefono"))) continue;
                guardados.add(new Contacto(o.getString("nombre"),
                        o.getString("parentesco"), o.getString("telefono"),
                        o.getBoolean("alertas"), o.getBoolean("emergencia")));
            }
            lista.clear();
            lista.addAll(guardados);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}