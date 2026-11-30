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
public class EventoResultadoDado implements EventoDominio {

    private final String idJugador;
    private final int resultadoDado;

    public EventoResultadoDado(String idJugador, int resultadoDado) {
        this.idJugador = idJugador;
        this.resultadoDado = resultadoDado;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public int getResultadoDado() {
        return resultadoDado;
    }

}
