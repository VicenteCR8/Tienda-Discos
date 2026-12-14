package cl.duoc.tiendadiscos.model;

public class CD extends Disco implements Coleccionable {

    public static final String TIPO = "CD";
    public static final String PREFIJO = "CD";
    public static final int CAPACIDAD_MAXIMA = 10;

    public static final String ESTANDAR = "Estándar";
    public static final String DELUXE = "Deluxe";
    public static final String REMASTERIZADA = "Remasterizada";

    public static final int MINIMO_DISCOS = 1;
    public static final int MAXIMO_DISCOS = 4;

    private static final double PRECIO_BASE = 12000;
    private static final double RECARGO_VARIOS_DISCOS = 0.25;
    private static final double RECARGO_DELUXE = 3000;

    private int cantidadDiscos;
    private String edicion;

    public CD(String codigo, String cancion, String artista, int anioLanzamiento, Cliente cliente,
              String imagen, int cantidadDiscos, String edicion) {
        super(codigo, cancion, artista, anioLanzamiento, cliente, imagen);
        setCantidadDiscos(cantidadDiscos);
        setEdicion(edicion);
    }

    public int getCantidadDiscos() {
        return cantidadDiscos;
    }

    public void setCantidadDiscos(int cantidadDiscos) {
        if (cantidadDiscos < MINIMO_DISCOS || cantidadDiscos > MAXIMO_DISCOS) {
            throw new IllegalArgumentException("La cantidad de discos de un CD debe estar entre "
                    + MINIMO_DISCOS + " y " + MAXIMO_DISCOS + ".");
        }
        this.cantidadDiscos = cantidadDiscos;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        if (!ESTANDAR.equals(edicion) && !DELUXE.equals(edicion) && !REMASTERIZADA.equals(edicion)) {
            throw new IllegalArgumentException("Elige la edición del CD: Estándar, Deluxe o Remasterizada.");
        }
        this.edicion = edicion;
    }

    @Override
    public boolean esDeColeccion() {
        return DELUXE.equals(edicion);
    }

    @Override
    protected String getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE;
        if (cantidadDiscos > 1) {
            precio += PRECIO_BASE * RECARGO_VARIOS_DISCOS;
        }
        if (DELUXE.equals(edicion)) {
            precio += RECARGO_DELUXE;
        }
        return precio;
    }
}
