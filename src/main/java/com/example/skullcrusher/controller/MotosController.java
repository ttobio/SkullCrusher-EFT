package com.example.skullcrusher.controller;

import com.example.skullcrusher.dao.MotoDaoSqlite;
import com.example.skullcrusher.exception.PersistenciaException;
import com.example.skullcrusher.model.EstadoMoto;
import com.example.skullcrusher.model.Moto;
import com.example.skullcrusher.model.MotoChopper;
import com.example.skullcrusher.model.MotoDeportiva;
import com.example.skullcrusher.repository.MotoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MotosController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final Path DIR_IMAGENES = Paths.get(System.getProperty("user.dir"), "media", "imagenes");
    private static final Path DIR_AUDIOS = Paths.get(System.getProperty("user.dir"), "media", "audios");

    private final MotoRepository repository = new MotoRepository(new MotoDaoSqlite());
    private final ObservableList<Moto> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Moto> listaFiltrada;

    private String filtroTipoActual = "TODOS";
    private MediaPlayer mediaPlayer;

    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalMotos;
    @FXML private Label lblDisponibles;
    @FXML private Label lblReservadas;
    @FXML private Label lblVendidas;
    @FXML private Label lblValorTotal;

    @FXML private ImageView imgLogo;
    @FXML private Button btnFiltroTodos;
    @FXML private Button btnFiltroDeportiva;
    @FXML private Button btnFiltroChopper;

    @FXML private TableView<Moto> tablaMotos;
    @FXML private TableColumn<Moto, String> colCodigo;
    @FXML private TableColumn<Moto, String> colTipo;
    @FXML private TableColumn<Moto, String> colModelo;
    @FXML private TableColumn<Moto, String> colCliente;
    @FXML private TableColumn<Moto, String> colEstado;
    @FXML private TableColumn<Moto, String> colPrecio;

    @FXML private ImageView imgVistaPrevia;
    @FXML private Label lblSinImagen;
    @FXML private Label lblTituloDetalle;
    @FXML private Label lblSubDetalle;
    @FXML private Label lblExtraDetalle;
    @FXML private Label lblPrecioDetalle;

    @FXML private Label lblEstadoAudio;
    @FXML private Slider sliderVolumen;
    @FXML private Label lblMensajeEstado;

    @FXML
    private void initialize() {
        cargarLogoSiExiste();
        configurarColumnasTabla();
        configurarFiltrosDinamicos();

        tablaMotos.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionada) -> mostrarDetalleMoto(seleccionada)
        );

        sliderVolumen.valueProperty().addListener((obs, ant, nuevo) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(nuevo.doubleValue());
            }
        });

        recargarDatosDesdeBD();
    }

    private void cargarLogoSiExiste() {
        try (InputStream is = getClass().getResourceAsStream("/com/example/skullcrusher/view/calavera.png")) {
            if (is != null) {
                imgLogo.setImage(new Image(is));
            }
        } catch (IOException ignored) {
        }
    }

    private void configurarColumnasTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(
                formatearPesos(c.getValue().calcularPrecioFinal())));

        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "Disponible" -> setStyle("-fx-text-fill: #4ade80; -fx-font-weight: bold;");
                        case "Reservada" -> setStyle("-fx-text-fill: #fbbf24; -fx-font-weight: bold;");
                        case "Vendida" -> setStyle("-fx-text-fill: #fb7185; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        tablaMotos.setPlaceholder(new Label("No hay motocicletas registradas o que coincidan con el filtro."));
    }

    private void configurarFiltrosDinamicos() {
        listaFiltrada = new FilteredList<>(listaMaestra, m -> true);
        tablaMotos.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((obs, ant, texto) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        listaFiltrada.setPredicate(moto -> {
            boolean coincideTipo = "TODOS".equals(filtroTipoActual)
                    || moto.getTipo().equalsIgnoreCase(filtroTipoActual);
            boolean coincideTexto = texto.isEmpty()
                    || moto.getCodigo().toLowerCase().contains(texto)
                    || moto.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || moto.getMarca().toLowerCase().contains(texto)
                    || moto.getModelo().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void recargarDatosDesdeBD() {
        try {
            Moto seleccionadaPrevia = tablaMotos.getSelectionModel().getSelectedItem();
            String codigoPrevio = (seleccionadaPrevia != null) ? seleccionadaPrevia.getCodigo() : null;

            List<Moto> todas = repository.obtenerTodas();
            listaMaestra.setAll(todas);
            aplicarFiltros();
            actualizarIndicadoresKPI(todas);

            if (codigoPrevio != null) {
                listaFiltrada.stream()
                        .filter(m -> m.getCodigo().equals(codigoPrevio))
                        .findFirst()
                        .ifPresent(m -> tablaMotos.getSelectionModel().select(m));
            } else if (!listaFiltrada.isEmpty()) {
                tablaMotos.getSelectionModel().selectFirst();
            } else {
                mostrarDetalleMoto(null);
            }
        } catch (PersistenciaException e) {
            mostrarMensajeError(e.getMessage());
        }
    }

    private void actualizarIndicadoresKPI(List<Moto> todas) {
        long disponibles = todas.stream().filter(m -> m.getEstado() == EstadoMoto.DISPONIBLE).count();
        long reservadas = todas.stream().filter(m -> m.getEstado() == EstadoMoto.RESERVADA).count();
        long vendidas = todas.stream().filter(m -> m.getEstado() == EstadoMoto.VENDIDA).count();
        double valorTotal = todas.stream().mapToDouble(Moto::calcularPrecioFinal).sum();

        lblTotalMotos.setText(String.valueOf(todas.size()));
        lblDisponibles.setText(String.valueOf(disponibles));
        lblReservadas.setText(String.valueOf(reservadas));
        lblVendidas.setText(String.valueOf(vendidas));
        lblValorTotal.setText(formatearPesos(valorTotal));
    }

    private void mostrarDetalleMoto(Moto moto) {
        detenerYLiberarAudio();
        if (moto == null) {
            imgVistaPrevia.setImage(null);
            lblSinImagen.setVisible(true);
            lblTituloDetalle.setText("Sin selección");
            lblSubDetalle.setText("Año: - | Cilindrada: -");
            lblExtraDetalle.setText("Especificación: -");
            lblPrecioDetalle.setText("Precio Final: $0");
            lblEstadoAudio.setText("Sin audio cargado");
            return;
        }

        lblTituloDetalle.setText(moto.getCodigo() + " • " + moto.getMarca() + " " + moto.getModelo());
        lblSubDetalle.setText("Año: " + moto.getAnio() + " | Cilindrada: " + moto.getCilindrada() + " cc | Estado: " + moto.getEstado());

        if (moto instanceof MotoDeportiva dep) {
            lblExtraDetalle.setText("Vel. Máx: " + dep.getVelocidadMaxima() + " km/h | ABS Pro: " + (dep.isTieneAbsPro() ? "Sí" : "No"));
        } else if (moto instanceof MotoChopper chop) {
            lblExtraDetalle.setText("Manillar: " + chop.getTipoManillar() + " | Alforjas: " + (chop.isTieneAlforjasCuero() ? "Sí" : "No"));
        }

        lblPrecioDetalle.setText("Precio Final: " + formatearPesos(moto.calcularPrecioFinal()));

        // Cargar imagen desde media/imagenes
        if (moto.getRutaImagen() != null && !moto.getRutaImagen().isBlank()) {
            Path rutaImg = DIR_IMAGENES.resolve(moto.getRutaImagen());
            if (Files.exists(rutaImg)) {
                imgVistaPrevia.setImage(new Image(rutaImg.toUri().toString()));
                lblSinImagen.setVisible(false);
            } else {
                imgVistaPrevia.setImage(null);
                lblSinImagen.setVisible(true);
            }
        } else {
            imgVistaPrevia.setImage(null);
            lblSinImagen.setVisible(true);
        }

        // Preparar audio si existe en media/audios
        if (moto.getRutaAudio() != null && !moto.getRutaAudio().isBlank()) {
            Path rutaAud = DIR_AUDIOS.resolve(moto.getRutaAudio());
            if (Files.exists(rutaAud)) {
                try {
                    Media media = new Media(rutaAud.toUri().toString());
                    mediaPlayer = new MediaPlayer(media);
                    mediaPlayer.setVolume(sliderVolumen.getValue());
                    lblEstadoAudio.setText("Audio listo: " + moto.getRutaAudio());
                } catch (Exception e) {
                    lblEstadoAudio.setText("Formato de audio no compatible");
                }
            } else {
                lblEstadoAudio.setText("Archivo de audio no encontrado");
            }
        } else {
            lblEstadoAudio.setText("Sin audio cargado");
        }
    }

    @FXML
    private void onFiltrarTodos() {
        filtroTipoActual = "TODOS";
        actualizarEstiloBotonesFiltro(btnFiltroTodos);
        aplicarFiltros();
    }

    @FXML
    private void onFiltrarDeportiva() {
        filtroTipoActual = MotoDeportiva.TIPO;
        actualizarEstiloBotonesFiltro(btnFiltroDeportiva);
        aplicarFiltros();
    }

    @FXML
    private void onFiltrarChopper() {
        filtroTipoActual = MotoChopper.TIPO;
        actualizarEstiloBotonesFiltro(btnFiltroChopper);
        aplicarFiltros();
    }

    private void actualizarEstiloBotonesFiltro(Button activo) {
        List<Button> botones = List.of(btnFiltroTodos, btnFiltroDeportiva, btnFiltroChopper);
        for (Button b : botones) {
            b.getStyleClass().removeAll("btn-filtro", "btn-filtro-activo");
            b.getStyleClass().add(b == activo ? "btn-filtro-activo" : "btn-filtro");
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        onFiltrarTodos();
        mostrarMensajeOk("Filtros restablecidos.");
    }

    @FXML
    private void onAbrirRegistrar() {
        abrirModalFormulario(null);
    }

    @FXML
    private void onAbrirEditar() {
        Moto seleccionada = tablaMotos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensajeError("Seleccione una motocicleta de la tabla para editar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoMoto.VENDIDA) {
            mostrarMensajeError("Una motocicleta en estado Vendida no puede ser editada.");
            return;
        }
        abrirModalFormulario(seleccionada);
    }

    private void abrirModalFormulario(Moto motoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/skullcrusher/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioMotoController controller = loader.getController();
            if (motoEditar == null) {
                controller.configurarModoCrear(repository);
            } else {
                controller.configurarModoEditar(repository, motoEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(motoEditar == null ? "Registrar Motocicleta" : "Editar Motocicleta " + motoEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaMotos.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(new Scene(root));
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarDatosDesdeBD();
                mostrarMensajeOk(motoEditar == null
                        ? "Motocicleta registrada correctamente en SQLite."
                        : "Motocicleta actualizada correctamente.");
            }
        } catch (IOException e) {
            mostrarMensajeError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Moto seleccionada = tablaMotos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensajeError("Seleccione una motocicleta para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoMoto(seleccionada.getCodigo());
            recargarDatosDesdeBD();
            mostrarMensajeOk("Estado de " + seleccionada.getCodigo() + " actualizado correctamente.");
        } catch (IllegalStateException | IllegalArgumentException | PersistenciaException e) {
            mostrarMensajeError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Moto seleccionada = tablaMotos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensajeError("Seleccione una motocicleta de la tabla para eliminar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoMoto.VENDIDA) {
            mostrarMensajeError("No se puede eliminar una motocicleta que ya fue Vendida.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la motocicleta " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de SQLite de forma permanente.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                detenerYLiberarAudio();
                repository.eliminarMoto(seleccionada.getCodigo());
                borrarArchivoSiExiste(DIR_IMAGENES, seleccionada.getRutaImagen());
                borrarArchivoSiExiste(DIR_AUDIOS, seleccionada.getRutaAudio());
                recargarDatosDesdeBD();
                mostrarMensajeOk("Motocicleta " + seleccionada.getCodigo() + " eliminada.");
            } catch (PersistenciaException | IllegalStateException e) {
                mostrarMensajeError(e.getMessage());
            }
        }
    }

    @FXML
    private void onCambiarFotoRapido() {
        Moto seleccionada = tablaMotos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensajeError("Seleccione primero una motocicleta para cambiar su fotografía.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar nueva foto para " + seleccionada.getCodigo());
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(tablaMotos.getScene().getWindow());
        if (f != null) {
            try {
                Files.createDirectories(DIR_IMAGENES);
                String nombreOriginal = f.getName();
                int punto = nombreOriginal.lastIndexOf('.');
                String ext = (punto >= 0) ? nombreOriginal.substring(punto).toLowerCase() : ".jpg";
                String nombreFinal = seleccionada.getCodigo() + ext;

                Files.copy(f.toPath(), DIR_IMAGENES.resolve(nombreFinal), StandardCopyOption.REPLACE_EXISTING);
                seleccionada.setRutaImagen(nombreFinal);
                repository.actualizarMoto(seleccionada);
                mostrarDetalleMoto(seleccionada);
                mostrarMensajeOk("Fotografía actualizada para " + seleccionada.getCodigo() + ".");
            } catch (IOException | PersistenciaException | IllegalStateException e) {
                mostrarMensajeError(e.getMessage());
            }
        }
    }

    @FXML
    private void onVerFichaComercial() {
        Moto seleccionada = tablaMotos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensajeError("Seleccione una motocicleta para ver su ficha comercial.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Ficha Comercial — " + seleccionada.getCodigo());
        alerta.setHeaderText(seleccionada.getMarca() + " " + seleccionada.getModelo());
        alerta.setContentText(seleccionada.generarFichaComercial());
        alerta.showAndWait();
    }

    @FXML
    private void onPlayAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            lblEstadoAudio.setText("Reproduciendo sonido del motor...");
        } else {
            mostrarMensajeError("La motocicleta seleccionada no tiene un archivo de audio asociado.");
        }
    }

    @FXML
    private void onPauseAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            lblEstadoAudio.setText("Audio en pausa");
        }
    }

    @FXML
    private void onStopAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            lblEstadoAudio.setText("Audio detenido");
        }
    }

    private void detenerYLiberarAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    private void borrarArchivoSiExiste(Path carpeta, String nombreArchivo) {
        if (nombreArchivo != null && !nombreArchivo.isBlank()) {
            try {
                Files.deleteIfExists(carpeta.resolve(nombreArchivo));
            } catch (IOException ignored) {
            }
        }
    }

    private String formatearPesos(double monto) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_CL);
        nf.setMaximumFractionDigits(0);
        return nf.format(monto);
    }

    private void mostrarMensajeOk(String msg) {
        lblMensajeEstado.getStyleClass().removeAll("barra-estado-error", "texto-secundario");
        if (!lblMensajeEstado.getStyleClass().contains("barra-estado-ok")) {
            lblMensajeEstado.getStyleClass().add("barra-estado-ok");
        }
        lblMensajeEstado.setText(msg);
    }

    private void mostrarMensajeError(String msg) {
        lblMensajeEstado.getStyleClass().removeAll("barra-estado-ok", "texto-secundario");
        if (!lblMensajeEstado.getStyleClass().contains("barra-estado-error")) {
            lblMensajeEstado.getStyleClass().add("barra-estado-error");
        }
        lblMensajeEstado.setText(msg);
    }
}