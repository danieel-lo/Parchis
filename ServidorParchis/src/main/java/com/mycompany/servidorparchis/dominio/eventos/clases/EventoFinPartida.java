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
public class EventoFinPartida implements EventoDominio{
    private final String idJugadorGanador;

    public EventoFinPartida(String idJugadorGanador) {
        this.idJugadorGanador = idJugadorGanador;
    }

    public String getIdJugadorGanador() {
        return idJugadorGanador;
    }
    
}
