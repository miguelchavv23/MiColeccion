package com.example.micoleccion.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.micoleccion.R;
import com.example.micoleccion.modelo.Elemento;
import com.example.micoleccion.red.ElementosApi;
import com.example.micoleccion.red.Mensajes;
import com.example.micoleccion.red.ServidorException;

public class FormularioActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String EXTRA_ID = "id";

    private EditText etTitulo;
    private Spinner spCategoria;
    private RadioGroup rgEstado;
    private CheckBox cbFavorito;
    private Button btnGuardar;
    private Button btnCancelar;
    private Button btnEliminar;
    private ProgressBar pbGuardando;

    private final ElementosApi api = new ElementosApi();
    private int idRecibido = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        etTitulo = findViewById(R.id.etTitulo);
        spCategoria = findViewById(R.id.spCategoria);
        rgEstado = findViewById(R.id.rgEstado);
        cbFavorito = findViewById(R.id.cbFavorito);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnEliminar = findViewById(R.id.btnEliminar);
        pbGuardando = findViewById(R.id.pbGuardando);

        btnGuardar.setOnClickListener(this);
        btnCancelar.setOnClickListener(this);
        btnEliminar.setOnClickListener(this);

        idRecibido = getIntent().getIntExtra(EXTRA_ID, -1);
        if (idRecibido != -1) {
            setTitle(R.string.titulo_editar);
            btnEliminar.setVisibility(View.VISIBLE);
            cargarElemento();
        } else {
            setTitle(R.string.titulo_formulario);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnGuardar) {
            guardar();
        } else if (id == R.id.btnCancelar) {
            finish();
        } else if (id == R.id.btnEliminar) {
            confirmarEliminar();
        }
    }

    // Habilita o bloquea la pantalla mientras se espera al servidor
    private void ocupado(boolean ocupado) {
        pbGuardando.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!ocupado);
        btnEliminar.setEnabled(!ocupado);
    }

    private boolean pantallaCerrada() {
        return isFinishing() || isDestroyed();
    }

    private void cargarElemento() {
        ocupado(true);
        new Thread(() -> {
            try {
                Elemento e = api.obtener(idRecibido);
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    ocupado(false);
                    rellenar(e);
                });
            } catch (ServidorException ex) {
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    Toast.makeText(this, Mensajes.texto(this, ex), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }).start();
    }

    private void rellenar(Elemento e) {
        etTitulo.setText(e.getTitulo());
        cbFavorito.setChecked(e.getFavorito() == 1);

        String[] categorias = getResources().getStringArray(R.array.categorias);
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equals(e.getCategoria())) {
                spCategoria.setSelection(i);
                break;
            }
        }

        if (e.getEstado().equals(getString(R.string.estado_pendiente))) {
            rgEstado.check(R.id.rbPendiente);
        } else {
            rgEstado.check(R.id.rbCompletado);
        }
    }

    private void guardar() {
        if (!validar()) {
            return;
        }

        String titulo = etTitulo.getText().toString().trim();
        String categoria = spCategoria.getSelectedItem().toString();
        String estado = rgEstado.getCheckedRadioButtonId() == R.id.rbPendiente
                ? getString(R.string.estado_pendiente)
                : getString(R.string.estado_completado);
        int favorito = cbFavorito.isChecked() ? 1 : 0;

        boolean esNuevo = idRecibido == -1;
        Elemento elemento = new Elemento(esNuevo ? 0 : idRecibido, titulo, categoria, estado, favorito);

        ocupado(true);
        new Thread(() -> {
            try {
                if (esNuevo) {
                    api.insertar(elemento);
                } else {
                    api.actualizar(elemento);
                }
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    Toast.makeText(this,
                            esNuevo ? R.string.elemento_guardado : R.string.elemento_actualizado,
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (ServidorException ex) {
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    ocupado(false);
                    Toast.makeText(this, Mensajes.texto(this, ex), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_titulo)
                .setMessage(R.string.confirmar_mensaje)
                .setPositiveButton(R.string.si, (dialog, which) -> eliminar())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void eliminar() {
        ocupado(true);
        new Thread(() -> {
            try {
                api.borrar(idRecibido);
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    Toast.makeText(this, R.string.elemento_eliminado, Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (ServidorException ex) {
                runOnUiThread(() -> {
                    if (pantallaCerrada()) {
                        return;
                    }
                    ocupado(false);
                    Toast.makeText(this, Mensajes.texto(this, ex), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    // Validaciones del Entregable 1, antes de llamar al servidor
    private boolean validar() {
        String titulo = etTitulo.getText().toString().trim();

        if (titulo.length() < 2 || titulo.length() > 60) {
            etTitulo.setError(getString(R.string.error_titulo));
            return false;
        }
        if (spCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.error_categoria, Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgEstado.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.error_estado, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}