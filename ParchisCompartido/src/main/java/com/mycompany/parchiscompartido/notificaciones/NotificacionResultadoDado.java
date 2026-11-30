/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionResultadoDado {

    private String idJugador;
    private int resultadoDado;

    public NotificacionResultadoDado(String idJugador, int resultadoDado) {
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
