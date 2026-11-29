package cliente.vista;

import cliente.control.ControlUnirsePartida;
import cliente.interfaces.IObservadorVista;
import cliente.modelo.ModeloCliente;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import negocio.clases.Jugador;

public class PantallaUnirsePartida extends JFrame implements IObservadorVista {

    private final ControlUnirsePartida control;
    private final ModeloCliente modelo;

    private JTextField txtNombre;
    private JButton btnVolver;
    private JButton btnUnirse;
    private final Map<negocio.Enum.Color, JToggleButton> botonesColor;
    private ButtonGroup grupoColores;

    private static final Color FONDO_VENTANA = Color.WHITE;
    private static final Color PANEL_GRIS = new Color(217, 217, 217);
    private static final Color BOTON_AZUL_OSCURO = new Color(34, 49, 66);
    private static final Color TEXTO_OSCURO = new Color(25, 25, 25);

    public PantallaUnirsePartida(ControlUnirsePartida control) {
        this.control = control;
        this.modelo = control.getModelo();
        this.botonesColor = new EnumMap<>(negocio.Enum.Color.class);
        this.modelo.agregarObservador(this);

        inicializarComponentes();
        actualizarEstadoColores();
    }

    private void inicializarComponentes() {
        setTitle("PARCHIS - Unirse a Partida");
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 15));
        root.setBackground(FONDO_VENTANA);
        root.setBorder(BorderFactory.createEmptyBorder(20, 45, 25, 45));

        // Título superior "PARCHIS"
        JLabel lblTitulo = new JLabel("PARCHIS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 36));
        lblTitulo.setForeground(TEXTO_OSCURO);
        root.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(PANEL_GRIS);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 10, 10, 10);

        // Ícono de perfil
        gbc.gridy = 0;
        IconoPerfilPanel iconoPerfil = new IconoPerfilPanel();
        iconoPerfil.setPreferredSize(new Dimension(105, 105));
        panelCentral.add(iconoPerfil, gbc);

        // Campo de nombre
        gbc.gridy = 1;
        txtNombre = new JTextField("Invitado");
        txtNombre.setPreferredSize(new Dimension(240, 32));
        txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtNombre.setForeground(Color.GRAY);
        txtNombre.setBackground(Color.WHITE);
        txtNombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        txtNombre.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("Invitado".equals(txtNombre.getText())) {
                    txtNombre.setText("");
                    txtNombre.setForeground(TEXTO_OSCURO);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtNombre.getText().trim().isEmpty()) {
                    txtNombre.setForeground(Color.GRAY);
                    txtNombre.setText("Invitado");
                }
            }
        });
        panelCentral.add(txtNombre, gbc);

        // Selector visual de color
        gbc.gridy = 2;
        JLabel lblColor = new JLabel("Selecciona tu color:");
        lblColor.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblColor.setForeground(TEXTO_OSCURO);
        panelCentral.add(lblColor, gbc);

        gbc.gridy = 3;
        JPanel panelColores = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelColores.setOpaque(false);
        grupoColores = new ButtonGroup();

        negocio.Enum.Color[] ordenColores = {
            negocio.Enum.Color.AZUL,
            negocio.Enum.Color.VERDE,
            negocio.Enum.Color.ROJO,
            negocio.Enum.Color.AMARILLO
        };

        for (negocio.Enum.Color c : ordenColores) {
            JToggleButton btnColor = crearBotonColor(c);
            botonesColor.put(c, btnColor);
            grupoColores.add(btnColor);
            panelColores.add(btnColor);
        }
        panelCentral.add(panelColores, gbc);

        root.add(panelCentral, BorderLayout.CENTER);

        // Botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 5));
        panelBotones.setBackground(FONDO_VENTANA);

        btnVolver = crearBotonOscuro("Volver");
        btnVolver.addActionListener(e -> System.exit(0));

        btnUnirse = crearBotonOscuro("Unirse a la sala");
        btnUnirse.addActionListener(e -> solicitarUnirse());

        panelBotones.add(btnVolver);
        panelBotones.add(btnUnirse);
        root.add(panelBotones, BorderLayout.SOUTH);

        add(root);
    }

    private JToggleButton crearBotonColor(negocio.Enum.Color colorEnum) {
        JToggleButton btn = new JToggleButton(colorEnum.name());
        btn.setPreferredSize(new Dimension(105, 32));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(obtenerColorAwt(colorEnum));
        btn.setForeground(colorEnum == negocio.Enum.Color.AMARILLO ? TEXTO_OSCURO : Color.WHITE);
        btn.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1));

        btn.addActionListener(e -> actualizarBordesSeleccion());
        return btn;
    }

    private void actualizarBordesSeleccion() {
        for (Map.Entry<negocio.Enum.Color, JToggleButton> entry : botonesColor.entrySet()) {
            JToggleButton btn = entry.getValue();
            if (!btn.isEnabled()) {
                btn.setBorder(BorderFactory.createLineBorder(new Color(170, 170, 170), 1));
            } else if (btn.isSelected()) {
                btn.setBorder(BorderFactory.createLineBorder(BOTON_AZUL_OSCURO, 3));
            } else {
                btn.setBorder(BorderFactory.createLineBorder(new Color(140, 140, 140), 1));
            }
        }
    }

    /**
     * Bloquea en tiempo real los colores que ya fueron elegidos por otros jugadores.
     */
    private void actualizarEstadoColores() {
        List<Jugador> actuales = modelo.getListaJugadores();

        for (Map.Entry<negocio.Enum.Color, JToggleButton> entry : botonesColor.entrySet()) {
            negocio.Enum.Color colorEnum = entry.getKey();
            JToggleButton btn = entry.getValue();

            boolean ocupado = actuales.stream().anyMatch(j -> j.getColor() == colorEnum);

            if (ocupado) {
                if (btn.isSelected()) {
                    grupoColores.clearSelection();
                }
                btn.setEnabled(false);
                btn.setText("OCUPADO");
                btn.setBackground(new Color(185, 185, 185));
                btn.setForeground(new Color(110, 110, 110));
            } else {
                btn.setEnabled(true);
                btn.setText(colorEnum.name());
                btn.setBackground(obtenerColorAwt(colorEnum));
                btn.setForeground(colorEnum == negocio.Enum.Color.AMARILLO ? TEXTO_OSCURO : Color.WHITE);
            }
        }

        // Si no hay ninguno seleccionado, selecciona automáticamente el primero disponible
        boolean algunoSeleccionado = botonesColor.values().stream()
                .anyMatch(b -> b.isEnabled() && b.isSelected());

        if (!algunoSeleccionado) {
            for (JToggleButton btn : botonesColor.values()) {
                if (btn.isEnabled()) {
                    btn.setSelected(true);
                    break;
                }
            }
        }

        actualizarBordesSeleccion();
    }

    private negocio.Enum.Color obtenerColorSeleccionado() {
        for (Map.Entry<negocio.Enum.Color, JToggleButton> entry : botonesColor.entrySet()) {
            if (entry.getValue().isEnabled() && entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return null;
    }

    private Color obtenerColorAwt(negocio.Enum.Color c) {
        switch (c) {
            case AZUL: return new Color(0, 114, 255);
            case VERDE: return new Color(46, 175, 50);
            case ROJO: return new Color(225, 45, 45);
            case AMARILLO: return new Color(255, 195, 0);
            default: return Color.GRAY;
        }
    }

    private JButton crearBotonOscuro(String texto) {
        JButton btn = new JButton(texto);
        btn.setPreferredSize(new Dimension(170, 34));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBackground(BOTON_AZUL_OSCURO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void solicitarUnirse() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty() || "Invitado".equals(nombre)) {
            mostrarMensajeError("Por favor escribe tu nombre antes de unirte a la sala.");
            return;
        }

        negocio.Enum.Color colorElegido = obtenerColorSeleccionado();
        if (colorElegido == null) {
            mostrarMensajeError("No quedan colores disponibles o debes seleccionar uno.");
            return;
        }

        String avatarPorDefecto = "Avatar_" + (modelo.getListaJugadores().size() + 1);

        btnUnirse.setEnabled(false);
        control.solicitarUnirse(nombre, avatarPorDefecto, colorElegido);
    }

    public void mostrarMensajeError(String mensaje) {
        btnUnirse.setEnabled(true);
        actualizarEstadoColores();
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public void abrirSalaEspera(ModeloCliente modelo) {
        modelo.removerObservador(this);
        PantallaSalaEspera salaEspera = new PantallaSalaEspera(control);
        salaEspera.setVisible(true);
        this.dispose();
    }

    @Override
    public void actualizar() {
        SwingUtilities.invokeLater(() -> {
            // Cada vez que entra alguien al servidor, actualiza los botones de colores bloqueados
            actualizarEstadoColores();

            if (modelo.getUltimoMensajeError() != null) {
                mostrarMensajeError(modelo.getUltimoMensajeError());
            } else if (modelo.isUnionExitosa()) {
                abrirSalaEspera(modelo);
            }
        });
    }

    private static class IconoPerfilPanel extends JPanel {
        public IconoPerfilPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(35, 35, 35));
            g2.setStroke(new BasicStroke(4.5f));

            int size = Math.min(getWidth(), getHeight()) - 10;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.drawOval(x, y, size, size);
            int headSize = size / 3;
            g2.drawOval(x + (size - headSize) / 2, y + size / 5, headSize, headSize);
            int arcW = (int) (size * 0.64);
            int arcH = (int) (size * 0.45);
            g2.drawArc(x + (size - arcW) / 2, y + (int) (size * 0.58), arcW, arcH, 20, 140);

            g2.dispose();
        }
    }
    
    
}