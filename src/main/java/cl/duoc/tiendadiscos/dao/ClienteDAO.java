package cl.duoc.tiendadiscos.dao;

import cl.duoc.tiendadiscos.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    boolean existeRut(String rut, int idExcluido) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
 
  
  
