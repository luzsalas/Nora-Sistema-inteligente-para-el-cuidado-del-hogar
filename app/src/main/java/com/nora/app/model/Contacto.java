package com.nora.app.model;

public class Contacto {

    private final String nombre;
    private final String parentesco;
    private final String telefono;
    private final boolean recibeAlertas;
    private final boolean emergencia;

    public Contacto(String nombre, String parentesco, String telefono,
                    boolean recibeAlertas, boolean emergencia) {
        this.nombre = nombre;
        this.parentesco = parentesco;
        this.telefono = telefono;
        this.recibeAlertas = recibeAlertas;
        this.emergencia = emergencia;
    }

    public String getNombre() { return nombre; }
    public String getParentesco() { return parentesco; }
    public String getTelefono() { return telefono; }
    public boolean isRecibeAlertas() { return recibeAlertas; }
    public boolean isEmergencia() { return emergencia; }
}
