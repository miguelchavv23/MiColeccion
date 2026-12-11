package com.example.micoleccion.red;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class JSONParser {

    private static final int TIMEOUT_MS = 5000;

    // GET que devuelve un array JSON
    public JSONArray getArray(String direccion) throws ServidorException {
        String texto = peticion("GET", direccion, null);
        try {
            return new JSONArray(texto);
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }

    // POST con un JSON en el cuerpo; devuelve el JSON que responde el servidor
    public JSONObject postObjeto(String direccion, JSONObject cuerpo) throws ServidorException {
        String texto = peticion("POST", direccion, cuerpo.toString());
        try {
            return new JSONObject(texto);
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }

    // GET que devuelve un objeto JSON
    public JSONObject getObjeto(String direccion) throws ServidorException {
        String texto = peticion("GET", direccion, null);
        try {
            return new JSONObject(texto);
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }

    // PUT con un JSON en el cuerpo
    public JSONObject putObjeto(String direccion, JSONObject cuerpo) throws ServidorException {
        String texto = peticion("PUT", direccion, cuerpo.toString());
        try {
            return new JSONObject(texto);
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }

    // DELETE: el id va en la ruta
    public void delete(String direccion) throws ServidorException {
        peticion("DELETE", direccion, null);
    }

    private String peticion(String metodo, String direccion, String cuerpo) throws ServidorException {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(direccion).openConnection();
            conexion.setRequestMethod(metodo);
            conexion.setConnectTimeout(TIMEOUT_MS);
            conexion.setReadTimeout(TIMEOUT_MS);
            conexion.setRequestProperty("Accept", "application/json");

            if (cuerpo != null) {
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream salida = conexion.getOutputStream()) {
                    salida.write(cuerpo.getBytes(StandardCharsets.UTF_8));
                }
            }

            int codigo = conexion.getResponseCode();
            InputStream flujo = codigo >= 400 ? conexion.getErrorStream() : conexion.getInputStream();
            String texto = leer(flujo);

            if (codigo >= 400) {
                throw new ServidorException(codigo, extraerMensaje(texto));
            }
            return texto;
        } catch (IOException e) {
            throw new ServidorException(ServidorException.SIN_CONEXION, "");
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    private String leer(InputStream flujo) throws IOException {
        if (flujo == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(flujo, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                sb.append(linea);
            }
        }
        return sb.toString();
    }

    // El servidor responde {"codigo":400,"mensaje":"..."}
    private String extraerMensaje(String texto) {
        try {
            return new JSONObject(texto).optString("mensaje", "");
        } catch (JSONException e) {
            return "";
        }
    }
}