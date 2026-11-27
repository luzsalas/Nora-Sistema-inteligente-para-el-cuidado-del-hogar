package com.nora.app.model;

public class Sensor {

    public enum Estado {
        NORMAL("Normal"),
        ALERTA("Atención"),
        SIN_CONEXION("Sin conexión");

        private final String texto;

        Estado(String texto) {
            this.texto = texto;
        }

        public String getTexto() {
            return texto;
        }
    }

    private final String nombre;
    private final String ubicacion;
    private final int icono;
    private String valor;
    private String ultimaLectura;
    private Estado estado;
    private boolean conectado;

    public Sensor(String nombre, String ubicacion, int icono, String valor,
                  String ultimaLectura, Estado estado, boolean conectado) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.icono = icono;
        this.valor = valor;
        this.ultimaLectura = ultimaLectura;
        this.estado = estado;
        this.conectado = conectado;
    }

    public String getNombre() { return nombre; }
    public String getUbicacion() { return ubicacion; }
    public int getIcono() { return icono; }
    public String getValor() { return valor; }
    public String getUltimaLectura() { return ultimaLectura; }
    public Estado getEstado() { return estado; }
    public boolean isConectado() { return conectado; }

    public void setValor(String valor) { this.valor = valor; }
    public void setUltimaLectura(String ultimaLectura) { this.ultimaLectura = ultimaLectura; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public void setConectado(boolean conectado) { this.conectado = conectado; }
}
