package cl.duoc.tiendadiscos.repository;

import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.Cliente;

import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDao;
    private final DiscoDAO discoDao;

    public ClienteRepository(ClienteDAO clienteDao, DiscoDAO discoDao) {
        this.clienteDao = clienteDao;
        this.discoDao = discoDao;
    }

    public List<Cliente> listar() throws PersistenciaException {
        return clienteDao.obtenerTodos();
    }

    public void registrar(Cliente cliente) throws PersistenciaException {
        validarRutUnico(cliente);
        clienteDao.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        validarRutUnico(cliente);
        clienteDao.actualizar(cliente);
    }

    public void eliminar(Cliente cliente) throws PersistenciaException {
        if (discoDao.contarPorCliente(cliente.getId()) > 0) {
            throw new IllegalArgumentException("No se puede eliminar a " + cliente.getNombre()
                    + " porque tiene discos registrados a su nombre.");
        }
        clienteDao.eliminar(cliente.getId());
    }

    private void validarRutUnico(Cliente cliente) throws PersistenciaException {
        if (clienteDao.existeRut(cliente.getRut(), cliente.getId())) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
    }
}
