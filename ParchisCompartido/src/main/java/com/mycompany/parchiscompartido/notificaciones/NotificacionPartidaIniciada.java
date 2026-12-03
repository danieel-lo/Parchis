/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionPartidaIniciada {

    private String idPartida;
    private String idJugadorInicial;

    public NotificacionPartidaIniciada(String idPartida, String idJugadorInicial) {
        this.idPartida = idPartida;
        this.idJugadorInicial = idJugadorInicial;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public String getIdJugadorInicial() {
        return idJugadorInicial;
    }

}
