/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parchiscompartido.notificaciones;

/**
 *
 * @author Usuario
 */
public class NotificacionJugadorRegistrado {

    private String idJugador;
    private String nombre;
    private String avatar;
    private String color;

    public NotificacionJugadorRegistrado(String idJugador, String nombre, String avatar, String color) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
    }

    public String getIdJugador() {
        return idJugador;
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
