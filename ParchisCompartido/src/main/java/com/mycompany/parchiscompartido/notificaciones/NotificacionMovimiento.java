/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Jorge
 */
public class NotificacionMovimiento {

    private String idJugador;
    private int idFicha;
    private int posicionOrigen;
    private int posicionDestino;

    public NotificacionMovimiento(String idJugador, int idFicha, int posicionOrigen, int posicionDestino) {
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
