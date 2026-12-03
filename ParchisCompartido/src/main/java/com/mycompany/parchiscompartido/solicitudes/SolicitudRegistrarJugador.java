/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.solicitudes;

/**
 *
 * @author Usuario
 */
public class SolicitudRegistrarJugador {

    private String nombre;
    private String avatar;
    private String color;

    public SolicitudRegistrarJugador(String nombre, String avatar, String color) {
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getColor() {
        return color;
    }
    
}
