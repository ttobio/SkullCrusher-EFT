package com.example.skullcrusher.model;

public interface Comercializable {
    double IVA = 0.19;

    double calcularImpuestoVenta();

    String generarFichaComercial();
}
