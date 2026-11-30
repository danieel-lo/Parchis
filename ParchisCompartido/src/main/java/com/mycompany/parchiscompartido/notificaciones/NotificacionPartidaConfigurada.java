/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionPartidaConfigurada {

    private String idPartida;
    private int numeroFichas;
    private int casillasSeguras;
    private int valorSalida;

    public NotificacionPartidaConfigurada(String idPartida, int numeroFichas, int casillasSeguras, int valorSalida) {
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
