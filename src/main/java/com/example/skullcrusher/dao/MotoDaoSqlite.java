package com.example.skullcrusher.dao;

import com.example.skullcrusher.conexion.ConexionBD;
import com.example.skullcrusher.exception.PersistenciaException;
import com.example.skullcrusher.model.Cliente;
import com.example.skullcrusher.model.EstadoMoto;
import com.example.skullcrusher.model.Moto;
import com.example.skullcrusher.model.MotoChopper;
import com.example.skullcrusher.model.MotoDeportiva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MotoDaoSqlite implements MotoDAO {

    private static final String SQL_UPSERT_CLIENTE = """
            INSERT INTO clientes (rut, nombre_completo, telefono)
            VALUES (?, ?, ?)
            ON CONFLICT(rut) DO UPDATE SET
                nombre_completo = excluded.nombre_completo,
                telefono = excluded.telefono;
            """;

    private static final String SQL_SELECT_BASE = """
            SELECT m.codigo, m.tipo, m.marca, m.modelo, m.anio, m.cilindrada,
                   m.precio_base, m.estado, m.velocidad_maxima, m.tiene_abs_pro,
                   m.tipo_manillar, m.tiene_alforjas_cuero, m.ruta_imagen, m.ruta_audio,
                   c.rut, c.nombre_completo, c.telefono
            FROM motos m
            INNER JOIN clientes c ON m.rut_cliente = c.rut
            """;

    @Override
    public List<Moto> listarTodas() throws PersistenciaException {
        List<Moto> lista = new ArrayList<>();
        String sql = SQL_SELECT_BASE + " ORDER BY m.codigo ASC;";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearMoto(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las motocicletas desde SQLite: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Moto> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_SELECT_BASE + " WHERE m.codigo = ?;";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearMoto(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la motocicleta " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Moto moto) throws PersistenciaException {
        String sqlInsertMoto = """
                INSERT INTO motos (
                    codigo, tipo, marca, modelo, anio, cilindrada, precio_base, estado,
                    velocidad_maxima, tiene_abs_pro, tipo_manillar, tiene_alforjas_cuero,
                    ruta_imagen, ruta_audio, rut_cliente
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarCliente(conn, moto.getCliente());

                try (PreparedStatement ps = conn.prepareStatement(sqlInsertMoto)) {
                    cargarParametrosMoto(ps, moto, true);
                    int filasAfectadas = ps.executeUpdate();
                    if (filasAfectadas == 0) {
                        throw new PersistenciaException("No se pudo registrar la motocicleta en la base de datos.");
                    }
                }
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la motocicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Moto moto) throws PersistenciaException {
        String sqlUpdateMoto = """
                UPDATE motos SET
                    tipo = ?, marca = ?, modelo = ?, anio = ?, cilindrada = ?,
                    precio_base = ?, estado = ?, velocidad_maxima = ?, tiene_abs_pro = ?,
                    tipo_manillar = ?, tiene_alforjas_cuero = ?, ruta_imagen = ?,
                    ruta_audio = ?, rut_cliente = ?
                WHERE codigo = ?;
                """;

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarCliente(conn, moto.getCliente());

                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateMoto)) {
                    cargarParametrosMoto(ps, moto, false);
                    int filasAfectadas = ps.executeUpdate();
                    if (filasAfectadas == 0) {
                        throw new PersistenciaException("No se encontró la motocicleta " + moto.getCodigo() + " para actualizar.");
                    }
                }
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la motocicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sqlDelete = "DELETE FROM motos WHERE codigo = ?;";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlDelete)) {

            ps.setString(1, codigo.trim().toUpperCase());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró la motocicleta " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la motocicleta: " + e.getMessage(), e);
        }
    }

    private void guardarOActualizarCliente(Connection conn, Cliente cliente) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPSERT_CLIENTE)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    private void cargarParametrosMoto(PreparedStatement ps, Moto moto, boolean esInsert) throws SQLException {
        int idx = 1;
        if (esInsert) {
            ps.setString(idx++, moto.getCodigo());
        }
        ps.setString(idx++, moto.getTipo());
        ps.setString(idx++, moto.getMarca());
        ps.setString(idx++, moto.getModelo());
        ps.setInt(idx++, moto.getAnio());
        ps.setInt(idx++, moto.getCilindrada());
        ps.setDouble(idx++, moto.getPrecioBase());
        ps.setString(idx++, moto.getEstado().getEtiqueta());

        if (moto instanceof MotoDeportiva deportiva) {
            ps.setInt(idx++, deportiva.getVelocidadMaxima());
            ps.setInt(idx++, deportiva.isTieneAbsPro() ? 1 : 0);
            ps.setNull(idx++, Types.VARCHAR);
            ps.setNull(idx++, Types.INTEGER);
        } else if (moto instanceof MotoChopper chopper) {
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.INTEGER);
            ps.setString(idx++, chopper.getTipoManillar());
            ps.setInt(idx++, chopper.isTieneAlforjasCuero() ? 1 : 0);
        }

        ps.setString(idx++, moto.getRutaImagen());
        ps.setString(idx++, moto.getRutaAudio());
        ps.setString(idx++, moto.getCliente().getRut());

        if (!esInsert) {
            ps.setString(idx, moto.getCodigo());
        }
    }

    private Moto mapearMoto(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        int cilindrada = rs.getInt("cilindrada");
        double precioBase = rs.getDouble("precio_base");
        EstadoMoto estado = EstadoMoto.desdeTexto(rs.getString("estado"));
        String rutaImagen = rs.getString("ruta_imagen");
        String rutaAudio = rs.getString("ruta_audio");

        if (MotoDeportiva.TIPO.equalsIgnoreCase(tipo)) {
            int velocidadMaxima = rs.getInt("velocidad_maxima");
            boolean tieneAbsPro = rs.getInt("tiene_abs_pro") == 1;
            return new MotoDeportiva(codigo, marca, modelo, anio, cilindrada, precioBase,
                    estado, rutaImagen, rutaAudio, cliente, velocidadMaxima, tieneAbsPro);
        } else {
            String tipoManillar = rs.getString("tipo_manillar");
            boolean tieneAlforjasCuero = rs.getInt("tiene_alforjas_cuero") == 1;
            return new MotoChopper(codigo, marca, modelo, anio, cilindrada, precioBase,
                    estado, rutaImagen, rutaAudio, cliente, tipoManillar, tieneAlforjasCuero);
        }
    }
}