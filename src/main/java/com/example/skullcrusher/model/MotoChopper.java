package com.example.skullcrusher.model;

import java.util.List;

public class MotoChopper extends Moto {

    public static final String TIPO = "Chopper";
    public static final List<String> MANILLARES_VALIDOS = List.of("Estándar", "Ape Hanger", "Drag Bar");

    private String tipoManillar;
    private boolean tieneAlforjasCuero;

    public MotoChopper(String codigo, String marca, String modelo, int anio, int cilindrada,
                       double precioBase, EstadoMoto estado, String rutaImagen, String rutaAudio,
                       Cliente cliente, String tipoManillar, boolean tieneAlforjasCuero) {
        super(codigo, marca, modelo, anio, cilindrada, precioBase, estado, rutaImagen, rutaAudio, cliente);
        setTipoManillar(tipoManillar);
        this.tieneAlforjasCuero = tieneAlforjasCuero;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase();
        if (tieneAlforjasCuero) {
            total += 250_000;
        }
        if ("Ape Hanger".equalsIgnoreCase(tipoManillar)) {
            total += 180_000;
        } else if ("Drag Bar".equalsIgnoreCase(tipoManillar)) {
            total += 100_000;
        }
        return total;
    }

    public String getTipoManillar() {
        return tipoManillar;
    }

    public void setTipoManillar(String tipoManillar) {
        if (tipoManillar == null || !MANILLARES_VALIDOS.contains(tipoManillar)) {
            throw new IllegalArgumentException("Tipo de manillar inválido. Use: Estándar, Ape Hanger o Drag Bar.");
        }
        this.tipoManillar = tipoManillar;
    }

    public boolean isTieneAlforjasCuero() {
        return tieneAlforjasCuero;
    }

    public void setTieneAlforjasCuero(boolean tieneAlforjasCuero) {
        this.tieneAlforjasCuero = tieneAlforjasCuero;
    }
}
