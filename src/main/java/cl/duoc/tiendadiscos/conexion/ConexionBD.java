package cl.duoc.tiendadiscos.conexion;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    public static final Path CARPETA_APP = buscarCarpetaApp();
    public static final Path CARPETA_MEDIA = CARPETA_APP.resolve("media");

    private static final String SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String BASE_DATOS = "tiendadiscos";
    private static final String URL = SERVIDOR + BASE_DATOS;

    private static String usuario = "root";
    private static String contrasena = "root";

    private static final String CREAR_BASE_DATOS = "CREATE DATABASE IF NOT EXISTS " + BASE_DATOS;

    private static final String CREAR_TABLA_CLIENTES = """
            CREATE TABLE IF NOT EXISTS clientes (
                id INT PRIMARY KEY,
                rut VARCHAR(10) NOT NULL UNIQUE,
                nombre VARCHAR(80) NOT NULL,
                telefono CHAR(9) NOT NULL,
                CHECK (id > 0),
                CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
                CHECK (CHAR_LENGTH(telefono) = 9)
            )
            """;

    private static final String CREAR_TABLA_DISCOS = """
            CREATE TABLE IF NOT EXISTS discos (
                codigo CHAR(7) PRIMARY KEY,
                tipo VARCHAR(6) NOT NULL,
                cancion VARCHAR(100) NOT NULL,
                artista VARCHAR(100) NOT NULL,
                anio_lanzamiento INT NOT NULL,
                estado VARCHAR(10) NOT NULL,
                cliente_id INT NOT NULL,
                imagen VARCHAR(100) NOT NULL,
                sello VARCHAR(40),
                edicion_limitada BOOLEAN,
                firmado BOOLEAN,
                cantidad_discos INT,
                edicion VARCHAR(15),
                FOREIGN KEY (cliente_id) REFERENCES clientes(id),
                CHECK (codigo REGEXP '^(VN|CD)-[0-9]{4}$'),
                CHECK (tipo IN ('Vinilo', 'CD')),
                CHECK (anio_lanzamiento BETWEEN 1950 AND 2026),
                CHECK (estado IN ('Reservado', 'Pagado', 'Entregado')),
                CHECK (cantidad_discos BETWEEN 1 AND 4),
                CHECK (edicion IN ('Estándar', 'Deluxe', 'Remasterizada'))
            )
            """;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, usuario, contrasena);
    }

    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.out.println("No fue posible cerrar la conexión: " + e.getMessage());
        }
    }

    public static void crearBaseDeDatos() throws SQLException {
        Connection conexion = null;
        try {
            conexion = DriverManager.getConnection(SERVIDOR, usuario, contrasena);
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute(CREAR_BASE_DATOS);
            }
        } finally {
            cerrar(conexion);
        }

        try (Connection conexionBase = getConnection();
             Statement sentencia = conexionBase.createStatement()) {
            sentencia.execute(CREAR_TABLA_CLIENTES);
            sentencia.execute(CREAR_TABLA_DISCOS);
        }
    }

    public static String getUsuario() {
        return usuario;
    }

    public static void configurar(String nuevoUsuario, String nuevaContrasena) {
        if (nuevoUsuario == null || nuevoUsuario.isBlank()) {
            throw new IllegalArgumentException("Escribe el usuario de MySQL.");
        }
        usuario = nuevoUsuario.trim();
        if (nuevaContrasena == null) {
            contrasena = "";
        } else {
            contrasena = nuevaContrasena;
        }
    }

    private static Path buscarCarpetaApp() {
        String exe = System.getProperty("jpackage.app-path");
        if (exe != null) {
            return Paths.get(exe).getParent().resolve("app");
        }
        return Paths.get("").toAbsolutePath();
    }
}
