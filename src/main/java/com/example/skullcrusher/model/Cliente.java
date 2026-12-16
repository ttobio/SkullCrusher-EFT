package com.example.skullcrusher.model;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe tener formato válido sin puntos y con guión (ej: 18452910-3).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos (ej: 987654321).");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}