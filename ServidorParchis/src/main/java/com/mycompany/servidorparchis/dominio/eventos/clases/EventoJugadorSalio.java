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
public class EventoJugadorSalio implements EventoDominio {

    private final String idJugador;

    public EventoJugadorSalio(String idJugador) {
        this.idJugador = idJugador;
    }

    public String getIdJugador() {
        return idJugador;
    }

}