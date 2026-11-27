package com.nora.app;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.nora.app.data.DatosPrueba;
import com.nora.app.ui.AlertasFragment;
import com.nora.app.ui.ContactosFragment;
import com.nora.app.ui.ContactosStorage;
import com.nora.app.ui.MonitorService;
import com.nora.app.ui.InicioFragment;
import com.nora.app.ui.SensoresFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ContactosStorage.cargar(this, DatosPrueba.getFamiliares());

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment;
                int id = item.getItemId();

                if (id == R.id.nav_inicio) {
                    fragment = new InicioFragment();
                } else if (id == R.id.nav_alertas) {
                    fragment = new AlertasFragment();
                } else if (id == R.id.nav_sensores) {
                    fragment = new SensoresFragment();
                } else if (id == R.id.nav_contactos) {
                    fragment = new ContactosFragment();
                } else {
                    return false;
                }

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, fragment)
                        .commit();
                return true;
            }
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_inicio);
        }
        actualizarBadge();

        ActivityCompat.requestPermissions(this, Build.VERSION.SDK_INT >= 33
                ? new String[]{Manifest.permission.SEND_SMS, Manifest.permission.POST_NOTIFICATIONS}
                : new String[]{Manifest.permission.SEND_SMS}, 1);
        ContextCompat.startForegroundService(this, new Intent(this, MonitorService.class));
    }

    @Override
    protected void onPause() {
        MonitorService.alCambiar = null;
        super.onPause();
    }

    /** Vuelve a dibujar Inicio, Alertas o Sensores cuando llega un aviso. */
    public void refrescarPantalla() {
        actualizarBadge();
        int actual = bottomNav.getSelectedItemId();
        if (actual != R.id.nav_contactos) {
            bottomNav.setSelectedItemId(actual);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        MonitorService.alCambiar = this::refrescarPantalla;
        refrescarPantalla();
    }

    /** Muestra en la pestaña "Alertas" el número de alertas activas. */
    public void actualizarBadge() {
        int activas = DatosPrueba.contarAlertasActivas();
        if (activas > 0) {
            BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_alertas);
            badge.setVisible(true);
            badge.setNumber(activas);
        } else {
            bottomNav.removeBadge(R.id.nav_alertas);
        }
    }
}
