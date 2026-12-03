/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.aplicacion.clases;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mycompany.parchiscompartido.notificaciones.NotificacionError;
import com.mycompany.parchiscompartido.notificaciones.NotificacionAnfitrionCambiado;
import com.mycompany.parchiscompartido.notificaciones.NotificacionEstadoTurno;
import com.mycompany.parchiscompartido.notificaciones.NotificacionJugadorAsignado;
import com.mycompany.parchiscompartido.notificaciones.NotificacionJugadorRegistrado;
import com.mycompany.parchiscompartido.notificaciones.NotificacionPartidaConfigurada;
import com.mycompany.parchiscompartido.solicitudes.SolicitudConfigurarPartida;
import com.mycompany.parchiscompartido.solicitudes.SolicitudLanzarDado;
import com.mycompany.parchiscompartido.solicitudes.SolicitudMovimiento;
import com.mycompany.parchiscompartido.solicitudes.SolicitudRegistrarJugador;
import com.mycompany.servidorparchis.aplicacion.interfaces.IEnviadorNotificaciones;
import com.mycompany.servidorparchis.aplicacion.interfaces.IProcesadorSolicitudes;
import com.mycompany.servidorparchis.aplicacion.interfaces.IPublicadorEventos;
import com.mycompany.servidorparchis.dominio.clases.Ficha;
import com.mycompany.servidorparchis.dominio.clases.Jugador;
import com.mycompany.servidorparchis.dominio.enums.Color;
import com.mycompany.servidorparchis.dominio.enums.EstadoTurno;
import com.mycompany.servidorparchis.dominio.interfaces.IFabricaPartidas;
import com.mycompany.servidorparchis.dominio.interfaces.IPartida;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 *
 * @author Usuario
 */
public class AplicacionPartida implements IProcesadorSolicitudes {

    private IPartida partida;
    private final IPublicadorEventos publicadorEventos;
    private final IFabricaPartidas fabricaPartida;
    private final SerializadorJSON serializador;
    private final IEnviadorNotificaciones enviadorNotificaciones;
    private final Map<String, String> jugadoresPorCliente = new HashMap<>();
    private String idClienteAnfitrion;

    public AplicacionPartida(IPublicadorEventos publicadorEventos, IFabricaPartidas fabricaPartida, SerializadorJSON serializador, IEnviadorNotificaciones enviadorNotificaciones) {
        this.publicadorEventos = publicadorEventos;
        this.fabricaPartida = fabricaPartida;
        this.serializador = serializador;
        this.enviadorNotificaciones = enviadorNotificaciones;
    }

    public synchronized void asociarJugador(String idCliente, String idJugador) {
        if (jugadoresPorCliente.containsKey(idCliente)) {
            throw new IllegalStateException("El cliente ya tiene un jugador asociado");
        }
        if (jugadoresPorCliente.containsValue(idJugador)) {
            throw new IllegalStateException("El jugador ya esta asociado");
        }
        if (jugadoresPorCliente.size() >= 4) {
            throw new IllegalStateException("La partida esta llena");
        }
        jugadoresPorCliente.put(idCliente, idJugador);
    }

    private synchronized void validarJugador(String idCliente, String idJugador) {
        String jugadorAsociado = jugadoresPorCliente.get(idCliente);
        if (jugadorAsociado == null) {
            throw new IllegalStateException("El cliente no tiene un jugador asociado");
        }
        if (!jugadorAsociado.equals(idJugador)) {
            throw new IllegalStateException("El jugador no pertenece al cliente");
        }
    }

    private synchronized void validarAnfitrion(String idCliente) {
        if (idClienteAnfitrion == null) {
            throw new IllegalStateException("No existe un anfitrion");
        }
        if (!idClienteAnfitrion.equals(idCliente)) {
            throw new IllegalStateException("El cliente no es el anfitrion");
        }
    }

    private void publicarEventosPendientes() {
        partida.obtenerEventosPendientes().forEach(e -> publicadorEventos.publicar(e));
    }

    public synchronized void configurarPartida(String idCliente, int numeroFichas, int casillasSeguras, int valorSalida) {
        if (partida != null) {
            throw new IllegalStateException("Ya existe una partida configurada");
        }
        partida = fabricaPartida.crearPartida(numeroFichas, casillasSeguras, valorSalida);
        partida.confirmarConfiguracion();
        idClienteAnfitrion = idCliente;
        publicarEventosPendientes();
    }

    public synchronized void registrarJugador(String idCliente, Jugador jugador) {
        if (partida == null) {
            throw new IllegalStateException("No existe una partida configurada");
        }
        if (jugadoresPorCliente.containsKey(idCliente)) {
            throw new IllegalStateException("El cliente ya tiene un jugador asociado");
        }
        if (jugadoresPorCliente.size() >= 4) {
            throw new IllegalStateException("La partida esta llena");
        }
        partida.agregarJugador(jugador);
        asociarJugador(idCliente, jugador.getIdJugador());
        notificarJugadorAsignado(idCliente, jugador.getIdJugador());
        notificarConfiguracionPartida(idCliente);
        notificarJugadoresRegistrados(idCliente, jugador.getIdJugador());
        publicarEventosPendientes();
    }

    public synchronized void salirPartida(String idCliente) {
        if (idCliente == null || idCliente.isBlank()) {
            return;
        }
        String idJugador = jugadoresPorCliente.get(idCliente);
        boolean eraAnfitrion = idCliente.equals(idClienteAnfitrion);
        if (idJugador == null && !eraAnfitrion) {
            return;
        }
        if (partida == null) {
            jugadoresPorCliente.remove(idCliente);
            if (eraAnfitrion) {
                idClienteAnfitrion = null;
            }
            return;
        }
        if (idJugador != null) {
            partida.eliminarJugador(idJugador);
            jugadoresPorCliente.remove(idCliente);
        }

        String idJugadorAnfitrion = null;
        if (eraAnfitrion) {
            idClienteAnfitrion = null;
            for (Jugador jugador : partida.getListaJugadores()) {
                for (Map.Entry<String, String> asociacion : jugadoresPorCliente.entrySet()) {
                    if (jugador.getIdJugador().equals(asociacion.getValue())) {
                        idClienteAnfitrion = asociacion.getKey();
                        idJugadorAnfitrion = jugador.getIdJugador();
                        break;
                    }
                }
                if (idClienteAnfitrion != null) {
                    break;
                }
            }
        }
        boolean liberarPartida = eraAnfitrion && partida.getListaJugadores().isEmpty();
        try {
            publicarEventosPendientes();
        } finally {
            if (liberarPartida) {
                partida = null;
                jugadoresPorCliente.clear();
            }
        }
        if (idJugadorAnfitrion != null) {
            NotificacionAnfitrionCambiado notificacion = new NotificacionAnfitrionCambiado(idJugadorAnfitrion);
            String mensajeJSON = serializador.serializarMensaje("NotificacionAnfitrionCambiado", notificacion);
            enviadorNotificaciones.enviarNotificacion(mensajeJSON);
        }
        notificarEstadoTurno();
    }

    @Override
    public synchronized void procesarDesconexion(String idCliente) {
        salirPartida(idCliente);
    }

    public synchronized void iniciarPartida(String idCliente) {
        if (partida == null) {
            throw new IllegalStateException("No existe una partida configurada");
        }
        validarAnfitrion(idCliente);
        if (!jugadoresPorCliente.containsKey(idCliente)) {
            throw new IllegalStateException("El anfitrion debe registrarse como jugador");
        }
        partida.iniciarPartida();
        publicarEventosPendientes();
        notificarEstadoTurno();
    }

    public synchronized int lanzarDado(String idJugador) {
        if (partida == null) {
            throw new IllegalStateException("No existe una partida configurada");
        }
        int resultado = partida.lanzarDado(idJugador);
        publicarEventosPendientes();
        if (resultado != 0) {
            notificarEstadoTurno();
        }
        return resultado;
    }

    public synchronized boolean procesarMovimiento(String idJugador, int idFicha) {
        if (partida == null) {
            throw new IllegalStateException("No existe una partida configurada");
        }
        boolean resultado = partida.procesarMovimiento(idJugador, idFicha);
        publicarEventosPendientes();
        if (resultado) {
            notificarEstadoTurno();
        }
        return resultado;
    }

    @Override
    public synchronized void procesarSolicitud(String idCliente, String mensaje) {
        try {
            if (idCliente == null || idCliente.isBlank()) {
                throw new IllegalArgumentException("Cliente no identificado");
            }
            if (mensaje == null || mensaje.isBlank()) {
                throw new IllegalArgumentException("Solicitud vacia");
            }

            JsonElement contenido = serializador.validarJSON(mensaje);
            if (!contenido.isJsonObject()) {
                throw new IllegalArgumentException("Solicitud invalida");
            }
            JsonObject solicitudJSON = contenido.getAsJsonObject();
            validarPropiedades(solicitudJSON, true, "tipo");
            if (!solicitudJSON.has("datos") || !solicitudJSON.get("datos").isJsonObject()) {
                throw new IllegalArgumentException("Datos invalidos");
            }
            JsonObject datos = solicitudJSON.getAsJsonObject("datos");
            String tipo = solicitudJSON.get("tipo").getAsString();
            switch (tipo) {
                case "SolicitudConfigurarPartida" -> {
                    validarPropiedades(datos, false, "numeroFichas", "casillasSeguras", "valorSalida");
                    SolicitudConfigurarPartida solicitud = serializador.deserializarDatos(mensaje, SolicitudConfigurarPartida.class);
                    configurarPartida(idCliente, solicitud.getNumeroFichas(), solicitud.getCasillasSeguras(), solicitud.getValorSalida());
                }
                case "SolicitudLanzarDado" -> {
                    validarPropiedades(datos, true, "idJugador");
                    SolicitudLanzarDado solicitud = serializador.deserializarDatos(mensaje, SolicitudLanzarDado.class);
                    validarJugador(idCliente, solicitud.getIdJugador());
                    if (lanzarDado(solicitud.getIdJugador()) == 0) {
                        throw new IllegalStateException("Lanzamiento de dado no permitido");
                    }
                }
                case "SolicitudMovimiento" -> {
                    validarPropiedades(datos, true, "idJugador");
                    validarPropiedades(datos, false, "ficha");
                    SolicitudMovimiento solicitud = serializador.deserializarDatos(mensaje, SolicitudMovimiento.class);
                    validarJugador(idCliente, solicitud.getIdJugador());
                    if (!procesarMovimiento(solicitud.getIdJugador(), solicitud.getFicha())) {
                        throw new IllegalStateException("Movimiento no permitido");
                    }
                }
                case "SolicitudRegistrarJugador" -> {
                    validarPropiedades(datos, true, "nombre", "avatar", "color");
                    SolicitudRegistrarJugador solicitud = serializador.deserializarDatos(mensaje, SolicitudRegistrarJugador.class);
                    String idJugador = UUID.randomUUID().toString();
                    Color color = Color.valueOf(solicitud.getColor());
                    Jugador jugador = new Jugador(idJugador, solicitud.getNombre(), solicitud.getAvatar(), color);
                    registrarJugador(idCliente, jugador);
                }
                case "SolicitudIniciarPartida" -> {
                    iniciarPartida(idCliente);
                }
                case "SolicitudSalirPartida" -> {
                    salirPartida(idCliente);
                }
                default ->
                    throw new IllegalArgumentException("Solicitud no reconocida");
            }
        } catch (JsonParseException e) {
            notificarError(idCliente, "json invalido", "JSON invalido");
        } catch (IllegalArgumentException e) {
            notificarError(idCliente, "Solicitud invalida", e.getMessage());
        } catch (IllegalStateException e) {
            notificarError(idCliente, "Operacion no permitida", e.getMessage());
        }
    }

    private void validarPropiedades(JsonObject datos, boolean texto, String... propiedades) {
        for (String propiedad : propiedades) {
            JsonElement valor = datos.get(propiedad);
            if (valor == null || !valor.isJsonPrimitive()) {
                throw new IllegalArgumentException("Propiedad requerida invalida: " + propiedad);
            }
            if (texto) {
                if (!valor.getAsJsonPrimitive().isString() || valor.getAsString().isBlank()) {
                    throw new IllegalArgumentException("La propiedad debe ser texto no vacio: " + propiedad);
                }
            } else {
                if (!valor.getAsJsonPrimitive().isNumber()) {
                    throw new IllegalArgumentException("La propiedad debe ser un entero: " + propiedad);
                }
                try {
                    valor.getAsBigDecimal().intValueExact();
                } catch (ArithmeticException | NumberFormatException e) {
                    throw new IllegalArgumentException("La propiedad debe ser un entero valido: " + propiedad, e);
                }
            }
        }
    }

    private void notificarError(String idCliente, String codigoError, String mensaje) {
        if (idCliente == null || idCliente.isBlank()) {
            return;
        }
        NotificacionError notificacion = new NotificacionError(codigoError, mensaje);
        String mensajeJSON = serializador.serializarMensaje("NotificacionError", notificacion);
        enviadorNotificaciones.enviarNotificacion(idCliente, mensajeJSON);
    }

    private void notificarJugadorAsignado(String idCliente, String idJugador) {
        NotificacionJugadorAsignado notificacion = new NotificacionJugadorAsignado(idJugador);
        String mensajeJSON = serializador.serializarMensaje("NotificacionJugadorAsignado", notificacion);
        enviadorNotificaciones.enviarNotificacion(idCliente, mensajeJSON);
    }

    private void notificarEstadoTurno() {
        if (partida == null || partida.getJugadorActual() == null) {
            return;
        }
        List<Integer> fichasMovibles = new ArrayList<>();
        EstadoTurno estado = partida.getEstadoTurno();
        int resultadoDado = partida.getDado().getValocActual();
        if (estado == EstadoTurno.ESPERANDO_SELECCION_FICHA || estado == EstadoTurno.BONUS_DISPONIBLE) {
            for (Ficha ficha : partida.evaluarMovimiento(resultadoDado)) {
                fichasMovibles.add(ficha.getIdFicha());
            }
        }
        NotificacionEstadoTurno notificacion = new NotificacionEstadoTurno(partida.getJugadorActual().getIdJugador(), estado.name(), resultadoDado, partida.getBonificacionPendiente(), fichasMovibles);
        String mensajeJSON = serializador.serializarMensaje("NotificacionEstadoTurno", notificacion);
        enviadorNotificaciones.enviarNotificacion(mensajeJSON);
    }

    private void notificarConfiguracionPartida(String idCliente) {
        NotificacionPartidaConfigurada notificacion = new NotificacionPartidaConfigurada(partida.getIdPartida(), partida.getNumeroDeFichas(), partida.getTablero().getCasillasSegurasPorAla(), partida.getTablero().getValorSalidaConfigurado());
        String mensajeJSON = serializador.serializarMensaje("NotificacionPartidaConfigurada", notificacion);
        enviadorNotificaciones.enviarNotificacion(idCliente, mensajeJSON);
    }

    private void notificarJugadoresRegistrados(String idCliente, String idJugadorNuevo) {
        for (Jugador jugador : partida.getListaJugadores()) {
            if (!jugador.getIdJugador().equals(idJugadorNuevo)) {
                NotificacionJugadorRegistrado notificacion = new NotificacionJugadorRegistrado(jugador.getIdJugador(), jugador.getNombre(), jugador.getAvatar(), jugador.getColor().name());
                String mensajeJSON = serializador.serializarMensaje("NotificacionJugadorRegistrado", notificacion);
                enviadorNotificaciones.enviarNotificacion(idCliente, mensajeJSON);
            }
        }
    }

}
