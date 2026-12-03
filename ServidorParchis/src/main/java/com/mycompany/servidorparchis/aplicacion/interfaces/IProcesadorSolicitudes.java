/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.servidorparchis.aplicacion.interfaces;

/**
 *
 * @author Usuario
 */
public interface IProcesadorSolicitudes {

    public void procesarSolicitud(String idCliente, String mensaje);

    public void procesarDesconexion(String idCliente);

}
