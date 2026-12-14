package com.duoc.veterinaria.model;

import java.time.Year;

public abstract class Mascota {
    public static final int ANIO_MINIMO = 1990;
    public static final double PESO_MAXIMO = 150.0;
    public static final int LARGO_MAX_DESCRIPCION = 200;

    private Long id;
    private Boolean esterilizada;
    private String descripcion;
    private Integer anioNacimiento;
    private Double pesoKg;

    public Mascota(Long id, Boolean esterilizada, String descripcion, Integer anioNacimiento, Double pesoKg) {
        this.setId(id);
        this.setEsterilizada(esterilizada);
        this.setDescripcion(descripcion);
        this.setAnioNacimiento(anioNacimiento);
        this.setPesoKg(pesoKg);
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public int getEdad() {
        return Year.now().getValue() - anioNacimiento;
    }

    public String getEtapaVida() {
        int edad = getEdad();
        if (edad <= 1) {
            return "Cachorro";
        } else if (edad <= 8) {
            return "Adulto";
        } else {
            return "Senior";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("el ID no puede ser nulo ni negativo.");
        }
        this.id = id;
    }

    public Boolean getEsterilizada() {
        return esterilizada;
    }

    public void setEsterilizada(Boolean esterilizada) {
        if (esterilizada == null) {
            throw new IllegalArgumentException("debes indicar si la mascota está esterilizada.");
        }
        this.esterilizada = esterilizada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("la descripción no puede estar vacía.");
        }
        if (descripcion.trim().length() > LARGO_MAX_DESCRIPCION) {
            throw new IllegalArgumentException("la descripción no puede superar " + LARGO_MAX_DESCRIPCION + " caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public Integer getAnioNacimiento() {
        return anioNacimiento;
    }

    public void setAnioNacimiento(Integer anioNacimiento) {
        int anioActual = Year.now().getValue();
        if (anioNacimiento == null || anioNacimiento < ANIO_MINIMO || anioNacimiento > anioActual) {
            throw new IllegalArgumentException("el año de nacimiento debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioNacimiento = anioNacimiento;
    }

    public Double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Double pesoKg) {
        if (pesoKg == null || pesoKg <= 0 || pesoKg > PESO_MAXIMO) {
            throw new IllegalArgumentException("el peso debe ser mayor a 0 y máximo " + PESO_MAXIMO + " kg.");
        }
        this.pesoKg = pesoKg;
    }

    @Override
    public String toString() {
        return "Mascota{" +
                "id=" + id +
                ", esterilizada=" + esterilizada +
                ", descripcion='" + descripcion + '\'' +
                ", anioNacimiento=" + anioNacimiento +
                ", pesoKg=" + pesoKg +
                '}';
    }
}
