package com.example.skullcrusher.dao;

import com.example.skullcrusher.exception.PersistenciaException;
import com.example.skullcrusher.model.Moto;

import java.util.List;
import java.util.Optional;

public interface MotoDAO {

    List<Moto> listarTodas() throws PersistenciaException;

    Optional<Moto> buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Moto moto) throws PersistenciaException;

    void actualizar(Moto moto) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
