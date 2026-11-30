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
public class EventoCambioTurno implements EventoDominio {

    private final String idJugadorAnterior;
    private final String idJugadorActual;

    public EventoCambioTurno(String idJugadorAnterior, String idJugadorActual) {
        this.idJugadorAnterior = idJugadorAnterior;
        this.idJugadorActual = idJugadorActual;
    }

    public String getIdJugadorAnterior() {
        return idJugadorAnterior;
    }

    public String getIdJugadorActual() {
        return idJugadorActual;
    }

}
