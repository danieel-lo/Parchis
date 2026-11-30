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
public class EventoPenalizacion implements EventoDominio{

    private final String idJugador;
    private final int idFicha;

    public String getIdJugador() {
        return idJugador;
    }

    public int getIdFicha() {
        return idFicha;
    }

    public EventoPenalizacion(String idJugador, int idFicha) {
        this.idJugador = idJugador;
        this.idFicha = idFicha;
    }
    
}
