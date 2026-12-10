package cl.duoc.ecoruta.repository;

import cl.duoc.ecoruta.dao.ClienteDAO;
import cl.duoc.ecoruta.dao.ExcursionDAO;
import cl.duoc.ecoruta.dao.PersistenciaException;
import cl.duoc.ecoruta.model.Cliente;
import cl.duoc.ecoruta.model.Excursion;
import cl.duoc.ecoruta.validacion.ValidacionException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Repositorio central que coordina las reglas de negocio, colecciones observables
 * y el acceso a los DAO de excursiones y clientes.
 */
public class EcoRutaRepository {

    private final ExcursionDAO excursionDao;
    private final ClienteDAO clienteDao;

    private final ObservableList<Excursion> excursiones = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public EcoRutaRepository(ExcursionDAO excursionDao, ClienteDAO clienteDao) {
        this.excursionDao = excursionDao;
        this.clienteDao = clienteDao;
    }

    public ObservableList<Excursion> getExcursiones() {
        return excursiones;
    }

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    /**
     * Sincroniza las colecciones en memoria con los registros actuales de la base de datos.
     */
    public void cargarDatos() throws PersistenciaException {
        clientes.setAll(clienteDao.listarTodos());
        excursiones.setAll(excursionDao.listarTodas());
    }

    /**
     * Valida y registra una nueva excursión junto con su cliente asociado.
     */
    public void registrarExcursion(Excursion excursion, boolean clienteEsNuevo)
            throws ValidacionException, PersistenciaException {
        if (excursionDao.buscarPorCodigo(excursion.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una excursión con el código "
                    + excursion.getCodigo() + ". El código no puede repetirse.");
        }
        asegurarCliente(excursion.getCliente(), clienteEsNuevo);
        excursionDao.insertar(excursion);
        cargarDatos();
    }

    /**
     * Valida y actualiza los datos de una excursión existente.
     */
    public void actualizarExcursion(Excursion excursion, boolean clienteEsNuevo)
            throws ValidacionException, PersistenciaException {
        if (excursionDao.buscarPorCodigo(excursion.getCodigo()) == null) {
            throw new ValidacionException("La excursión " + excursion.getCodigo()
                    + " ya no existe en la base de datos.");
        }
        asegurarCliente(excursion.getCliente(), clienteEsNuevo);
        excursionDao.actualizar(excursion);
        cargarDatos();
    }

    /**
     * Elimina una excursión por su código y actualiza las listas en memoria.
     */
    public void eliminarExcursion(Excursion excursion) throws PersistenciaException {
        excursionDao.eliminar(excursion.getCodigo());
        cargarDatos();
    }

    private void asegurarCliente(Cliente cliente, boolean esNuevo)
            throws ValidacionException, PersistenciaException {
        boolean existe = clienteDao.buscarPorRut(cliente.getRut()) != null;
        if (esNuevo) {
            if (existe) {
                throw new ValidacionException("Ya existe un cliente con el RUT " + cliente.getRut()
                        + ". Selecciónelo de la lista de clientes registrados.");
            }
            clienteDao.insertar(cliente);
        } else if (!existe) {
            throw new ValidacionException("El cliente con RUT " + cliente.getRut()
                    + " no está registrado.");
        }
    }
}