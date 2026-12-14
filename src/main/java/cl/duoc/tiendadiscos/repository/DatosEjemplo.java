package cl.duoc.tiendadiscos.repository;

import cl.duoc.tiendadiscos.dao.ClienteDAO;
import cl.duoc.tiendadiscos.dao.DiscoDAO;
import cl.duoc.tiendadiscos.dao.PersistenciaException;
import cl.duoc.tiendadiscos.model.CD;
import cl.duoc.tiendadiscos.model.Cliente;
import cl.duoc.tiendadiscos.model.Disco;
import cl.duoc.tiendadiscos.model.Vinilo;

public class DatosEjemplo {

    private final ClienteDAO clienteDao;
    private final DiscoDAO discoDao;

    public DatosEjemplo(ClienteDAO clienteDao, DiscoDAO discoDao) {
        this.clienteDao = clienteDao;
        this.discoDao = discoDao;
    }

    public boolean cargarSiEstaVacia() throws PersistenciaException {
        if (!clienteDao.obtenerTodos().isEmpty()) {
            return false;
        }

        Cliente camila = new Cliente("19876543-2", "Camila Rojas", "987654321");
        Cliente matias = new Cliente("20123456-K", "Matías Soto", "912345678");
        Cliente javiera = new Cliente("18765432-1", "Javiera Muñoz", "956781234");
        clienteDao.insertar(camila);
        clienteDao.insertar(matias);
        clienteDao.insertar(javiera);

        guardar(new Vinilo("VN-0001", "Bohemian Rhapsody", "Queen", 1975, camila, "VN-0001.png",
                "EMI", true, true), Disco.ENTREGADO);
        guardar(new Vinilo("VN-0002", "Imagine", "John Lennon", 1971, camila, "VN-0002.png",
                "Apple Records", false, false), Disco.PAGADO);
        guardar(new Vinilo("VN-0003", "Come Together", "The Beatles", 1969, javiera, "VN-0003.png",
                "Apple Records", false, false), Disco.RESERVADO);
        guardar(new Vinilo("VN-0004", "Billie Jean", "Michael Jackson", 1983, camila, "VN-0004.png",
                "Epic Records", true, false), Disco.RESERVADO);
        guardar(new CD("CD-0001", "Thriller", "Michael Jackson", 1982, matias, "CD-0001.png",
                1, CD.ESTANDAR), Disco.RESERVADO);
        guardar(new CD("CD-0002", "Karma Police", "Radiohead", 1997, matias, "CD-0002.png",
                2, CD.DELUXE), Disco.PAGADO);
        guardar(new CD("CD-0003", "Come As You Are", "Nirvana", 1992, camila, "CD-0003.png",
                1, CD.REMASTERIZADA), Disco.RESERVADO);
        guardar(new CD("CD-0004", "Wonderwall", "Oasis", 1995, javiera, "CD-0004.png",
                1, CD.ESTANDAR), Disco.ENTREGADO);
        return true;
    }

    private void guardar(Disco disco, String estado) throws PersistenciaException {
        disco.setEstado(estado);
        discoDao.insertar(disco);
    }
}
