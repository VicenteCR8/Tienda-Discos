package cl.duoc.tiendadiscos.model;

public abstract class Disco {

    public static final String RESERVADO = "Reservado";
    public static final String PAGADO = "Pagado";
    public static final String ENTREGADO = "Entregado";

    public static final int ANIO_MINIMO = 1950;
    public static final int ANIO_MAXIMO = 2026;

    private String codigo;
    private String cancion;
    private String artista;
    private int anioLanzamiento;
    private String estado;
    private Cliente cliente;
    private String imagen;

    protected Disco(String codigo, String cancion, String artista, int anioLanzamiento,
                    Cliente cliente, String imagen) {
        setCodigo(codigo);
        setCancion(cancion);
        setArtista(artista);
        setAnioLanzamiento(anioLanzamiento);
        setCliente(cliente);
        setImagen(imagen);
        this.estado = RESERVADO;
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        String formato = getPrefijoCodigo() + "-\\d{4}";
        if (codigo == null || !codigo.trim().toUpperCase().matches(formato)) {
            throw new IllegalArgumentException("El código de un " + getTipo() + " debe tener el formato "
                    + getPrefijoCodigo() + "-0000, por ejemplo " + getPrefijoCodigo() + "-0012.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getCancion() {
        return cancion;
    }

    public void setCancion(String cancion) {
        if (cancion == null || cancion.isBlank()) {
            throw new IllegalArgumentException("La canción no puede estar vacía.");
        }
        this.cancion = cancion.trim();
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        if (artista == null || artista.isBlank()) {
            throw new IllegalArgumentException("El artista no puede estar vacío.");
        }
        this.artista = artista.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre "
                    + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!RESERVADO.equals(estado) && !PAGADO.equals(estado) && !ENTREGADO.equals(estado)) {
            throw new IllegalArgumentException("El estado debe ser Reservado, Pagado o Entregado.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona el cliente que reserva el disco.");
        }
        this.cliente = cliente;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        if (imagen == null || imagen.isBlank()) {
            throw new IllegalArgumentException("Selecciona una portada para el disco.");
        }
        this.imagen = imagen.trim();
    }

    public String getSiguienteEstado() {
        switch (estado) {
            case RESERVADO:
                return PAGADO;
            case PAGADO:
                return ENTREGADO;
            default:
                return null;
        }
    }

    public void avanzarEstado() {
        String siguiente = getSiguienteEstado();
        if (siguiente == null) {
            throw new IllegalArgumentException("El disco " + codigo + " ya fue entregado, no puede avanzar más.");
        }
        this.estado = siguiente;
    }

    public boolean sePuedeModificar() {
        return !ENTREGADO.equals(estado);
    }

    protected abstract String getPrefijoCodigo();

    public abstract String getTipo();

    public abstract int getCapacidadMaxima();

    public abstract double calcularPrecio();
}
