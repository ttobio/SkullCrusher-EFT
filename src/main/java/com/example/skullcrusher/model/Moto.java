package com.example.skullcrusher.model;

public abstract class Moto implements Comercializable {

    private final String codigo;
    private String marca;
    private String modelo;
    private int anio;
    private int cilindrada;
    private double precioBase;
    private EstadoMoto estado;
    private String rutaImagen;
    private String rutaAudio;
    private Cliente cliente;

    public Moto(String codigo, String marca, String modelo, int anio, int cilindrada,
                double precioBase, EstadoMoto estado, String rutaImagen, String rutaAudio, Cliente cliente) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^M\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener formato M seguido de 3 dígitos (ej: M001).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setCilindrada(cilindrada);
        setPrecioBase(precioBase);
        setEstado(estado != null ? estado : EstadoMoto.DISPONIBLE);
        this.rutaImagen = rutaImagen;
        this.rutaAudio = rutaAudio;
        setCliente(cliente);
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    // Sobrecarga de método (IE 1.2.1): calcula precio final aplicando un porcentaje de descuento
    public double calcularPrecioFinal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 50%.");
        }
        double precio = calcularPrecioFinal();
        return precio - (precio * (porcentajeDescuento / 100.0));
    }

    @Override
    public double calcularImpuestoVenta() {
        return calcularPrecioFinal() * IVA;
    }

    @Override
    public String generarFichaComercial() {
        return """
                === FICHA COMERCIAL SKULLCRUSHER MOTOS ===
                Código: %s | Tipo: %s
                Moto: %s %s (%d) - %d cc
                Estado actual: %s
                Cliente asociado: %s
                Precio Base: $%,.0f
                Precio Final (c/extras): $%,.0f
                IVA (19%%): $%,.0f
                """.formatted(
                codigo, getTipo(), marca, modelo, anio, cilindrada,
                estado.getEtiqueta(), cliente.toString(),
                precioBase, calcularPrecioFinal(), calcularImpuestoVenta()
        );
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca de la motocicleta es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo de la motocicleta es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio < 2000 || anio > 2026) {
            throw new IllegalArgumentException("El año debe estar entre 2000 y 2026.");
        }
        this.anio = anio;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        if (cilindrada < 125 || cilindrada > 2500) {
            throw new IllegalArgumentException("La cilindrada debe estar entre 125 cc y 2500 cc.");
        }
        this.cilindrada = cilindrada;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor a $0.");
        }
        this.precioBase = precioBase;
    }

    public EstadoMoto getEstado() {
        return estado;
    }

    public void setEstado(EstadoMoto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la motocicleta es obligatorio.");
        }
        this.estado = estado;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public String getRutaAudio() {
        return rutaAudio;
    }

    public void setRutaAudio(String rutaAudio) {
        this.rutaAudio = rutaAudio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente válido a la motocicleta.");
        }
        this.cliente = cliente;
    }
}
