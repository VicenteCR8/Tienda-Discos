package cl.duoc.tiendadiscos.model;

public class Cliente {

    public static final int MAX_DISCOS_SIN_ENTREGAR = 3;

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().toUpperCase().matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9, sin puntos.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
