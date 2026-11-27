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
import com.nora.app.adapter.SensorAdapter;
import com.nora.app.data.DatosPrueba;

public class SensoresFragment extends Fragment {

    public SensoresFragment() {
        super(R.layout.fragment_sensores);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int conectados = DatosPrueba.contarSensoresConectados();
        int total = DatosPrueba.getSensores().size();
        ((TextView) view.findViewById(R.id.tvSensoresSubtitulo))
                .setText(conectados + " de " + total + " dispositivos en línea");

        RecyclerView rv = view.findViewById(R.id.rvSensores);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new SensorAdapter(DatosPrueba.getSensores()));
    }
}
