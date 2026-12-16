package com.example.skullcrusher.controller;

import com.example.skullcrusher.exception.PersistenciaException;
import com.example.skullcrusher.model.Cliente;
import com.example.skullcrusher.model.EstadoMoto;
import com.example.skullcrusher.model.Moto;
import com.example.skullcrusher.model.MotoChopper;
import com.example.skullcrusher.model.MotoDeportiva;
import com.example.skullcrusher.repository.MotoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FormularioMotoController {

    private static final Path DIR_IMAGENES = Paths.get(System.getProperty("user.dir"), "media", "imagenes");
    private static final Path DIR_AUDIOS = Paths.get(System.getProperty("user.dir"), "media", "audios");

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCilindrada;
    @FXML private TextField txtPrecioBase;

    @FXML private javafx.scene.layout.VBox boxDeportiva;
    @FXML private TextField txtVelocidadMax;
    @FXML private CheckBox chkAbsPro;

    @FXML private javafx.scene.layout.VBox boxChopper;
    @FXML private ComboBox<String> cbManillar;
    @FXML private CheckBox chkAlforjas;

    @FXML private Label lblNombreImagen;
    @FXML private Label lblNombreAudio;

    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private Label lblErrorFormulario;

    private MotoRepository repository;
    private Moto motoEnEdicion;
    private File archivoImagenElegido;
    private File archivoAudioElegido;
    private boolean guardadoExitoso = false;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(MotoDeportiva.TIPO, MotoChopper.TIPO));
        cbManillar.setItems(FXCollections.observableArrayList(MotoChopper.MANILLARES_VALIDOS));
        cbManillar.getSelectionModel().selectFirst();

        cbTipo.valueProperty().addListener((obs, ant, actual) -> actualizarCamposPorTipo(actual));
        cbTipo.getSelectionModel().selectFirst();
    }

    public void configurarModoCrear(MotoRepository repository) {
        this.repository = repository;
        this.motoEnEdicion = null;
        lblTituloFormulario.setText("Registrar Nueva Motocicleta");
        txtCodigo.setDisable(false);
    }

    public void configurarModoEditar(MotoRepository repository, Moto moto) {
        this.repository = repository;
        this.motoEnEdicion = moto;
        lblTituloFormulario.setText("Editar Motocicleta " + moto.getCodigo());

        cbTipo.setValue(moto.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(moto.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(moto.getMarca());
        txtModelo.setText(moto.getModelo());
        txtAnio.setText(String.valueOf(moto.getAnio()));
        txtCilindrada.setText(String.valueOf(moto.getCilindrada()));
        txtPrecioBase.setText(String.valueOf((long) moto.getPrecioBase()));

        if (moto instanceof MotoDeportiva dep) {
            txtVelocidadMax.setText(String.valueOf(dep.getVelocidadMaxima()));
            chkAbsPro.setSelected(dep.isTieneAbsPro());
        } else if (moto instanceof MotoChopper chop) {
            cbManillar.setValue(chop.getTipoManillar());
            chkAlforjas.setSelected(chop.isTieneAlforjasCuero());
        }

        if (moto.getRutaImagen() != null && !moto.getRutaImagen().isBlank()) {
            lblNombreImagen.setText(moto.getRutaImagen());
        }
        if (moto.getRutaAudio() != null && !moto.getRutaAudio().isBlank()) {
            lblNombreAudio.setText(moto.getRutaAudio());
        }

        txtRutCliente.setText(moto.getCliente().getRut());
        txtNombreCliente.setText(moto.getCliente().getNombreCompleto());
        txtTelefonoCliente.setText(moto.getCliente().getTelefono());
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esDeportiva = MotoDeportiva.TIPO.equalsIgnoreCase(tipo);
        boxDeportiva.setVisible(esDeportiva);
        boxDeportiva.setManaged(esDeportiva);
        boxChopper.setVisible(!esDeportiva);
        boxChopper.setManaged(!esDeportiva);
    }

    @FXML
    private void onSeleccionarImagen() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar fotografía de la motocicleta");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(txtCodigo.getScene().getWindow());
        if (f != null) {
            archivoImagenElegido = f;
            lblNombreImagen.setText(f.getName());
        }
    }

    @FXML
    private void onSeleccionarAudio() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar sonido del motor");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio (*.mp3, *.wav)", "*.mp3", "*.wav"));
        File f = fc.showOpenDialog(txtCodigo.getScene().getWindow());
        if (f != null) {
            archivoAudioElegido = f;
            lblNombreAudio.setText(f.getName());
        }
    }

    @FXML
    private void onGuardar() {
        lblErrorFormulario.setText("");
        try {
            String tipo = cbTipo.getValue();
            String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim().toUpperCase() : "";
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();

            int anio = parsearEntero(txtAnio.getText(), "Año");
            int cilindrada = parsearEntero(txtCilindrada.getText(), "Cilindrada");
            double precioBase = parsearDouble(txtPrecioBase.getText(), "Precio Base");

            Cliente cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );

            EstadoMoto estadoActual = (motoEnEdicion != null) ? motoEnEdicion.getEstado() : EstadoMoto.DISPONIBLE;
            String nombreImagen = (motoEnEdicion != null) ? motoEnEdicion.getRutaImagen() : null;
            String nombreAudio = (motoEnEdicion != null) ? motoEnEdicion.getRutaAudio() : null;

            if (archivoImagenElegido != null) {
                nombreImagen = copiarArchivoMedia(archivoImagenElegido, DIR_IMAGENES, codigo);
            }
            if (archivoAudioElegido != null) {
                nombreAudio = copiarArchivoMedia(archivoAudioElegido, DIR_AUDIOS, codigo);
            }

            Moto motoConstruida;
            if (MotoDeportiva.TIPO.equalsIgnoreCase(tipo)) {
                int velMax = parsearEntero(txtVelocidadMax.getText(), "Velocidad Máxima");
                boolean absPro = chkAbsPro.isSelected();
                motoConstruida = new MotoDeportiva(codigo, marca, modelo, anio, cilindrada,
                        precioBase, estadoActual, nombreImagen, nombreAudio, cliente, velMax, absPro);
            } else {
                String manillar = cbManillar.getValue();
                boolean alforjas = chkAlforjas.isSelected();
                motoConstruida = new MotoChopper(codigo, marca, modelo, anio, cilindrada,
                        precioBase, estadoActual, nombreImagen, nombreAudio, cliente, manillar, alforjas);
            }

            if (motoEnEdicion == null) {
                repository.registrarMoto(motoConstruida);
            } else {
                repository.actualizarMoto(motoConstruida);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException | IOException e) {
            lblErrorFormulario.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private String copiarArchivoMedia(File origen, Path carpetaDestino, String codigo) throws IOException {
        Files.createDirectories(carpetaDestino);
        String nombreOriginal = origen.getName();
        int punto = nombreOriginal.lastIndexOf('.');
        String ext = (punto >= 0) ? nombreOriginal.substring(punto) : "";
        String nombreFinal = codigo + ext.toLowerCase();
        Files.copy(origen.toPath(), carpetaDestino.resolve(nombreFinal), StandardCopyOption.REPLACE_EXISTING);
        return nombreFinal;
    }

    private int parsearEntero(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un número entero válido.");
        }
    }

    private double parsearDouble(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un valor numérico válido.");
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}