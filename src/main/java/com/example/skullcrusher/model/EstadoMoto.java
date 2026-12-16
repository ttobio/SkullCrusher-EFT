package com.example.skullcrusher.model;

public enum EstadoMoto {
    DISPONIBLE("Disponible"),
    RESERVADA("Reservada"),
    VENDIDA("Vendida");

    private final String etiqueta;

    EstadoMoto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoMoto siguienteEstado() {
        return switch (this) {
            case DISPONIBLE -> RESERVADA;
            case RESERVADA -> VENDIDA;
            case VENDIDA -> throw new IllegalStateException("La motocicleta ya está Vendida y no puede avanzar más.");
        };
    }

    public static EstadoMoto desdeTexto(String texto) {
        for (EstadoMoto estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto) || estado.name().equalsIgnoreCase(texto)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de moto inválido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
