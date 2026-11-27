package com.nora.app.model;

public class Alerta {

    public enum Nivel {
        BAJO("Riesgo bajo"),
        MEDIO("Riesgo medio"),
        ALTO("Riesgo alto");

        private final String texto;

        Nivel(String texto) {
            this.texto = texto;
        }

        public String getTexto() {
            return texto;
        }
    }

    private final String titulo;
    private final String descripcion;
    private final Nivel nivel;
    private final String fechaHora;
    private final boolean activa;

    public Alerta(String titulo, String descripcion, Nivel nivel, String fechaHora, boolean activa) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.nivel = nivel;
        this.fechaHora = fechaHora;
        this.activa = activa;
    }

    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public Nivel getNivel() { return nivel; }
    public String getFechaHora() { return fechaHora; }
    public boolean isActiva() { return activa; }
}
