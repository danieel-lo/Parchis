/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.aplicacion.clases;

import com.mycompany.servidorparchis.aplicacion.interfaces.IPublicadorEventos;
import com.mycompany.servidorparchis.aplicacion.interfaces.ISuscriptorEventos;
import com.mycompany.servidorparchis.dominio.eventos.interfaces.EventoDominio;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Usuario
 */
public class BusEventos implements IPublicadorEventos{
    private final List<ISuscriptorEventos> suscriptores = new ArrayList<>();
    
    public void suscribir(ISuscriptorEventos suscriptor){
        if(!suscriptores.contains(suscriptor)){
            suscriptores.add(suscriptor);
        }
    }
    
    @Override
    public void publicar(EventoDominio evento) {
        suscriptores.forEach(s->s.recibirEvento(evento));
    }
    
}
