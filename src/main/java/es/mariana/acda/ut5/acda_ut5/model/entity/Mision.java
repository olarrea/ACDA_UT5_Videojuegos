package es.mariana.acda.ut5.acda_ut5.model.entity;

public class Mision {

    private String id;
    private String nombre;
    private String dificultad;
    private int duracionMinutos;
    private int experienciaOtorgada;

    public Mision() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public int getExperienciaOtorgada() {
        return experienciaOtorgada;
    }

    public void setExperienciaOtorgada(int experienciaOtorgada) {
        this.experienciaOtorgada = experienciaOtorgada;
    }
}

