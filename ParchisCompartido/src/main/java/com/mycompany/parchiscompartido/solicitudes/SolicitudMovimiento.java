/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.solicitudes;

/**
 *
 * @author Usuario
 */
public class SolicitudMovimiento {

    private String idJugador;
    private int ficha;

    public SolicitudMovimiento(String idJugador, int ficha) {
        this.idJugador = idJugador;
        this.ficha = ficha;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public int getFicha() {
        return ficha;
    }
    
}
