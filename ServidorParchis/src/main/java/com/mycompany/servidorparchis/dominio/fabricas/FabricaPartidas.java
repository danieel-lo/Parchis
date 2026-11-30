/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.fabricas;

import com.mycompany.servidorparchis.dominio.clases.Dado;
import com.mycompany.servidorparchis.dominio.clases.Partida;
import com.mycompany.servidorparchis.dominio.clases.Tablero;
import com.mycompany.servidorparchis.dominio.interfaces.IFabricaPartidas;
import com.mycompany.servidorparchis.dominio.interfaces.IPartida;



/**
 *
 * @author Jorge
 */
public class FabricaPartidas implements IFabricaPartidas {

    @Override
    public IPartida crearPartida(int numeroFichas, int casillasSeguras, int valorSalida) {
        Tablero tablero = new Tablero(valorSalida, casillasSeguras);
        Dado dado = new Dado();
        Partida partida = new Partida(tablero, numeroFichas, dado);
        return partida;
    }

}
