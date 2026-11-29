package servidor.aplicacion;

import java.util.List;
import negocio.Enum.Color;
import negocio.clases.Partida;
import negocio.eventos.JugadorUnidoEvent;
import servidor.interfaces.IEnviadorNotificaciones;
import servidor.interfaces.IProcesadorSolicitudes;
import servidor.interfaces.IPublicadorEventos;

public class AplicacionPartida implements IProcesadorSolicitudes {

    private final Partida partida;
    private final IPublicadorEventos publicadorEventos;
    private final IEnviadorNotificaciones enviadorNotificaciones;

    public AplicacionPartida(Partida partida, IPublicadorEventos publicadorEventos, IEnviadorNotificaciones enviadorNotificaciones) {
        this.partida = partida;
        this.publicadorEventos = publicadorEventos;
        this.enviadorNotificaciones = enviadorNotificaciones;
    }

    @Override
    public void procesarSolicitud(String mensajeCrudo, String idConexionCliente) {
        if (mensajeCrudo == null || mensajeCrudo.isEmpty()) return;

        String[] partes = mensajeCrudo.split("\\|");
        String comando = partes[0];

        if ("UNIRSE".equals(comando) && partes.length >= 4) {
            procesarSolicitudUnion(partes[1], partes[2], partes[3], idConexionCliente);
        } else if ("LISTO".equals(comando) && partes.length >= 2) {
            procesarSolicitudListo(partes[1], idConexionCliente);
        } else if ("OBTENER_SALA".equals(comando)) {
            String listaSerializada = partida.getListaJugadores().stream()
                    .map(j -> j.getIdJugador() + ":" + j.getNombre() + ":" + j.getAvatar() + ":" + j.getColor().name() + ":" + j.isListo())
                    .collect(java.util.stream.Collectors.joining(";"));
            enviadorNotificaciones.enviarNotificacionACliente(idConexionCliente, "SALA_ACTUAL|" + listaSerializada);
        }
    }

    private void procesarSolicitudUnion(String nombre, String avatar, String colorStr, String idConexionCliente) {
        try {
            Color color = Color.valueOf(colorStr.toUpperCase());
            JugadorUnidoEvent evento = partida.unirseAPartida(nombre, avatar, color);
            publicadorEventos.publicar(evento);
        } catch (IllegalArgumentException | IllegalStateException e) {
            enviadorNotificaciones.enviarNotificacionACliente(idConexionCliente, "ERROR_UNION|" + e.getMessage());
        } catch (Exception e) {
            enviadorNotificaciones.enviarNotificacionACliente(idConexionCliente, "ERROR_UNION|Datos de unión inválidos.");
        }
    }

    private void procesarSolicitudListo(String nombre, String idConexionCliente) {
        try {
            List<negocio.eventos.EventosDominio> eventos = partida.marcarJugadorListo(nombre);
            for (negocio.eventos.EventosDominio evento : eventos) {
                publicadorEventos.publicar(evento);
            }
        } catch (Exception e) {
            enviadorNotificaciones.enviarNotificacionACliente(idConexionCliente, "ERROR_UNION|" + e.getMessage());
        }
    }
}