package cliente.vista;

import cliente.control.ControlUnirsePartida;
import cliente.interfaces.IObservadorVista;
import cliente.modelo.ModeloCliente;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import negocio.clases.Jugador;

public class PantallaSalaEspera extends JFrame implements IObservadorVista {

    private final ControlUnirsePartida control;
    private final ModeloCliente modelo;
    private JLabel lblContador;
    private JLabel lblEsperando;
    private JPanel panelTarjetas;
    private JButton btnListo;
    private boolean alertaMostrada = false;

    private static final Color FONDO_VENTANA = Color.WHITE;
    private static final Color PANEL_GRIS = new Color(217, 217, 217);
    private static final Color TARJETA_GRIS = new Color(204, 204, 204);
    private static final Color BOTON_AZUL_OSCURO = new Color(34, 49, 66);
    private static final Color TEXTO_OSCURO = new Color(25, 25, 25);

    private static final Color[] COLORES_SLOTS = {
        new Color(0, 114, 255),
        new Color(102, 255, 0),
        new Color(255, 0, 0),
        new Color(255, 184, 0)
    };

    public PantallaSalaEspera(ControlUnirsePartida control) {
        this.control = control;
        this.modelo = control.getModelo();
        this.modelo.agregarObservador(this);

        inicializarComponentes();
        actualizarListaParticipantes();
    }

    private void inicializarComponentes() {
        setTitle("PARCHIS - Sala de espera");
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(FONDO_VENTANA);
        root.setBorder(BorderFactory.createEmptyBorder(18, 55, 22, 55));

        JPanel panelHeader = new JPanel();
        panelHeader.setLayout(new BoxLayout(panelHeader, BoxLayout.Y_AXIS));
        panelHeader.setBackground(FONDO_VENTANA);

        JLabel lblTitulo = new JLabel("PARCHIS");
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 36));
        lblTitulo.setForeground(TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Sala de espera");
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 20));
        lblSubtitulo.setForeground(TEXTO_OSCURO);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelHeader.add(lblTitulo);
        panelHeader.add(lblSubtitulo);
        root.add(panelHeader, BorderLayout.NORTH);

        JPanel panelGris = new JPanel(new BorderLayout(0, 14));
        panelGris.setBackground(PANEL_GRIS);
        panelGris.setBorder(BorderFactory.createEmptyBorder(18, 55, 22, 55));

        JPanel panelEstadoSala = new JPanel();
        panelEstadoSala.setLayout(new BoxLayout(panelEstadoSala, BoxLayout.Y_AXIS));
        panelEstadoSala.setOpaque(false);

        lblEsperando = new JLabel("Esperando a otros jugadores");
        lblEsperando.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblEsperando.setForeground(TEXTO_OSCURO);
        lblEsperando.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblContador = new JLabel("(0/4)");
        lblContador.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblContador.setForeground(TEXTO_OSCURO);
        lblContador.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelEstadoSala.add(lblEsperando);
        panelEstadoSala.add(Box.createVerticalStrut(6));
        panelEstadoSala.add(lblContador);
        panelGris.add(panelEstadoSala, BorderLayout.NORTH);

        panelTarjetas = new JPanel(new GridLayout(1, 4, 22, 0));
        panelTarjetas.setOpaque(false);
        panelGris.add(panelTarjetas, BorderLayout.CENTER);

        root.add(panelGris, BorderLayout.CENTER);

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        panelFooter.setBackground(FONDO_VENTANA);

        btnListo = new JButton("Listo");
        btnListo.setPreferredSize(new Dimension(210, 34));
        btnListo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnListo.setBackground(BOTON_AZUL_OSCURO);
        btnListo.setForeground(Color.WHITE);
        btnListo.setFocusPainted(false);
        btnListo.setBorderPainted(false);
        btnListo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnListo.addActionListener(e -> {
            btnListo.setEnabled(false);
            btnListo.setText("Esperando al resto...");
            control.marcarListo();
        });

        panelFooter.add(btnListo);
        root.add(panelFooter, BorderLayout.SOUTH);

        add(root);
    }

    public void actualizarListaParticipantes() {
        panelTarjetas.removeAll();
        List<Jugador> jugadores = modelo.getListaJugadores();
        long listosCount = jugadores.stream().filter(Jugador::isListo).count();

        lblContador.setText("(" + jugadores.size() + "/4)  •  Listos: " + listosCount + "/" + jugadores.size());

        for (int i = 0; i < 4; i++) {
            Color colorCirculo = COLORES_SLOTS[i];
            if (i < jugadores.size()) {
                Jugador j = jugadores.get(i);
                String estado = j.isListo() ? "Listo" : "En Espera";
                panelTarjetas.add(crearTarjetaOcupada(j, obtenerColorAwt(j.getColor(), colorCirculo), estado));
            } else {
                panelTarjetas.add(crearTarjetaVacia(colorCirculo));
            }
        }

        if (modelo.isPartidaActiva()) {
            lblEsperando.setText("¡Todos listos! Iniciando partida...");
            btnListo.setEnabled(false);
            btnListo.setText("Partida iniciada");

            if (!alertaMostrada) {
                alertaMostrada = true;
                JOptionPane.showMessageDialog(this,
                        "¡Todos los jugadores están listos!\nLa partida ha comenzado. Turno inicial: " + modelo.getPrimerJugadorTurno(),
                        "Partida Iniciada", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    private JPanel crearTarjetaOcupada(Jugador jugador, Color colorCirculo, String textoEstado) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(TARJETA_GRIS);
        card.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        JPanel avatarBox = new JPanel(new GridBagLayout());
        avatarBox.setBackground(new Color(45, 55, 72));
        avatarBox.setPreferredSize(new Dimension(64, 64));
        avatarBox.setMaximumSize(new Dimension(64, 64));
        avatarBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        String inicial = jugador.getNombre().isEmpty() ? "?" : jugador.getNombre().substring(0, 1).toUpperCase();
        JLabel lblInicial = new JLabel(inicial);
        lblInicial.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblInicial.setForeground(Color.WHITE);
        avatarBox.add(lblInicial);

        JLabel lblNombre = new JLabel(jugador.getNombre(), SwingConstants.CENTER);
        lblNombre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblNombre.setForeground(TEXTO_OSCURO);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        CirculoColorPanel circulo = new CirculoColorPanel(colorCirculo);
        circulo.setPreferredSize(new Dimension(28, 28));
        circulo.setMaximumSize(new Dimension(28, 28));
        circulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEstado = new JLabel(textoEstado, SwingConstants.CENTER);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblEstado.setForeground("Listo".equals(textoEstado) ? new Color(25, 125, 45) : TEXTO_OSCURO);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(avatarBox);
        card.add(Box.createVerticalStrut(12));
        card.add(lblNombre);
        card.add(Box.createVerticalStrut(8));
        card.add(circulo);
        card.add(Box.createVerticalStrut(8));
        card.add(lblEstado);

        return card;
    }

    private JPanel crearTarjetaVacia(Color colorCirculo) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(TARJETA_GRIS);
        card.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        SiluetaVaciaPanel silueta = new SiluetaVaciaPanel();
        silueta.setPreferredSize(new Dimension(64, 64));
        silueta.setMaximumSize(new Dimension(64, 64));
        silueta.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEsperandoSlot = new JLabel("Esperando...", SwingConstants.CENTER);
        lblEsperandoSlot.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblEsperandoSlot.setForeground(TEXTO_OSCURO);
        lblEsperandoSlot.setAlignmentX(Component.CENTER_ALIGNMENT);

        CirculoColorPanel circulo = new CirculoColorPanel(colorCirculo);
        circulo.setPreferredSize(new Dimension(28, 28));
        circulo.setMaximumSize(new Dimension(28, 28));
        circulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(silueta);
        card.add(Box.createVerticalStrut(12));
        card.add(lblEsperandoSlot);
        card.add(Box.createVerticalStrut(8));
        card.add(circulo);

        return card;
    }

    private Color obtenerColorAwt(negocio.Enum.Color c, Color fallback) {
        if (c == null) return fallback;
        switch (c) {
            case AZUL: return COLORES_SLOTS[0];
            case VERDE: return COLORES_SLOTS[1];
            case ROJO: return COLORES_SLOTS[2];
            case AMARILLO: return COLORES_SLOTS[3];
            default: return fallback;
        }
    }

    @Override
    public void actualizar() {
        SwingUtilities.invokeLater(this::actualizarListaParticipantes);
    }

    private static class CirculoColorPanel extends JPanel {
        private final Color color;

        public CirculoColorPanel(Color color) {
            this.color = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            int d = Math.min(getWidth(), getHeight()) - 2;
            g2.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
            g2.dispose();
        }
    }

    private static class SiluetaVaciaPanel extends JPanel {
        public SiluetaVaciaPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(150, 150, 150));
            float[] dash = {3f, 3f};
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0f));
            g2.drawRect(4, 4, getWidth() - 9, getHeight() - 9);

            g2.setColor(new Color(145, 145, 145));
            int cx = getWidth() / 2;
            g2.fillOval(cx - 8, 16, 16, 16);
            g2.fillArc(cx - 14, 34, 28, 22, 0, 180);

            g2.dispose();
        }
    }
}