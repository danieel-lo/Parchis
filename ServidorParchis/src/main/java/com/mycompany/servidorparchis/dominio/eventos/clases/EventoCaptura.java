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
public class EventoCaptura implements EventoDominio {

    private final String idJugadorAtacante;
    private final int idFichaAtacante;
    private final String idJugadorCapturado;
    private final int idFichaCapturada;

    public EventoCaptura(String idJugadorAtacante, int idFichaAtacante, String idJugadorCapturado, int idFichaCapturada) {
        this.idJugadorAtacante = idJugadorAtacante;
        this.idFichaAtacante = idFichaAtacante;
        this.idJugadorCapturado = idJugadorCapturado;
        this.idFichaCapturada = idFichaCapturada;
    }

    public String getIdJugadorAtacante() {
        return idJugadorAtacante;
    }

    public int getIdFichaAtacante() {
        return idFichaAtacante;
    }

    public String getIdJugadorCapturado() {
        return idJugadorCapturado;
    }

    public int getIdFichaCapturada() {
        return idFichaCapturada;
    }

}
