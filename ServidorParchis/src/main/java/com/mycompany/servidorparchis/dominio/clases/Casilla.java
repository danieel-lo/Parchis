/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servidorparchis.dominio.clases;

import com.mycompany.servidorparchis.dominio.enums.Color;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jorge
 */
public class Casilla {

    private int numero;
    private boolean esSeguro;
    private boolean esSalida;
    private boolean esMeta;
    private Color color;
    private List<Ficha> fichasPresentes;

    public Casilla(int numero, boolean esSeguro, boolean esSalida, boolean esMeta, Color color) {
        this.numero = numero;
        this.esSeguro = esSeguro;
        this.esSalida = esSalida;
        this.esMeta = esMeta;
        this.color = color;
        this.fichasPresentes = new ArrayList<>();
    }

    public int getNumero() {
        return numero;
    }

    public boolean isEsSeguro() {
        return esSeguro;
    }

    public boolean isEsSalida() {
        return esSalida;
    }

    public boolean isEsMeta() {
        return esMeta;
    }

    public Color getColor() {
        return color;
    }

    public List<Ficha> getFichasPresentes() {
        return fichasPresentes;
    }

    public void agregarFicha(Ficha ficha) {
        fichasPresentes.add(ficha);
    }

    public void removerFicha(Ficha ficha) {
        fichasPresentes.remove(ficha);
    }

    public boolean tieneBarreras() {
        return tieneBarreras(null);
    }

    public boolean tieneBarreras(Color colorFichaQueSale) {
        List<Ficha> fichas = new ArrayList<>(fichasPresentes);

        if (colorFichaQueSale != null) {
            for (int i = 0; i < fichas.size(); i++) {
                if (fichas.get(i).getColor() == colorFichaQueSale) {
                    fichas.remove(i);
                    break;
                }
            }
        }
        for (int i = 0; i < fichas.size(); i++) {
            for (int j = i + 1; j < fichas.size(); j++) {
                if (fichas.get(i).getColor() == fichas.get(j).getColor()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean estaOcupadaPorRival(Color colorPropio) {
        return fichasPresentes.stream().anyMatch(p -> p.getColor() != colorPropio);
    }

    public Ficha obtenerFichaRival(Color colorPropio) {
        return fichasPresentes.stream().filter(p -> p.getColor() != colorPropio).findFirst().orElse(null);
    }

}
