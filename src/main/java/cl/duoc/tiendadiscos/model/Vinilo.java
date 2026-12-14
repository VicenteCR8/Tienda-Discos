package cl.duoc.tiendadiscos.model;

public class Vinilo extends Disco implements Coleccionable {

    public static final String TIPO = "Vinilo";
    public static final String PREFIJO = "VN";
    public static final int CAPACIDAD_MAXIMA = 5;
    public static final int LARGO_MAXIMO_SELLO = 40;

    private static final double PRECIO_BASE = 25000;
    private static final double RECARGO_EDICION_LIMITADA = 0.3;

    private String sello;
    private boolean edicionLimitada;
    private boolean firmado;

    public Vinilo(String codigo, String cancion, String artista, int anioLanzamiento, Cliente cliente,
                  String imagen, String sello, boolean edicionLimitada, boolean firmado) {
        super(codigo, cancion, artista, anioLanzamiento, cliente, imagen);
        setSello(sello);
        this.edicionLimitada = edicionLimitada;
        this.firmado = firmado;
    }

    public String getSello() {
        return sello;
    }

    public void setSello(String sello) {
        if (sello == null || sello.isBlank()) {
            throw new IllegalArgumentException("El sello discográfico no puede estar vacío.");
        }
        if (sello.trim().length() > LARGO_MAXIMO_SELLO) {
            throw new IllegalArgumentException("El sello discográfico puede tener como máximo "
                    + LARGO_MAXIMO_SELLO + " caracteres.");
        }
        this.sello = sello.trim();
    }

    public boolean isEdicionLimitada() {
        return edicionLimitada;
    }

    public void setEdicionLimitada(boolean edicionLimitada) {
        this.edicionLimitada = edicionLimitada;
    }

    public boolean isFirmado() {
        return firmado;
    }

    public void setFirmado(boolean firmado) {
        this.firmado = firmado;
    }

    @Override
    public boolean esDeColeccion() {
        return edicionLimitada || firmado;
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
        if (edicionLimitada) {
            precio += PRECIO_BASE * RECARGO_EDICION_LIMITADA;
        }
        return precio;
    }
}
