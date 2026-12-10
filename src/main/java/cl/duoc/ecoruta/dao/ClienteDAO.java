package cl.duoc.ecoruta.dao;

import cl.duoc.ecoruta.model.Cliente;

import java.util.List;

/** Contrato de acceso a datos de clientes. */
public interface ClienteDAO {

    void insertar(Cliente cliente) throws PersistenciaException;

    /** Devuelve el cliente o null si no existe. */
    Cliente buscarPorRut(String rut) throws PersistenciaException;

    List<Cliente> listarTodos() throws PersistenciaException;
}
