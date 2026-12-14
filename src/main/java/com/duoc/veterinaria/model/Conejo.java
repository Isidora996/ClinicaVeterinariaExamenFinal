package com.duoc.veterinaria.model;

public class Conejo extends Mascota {
    public static final double PESO_MAXIMO_CONEJO = 12.0;
    public static final int LARGO_MIN_RAZA = 3;
    public static final int LARGO_MAX_RAZA = 40;
    public static final String PATRON_RAZA = "[\\p{L} -]+";
    public static final int HORAS_MAX_FUERA_JAULA = 24;
    public static final double LARGO_OREJAS_MIN = 3.0;
    public static final double LARGO_OREJAS_MAX = 25.0;

    private String raza;
    private Boolean orejasCaidas;
    private Integer horasFueraJaula;
    private Double largoOrejasCm;

    public Conejo(Long id, Boolean esterilizada, String descripcion, Integer anioNacimiento, Double pesoKg,
                  String raza, Boolean orejasCaidas, Integer horasFueraJaula, Double largoOrejasCm) {
        super(id, esterilizada, descripcion, anioNacimiento, pesoKg);
        this.setRaza(raza);
        this.setOrejasCaidas(orejasCaidas);
        this.setHorasFueraJaula(horasFueraJaula);
        this.setLargoOrejasCm(largoOrejasCm);
    }

    @Override
    public String getTipo() {
        return "Conejo";
    }

    @Override
    public String getDetalle() {
        return raza.toLowerCase() + " / " + (orejasCaidas ? "orejas caídas" : "orejas erguidas")
                + " / " + largoOrejasCm + " cm / " + horasFueraJaula + " h fuera de jaula";
    }

    @Override
    public String getEtapaVida() {
        int edad = getEdad();
        if (edad <= 1) {
            return "Gazapo";
        } else if (edad <= 6) {
            return "Adulto";
        } else {
            return "Senior";
        }
    }

    @Override
    public void setPesoKg(Double pesoKg) {
        if (pesoKg != null && pesoKg > PESO_MAXIMO_CONEJO) {
            throw new IllegalArgumentException("un conejo no puede pesar más de " + PESO_MAXIMO_CONEJO + " kg.");
        }
        super.setPesoKg(pesoKg);
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        if (raza == null || raza.trim().isEmpty()) {
            throw new IllegalArgumentException("la raza del conejo no puede estar vacía.");
        }
        String limpia = raza.trim();
        if (limpia.length() < LARGO_MIN_RAZA || limpia.length() > LARGO_MAX_RAZA) {
            throw new IllegalArgumentException("la raza debe tener entre " + LARGO_MIN_RAZA + " y " + LARGO_MAX_RAZA + " caracteres.");
        }
        if (!limpia.matches(PATRON_RAZA)) {
            throw new IllegalArgumentException("la raza solo puede tener letras, espacios o guiones.");
        }
        this.raza = limpia;
    }

    public Boolean getOrejasCaidas() {
        return orejasCaidas;
    }

    public void setOrejasCaidas(Boolean orejasCaidas) {
        if (orejasCaidas == null) {
            throw new IllegalArgumentException("debes indicar si el conejo tiene orejas caídas.");
        }
        this.orejasCaidas = orejasCaidas;
    }

    public Integer getHorasFueraJaula() {
        return horasFueraJaula;
    }

    public void setHorasFueraJaula(Integer horasFueraJaula) {
        if (horasFueraJaula == null || horasFueraJaula < 0 || horasFueraJaula > HORAS_MAX_FUERA_JAULA) {
            throw new IllegalArgumentException("las horas fuera de la jaula deben estar entre 0 y " + HORAS_MAX_FUERA_JAULA + ".");
        }
        this.horasFueraJaula = horasFueraJaula;
    }

    public Double getLargoOrejasCm() {
        return largoOrejasCm;
    }

    public void setLargoOrejasCm(Double largoOrejasCm) {
        if (largoOrejasCm == null || largoOrejasCm < LARGO_OREJAS_MIN || largoOrejasCm > LARGO_OREJAS_MAX) {
            throw new IllegalArgumentException("el largo de las orejas debe estar entre " + LARGO_OREJAS_MIN + " y " + LARGO_OREJAS_MAX + " cm.");
        }
        this.largoOrejasCm = largoOrejasCm;
    }

    @Override
    public String toString() {
        return "Conejo{" +
                "raza='" + raza + '\'' +
                ", orejasCaidas=" + orejasCaidas +
                ", horasFueraJaula=" + horasFueraJaula +
                ", largoOrejasCm=" + largoOrejasCm +
                '}' + super.toString();
    }
}
