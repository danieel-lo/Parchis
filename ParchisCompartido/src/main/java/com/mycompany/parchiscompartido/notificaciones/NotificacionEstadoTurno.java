/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

import java.util.List;

/**
 *
 * @author Usuario
 */
public class NotificacionEstadoTurno {

    private String idJugadorActual;
    private String estadoTurno;
    private int resultadoDado;
    private int bonificacionPendiente;
    private List<Integer> fichasMovibles;

    public NotificacionEstadoTurno(String idJugadorActual, String estadoTurno, int resultadoDado, int bonificacionPendiente, List<Integer> fichasMovibles) {
        this.idJugadorActual = idJugadorActual;
        this.estadoTurno = estadoTurno;
        this.resultadoDado = resultadoDado;
        this.bonificacionPendiente = bonificacionPendiente;
        this.fichasMovibles = fichasMovibles;
    }

    public String getIdJugadorActual() {
        return idJugadorActual;
    }

    public String getEstadoTurno() {
        return estadoTurno;
    }

    public int getResultadoDado() {
        return resultadoDado;
    }

    public int getBonificacionPendiente() {
        return bonificacionPendiente;
    }

    public List<Integer> getFichasMovibles() {
        return fichasMovibles;
    }
    
}
