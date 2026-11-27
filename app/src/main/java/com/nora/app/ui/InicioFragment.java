package com.nora.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.nora.app.MainActivity;
import com.nora.app.R;
import com.nora.app.data.DatosPrueba;
import com.nora.app.model.Alerta;
import com.nora.app.model.Sensor;

import java.util.List;

public class InicioFragment extends Fragment {

    public InicioFragment() {
        super(R.layout.fragment_inicio);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnSimular).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (DatosPrueba.isAlertaSimulada()) {
                    DatosPrueba.reiniciar();
                } else {
                    DatosPrueba.simularAlerta();
                }
                refrescar(requireView());
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).actualizarBadge();
                }
            }
        });

        refrescar(view);
    }

    private void refrescar(View view) {
        Context c = requireContext();
        List<Sensor> sensores = DatosPrueba.getSensores();
        List<Alerta> alertas = DatosPrueba.getAlertas();

        // ----- Tarjetas de resumen -----
        bindTile(view.findViewById(R.id.tileTemperatura), sensores.get(0), "Temperatura");
        view.findViewById(R.id.tileGas).setVisibility(View.GONE);
        bindTile(view.findViewById(R.id.tilePuerta), sensores.get(1), "Puerta");

        int conectados = DatosPrueba.contarSensoresConectados();
        int total = sensores.size();
        View tileConexion = view.findViewById(R.id.tileConexion);
        ((TextView) tileConexion.findViewById(R.id.tvTileTitulo)).setText("Conexión");
        ((TextView) tileConexion.findViewById(R.id.tvTileValor)).setText(conectados + "/" + total);
        Sensor.Estado estadoConexion = conectados == total ? Sensor.Estado.NORMAL : Sensor.Estado.SIN_CONEXION;
        TextView tvEstado = tileConexion.findViewById(R.id.tvTileEstado);
        tvEstado.setText(conectados == total ? "Todo en línea" : "Revisar sensores");
        view.findViewById(R.id.btnSimular).setVisibility(View.GONE);
        tvEstado.setTextColor(UiUtils.colorEstado(c, estadoConexion));
        ImageView iv = tileConexion.findViewById(R.id.ivTileIcono);
        iv.setImageResource(R.drawable.ic_wifi);
        UiUtils.tint(iv, UiUtils.colorEstado(c, estadoConexion));
        UiUtils.circulo(iv, UiUtils.fondoEstado(c, estadoConexion));

        // ----- Estado general del hogar -----
        CardView card = view.findViewById(R.id.cardEstado);
        ImageView icono = view.findViewById(R.id.ivEstadoIcono);
        TextView titulo = view.findViewById(R.id.tvEstadoTitulo);
        TextView descripcion = view.findViewById(R.id.tvEstadoDescripcion);

        int activas = DatosPrueba.contarAlertasActivas();
        if (activas > 0) {
            card.setCardBackgroundColor(UiUtils.color(c, R.color.danger_red_bg));
            icono.setImageResource(R.drawable.ic_warning);
            UiUtils.tint(icono, UiUtils.color(c, R.color.danger_red));
            UiUtils.circulo(icono, UiUtils.color(c, R.color.white));
            titulo.setText("Atención requerida");
            descripcion.setText(activas == 1
                    ? "Hay 1 alerta activa en el hogar."
                    : "Hay " + activas + " alertas activas en el hogar.");
        } else {
            card.setCardBackgroundColor(UiUtils.color(c, R.color.ok_green_bg));
            icono.setImageResource(R.drawable.ic_shield);
            UiUtils.tint(icono, UiUtils.color(c, R.color.ok_green));
            UiUtils.circulo(icono, UiUtils.color(c, R.color.white));
            titulo.setText("Todo en orden");
            descripcion.setText(conectados == total
                    ? "Los sensores funcionan con normalidad y no hay alertas activas."
                    : "Sin conexión con los sensores.");
            if (conectados != total) titulo.setText("Sin conexión");
        }

        // ----- Última alerta -----
        if (!alertas.isEmpty()) {
            Alerta ultima = alertas.get(0);
            ((TextView) view.findViewById(R.id.tvUltimaTitulo)).setText(ultima.getTitulo());
            ((TextView) view.findViewById(R.id.tvUltimaDescripcion)).setText(ultima.getDescripcion());
            ((TextView) view.findViewById(R.id.tvUltimaFecha)).setText(ultima.getFechaHora());
        }

        if (alertas.isEmpty()) {
            ((TextView) view.findViewById(R.id.tvUltimaTitulo)).setText("Sin alertas");
            ((TextView) view.findViewById(R.id.tvUltimaDescripcion)).setText("No hay avisos por ahora.");
            ((TextView) view.findViewById(R.id.tvUltimaFecha)).setText("");
        }

        // ----- Botón demo -----
        ((TextView) view.findViewById(R.id.btnSimular)).setText(
                DatosPrueba.isAlertaSimulada() ? "Restablecer demo" : "Simular alerta (demo)");
    }

    private void bindTile(View tile, Sensor sensor, String titulo) {
        Context c = requireContext();
        int color = UiUtils.colorEstado(c, sensor.getEstado());
        int fondo = UiUtils.fondoEstado(c, sensor.getEstado());

        ((TextView) tile.findViewById(R.id.tvTileTitulo)).setText(titulo);
        ((TextView) tile.findViewById(R.id.tvTileValor)).setText(sensor.getValor());

        TextView estado = tile.findViewById(R.id.tvTileEstado);
        estado.setText(sensor.getEstado().getTexto());
        estado.setTextColor(color);

        ImageView icono = tile.findViewById(R.id.ivTileIcono);
        icono.setImageResource(sensor.getIcono());
        UiUtils.tint(icono, color);
        UiUtils.circulo(icono, fondo);
    }
}
