/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionPenalizacion {

    private String idJugador;
    private int idFicha;

    public NotificacionPenalizacion(String idJugador, int idFicha) {
        this.idJugador = idJugador;
        this.idFicha = idFicha;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public int getIdFicha() {
        return idFicha;
    }

}
