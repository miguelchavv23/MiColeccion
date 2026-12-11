package com.example.micoleccion.red;

import com.example.micoleccion.modelo.Elemento;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ElementosApi {

    private final JSONParser parser = new JSONParser();

    // Todos los métodos deben llamarse desde un hilo secundario

    public ArrayList<Elemento> listar() throws ServidorException {
        JSONArray array = parser.getArray(Config.URL_ELEMENTOS);
        ArrayList<Elemento> lista = new ArrayList<>();
        try {
            for (int i = 0; i < array.length(); i++) {
                lista.add(aElemento(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
        return lista;
    }

    public Elemento obtener(int id) throws ServidorException {
        JSONObject objeto = parser.getObjeto(Config.URL_ELEMENTOS + "/" + id);
        try {
            return aElemento(objeto);
        } catch (JSONException e) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }

    public void insertar(Elemento e) throws ServidorException {
        parser.postObjeto(Config.URL_ELEMENTOS, aJson(e));
    }

    public void actualizar(Elemento e) throws ServidorException {
        parser.putObjeto(Config.URL_ELEMENTOS + "/" + e.getId(), aJson(e));
    }

    // El id del borrado va en la ruta
    public void borrar(int id) throws ServidorException {
        parser.delete(Config.URL_ELEMENTOS + "/" + id);
    }

    private Elemento aElemento(JSONObject o) throws JSONException {
        return new Elemento(
                o.getInt("id"),
                o.getString("titulo"),
                o.getString("categoria"),
                o.getString("estado"),
                o.getInt("favorito"));
    }

    // Los nombres de los campos coinciden con los de la entidad del servidor
    private JSONObject aJson(Elemento e) throws ServidorException {
        try {
            JSONObject o = new JSONObject();
            o.put("titulo", e.getTitulo());
            o.put("categoria", e.getCategoria());
            o.put("estado", e.getEstado());
            o.put("favorito", e.getFavorito());
            return o;
        } catch (JSONException ex) {
            throw new ServidorException(ServidorException.RESPUESTA_INVALIDA, "");
        }
    }
}