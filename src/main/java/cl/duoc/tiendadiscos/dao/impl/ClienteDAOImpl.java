package cl.duoc.tiendadiscos.dao.impl;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {

        String sql = "SELECT * FROM clientes ORDER BY id";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Cliente cliente = new Cliente(
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("telefono"));
                cliente.setId(resultado.getInt("id"));
                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los clientes de la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un cliente con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }

        return clientes;
    }

    @Override
    public boolean existeRut(String rut, int idExcluido) throws PersistenciaException {

        String sql = "SELECT COUNT(*) AS total FROM clientes WHERE rut = ? AND id <> ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);
            sentencia.setInt(2, idExcluido);

            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt("total") > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible revisar el RUT " + rut + ".", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {

        String sqlId = "SELECT IFNULL(MAX(id), 0) + 1 AS siguiente FROM clientes";
        String sql = "INSERT INTO clientes (id, rut, nombre, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consultaId = conexion.prepareStatement(sqlId);
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            int id;
            try (ResultSet resultado = consultaId.executeQuery()) {
                resultado.next();
                id = resultado.getInt("siguiente");
            }

            sentencia.setInt(1, id);
            sentencia.setString(2, cliente.getRut());
            sentencia.setString(3, cliente.getNombre());
            sentencia.setString(4, cliente.getTelefono());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar a " + cliente.getNombre() + ".");
            }
            cliente.setId(id);

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar a " + cliente.getNombre() + ".", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {

        String sql = "UPDATE clientes SET rut = ?, nombre = ?, telefono = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setInt(4, cliente.getId());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró a " + cliente.getNombre() + " para actualizarlo.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar a " + cliente.getNombre() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM clientes WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente para eliminarlo.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el cliente.", e);
        }
    }
}
