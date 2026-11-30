/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Modelo.interfaces;

import Modelo.Enum.EstadoPartida;
import Modelo.Enum.EstadoTurno;
import Modelo.clases.Dado;
import Modelo.clases.Jugador;
import Modelo.clases.Tablero;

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
