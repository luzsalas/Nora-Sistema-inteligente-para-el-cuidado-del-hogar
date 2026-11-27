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
import com.nora.app.model.Alerta;
import com.nora.app.ui.UiUtils;

import java.util.List;

public class AlertaAdapter extends RecyclerView.Adapter<AlertaAdapter.VH> {

    private final List<Alerta> datos;

    public AlertaAdapter(List<Alerta> datos) {
        this.datos = datos;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alerta, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context c = h.itemView.getContext();
        Alerta a = datos.get(position);

        h.titulo.setText(a.getTitulo());
        h.descripcion.setText(a.getDescripcion());
        h.fecha.setText(a.getFechaHora());

        int colorNivel = UiUtils.colorNivel(c, a.getNivel());
        int fondoNivel = UiUtils.fondoNivel(c, a.getNivel());

        h.nivel.setText(a.getNivel().getTexto());
        UiUtils.chip(h.nivel, colorNivel, fondoNivel);

        if (a.isActiva()) {
            h.icono.setImageResource(R.drawable.ic_warning);
            UiUtils.tint(h.icono, colorNivel);
            UiUtils.circulo(h.icono, fondoNivel);
            h.estado.setText("ACTIVA");
            h.estado.setTextColor(UiUtils.color(c, R.color.danger_red));
        } else {
            h.icono.setImageResource(R.drawable.ic_check_circle);
            UiUtils.tint(h.icono, UiUtils.color(c, R.color.gray_text));
            UiUtils.circulo(h.icono, UiUtils.color(c, R.color.gray_bg));
            h.estado.setText("Resuelta");
            h.estado.setTextColor(UiUtils.color(c, R.color.ok_green));
        }
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icono;
        final TextView titulo, nivel, descripcion, fecha, estado;

        VH(@NonNull View v) {
            super(v);
            icono = v.findViewById(R.id.ivAlertaIcono);
            titulo = v.findViewById(R.id.tvAlertaTitulo);
            nivel = v.findViewById(R.id.tvAlertaNivel);
            descripcion = v.findViewById(R.id.tvAlertaDescripcion);
            fecha = v.findViewById(R.id.tvAlertaFecha);
            estado = v.findViewById(R.id.tvAlertaEstado);
        }
    }
}
