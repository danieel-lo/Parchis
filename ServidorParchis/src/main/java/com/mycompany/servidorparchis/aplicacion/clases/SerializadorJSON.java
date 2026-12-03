/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.aplicacion.clases;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;

/**
 *
 * @author Usuario
 */
public class SerializadorJSON {

    private final Gson gson;

    public SerializadorJSON(Gson gson) {
        this.gson = gson;
    }

    public String serializar(Object objeto) {
        return gson.toJson(objeto);
    }

    public <T> T deserializar(String json, Class<T> tipo) {
        return gson.fromJson(json, tipo);
    }

    public String serializarMensaje(String tipo, Object objeto) {
        JsonObject mensaje = new JsonObject();
        mensaje.addProperty("tipo", tipo);
        mensaje.add("datos", gson.toJsonTree(objeto));
        return gson.toJson(mensaje);
    }

    public String obtenerTipoMensaje(String json) {
        JsonObject mensaje = gson.fromJson(json, JsonObject.class);
        return mensaje.get("tipo").getAsString();
    }

    public <T> T deserializarDatos(String json, Class<T> tipo) {
        JsonObject mensaje = gson.fromJson(json, JsonObject.class);
        return gson.fromJson(mensaje.get("datos"), tipo);
    }

    public JsonElement validarJSON(String mensaje) {
        try (JsonReader lector = new JsonReader(new StringReader(mensaje))) {
            lector.setStrictness(Strictness.STRICT);
            JsonElement contenido = JsonParser.parseReader(lector);
            if (lector.peek() != JsonToken.END_DOCUMENT) {
                throw new JsonParseException("Contenido adicional despues del JSON");
            }
            return contenido;
        } catch (IOException | JsonParseException e) {
            throw new JsonParseException("El mensaje no contiene JSON valido", e);
        }
    }

}
