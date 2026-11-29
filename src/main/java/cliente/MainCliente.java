package cliente;

import cliente.aplicacion.AplicacionCliente;
import cliente.control.ControlUnirsePartida;
import cliente.modelo.ModeloCliente;
import cliente.red.SocketCliente;
import cliente.vista.PantallaUnirsePartida;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainCliente {

    public static void main(String[] args) {
        try {
            SocketCliente socketCliente = new SocketCliente("localhost", 5000);
            AplicacionCliente appCliente = new AplicacionCliente(socketCliente);
            socketCliente.setAplicacionCliente(appCliente);
            socketCliente.conectar();

            ModeloCliente modelo = new ModeloCliente();
            ControlUnirsePartida control = new ControlUnirsePartida(appCliente, modelo);
            appCliente.setControl(control);

            SwingUtilities.invokeLater(() -> {
                PantallaUnirsePartida vista = new PantallaUnirsePartida(control);
                vista.setVisible(true);
            });

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar al servidor en localhost:5000.\nInicia primero MainServidor.",
                    "Error de Conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
}