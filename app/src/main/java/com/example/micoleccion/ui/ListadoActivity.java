package com.example.micoleccion.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.micoleccion.R;
import com.example.micoleccion.adaptadores.ElementoAdapter;
import com.example.micoleccion.modelo.Elemento;
import com.example.micoleccion.red.ElementosApi;
import com.example.micoleccion.red.Mensajes;
import com.example.micoleccion.red.ServidorException;

import java.util.ArrayList;
import java.util.List;

public class ListadoActivity extends AppCompatActivity {

    private RecyclerView rvColeccion;
    private TextView tvVacio;
    private ProgressBar pbCarga;
    private Button btnNuevo;
    private Button btnAjustes;
    private ElementoAdapter adapter;

    private final ElementosApi api = new ElementosApi();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado);

        rvColeccion = findViewById(R.id.rvColeccion);
        tvVacio = findViewById(R.id.tvVacio);
        pbCarga = findViewById(R.id.pbCarga);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnAjustes = findViewById(R.id.btnAjustes);

        adapter = new ElementoAdapter(new ArrayList<>(), elemento -> abrirFormulario(elemento.getId()));
        rvColeccion.setLayoutManager(new LinearLayoutManager(this));
        rvColeccion.setAdapter(adapter);

        btnNuevo.setOnClickListener(v -> abrirFormulario(-1));
        btnAjustes.setOnClickListener(v ->
                startActivity(new Intent(this, AjustesActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarTitulo();
        cargarDesdeServidor();
    }

    private void aplicarTitulo() {
        SharedPreferences prefs = getSharedPreferences(AjustesActivity.PREFS, MODE_PRIVATE);
        String nombre = prefs.getString(AjustesActivity.KEY_NOMBRE, "");
        if (nombre.isEmpty()) {
            setTitle(R.string.app_name);
        } else {
            setTitle(getString(R.string.titulo_con_usuario, nombre));
        }
    }

    // La petición de red va en un hilo aparte; la interfaz se actualiza en el hilo principal
    private void cargarDesdeServidor() {
        pbCarga.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                ArrayList<Elemento> lista = api.listar();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    mostrarLista(lista);
                });
            } catch (ServidorException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    mostrarError(Mensajes.texto(this, e));
                });
            }
        }).start();
    }

    private void mostrarLista(List<Elemento> todos) {
        pbCarga.setVisibility(View.GONE);

        SharedPreferences prefs = getSharedPreferences(AjustesActivity.PREFS, MODE_PRIVATE);
        boolean soloFavoritos = prefs.getBoolean(AjustesActivity.KEY_SOLO_FAVORITOS, false);

        List<Elemento> visibles = new ArrayList<>();
        for (Elemento e : todos) {
            if (!soloFavoritos || e.getFavorito() == 1) {
                visibles.add(e);
            }
        }

        adapter.actualizar(visibles);

        if (visibles.isEmpty()) {
            tvVacio.setText(R.string.sin_elementos);
            tvVacio.setVisibility(View.VISIBLE);
            rvColeccion.setVisibility(View.GONE);
        } else {
            tvVacio.setVisibility(View.GONE);
            rvColeccion.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarError(String mensaje) {
        pbCarga.setVisibility(View.GONE);
        adapter.actualizar(new ArrayList<>());
        rvColeccion.setVisibility(View.GONE);
        tvVacio.setText(mensaje);
        tvVacio.setVisibility(View.VISIBLE);
    }

    private void abrirFormulario(int id) {
        Intent intent = new Intent(this, FormularioActivity.class);
        intent.putExtra(FormularioActivity.EXTRA_ID, id);
        startActivity(intent);
    }
}