/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.eventos.clases;

import com.mycompany.servidorparchis.dominio.eventos.interfaces.EventoDominio;

/**
 *
 * @author Usuario
 */
public class EventoJugadorRegistrado implements EventoDominio {

    private final String idJugador;
    private final String nombre;
    private final String avatar;
    private final String color;

    public EventoJugadorRegistrado(String idJugador, String nombre, String avatar, String color) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getColor() {
        return color;
    }

}
