package com.example.skullcrusher.conexion;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    // Ruta portable: crea skullcrusher.db en la carpeta desde donde se ejecute la app
    private static final String RUTA_BD = Paths.get(System.getProperty("user.dir"), "skullcrusher.db").toString();
    private static final String URL = "jdbc:sqlite:" + RUTA_BD;

    // Bloque estático: se ejecuta una sola vez al cargar la clase y crea las tablas si no existen
    static {
        inicializarBaseDeDatos();
    }

    private static void inicializarBaseDeDatos() {
        String sqlClientes = """
                CREATE TABLE IF NOT EXISTS clientes (
                    rut TEXT PRIMARY KEY,
                    nombre_completo TEXT NOT NULL,
                    telefono TEXT NOT NULL
                );
                """;

        String sqlMotos = """
                CREATE TABLE IF NOT EXISTS motos (
                    codigo TEXT PRIMARY KEY,
                    tipo TEXT NOT NULL,
                    marca TEXT NOT NULL,
                    modelo TEXT NOT NULL,
                    anio INTEGER NOT NULL,
                    cilindrada INTEGER NOT NULL,
                    precio_base REAL NOT NULL,
                    estado TEXT NOT NULL,
                    velocidad_maxima INTEGER,
                    tiene_abs_pro INTEGER,
                    tipo_manillar TEXT,
                    tiene_alforjas_cuero INTEGER,
                    ruta_imagen TEXT,
                    ruta_audio TEXT,
                    rut_cliente TEXT NOT NULL,
                    FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
                );
                """;

        try (Connection conn = obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlClientes);
            stmt.execute(sqlMotos);
        } catch (SQLException e) {
            System.err.println("Error al inicializar las tablas de SQLite: " + e.getMessage());
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        // En SQLite las claves foráneas vienen desactivadas por defecto; aquí las activamos
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}