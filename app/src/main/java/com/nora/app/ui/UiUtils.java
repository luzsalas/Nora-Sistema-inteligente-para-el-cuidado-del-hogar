package com.nora.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.nora.app.R;
import com.nora.app.model.Alerta;
import com.nora.app.model.Sensor;

public final class UiUtils {

    private UiUtils() { }

    public static int color(Context c, int resId) {
        return ContextCompat.getColor(c, resId);
    }

    public static int dp(Context c, int valor) {
        return Math.round(valor * c.getResources().getDisplayMetrics().density);
    }

    /** Fondo circular de color para iconos y avatares. */
    public static void circulo(View v, int colorFondo) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(colorFondo);
        v.setBackground(g);
    }

    /** Etiqueta con forma de pastilla. */
    public static void chip(TextView tv, int colorTexto, int colorFondo) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(tv.getContext(), 50));
        g.setColor(colorFondo);
        tv.setBackground(g);
        tv.setTextColor(colorTexto);
    }

    public static void tint(ImageView iv, int color) {
        ImageViewCompat.setImageTintList(iv, ColorStateList.valueOf(color));
    }

    public static int colorNivel(Context c, Alerta.Nivel nivel) {
        switch (nivel) {
            case ALTO:  return color(c, R.color.danger_red);
            case MEDIO: return color(c, R.color.warn_orange);
            default:    return color(c, R.color.info_amber);
        }
    }

    public static int fondoNivel(Context c, Alerta.Nivel nivel) {
        switch (nivel) {
            case ALTO:  return color(c, R.color.danger_red_bg);
            case MEDIO: return color(c, R.color.warn_orange_bg);
            default:    return color(c, R.color.info_amber_bg);
        }
    }

    public static int colorEstado(Context c, Sensor.Estado estado) {
        switch (estado) {
            case ALERTA:       return color(c, R.color.danger_red);
            case SIN_CONEXION: return color(c, R.color.gray_text);
            default:           return color(c, R.color.ok_green);
        }
    }

    public static int fondoEstado(Context c, Sensor.Estado estado) {
        switch (estado) {
            case ALERTA:       return color(c, R.color.danger_red_bg);
            case SIN_CONEXION: return color(c, R.color.gray_bg);
            default:           return color(c, R.color.ok_green_bg);
        }
    }
}
