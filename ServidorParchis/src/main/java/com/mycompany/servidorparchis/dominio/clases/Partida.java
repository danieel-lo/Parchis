/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.clases;

import com.mycompany.servidorparchis.dominio.enums.EstadoFicha;
import com.mycompany.servidorparchis.dominio.enums.EstadoPartida;
import com.mycompany.servidorparchis.dominio.enums.EstadoTurno;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoCambioTurno;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoCaptura;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoEntradaMeta;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoFinPartida;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoJugadorRegistrado;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoJugadorSalio;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoMovimiento;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPartidaConfigurada;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPartidaIniciada;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoPenalizacion;
import com.mycompany.servidorparchis.dominio.eventos.clases.EventoResultadoDado;
import com.mycompany.servidorparchis.dominio.eventos.interfaces.EventoDominio;
import com.mycompany.servidorparchis.dominio.interfaces.IPartida;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Jorge
 */
public class Partida implements IPartida {

    private List<Jugador> listaJugadores;
    private final List<Jugador> ordenTurnos = new ArrayList<>();
    private Jugador jugadorActual;
    private Tablero tablero;
    private Dado dado;
    private EstadoPartida estadoPartida;
    private EstadoTurno estadoTurno;
    private int bonificacionPendiente;
    private Ficha fichaOrigenBonificacion;
    private String mensajeTurno;
    private int numeroDeFichas;
    private boolean configuracionConfirmada = false;
    private final List<EventoDominio> eventosPendientes = new ArrayList<>();
    private final String idPartida = UUID.randomUUID().toString();

    public Partida(Tablero tablero, int numeroDeFichas, Dado dado) {
        //validamos el numero de fichas por jugador 
        if (numeroDeFichas < 3 || numeroDeFichas > 6) {
            throw new IllegalArgumentException("El numero de fichas por jugador debe de estar entre 3 a 6 fichas");
        }
        //inicializamos las listas y las variables de control de la partida
        this.listaJugadores = new ArrayList<>();
        this.jugadorActual = null;
        this.tablero = tablero;
        this.dado = dado;
        this.estadoPartida = EstadoPartida.ESPERANDO_JUGADORES;
        this.estadoTurno = EstadoTurno.ESPERANDO_TIRO;
        this.bonificacionPendiente = 0;
        this.mensajeTurno = "Esperando jugadores.";
        this.numeroDeFichas = numeroDeFichas;
    }

    @Override
    public void confirmarConfiguracion() {
        if (!configuracionConfirmada) {
            configuracionConfirmada = true;
            //registramos el evento de configuracion de partida
            eventosPendientes.add(new EventoPartidaConfigurada(idPartida, numeroDeFichas, tablero.getCasillasSegurasPorAla(), tablero.getValorSalidaConfigurado()));
        }
    }

    @Override
    public void agregarJugador(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo");
        }
        if (jugador.getIdJugador() == null || jugador.getIdJugador().isBlank()) {
            throw new IllegalArgumentException("El jugador debe tener un identificador");
        }
        if (jugador.getAvatar() == null || jugador.getAvatar().isBlank()) {
            throw new IllegalArgumentException("El jugador debe tener un avatar");
        }
        if (estadoPartida != EstadoPartida.ESPERANDO_JUGADORES) {
            throw new IllegalStateException("La partida ya ha iniciado");
        }
        if (!configuracionConfirmada) {
            throw new IllegalStateException("La configuracion no esta confirmada");
        }
        if (listaJugadores.size() >= 4) {
            throw new IllegalStateException("La partida ya tiene cuatro jugadores");
        }
        if (jugador.getColor() == null) {
            throw new IllegalArgumentException("El jugador debe tener un color valido");
        }
        for (Jugador jugadorRegistrado : listaJugadores) {
            if (jugadorRegistrado.getIdJugador().equals(jugador.getIdJugador())) {
                throw new IllegalArgumentException("Ya existe un jugador con ese identificador");
            }
            if (jugadorRegistrado.getColor() == jugador.getColor()) {
                throw new IllegalArgumentException("El color ya esta ocupado");
            }
            if (jugadorRegistrado.getAvatar().equals(jugador.getAvatar())) {
                throw new IllegalArgumentException("El avatar ya esta ocupado");
            }
        }
        //agregamos el jugador a la lista de la partida
        listaJugadores.add(jugador);
        //generamos las fichas correspondientes para este jugador segun lo configurado
        for (int i = 1; i <= numeroDeFichas; i++) {
            jugador.getFichas().add(new Ficha(i, jugador.getColor()));
        }
        eventosPendientes.add(new EventoJugadorRegistrado(jugador.getIdJugador(), jugador.getNombre(), jugador.getAvatar(), jugador.getColor().name()));
    }

    @Override
    public void eliminarJugador(String idJugador) {
        int indiceJugador = -1;
        for (int i = 0; i < listaJugadores.size(); i++) {
            if (listaJugadores.get(i).getIdJugador().equals(idJugador)) {
                indiceJugador = i;
                break;
            }
        }
        if (indiceJugador == -1) {
            return;
        }
        Jugador jugador = listaJugadores.get(indiceJugador);
        for (Ficha ficha : jugador.getFichas()) {
            Casilla casilla = tablero.obtenerCasilla(ficha.getPosicionActual());
            if (casilla != null) {
                casilla.removerFicha(ficha);
            }
            ficha.regresarAlCirculo();
        }
        int indiceTurno = ordenTurnos.indexOf(jugador);
        listaJugadores.remove(indiceJugador);
        ordenTurnos.remove(jugador);
        jugador.reiniciarTurno();
        eventosPendientes.add(new EventoJugadorSalio(idJugador));

        if (listaJugadores.isEmpty()) {
            jugadorActual = null;
            reiniciarBonificacion();
            estadoTurno = EstadoTurno.ESPERANDO_TIRO;
            if (estadoPartida == EstadoPartida.EN_CURSO) {
                estadoPartida = EstadoPartida.FINALIZAR;
            }
            mensajeTurno = "No quedan jugadores en la partida.";
            return;
        }
        if (estadoPartida == EstadoPartida.EN_CURSO && listaJugadores.size() == 1) {
            jugadorActual = listaJugadores.get(0);
            jugadorActual.reiniciarTurno();
            reiniciarBonificacion();
            estadoPartida = EstadoPartida.FINALIZAR;
            estadoTurno = EstadoTurno.VICTORIA;
            mensajeTurno = "Felicidades! " + jugadorActual.getNombre() + " ha ganado la partida.";
            eventosPendientes.add(new EventoFinPartida(jugadorActual.getIdJugador()));

        } else if (estadoPartida == EstadoPartida.EN_CURSO && jugadorActual == jugador) {
            jugadorActual = ordenTurnos.get(indiceTurno % ordenTurnos.size());
            jugadorActual.reiniciarTurno();
            reiniciarBonificacion();
            estadoTurno = EstadoTurno.ESPERANDO_TIRO;
            mensajeTurno = "Turno de " + jugadorActual.getNombre();
            eventosPendientes.add(new EventoCambioTurno(idJugador, jugadorActual.getIdJugador()));
        }
    }

    @Override
    public void iniciarPartida() {
        if (!configuracionConfirmada) {
            throw new IllegalStateException("La configuracion no esta confirmada");
        }
        if (estadoPartida != EstadoPartida.ESPERANDO_JUGADORES) {
            throw new IllegalStateException("La partida ya ha iniciado");
        }
        if (listaJugadores.size() < 2 || listaJugadores.size() > 4) {
            throw new IllegalStateException("Debe haber entre dos y cuatro jugadores para iniciar la partida");
        }
        ordenTurnos.addAll(listaJugadores);
        Collections.shuffle(ordenTurnos);
        jugadorActual = ordenTurnos.get(0);
        estadoPartida = EstadoPartida.EN_CURSO;
        estadoTurno = EstadoTurno.ESPERANDO_TIRO;
        mensajeTurno = "Turno inicial de: " + jugadorActual.getNombre();
        eventosPendientes.add(new EventoPartidaIniciada(idPartida, jugadorActual.getIdJugador()));
    }

    @Override
    public List<Jugador> getListaJugadores() {
        return new ArrayList<>(listaJugadores);
    }

    @Override
    public int getNumeroDeFichas() {
        return numeroDeFichas;
    }

    @Override
    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    @Override
    public EstadoTurno getEstadoTurno() {
        return estadoTurno;
    }

    @Override
    public Tablero getTablero() {
        return tablero;
    }

    @Override
    public Dado getDado() {
        return dado;
    }

    @Override
    public String getMensajeTurno() {
        return mensajeTurno;
    }

    @Override
    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    @Override
    public int getBonificacionPendiente() {
        return bonificacionPendiente;
    }

    @Override
    public String getIdPartida() {
        return idPartida;
    }

    @Override
    public int lanzarDado(String idJugador) {
        if (!validarTurnoActivo(idJugador) || estadoTurno != EstadoTurno.ESPERANDO_TIRO) {
            return 0;
        }

        //lanzamos el dado y obtenemos el resultado
        int resultado = dado.lanzarDado();
        if (jugadorActual != null) {
            //registramos el tiro en la entidad del jugador
            jugadorActual.registrarTiro(resultado);
            //registramos el evento a la lista de evntos pendientes 
            eventosPendientes.add(new EventoResultadoDado(idJugador, resultado));

            //comprobamos la regla de sacar tres 6 consecutivos
            if (jugadorActual.tienenTresSeises()) {
                //obtenemos la ultima ficha movida para penalizarla
                Ficha ultima = jugadorActual.getUltimaFichaMovida();
                //provisional: no penalizamos fichas en base ni en meta
                if (ultima != null && !ultima.estaEnBase() && ultima.getEstado() != EstadoFicha.EN_META) {
                    penalizarFicha(ultima);
                }
                estadoTurno = EstadoTurno.TURNO_PENALIZADO;
                String nombreAnterior = jugadorActual.getNombre();
                //pasamos el turno al siguiente jugador
                finalizarTurno();
                mensajeTurno = nombreAnterior + " saco tres 6 seguidos! Turno de " + jugadorActual.getNombre();
                return resultado;
            }

            //evaluamos si el jugador tiene fichas que pueda mover con este resultado
            List<Ficha> movibles = evaluarMovimiento(resultado);
            //si no tiene fichas movibles
            if (movibles.isEmpty()) {
                //si no saco un 6 pierde el turno y pasa al siguiente
                if (resultado != 6) {
                    String nombreAnterior = jugadorActual.getNombre();
                    finalizarTurno();
                    mensajeTurno = nombreAnterior + " saco un " + resultado + " (sin movimientos). Turno de " + jugadorActual.getNombre();
                } else {
                    //si saco un 6 pero no tiene movimientos vuelve a tirar
                    mensajeTurno = jugadorActual.getNombre() + " saco un 6 pero no tiene movimientos. Vuelve a tirar!";
                    estadoTurno = EstadoTurno.ESPERANDO_TIRO;
                }
            } else {
                //si tiene fichas movibles cambiamos el estado para esperar que seleccione una
                estadoTurno = EstadoTurno.ESPERANDO_SELECCION_FICHA;
                mensajeTurno = jugadorActual.getNombre() + " saco un " + resultado + ". Selecciona la ficha que deseas mover.";
            }
        }
        return resultado;
    }

    public List<Ficha> evaluarMovimiento(int resultadoDado) {
        //creamos la lista donde guardaremos las fichas que se pueden mover
        List<Ficha> movibles = new ArrayList<>();
        if (jugadorActual == null) {
            return movibles;
        }
        //determinamos si vamos a mover por bonus pendiente o por el tiro del dado
        int pasos = (bonificacionPendiente > 0) ? bonificacionPendiente : resultadoDado;
        //recorremos todas las fichas del jugador actual
        for (Ficha ficha : jugadorActual.getFichas()) {
            //si la ficha ya llego a la meta la ignoramos
            if (ficha.getEstado() == EstadoFicha.EN_META) {
                continue;
            }
            if (bonificacionPendiente == 20 && ficha != fichaOrigenBonificacion) {
                continue;
            }
            if (bonificacionPendiente == 10
                    && (ficha == fichaOrigenBonificacion || ficha.getEstado() != EstadoFicha.EN_JUEGO)) {
                continue;
            }
            int posOrigen = ficha.getPosicionActual();
            //verificamos las barreras tambien al salir de la base
            if (!tablero.hayBarreraEnTrayecto(posOrigen, pasos, ficha.getColor())) {
                //calculamos la casilla de destino
                Casilla destino = tablero.calcularCasillaDestino(posOrigen, pasos, ficha.getColor());
                //si hay una casilla de destino valida agregamos la ficha a la lista
                if (destino != null) {
                    movibles.add(ficha);
                }
            }
        }
        if (bonificacionPendiente == 0) {
            List<Ficha> fichasDeBarrera = new ArrayList<>();
            for (Ficha ficha : movibles) {
                if (tablero.esBarreraPropia(ficha.getPosicionActual(), ficha.getColor())) {
                    Casilla destino = tablero.calcularCasillaDestino(ficha.getPosicionActual(), pasos, ficha.getColor());
                    if (destino.getNumero() != ficha.getPosicionActual()) {
                        fichasDeBarrera.add(ficha);
                    }
                }
            }
            if (!fichasDeBarrera.isEmpty()) {
                return fichasDeBarrera;
            }
        }
        //regresamos la lista con las fichas movibles
        return movibles;
    }

    @Override
    public boolean procesarMovimiento(String idJugador, int idFicha) {
        //validamos que sea el turno del jugador, que la partida este en curso y que el jugador este seleccionando una ficha 
        if (!validarTurnoActivo(idJugador) || (estadoTurno != EstadoTurno.ESPERANDO_SELECCION_FICHA && estadoTurno != EstadoTurno.BONUS_DISPONIBLE)) {
            return false;
        }
        Ficha ficha = jugadorActual.getFichas().stream().filter(f -> f.getIdFicha() == idFicha).findFirst().orElse(null);
        if (ficha == null) {
            return false;
        }
        if (!evaluarMovimiento(dado.getValocActual()).contains(ficha)) {
            return false;
        }
        //obtenemos los pasos a avanzar usando el bonus o el valor del dado
        int pasos = (bonificacionPendiente > 0) ? bonificacionPendiente : dado.getValocActual();
        int posOrigen = ficha.getPosicionActual();
        //calculamos a que casilla debe llegar la ficha
        Casilla destino = tablero.calcularCasillaDestino(posOrigen, pasos, ficha.getColor());
        //si no hay casilla valida cancelamos el movimiento
        if (destino == null) {
            mensajeTurno = "Movimiento invalido o bloqueado por barrera.";
            return false;
        }
        //reiniciamos la bonificacion pendiente porque ya se consumio
        reiniciarBonificacion();
        //removemos la ficha de su casilla de origen si no estaba en la base
        if (posOrigen != -1) {
            Casilla origen = tablero.obtenerCasilla(posOrigen);
            if (origen != null) {
                origen.removerFicha(ficha);
            }
        }
        Ficha rival = null;
        //comprobamos si la casilla de destino es la meta
        if (destino.isEsMeta()) {
            ficha.llegarAMeta(destino.getNumero());
        } else {
            //comprobamos si existe una ficha rival
            if (destino.estaOcupadaPorRival(ficha.getColor())) {
                boolean puedeCapturar = !destino.isEsSeguro();

                //validamos si puede capturar en una casilla segura
                if (destino.isEsSeguro()) {
                    for (Ficha fichaPresente : destino.getFichasPresentes()) {
                        if (fichaPresente.getColor() == ficha.getColor()) {
                            puedeCapturar = true;
                            break;
                        }
                    }
                }

                if (puedeCapturar) {
                    rival = destino.obtenerFichaRival(ficha.getColor());
                }
            }
            ficha.moverA(destino.getNumero());
            destino.agregarFicha(ficha);
        }
        //registramos primero el evento de movimiento
        eventosPendientes.add(new EventoMovimiento(idJugador, idFicha, posOrigen, destino.getNumero()));
        //procesamos las consecuencias del movimiento
        if (destino.isEsMeta()) {
            procesarEntradaMeta(ficha, 0);
        } else if (rival != null) {
            procesarCaptura(ficha, rival);
        } else {
            mensajeTurno = "Ficha #" + ficha.getIdFicha() + " movida a casilla " + destino.getNumero();
        }
        //guardamos el registro de la jugada realizada
        Casilla origenCasilla = (posOrigen != -1) ? tablero.obtenerCasilla(posOrigen) : null;
        jugadorActual.registrarJugada(new Jugada(pasos, ficha, origenCasilla, destino));
        //comprobamos si con este movimiento el jugador gano la partida
        if (verificarFinPartida()) {
            reiniciarBonificacion();
            jugadorActual.reiniciarTurno();
            estadoPartida = EstadoPartida.FINALIZAR;
            estadoTurno = EstadoTurno.VICTORIA;
            mensajeTurno = "Felicidades! " + jugadorActual.getNombre() + " ha ganado la partida.";
            eventosPendientes.add(new EventoFinPartida(jugadorActual.getIdJugador()));
        } else {
            //provisional: descartamos una bonificacion que no pueda utilizarse
            if (bonificacionPendiente > 0 && evaluarMovimiento(dado.getValocActual()).isEmpty()) {
                reiniciarBonificacion();
                mensajeTurno += " Bonificacion sin movimientos validos.";
            }
            if (bonificacionPendiente > 0) {
                //si le quedo un bonus pendiente cambiamos el estado para que vuelva a mover
                estadoTurno = EstadoTurno.BONUS_DISPONIBLE;
            } else if (dado.getValocActual() == 6) {
                //si saco un 6 conserva el turno para volver a tirar
                estadoTurno = EstadoTurno.ESPERANDO_TIRO;
                mensajeTurno += " Sacaste un 6! Vuelves a tirar.";
            } else {
                //si no hubo bonus ni 6 finalizamos el turno
                finalizarTurno();
            }
        }
        return true;
    }

    private void penalizarFicha(Ficha ficha) {
        //validamos que la ficha no sea nula y no este en base ni en meta
        if (ficha != null && !ficha.estaEnBase() && ficha.getEstado() != EstadoFicha.EN_META) {
            //obtenemos su casilla actual y la removemos de ahi
            Casilla c = tablero.obtenerCasilla(ficha.getPosicionActual());
            if (c != null) {
                c.removerFicha(ficha);
            }
            //regresamos la ficha a la base
            ficha.regresarAlCirculo();
            eventosPendientes.add(new EventoPenalizacion(jugadorActual.getIdJugador(), ficha.getIdFicha()));
        }
    }

    private void procesarCaptura(Ficha atacante, Ficha rival) {
        if (rival != null) {
            //buscamos al jugador propietario de la ficha rival
            Jugador jugadorCapturado = listaJugadores.stream().filter(j -> j.getFichas().stream().anyMatch(f -> f == rival)).findFirst().orElseThrow();
            //removemos la ficha rival de la casilla donde fue capturada
            Casilla c = tablero.obtenerCasilla(rival.getPosicionActual());
            if (c != null) {
                c.removerFicha(rival);
            }
            //enviamos la ficha rival de vuelta a su base
            rival.regresarAlCirculo();
            //otorgamos la bonificacion de 20 casillas
            otorgarBonificacion(20, atacante);
            mensajeTurno = "Capturaste una ficha rival! Obtienes +20 casillas de bonus.";
            //registramos el evento de captura
            eventosPendientes.add(new EventoCaptura(jugadorActual.getIdJugador(), atacante.getIdFicha(), jugadorCapturado.getIdJugador(), rival.getIdFicha()));
        }
    }

    private void procesarEntradaMeta(Ficha ficha, int pasosSobrantes) {
        //al meter una ficha a la meta se otorgan 10 casillas de bonificacion
        otorgarBonificacion(10, ficha);
        mensajeTurno = "Ficha #" + ficha.getIdFicha() + " ha llegado a la META! Obtienes +10 casillas de bonus.";
        eventosPendientes.add(new EventoEntradaMeta(jugadorActual.getIdJugador(), ficha.getIdFicha()));
    }

    private void otorgarBonificacion(int casillas, Ficha ficha) {
        //guardamos la cantidad de casillas pendientes por avanzar de bonus
        this.bonificacionPendiente = casillas;
        this.fichaOrigenBonificacion = ficha;
    }

    private void reiniciarBonificacion() {
        bonificacionPendiente = 0;
        fichaOrigenBonificacion = null;
    }

    private boolean verificarFinPartida() {
        if (jugadorActual == null) {
            return false;
        }
        //comprobamos si todas las fichas del jugador actual estan en la meta
        return jugadorActual.getFichas().stream()
                .allMatch(f -> f.getEstado() == EstadoFicha.EN_META);
    }

    private void finalizarTurno() {
        if (listaJugadores.isEmpty()) {
            return;
        }
        //guardamos el ID del jugador que termina su turno
        String idJugadorAnterior = jugadorActual.getIdJugador();
        //reiniciamos los controles del jugador que termina
        jugadorActual.reiniciarTurno();
        reiniciarBonificacion();
        //obtenemos el indice del siguiente jugador de forma ciclica
        int idx = ordenTurnos.indexOf(jugadorActual);
        jugadorActual = ordenTurnos.get((idx + 1) % ordenTurnos.size());
        //restablecemos el estado del turno para esperar el siguiente tiro
        estadoTurno = EstadoTurno.ESPERANDO_TIRO;
        mensajeTurno = "Turno de " + jugadorActual.getNombre();
        //registramos el evento de cambio de turno
        eventosPendientes.add(new EventoCambioTurno(idJugadorAnterior, jugadorActual.getIdJugador()));
    }

    private boolean validarTurnoActivo(String idJugador) {
        return idJugador != null && jugadorActual != null && estadoPartida == EstadoPartida.EN_CURSO && idJugador.equals(jugadorActual.getIdJugador());
    }

    @Override
    public List<EventoDominio> obtenerEventosPendientes() {
        List<EventoDominio> eventos = new ArrayList<>(eventosPendientes);
        eventosPendientes.clear();
        return eventos;
    }

}
