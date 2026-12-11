package com.example.micoleccion.red;

import android.content.Context;

import com.example.micoleccion.R;

public final class Mensajes {

    private Mensajes() {
    }

    // Convierte cualquier error de red en un texto comprensible para el usuario
    public static String texto(Context contexto, ServidorException e) {
        if (e.getCodigo() == ServidorException.SIN_CONEXION) {
            return contexto.getString(R.string.error_sin_conexion);
        }
        if (e.getCodigo() == ServidorException.RESPUESTA_INVALIDA) {
            return contexto.getString(R.string.error_respuesta);
        }
        String mensajeServidor = e.getMessage();
        if (mensajeServidor != null && !mensajeServidor.isEmpty()) {
            return mensajeServidor;
        }
        return contexto.getString(R.string.error_servidor);
    }
}