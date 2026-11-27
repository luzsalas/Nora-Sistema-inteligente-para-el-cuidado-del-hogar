package com.nora.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nora.app.R;
import com.nora.app.model.Sensor;
import com.nora.app.ui.UiUtils;

import java.util.List;

public class SensorAdapter extends RecyclerView.Adapter<SensorAdapter.VH> {

    private final List<Sensor> datos;

    public SensorAdapter(List<Sensor> datos) {
        this.datos = datos;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sensor, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context c = h.itemView.getContext();
        Sensor s = datos.get(position);

        int color = UiUtils.colorEstado(c, s.getEstado());
        int fondo = UiUtils.fondoEstado(c, s.getEstado());

        h.nombre.setText(s.getNombre());
        h.ubicacion.setText(s.getUbicacion());
        h.valor.setText(s.getValor());

        h.icono.setImageResource(s.getIcono());
        UiUtils.tint(h.icono, color);
        UiUtils.circulo(h.icono, fondo);

        h.estado.setText(s.getEstado().getTexto());
        UiUtils.chip(h.estado, color, fondo);

        int colorConexion = s.isConectado()
                ? UiUtils.color(c, R.color.ok_green)
                : UiUtils.color(c, R.color.gray_text);
        UiUtils.tint(h.iconoConexion, colorConexion);
        h.conexion.setTextColor(colorConexion);
        h.conexion.setText((s.isConectado() ? "Conectado · " : "Sin conexión · ") + s.getUltimaLectura());
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icono, iconoConexion;
        final TextView nombre, ubicacion, valor, estado, conexion;

        VH(@NonNull View v) {
            super(v);
            icono = v.findViewById(R.id.ivSensorIcono);
            iconoConexion = v.findViewById(R.id.ivSensorConexion);
            nombre = v.findViewById(R.id.tvSensorNombre);
            ubicacion = v.findViewById(R.id.tvSensorUbicacion);
            valor = v.findViewById(R.id.tvSensorValor);
            estado = v.findViewById(R.id.tvSensorEstado);
            conexion = v.findViewById(R.id.tvSensorConexion);
        }
    }
}
