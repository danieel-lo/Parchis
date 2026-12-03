/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis;

import com.google.gson.Gson;
import com.mycompany.servidorparchis.aplicacion.clases.AplicacionPartida;
import com.mycompany.servidorparchis.aplicacion.clases.BusEventos;
import com.mycompany.servidorparchis.aplicacion.clases.ManejadorNotificaciones;
import com.mycompany.servidorparchis.aplicacion.clases.SerializadorJSON;
import com.mycompany.servidorparchis.dominio.fabricas.FabricaPartidas;
import com.mycompany.servidorparchis.dominio.interfaces.IFabricaPartidas;
import com.mycompany.servidorparchis.infraestructura.clases.SocketServidor;
import java.io.IOException;

/**
 *
 * @author Usuario
 */
public class ServidorParchis {

    public static void main(String[] args) {
        SocketServidor socketServidor = new SocketServidor(5000);
        Gson gson = new Gson();
        SerializadorJSON serializador = new SerializadorJSON(gson);
        IFabricaPartidas fabricaPartida = new FabricaPartidas();
        BusEventos busEventos = new BusEventos();
        AplicacionPartida aplicacionPartida = new AplicacionPartida(busEventos, fabricaPartida, serializador, socketServidor);
        ManejadorNotificaciones manejadorNotificaciones = new ManejadorNotificaciones(socketServidor, serializador);
        busEventos.suscribir(manejadorNotificaciones);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> socketServidor.cerrar()));
        try {
            socketServidor.iniciar(aplicacionPartida);
        } catch (IOException e) {
            System.out.println("Error al iniciar o ejecutar el servidor: " + e.getMessage());
        } finally {
            socketServidor.cerrar();
        }
    }
}
