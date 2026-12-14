package com.duoc.veterinaria.model;

import java.util.Arrays;
import java.util.List;

public class Gato extends Mascota {
    public static final List<String> TIPOS_PELAJE = Arrays.asList("Corto", "Largo", "Sin pelo");

    private Boolean esDeInterior;
    private String tipoPelaje;

    public Gato(Long id, Boolean esterilizada, String descripcion, Integer anioNacimiento, Double pesoKg,
                Boolean esDeInterior, String tipoPelaje) {
        super(id, esterilizada, descripcion, anioNacimiento, pesoKg);
        this.setEsDeInterior(esDeInterior);
        this.setTipoPelaje(tipoPelaje);
    }

    @Override
    public String getTipo() {
        return "Gato";
    }

    @Override
    public String getDetalle() {
        return "pelaje " + tipoPelaje.toLowerCase() + " / " + (esDeInterior ? "interior" : "exterior");
    }

    public Boolean getEsDeInterior() {
        return esDeInterior;
    }

    public void setEsDeInterior(Boolean esDeInterior) {
        if (esDeInterior == null) {
            throw new IllegalArgumentException("debes indicar si el gato es de interior.");
        }
        this.esDeInterior = esDeInterior;
    }

    public String getTipoPelaje() {
        return tipoPelaje;
    }

    public void setTipoPelaje(String tipoPelaje) {
        if (tipoPelaje == null || !TIPOS_PELAJE.contains(tipoPelaje)) {
            throw new IllegalArgumentException("tipo de pelaje inválido, opciones: " + TIPOS_PELAJE);
        }
        this.tipoPelaje = tipoPelaje;
    }

    @Override
    public String toString() {
        return "Gato{" +
                "esDeInterior=" + esDeInterior +
                ", tipoPelaje='" + tipoPelaje + '\'' +
                '}' + super.toString();
    }
}
