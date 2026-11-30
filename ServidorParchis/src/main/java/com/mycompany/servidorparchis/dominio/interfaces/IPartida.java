/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.interfaces;

import com.mycompany.servidorparchis.dominio.clases.Dado;
import com.mycompany.servidorparchis.dominio.clases.Jugador;
import com.mycompany.servidorparchis.dominio.clases.Tablero;
import com.mycompany.servidorparchis.dominio.enums.EstadoPartida;
import com.mycompany.servidorparchis.dominio.enums.EstadoTurno;



/**
 *
 * @author Jorge
 */
public interface IPartida extends SujetoPartida {

    public Jugador getJugadorActual();

    public EstadoTurno getEstadoTurno();

    public Tablero getTablero();

    public Dado getDado();

    public String getMensajeTurno();

    public EstadoPartida getEstadoPartida();

    public int getBonificacionPendiente();
    
    public void confirmarConfiguracion();
    
}
