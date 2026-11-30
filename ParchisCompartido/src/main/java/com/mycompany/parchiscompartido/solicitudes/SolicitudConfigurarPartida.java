/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.solicitudes;

/**
 *
 * @author Usuario
 */
public class SolicitudConfigurarPartida {

    private int numeroFichas;
    private int casillasSeguras;
    private int valorSalida;

    public SolicitudConfigurarPartida(int numeroFichas, int casillasSeguras, int valorSalida) {
        this.numeroFichas = numeroFichas;
        this.casillasSeguras = casillasSeguras;
        this.valorSalida = valorSalida;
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
