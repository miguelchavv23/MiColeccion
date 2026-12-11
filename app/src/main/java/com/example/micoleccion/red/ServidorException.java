package com.example.micoleccion.red;

public class ServidorException extends Exception {

    public static final int SIN_CONEXION = 0;
    public static final int RESPUESTA_INVALIDA = -1;

    private final int codigo;

    public ServidorException(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }
}