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
public class EventoPartidaConfigurada implements EventoDominio {

    private final String idPartida;
    private final int numeroFichas;
    private final int casillasSeguras;
    private final int valorSalida;

    public EventoPartidaConfigurada(String idPartida, int numeroFichas, int casillasSeguras, int valorSalida) {
        this.idPartida = idPartida;
        this.numeroFichas = numeroFichas;
        this.casillasSeguras = casillasSeguras;
        this.valorSalida = valorSalida;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public int getNumeroFichas() {
        return numeroFichas;
    }

    public int getCasillasSeguras() {
        return casillasSeguras;
    }

    public int getValorSalida() {
        return valorSalida;
    }
    
}
