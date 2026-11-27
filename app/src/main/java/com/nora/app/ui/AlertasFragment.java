package com.nora.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nora.app.R;
import com.nora.app.adapter.AlertaAdapter;
import com.nora.app.data.DatosPrueba;

public class AlertasFragment extends Fragment {

    public AlertasFragment() {
        super(R.layout.fragment_alertas);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int activas = DatosPrueba.contarAlertasActivas();
        int total = DatosPrueba.getAlertas().size();

        ((TextView) view.findViewById(R.id.tvAlertasSubtitulo)).setText(
                activas == 0 ? "Sin alertas activas" : activas + " alerta(s) requieren atención");

        TextView tvActivas = view.findViewById(R.id.tvContadorActivas);
        tvActivas.setText(String.valueOf(activas));
        tvActivas.setTextColor(UiUtils.color(requireContext(),
                activas == 0 ? R.color.ok_green : R.color.danger_red));

        ((TextView) view.findViewById(R.id.tvContadorHistorial)).setText(String.valueOf(total));

        RecyclerView rv = view.findViewById(R.id.rvAlertas);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new AlertaAdapter(DatosPrueba.getAlertas()));
    }
}
