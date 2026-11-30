/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionCambioTurno {

    private String idJugadorAnterior;
    private String idJugadorActual;

    public NotificacionCambioTurno(String idJugadorAnterior, String idJugadorActual) {
        this.idJugadorAnterior = idJugadorAnterior;
        this.idJugadorActual = idJugadorActual;
    }

    public String getIdJugadorAnterior() {
        return idJugadorAnterior;
    }

    public String getIdJugadorActual() {
        return idJugadorActual;
    }

}
