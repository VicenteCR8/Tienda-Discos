package cl.duoc.tiendadiscos.repository;

import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Disco;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class DiscoRepository {

    private final DiscoDAO discoDao;
    private final ClienteDAO clienteDao;
    private final ImagenRepository imagenRepository = new ImagenRepository();

    public DiscoRepository(DiscoDAO discoDao, ClienteDAO clienteDao) {
        this.discoDao = discoDao;
        this.clienteDao = clienteDao;
    }

    public List<Disco> listar() throws PersistenciaException {
        List<Cliente> clientes = clienteDao.obtenerTodos();
        return discoDao.obtenerTodos(clientes);
    }

    public void registrar(Disco disco, File portada) throws PersistenciaException {
        if (portada == null) {
            throw new IllegalArgumentException("Selecciona una portada para el disco.");
        }
        if (discoDao.existeCodigo(disco.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un disco con el código " + disco.getCodigo()
                    + ". Usa otro código.");
        }
        validarLimiteCliente(disco.getCliente());
        validarCapacidad(disco);

        disco.setImagen(imagenRepository.guardar(disco.getCodigo(), portada));
        try {
            discoDao.insertar(disco);
        } catch (PersistenciaException e) {
            imagenRepository.eliminar(disco.getImagen());
            throw e;
        }
    }

    public void actualizar(Disco disco, Cliente clienteAnterior, File portadaNueva) throws PersistenciaException {
        if (!disco.sePuedeModificar()) {
            throw new IllegalArgumentException("El disco " + disco.getCodigo() + " ya fue entregado y no se puede editar.");
        }
        if (disco.getCliente().getId() != clienteAnterior.getId()) {
            validarLimiteCliente(disco.getCliente());
        }

        if (portadaNueva != null) {
            String anterior = disco.getImagen();
            disco.setImagen(imagenRepository.guardar(disco.getCodigo(), portadaNueva));
            if (!anterior.equals(disco.getImagen())) {
                imagenRepository.eliminar(anterior);
            }
        }
        discoDao.actualizar(disco);
    }

    public void avanzarEstado(Disco disco) throws PersistenciaException {
        disco.avanzarEstado();
        discoDao.actualizar(disco);
    }

    public void eliminar(Disco disco) throws PersistenciaException {
        if (!disco.sePuedeModificar()) {
            throw new IllegalArgumentException("El disco " + disco.getCodigo() + " ya fue entregado y no se puede eliminar.");
        }
        discoDao.eliminar(disco.getCodigo());
        imagenRepository.eliminar(disco.getImagen());
    }

    public Path obtenerPortada(Disco disco) {
        return imagenRepository.obtener(disco.getImagen());
    }

    private void validarLimiteCliente(Cliente cliente) throws PersistenciaException {
        if (discoDao.contarNoEntregados(cliente) >= Cliente.MAX_DISCOS_SIN_ENTREGAR) {
            throw new IllegalArgumentException(cliente.getNombre() + " ya tiene "
                    + Cliente.MAX_DISCOS_SIN_ENTREGAR + " discos sin entregar. Debe retirar uno antes de reservar otro.");
        }
    }

    private void validarCapacidad(Disco disco) throws PersistenciaException {
        if (discoDao.contarNoEntregados(disco.getTipo()) >= disco.getCapacidadMaxima()) {
            throw new IllegalArgumentException("La tienda ya tiene " + disco.getCapacidadMaxima() + " discos de tipo "
                    + disco.getTipo() + " sin entregar, que es su capacidad máxima.");
        }
    }
}
