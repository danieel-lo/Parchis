/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionCaptura {

    private String idJugadorAtacante;
    private int idFichaAtacante;
    private String idJugadorCapturado;
    private int idFichaCapturada;

    public NotificacionCaptura(String idJugadorAtacante, int idFichaAtacante, String idJugadorCapturado, int idFichaCapturada) {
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
