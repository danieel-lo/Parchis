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
public class EventoMovimiento implements EventoDominio {

    private final String idJugador;
    private final int idFicha;
    private final int posicionOrigen;
    private final int posicionDestino;

    public EventoMovimiento(String idJugador, int idFicha, int posicionOrigen, int posicionDestino) {
        this.idJugador = idJugador;
        this.idFicha = idFicha;
        this.posicionOrigen = posicionOrigen;
        this.posicionDestino = posicionDestino;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public int getIdFicha() {
        return idFicha;
    }

    public int getPosicionOrigen() {
        return posicionOrigen;
    }

    public int getPosicionDestino() {
        return posicionDestino;
    }
    
}
