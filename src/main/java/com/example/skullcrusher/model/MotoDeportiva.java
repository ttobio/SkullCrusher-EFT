package com.example.skullcrusher.model;

public class MotoDeportiva extends Moto {

    public static final String TIPO = "Deportiva";

    private int velocidadMaxima;
    private boolean tieneAbsPro;

    public MotoDeportiva(String codigo, String marca, String modelo, int anio, int cilindrada,
                         double precioBase, EstadoMoto estado, String rutaImagen, String rutaAudio,
                         Cliente cliente, int velocidadMaxima, boolean tieneAbsPro) {
        super(codigo, marca, modelo, anio, cilindrada, precioBase, estado, rutaImagen, rutaAudio, cliente);
        setVelocidadMaxima(velocidadMaxima);
        this.tieneAbsPro = tieneAbsPro;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase();
        if (tieneAbsPro) {
            total += 350_000;
        }
        if (velocidadMaxima > 280) {
            total += 200_000;
        }
        return total;
    }

    public int getVelocidadMaxima() {
        return velocidadMaxima;
    }

    public void setVelocidadMaxima(int velocidadMaxima) {
        if (velocidadMaxima < 180 || velocidadMaxima > 360) {
            throw new IllegalArgumentException("La velocidad máxima debe estar entre 180 y 360 km/h.");
        }
        this.velocidadMaxima = velocidadMaxima;
    }

    public boolean isTieneAbsPro() {
        return tieneAbsPro;
    }

    public void setTieneAbsPro(boolean tieneAbsPro) {
        this.tieneAbsPro = tieneAbsPro;
    }
}