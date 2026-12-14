package cl.duoc.tiendadiscos.dao.impl;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.CD;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Disco;
import cl.duoc.tiendadiscos.model.Vinilo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiscoDAOImpl implements DiscoDAO {

    @Override
    public List<Disco> obtenerTodos(List<Cliente> clientes) throws PersistenciaException {

        String sql = "SELECT * FROM discos ORDER BY codigo";
        List<Disco> discos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                discos.add(crearDisco(resultado, clientes));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los discos de la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un disco con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }

        return discos;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {

        String sql = "SELECT COUNT(*) AS total FROM discos WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            return leerTotal(sentencia) > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible revisar el código " + codigo + ".", e);
        }
    }

    @Override
    public void insertar(Disco disco) throws PersistenciaException {

        String sql = "INSERT INTO discos (tipo, cancion, artista, anio_lanzamiento, estado, cliente_id, imagen, "
                + "sello, edicion_limitada, firmado, cantidad_discos, edicion, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarDatos(sentencia, disco);
            sentencia.setString(13, disco.getCodigo());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el disco " + disco.getCodigo() + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el disco " + disco.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Disco disco) throws PersistenciaException {

        String sql = "UPDATE discos SET tipo = ?, cancion = ?, artista = ?, anio_lanzamiento = ?, estado = ?, "
                + "cliente_id = ?, imagen = ?, sello = ?, edicion_limitada = ?, firmado = ?, "
                + "cantidad_discos = ?, edicion = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarDatos(sentencia, disco);
            sentencia.setString(13, disco.getCodigo());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el disco " + disco.getCodigo() + " para actualizarlo.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el disco " + disco.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String sql = "DELETE FROM discos WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el disco " + codigo + " para eliminarlo.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el disco " + codigo + ".", e);
        }
    }

    @Override
    public int contarNoEntregados(Cliente cliente) throws PersistenciaException {

        String sql = "SELECT COUNT(*) AS total FROM discos WHERE cliente_id = ? AND estado <> ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cliente.getId());
            sentencia.setString(2, Disco.ENTREGADO);
            return leerTotal(sentencia);

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los discos de " + cliente.getNombre() + ".", e);
        }
    }

    @Override
    public int contarNoEntregados(String tipo) throws PersistenciaException {

        String sql = "SELECT COUNT(*) AS total FROM discos WHERE tipo = ? AND estado <> ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, tipo);
            sentencia.setString(2, Disco.ENTREGADO);
            return leerTotal(sentencia);

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los discos de tipo " + tipo + ".", e);
        }
    }

    @Override
    public int contarPorCliente(int clienteId) throws PersistenciaException {

        String sql = "SELECT COUNT(*) AS total FROM discos WHERE cliente_id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, clienteId);
            return leerTotal(sentencia);

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los discos del cliente.", e);
        }
    }

    private int leerTotal(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            resultado.next();
            return resultado.getInt("total");
        }
    }

    private void asignarDatos(PreparedStatement sentencia, Disco disco) throws SQLException {
        sentencia.setString(1, disco.getTipo());
        sentencia.setString(2, disco.getCancion());
        sentencia.setString(3, disco.getArtista());
        sentencia.setInt(4, disco.getAnioLanzamiento());
        sentencia.setString(5, disco.getEstado());
        sentencia.setInt(6, disco.getCliente().getId());
        sentencia.setString(7, disco.getImagen());

        sentencia.setObject(8, null);
        sentencia.setObject(9, null);
        sentencia.setObject(10, null);
        sentencia.setObject(11, null);
        sentencia.setObject(12, null);

        if (disco instanceof Vinilo) {
            Vinilo vinilo = (Vinilo) disco;
            sentencia.setString(8, vinilo.getSello());
            sentencia.setBoolean(9, vinilo.isEdicionLimitada());
            sentencia.setBoolean(10, vinilo.isFirmado());
        }

        if (disco instanceof CD) {
            CD cd = (CD) disco;
            sentencia.setInt(11, cd.getCantidadDiscos());
            sentencia.setString(12, cd.getEdicion());
        }
    }

    private Disco crearDisco(ResultSet resultado, List<Cliente> clientes) throws SQLException, PersistenciaException {
        String codigo = resultado.getString("codigo");
        String cancion = resultado.getString("cancion");
        String artista = resultado.getString("artista");
        int anio = resultado.getInt("anio_lanzamiento");
        String imagen = resultado.getString("imagen");
        Cliente cliente = buscarCliente(clientes, resultado.getInt("cliente_id"));

        Disco disco;
        if (Vinilo.TIPO.equals(resultado.getString("tipo"))) {
            disco = new Vinilo(codigo, cancion, artista, anio, cliente, imagen,
                    resultado.getString("sello"),
                    resultado.getBoolean("edicion_limitada"),
                    resultado.getBoolean("firmado"));
        } else {
            disco = new CD(codigo, cancion, artista, anio, cliente, imagen,
                    resultado.getInt("cantidad_discos"),
                    resultado.getString("edicion"));
        }
        disco.setEstado(resultado.getString("estado"));
        return disco;
    }

    private Cliente buscarCliente(List<Cliente> clientes, int clienteId) throws PersistenciaException {
        for (Cliente cliente : clientes) {
            if (cliente.getId() == clienteId) {
                return cliente;
            }
        }
        throw new PersistenciaException("No se encontró el cliente con id " + clienteId + ".");
    }
}
