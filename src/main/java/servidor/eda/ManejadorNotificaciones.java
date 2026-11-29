package servidor.eda;

import java.util.stream.Collectors;
import negocio.eventos.EventosDominio;
import negocio.eventos.JugadorUnidoEvent;
import servidor.interfaces.IEnviadorNotificaciones;
import servidor.interfaces.ISuscriptorEventos;

public class ManejadorNotificaciones implements ISuscriptorEventos {

    private final IEnviadorNotificaciones enviador;

    public ManejadorNotificaciones(IEnviadorNotificaciones enviador) {
        this.enviador = enviador;
    }

    @Override
    public void alRecibirEvento(EventosDominio evento) {
        if (evento instanceof JugadorUnidoEvent) {
            manejarJugadorUnido((JugadorUnidoEvent) evento);
        } else if (evento instanceof negocio.eventos.PartidaIniciadaEvent) {
            manejarPartidaIniciada((negocio.eventos.PartidaIniciadaEvent) evento);
        }
    }

    private void manejarPartidaIniciada(negocio.eventos.PartidaIniciadaEvent evento) {
        String payload = "PARTIDA_INICIADA|" + evento.getPrimerJugador().getNombre();
        enviador.enviarNotificacionATodos(payload);
    }
    
    private void manejarJugadorUnido(JugadorUnidoEvent evento) {
        String listaSerializada = evento.getListaJugadores().stream()
                .map(j -> j.getIdJugador() + ":" + j.getNombre() + ":" + j.getAvatar() + ":" + j.getColor().name() + ":" + j.isListo())
                .collect(Collectors.joining(";"));

        String payload = "JUGADOR_UNIDO|" + evento.getJugador().getNombre() + "|" + listaSerializada;
        enviador.enviarNotificacionATodos(payload);
    }
}