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
public class EventoPartidaIniciada implements EventoDominio {

    private final String idPartida;
    private final String idJugadorInicial;

    public EventoPartidaIniciada(String idPartida, String idJugadorInicial) {
        this.idPartida = idPartida;
        this.idJugadorInicial = idJugadorInicial;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public String getIdJugadorInicial() {
        return idJugadorInicial;
    }

}
