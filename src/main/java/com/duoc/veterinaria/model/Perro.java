package com.duoc.veterinaria.model;

import java.util.Arrays;
import java.util.List;

public class Perro extends Mascota {
    public static final List<String> TAMANIOS = Arrays.asList("Pequeño", "Mediano", "Grande");

    private Boolean esDeRaza;
    private String tamanio;

    public Perro(Long id, Boolean esterilizada, String descripcion, Integer anioNacimiento, Double pesoKg,
                 Boolean esDeRaza, String tamanio) {
        super(id, esterilizada, descripcion, anioNacimiento, pesoKg);
        this.setEsDeRaza(esDeRaza);
        this.setTamanio(tamanio);
    }

    @Override
    public String getTipo() {
        return "Perro";
    }

    @Override
    public String getDetalle() {
        return tamanio.toLowerCase() + " / " + (esDeRaza ? "de raza" : "mestizo");
    }

    public Boolean getEsDeRaza() {
        return esDeRaza;
    }

    public void setEsDeRaza(Boolean esDeRaza) {
        if (esDeRaza == null) {
            throw new IllegalArgumentException("debes indicar si el perro es de raza.");
        }
        this.esDeRaza = esDeRaza;
    }

    public String getTamanio() {
        return tamanio;
    }

    public void setTamanio(String tamanio) {
        if (tamanio == null || !TAMANIOS.contains(tamanio)) {
            throw new IllegalArgumentException("tamaño inválido, opciones: " + TAMANIOS);
        }
        this.tamanio = tamanio;
    }

    @Override
    public String toString() {
        return "Perro{" +
                "esDeRaza=" + esDeRaza +
                ", tamanio='" + tamanio + '\'' +
                '}' + super.toString();
    }
}
