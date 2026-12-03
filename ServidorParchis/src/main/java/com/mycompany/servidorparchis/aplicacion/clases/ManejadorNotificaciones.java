/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.aplicacion.clases;

import com.mycompany.parchiscompartido.notificaciones.NotificacionResultadoDado;
import com.mycompany.parchiscompartido.notificaciones.NotificacionCambioTurno;
import com.mycompany.parchiscompartido.notificaciones.NotificacionCaptura;
import com.mycompany.parchiscompartido.notificaciones.NotificacionPenalizacion;
import com.mycompany.parchiscompartido.notificaciones.NotificacionEntradaMeta;
import com.mycompany.parchiscompartido.notificaciones.NotificacionFinPartida;
import com.mycompany.parchiscompartido.notificaciones.NotificacionJugadorRegistrado;
import com.mycompany.parchiscompartido.notificaciones.NotificacionJugadorSalio;
import com.mycompany.parchiscompartido.notificaciones.NotificacionMovimiento;
import com.mycompany.parchiscompartido.notificaciones.NotificacionPartidaConfigurada;
import com.mycompany.parchiscompartido.notificaciones.NotificacionPartidaIniciada;
import com.mycompany.servidorparchis.aplicacion.interfaces.IEnviadorNotificaciones;
import com.mycompany.servidorparchis.aplicacion.interfaces.ISuscriptorEventos;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoResultadoDado;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoCambioTurno;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoCaptura;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPenalizacion;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoEntradaMeta;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoFinPartida;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoJugadorRegistrado;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoJugadorSalio;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoMovimiento;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPartidaConfigurada;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPartidaIniciada;
import com.mycompany.servidorparchis.dominio.eventos.interfaces.EventoDominio;

/**
 *
 * @author Usuario
 */
public class ManejadorNotificaciones implements ISuscriptorEventos {

    private final IEnviadorNotificaciones enviadorNotificaciones;
    private final SerializadorJSON serializador;

    public ManejadorNotificaciones(IEnviadorNotificaciones enviadorNotificaciones, SerializadorJSON serializador) {
        this.enviadorNotificaciones = enviadorNotificaciones;
        this.serializador = serializador;
    }

    private NotificacionMovimiento convertirMovimiento(EventoMovimiento evento) {
        return new NotificacionMovimiento(evento.getIdJugador(), evento.getIdFicha(), evento.getPosicionOrigen(), evento.getPosicionDestino());
    }

    @Override
    public void recibirEvento(EventoDominio evento) {
        Object notificacion = convertirEvento(evento);
        String tipo = notificacion.getClass().getSimpleName();
        String mensaje = serializador.serializarMensaje(tipo, notificacion);
        enviadorNotificaciones.enviarNotificacion(mensaje);
    }

    private NotificacionResultadoDado convertirResultadoDado(EventoResultadoDado evento) {
        return new NotificacionResultadoDado(evento.getIdJugador(), evento.getResultadoDado());
    }

    private NotificacionCambioTurno convertirCambioTurno(EventoCambioTurno evento) {
        return new NotificacionCambioTurno(evento.getIdJugadorAnterior(), evento.getIdJugadorActual());
    }

    private NotificacionCaptura convertirCaptura(EventoCaptura evento) {
        return new NotificacionCaptura(evento.getIdJugadorAtacante(), evento.getIdFichaAtacante(), evento.getIdJugadorCapturado(), evento.getIdFichaCapturada());
    }

    private NotificacionPenalizacion convertirPenalizacion(EventoPenalizacion evento) {
        return new NotificacionPenalizacion(evento.getIdJugador(), evento.getIdFicha());
    }

    private NotificacionEntradaMeta convertirEntradaMeta(EventoEntradaMeta evento) {
        return new NotificacionEntradaMeta(evento.getIdJugador(), evento.getIdFicha());
    }

    private NotificacionFinPartida convertirFinPartida(EventoFinPartida evento) {
        return new NotificacionFinPartida(evento.getIdJugadorGanador());
    }

    private NotificacionPartidaConfigurada convertirPartidaConfigurada(EventoPartidaConfigurada evento) {
        return new NotificacionPartidaConfigurada(evento.getIdPartida(), evento.getNumeroFichas(), evento.getCasillasSeguras(), evento.getValorSalida());
    }

    private Object convertirEvento(EventoDominio evento) {
        return switch (evento) {
            case EventoMovimiento e ->
                convertirMovimiento(e);
            case EventoResultadoDado e ->
                convertirResultadoDado(e);
            case EventoCambioTurno e ->
                convertirCambioTurno(e);
            case EventoCaptura e ->
                convertirCaptura(e);
            case EventoPenalizacion e ->
                convertirPenalizacion(e);
            case EventoEntradaMeta e ->
                convertirEntradaMeta(e);
            case EventoFinPartida e ->
                convertirFinPartida(e);
            case EventoPartidaConfigurada e ->
                convertirPartidaConfigurada(e);
            case EventoJugadorRegistrado e ->
                convertirJugadorRegistrado(e);
            case EventoJugadorSalio e ->
                convertirJugadorSalio(e);
            case EventoPartidaIniciada e ->
                convertirPartidaIniciada(e);
            default ->
                throw new IllegalArgumentException("Evento no reconocido");
        };
    }

    private NotificacionJugadorRegistrado convertirJugadorRegistrado(EventoJugadorRegistrado evento) {
        return new NotificacionJugadorRegistrado(evento.getIdJugador(), evento.getNombre(), evento.getAvatar(), evento.getColor());
    }

    private NotificacionPartidaIniciada convertirPartidaIniciada(EventoPartidaIniciada evento) {
        return new NotificacionPartidaIniciada(evento.getIdPartida(), evento.getIdJugadorInicial());
    }

    private NotificacionJugadorSalio convertirJugadorSalio(EventoJugadorSalio evento) {
        return new NotificacionJugadorSalio(evento.getIdJugador());
    }

}
