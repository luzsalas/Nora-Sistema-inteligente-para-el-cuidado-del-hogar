package com.nora.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nora.app.R;
import com.nora.app.adapter.ContactoAdapter;
import com.nora.app.data.DatosPrueba;
import com.nora.app.model.Contacto;

public class ContactosFragment extends Fragment {
    private ContactoAdapter adapterFamiliares;
    private java.util.List<Contacto> familiares;

    public ContactosFragment() {
        super(R.layout.fragment_contactos);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        familiares = DatosPrueba.getFamiliares();
        ContactosStorage.cargar(requireContext(), familiares);

        // Cargar los contactos guardados
        ContactosStorage.cargar(requireContext(), DatosPrueba.getFamiliares());

        UiUtils.circulo(view.findViewById(R.id.tvPerfilInicial), UiUtils.color(requireContext(), R.color.white));
        ((TextView) view.findViewById(R.id.tvPerfilSubtitulo)).setText(
                "Protegida por NORA · " + DatosPrueba.contarContactosConAlertas() + " contactos reciben alertas");

        RecyclerView rvFamiliares = view.findViewById(R.id.rvFamiliares);
        rvFamiliares.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFamiliares.setNestedScrollingEnabled(false);
        adapterFamiliares = new ContactoAdapter(familiares);
        adapterFamiliares.setOnContactoClick((c, pos) -> mostrarDialogo(c, pos));
        rvFamiliares.setAdapter(adapterFamiliares);

        RecyclerView rvEmergencias = view.findViewById(R.id.rvEmergencias);
        rvEmergencias.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvEmergencias.setNestedScrollingEnabled(false);
        rvEmergencias.setAdapter(new ContactoAdapter(DatosPrueba.getEmergencias()));

        view.findViewById(R.id.btnAgregarContacto).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogo(null, -1);
            }
        });
    }

    private void mostrarDialogo(@Nullable final Contacto existente, final int posicion) {
        View form = getLayoutInflater().inflate(R.layout.dialog_contacto, null);
        final EditText etNombre = form.findViewById(R.id.etNombre);
        final EditText etParentesco = form.findViewById(R.id.etParentesco);
        final EditText etTelefono = form.findViewById(R.id.etTelefono);
        final com.google.android.material.switchmaterial.SwitchMaterial sw = form.findViewById(R.id.swAlertas);

        if (existente != null) {
            etNombre.setText(existente.getNombre());
            etParentesco.setText(existente.getParentesco());
            etTelefono.setText(existente.getTelefono());
            sw.setChecked(existente.isRecibeAlertas());
        }

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existente == null ? "Nuevo contacto" : "Editar contacto")
                .setView(form)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String tel = etTelefono.getText().toString().trim();
                    if (nombre.isEmpty() || tel.isEmpty()) {
                        Toast.makeText(requireContext(), "Escribe nombre y teléfono", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Contacto nuevo = new Contacto(nombre,
                            etParentesco.getText().toString().trim(), tel, sw.isChecked(), false);
                    if (existente == null) {
                        DatosPrueba.getFamiliares().add(nuevo);
                    } else {
                        DatosPrueba.getFamiliares().set(posicion, nuevo);
                    }
                    ContactosStorage.guardar(requireContext(), DatosPrueba.getFamiliares());
                    adapterFamiliares.notifyDataSetChanged();
                });

        if (existente != null) {
            b.setNeutralButton("Eliminar", (d, w) -> {
                DatosPrueba.getFamiliares().remove(posicion);
                ContactosStorage.guardar(requireContext(), DatosPrueba.getFamiliares());
                adapterFamiliares.notifyDataSetChanged();
            });
        }
        b.show();
    }
    @Override
    public void onPause() {
        super.onPause();
        if (familiares != null) {
            ContactosStorage.guardar(requireContext(), familiares);
        }
    }
}