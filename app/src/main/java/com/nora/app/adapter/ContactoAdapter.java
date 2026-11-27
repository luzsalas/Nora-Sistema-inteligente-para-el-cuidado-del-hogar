package com.nora.app.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nora.app.R;
import com.nora.app.model.Contacto;
import com.nora.app.ui.UiUtils;
import com.nora.app.ui.WhatsAppHelper;

import java.util.List;




public class ContactoAdapter extends RecyclerView.Adapter<ContactoAdapter.VH> {
    public interface OnContactoClick {
        void onClick(Contacto contacto, int posicion);
    }

    private OnContactoClick listener;

    public void setOnContactoClick(OnContactoClick listener) {
        this.listener = listener;
    }


    private final List<Contacto> datos;

    public ContactoAdapter(List<Contacto> datos) {
        this.datos = datos;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contacto, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Context c = h.itemView.getContext();
        final Contacto contacto = datos.get(position);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(contacto, h.getBindingAdapterPosition());
            }
        });

        h.nombre.setText(contacto.getNombre());
        h.detalle.setText(contacto.getParentesco() + " · " + contacto.getTelefono());

        String nombre = contacto.getNombre();
        h.inicial.setText(nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase());
        UiUtils.circulo(h.inicial, contacto.isEmergencia()
                ? UiUtils.color(c, R.color.danger_red)
                : UiUtils.color(c, R.color.nora_teal));

        if (contacto.isRecibeAlertas()) {
            h.recibe.setVisibility(View.VISIBLE);
            UiUtils.chip(h.recibe,
                    UiUtils.color(c, R.color.ok_green),
                    UiUtils.color(c, R.color.ok_green_bg));
        } else {
            h.recibe.setVisibility(View.GONE);
        }

        UiUtils.tint(h.llamar, UiUtils.color(c, R.color.nora_teal_dark));
        h.llamar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // ACTION_DIAL abre el marcador sin necesitar permisos
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + contacto.getTelefono()));
                c.startActivity(intent);
            }
        });
        UiUtils.tint(h.whatsapp, UiUtils.color(c, R.color.ok_green));
        h.whatsapp.setVisibility(contacto.isEmergencia() ? View.GONE : View.VISIBLE);
        h.whatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                WhatsAppHelper.enviar(c, contacto.getTelefono(),
                        "⚠️ Alerta de NORA: se detectó una situación en el hogar. Por favor revisa a tu familiar.");
            }
        });
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView inicial, nombre, detalle, recibe;
        final ImageView whatsapp;
        final ImageView llamar;

        VH(@NonNull View v) {
            super(v);
            inicial = v.findViewById(R.id.tvContactoInicial);
            nombre = v.findViewById(R.id.tvContactoNombre);
            detalle = v.findViewById(R.id.tvContactoDetalle);
            recibe = v.findViewById(R.id.tvContactoRecibe);
            llamar = v.findViewById(R.id.btnLlamar);
            whatsapp = v.findViewById(R.id.btnWhatsapp);
        }
    }
}
