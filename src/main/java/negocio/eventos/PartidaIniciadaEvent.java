package negocio.eventos;

import java.util.ArrayList;
import java.util.List;
import negocio.clases.Jugador;

public class PartidaIniciadaEvent extends EventosDominio {

    private final Jugador primerJugador;
    private final List<Jugador> listaJugadores;

    public PartidaIniciadaEvent(Jugador primerJugador, List<Jugador> listaJugadores) {
        super();
        this.primerJugador = primerJugador;
        this.listaJugadores = new ArrayList<>(listaJugadores);
    }

    public Jugador getPrimerJugador() {
        return primerJugador;
    }

    public List<Jugador> getListaJugadores() {
        return listaJugadores;
    }
}