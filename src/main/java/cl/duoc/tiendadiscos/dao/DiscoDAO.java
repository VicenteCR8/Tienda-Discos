package cl.duoc.tiendadiscos.dao;

import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Disco;

import java.util.List;

public interface DiscoDAO {

    List<Disco> obtenerTodos(List<Cliente> clientes) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(Disco disco) throws PersistenciaException;

    void actualizar(Disco disco) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    int contarNoEntregados(Cliente cliente) throws PersistenciaException;

    int contarNoEntregados(String tipo) throws PersistenciaException;

    int contarPorCliente(int clienteId) throws PersistenciaException;
}
