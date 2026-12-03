/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.infraestructura.clases;

import com.mycompany.servidorparchis.aplicacion.interfaces.IEnviadorNotificaciones;
import com.mycompany.servidorparchis.aplicacion.interfaces.IProcesadorSolicitudes;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Usuario
 */
public class SocketServidor implements IEnviadorNotificaciones {

    private final int puerto;
    private ServerSocket servidor;
    private final Map<String, Socket> clientes = new ConcurrentHashMap<>();
    private volatile boolean cerrando = false;

    public SocketServidor(int puerto) {
        this.puerto = puerto;
    }

    public void iniciar(IProcesadorSolicitudes procesadorSolicitudes) throws IOException {
        synchronized (this) {
            if (cerrando) {
                return;
            }
            servidor = new ServerSocket(puerto);
        }
        System.out.println("Servidor iniciado en el puerto " + puerto);
        while (!cerrando) {
            try {
                Socket cliente = servidor.accept();
                synchronized (this) {
                    if (cerrando) {
                        cliente.close();
                        break;
                    }
                    String idCliente = UUID.randomUUID().toString();
                    clientes.put(idCliente, cliente);
                    System.out.println("Cliente conectado: " + idCliente);
                    Thread hilo = new Thread(() -> atenderCliente(idCliente, cliente, procesadorSolicitudes));
                    hilo.start();
                }
            } catch (IOException e) {
                if (!cerrando) {
                    throw e;
                }
            }
        }
    }

    private void atenderCliente(String idCliente, Socket cliente, IProcesadorSolicitudes procesadorSolicitudes) {
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8))) {
            String mensaje;
            while ((mensaje = lector.readLine()) != null) {
                procesadorSolicitudes.procesarSolicitud(idCliente, mensaje);
            }
        } catch (IOException e) {
            System.out.println("Error de comunicacion: " + e.getMessage());
        } finally {
            clientes.remove(idCliente);
            try {
                cliente.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar el socket");
            }
            System.out.println("Cliente desconectado: " + idCliente);
            procesadorSolicitudes.procesarDesconexion(idCliente);
        }
    }

    @Override
    public void enviarNotificacion(String mensaje) {
        for (String idCliente : clientes.keySet()) {
            enviarNotificacion(idCliente, mensaje);
        }
    }

    public synchronized void cerrar() {
        if (cerrando) {
            return;
        }
        cerrando = true;
        try {
            if (servidor != null && !servidor.isClosed()) {
                servidor.close();
            }
        } catch (IOException e) {
            System.out.println("Error al cerrar el servidor");
        }
        for (Socket cliente : clientes.values()) {
            try {
                cliente.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar el socket del cliente");
            }
        }
        clientes.clear();
        System.out.println("Servidor cerrado correctamente");
    }

    @Override
    public void enviarNotificacion(String idCliente, String mensaje) {
        Socket cliente = clientes.get(idCliente);
        if (cliente == null) {
            return;
        }
        synchronized (cliente) {
            try {
                BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8));
                escritor.write(mensaje);
                escritor.newLine();
                escritor.flush();
            } catch (IOException e) {
                System.out.println("Error al enviar notificacion: " + e.getMessage());
                clientes.remove(idCliente);
                try {
                    cliente.close();
                } catch (IOException ex) {
                    System.out.println("Error al cerrar el socket");
                }
            }
        }
    }

}
