package com.example.skullcrusher.repository;

import com.example.skullcrusher.dao.MotoDAO;
import com.example.skullcrusher.exception.PersistenciaException;
import com.example.skullcrusher.model.EstadoMoto;
import com.example.skullcrusher.model.Moto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MotoRepository {

    private final MotoDAO motoDAO;
    private final List<Moto> cacheMotos;

    public MotoRepository(MotoDAO motoDAO) {
        if (motoDAO == null) {
            throw new IllegalArgumentException("La implementación de MotoDAO no puede ser nula.");
        }
        this.motoDAO = motoDAO;
        this.cacheMotos = new ArrayList<>();
    }

    public List<Moto> obtenerTodas() throws PersistenciaException {
        List<Moto> desdeBd = motoDAO.listarTodas();
        cacheMotos.clear();
        cacheMotos.addAll(desdeBd);
        return Collections.unmodifiableList(cacheMotos);
    }

    public Optional<Moto> buscarPorCodigo(String codigo) throws PersistenciaException {
        return motoDAO.buscarPorCodigo(codigo);
    }

    public void registrarMoto(Moto moto) throws PersistenciaException {
        if (motoDAO.buscarPorCodigo(moto.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una motocicleta registrada con el código " + moto.getCodigo() + ".");
        }
        motoDAO.insertar(moto);
        cacheMotos.add(moto);
    }

    public void actualizarMoto(Moto moto) throws PersistenciaException {
        Optional<Moto> existente = motoDAO.buscarPorCodigo(moto.getCodigo());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No existe la motocicleta con código " + moto.getCodigo() + ".");
        }
        if (existente.get().getEstado() == EstadoMoto.VENDIDA) {
            throw new IllegalStateException("Una motocicleta en estado Vendida no puede ser editada.");
        }
        motoDAO.actualizar(moto);
        obtenerTodas();
    }

    public void avanzarEstadoMoto(String codigo) throws PersistenciaException {
        Moto moto = motoDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la motocicleta " + codigo + "."));

        EstadoMoto nuevoEstado = moto.getEstado().siguienteEstado();
        moto.setEstado(nuevoEstado);
        motoDAO.actualizar(moto);
        obtenerTodas();
    }

    public void eliminarMoto(String codigo) throws PersistenciaException {
        Moto moto = motoDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la motocicleta " + codigo + "."));

        if (moto.getEstado() == EstadoMoto.VENDIDA) {
            throw new IllegalStateException("No se puede eliminar una motocicleta que ya fue Vendida.");
        }
        motoDAO.eliminar(codigo);
        cacheMotos.removeIf(m -> m.getCodigo().equalsIgnoreCase(codigo));
    }
}