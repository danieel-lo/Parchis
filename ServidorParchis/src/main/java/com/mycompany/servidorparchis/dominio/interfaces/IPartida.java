/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.interfaces;

import com.mycompany.servidorparchis.dominio.clases.Dado;
import com.mycompany.servidorparchis.dominio.clases.Ficha;
import com.mycompany.servidorparchis.dominio.clases.Jugador;
import com.mycompany.servidorparchis.dominio.clases.Tablero;
import com.mycompany.servidorparchis.dominio.enums.EstadoPartida;
import com.mycompany.servidorparchis.dominio.enums.EstadoTurno;
import com.mycompany.servidorparchis.dominio.eventos.interfaces.EventoDominio;
import java.util.List;

/**
 *
 * @author Jorge
 */
public interface IPartida {

    public Jugador getJugadorActual();

    public EstadoTurno getEstadoTurno();

    public Tablero getTablero();

    public Dado getDado();

    public String getMensajeTurno();

    public EstadoPartida getEstadoPartida();

    public int getBonificacionPendiente();

    public void confirmarConfiguracion();

    public void agregarJugador(Jugador jugador);

    public void eliminarJugador(String idJugador);

    public void iniciarPartida();

    public int lanzarDado(String idJugador);

    public boolean procesarMovimiento(String idJugador, int idFicha);
    
    public List<Ficha> evaluarMovimiento(int resultadoDado);

    public List<EventoDominio> obtenerEventosPendientes();

    public List<Jugador> getListaJugadores();

    public String getIdPartida();

    public int getNumeroDeFichas();
}
