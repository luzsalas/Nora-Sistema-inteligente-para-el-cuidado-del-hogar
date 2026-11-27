package com.nora.app.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public final class WhatsAppHelper {

    private WhatsAppHelper() { }

    public static void enviar(Context c, String telefono, String mensaje) {
        String numero = telefono.replaceAll("[^0-9]", "");
        if (numero.length() == 10) {
            numero = "52" + numero;   // código de México
        }
        try {
            String url = "https://wa.me/" + numero + "?text=" + Uri.encode(mensaje);
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(c, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }
}