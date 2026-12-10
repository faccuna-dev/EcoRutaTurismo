package cl.duoc.ecoruta.dao;

import cl.duoc.ecoruta.model.Excursion;

import java.util.List;

/**
 * Contrato de acceso a datos de excursiones.
 */
public interface ExcursionDAO {

    void insertar(Excursion excursion) throws PersistenciaException;

    void actualizar(Excursion excursion) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    /** Devuelve la excursión o null si no existe. */
    Excursion buscarPorCodigo(String codigo) throws PersistenciaException;

    List<Excursion> listarTodas() throws PersistenciaException;
}