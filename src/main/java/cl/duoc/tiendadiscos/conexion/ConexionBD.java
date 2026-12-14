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

    private static final String DRIVER = "org.sqlite.JDBC";
    private static final String URL = "jdbc:sqlite:" + CARPETA_APP.resolve("tiendadiscos.db");

    private static final String CREAR_TABLA_CLIENTES = """
            CREATE TABLE IF NOT EXISTS clientes (
                id INTEGER PRIMARY KEY,
                rut TEXT NOT NULL UNIQUE,
                nombre TEXT NOT NULL,
                telefono TEXT NOT NULL,
                CHECK (id > 0),
                CHECK (length(trim(nombre)) > 0),
                CHECK (length(telefono) = 9)
            )
            """;

    private static final String CREAR_TABLA_DISCOS = """
            CREATE TABLE IF NOT EXISTS discos (
                codigo TEXT PRIMARY KEY,
                tipo TEXT NOT NULL,
                cancion TEXT NOT NULL,
                artista TEXT NOT NULL,
                anio_lanzamiento INTEGER NOT NULL,
                estado TEXT NOT NULL,
                cliente_id INTEGER NOT NULL,
                imagen TEXT NOT NULL,
                sello TEXT,
                edicion_limitada INTEGER,
                firmado INTEGER,
                cantidad_discos INTEGER,
                edicion TEXT,
                FOREIGN KEY (cliente_id) REFERENCES clientes(id),
                CHECK (codigo GLOB 'VN-[0-9][0-9][0-9][0-9]' OR codigo GLOB 'CD-[0-9][0-9][0-9][0-9]'),
                CHECK (tipo IN ('Vinilo', 'CD')),
                CHECK (anio_lanzamiento BETWEEN 1950 AND 2026),
                CHECK (estado IN ('Reservado', 'Pagado', 'Entregado')),
                CHECK (edicion_limitada IN (0, 1)),
                CHECK (firmado IN (0, 1)),
                CHECK (cantidad_discos BETWEEN 1 AND 4),
                CHECK (edicion IN ('Estándar', 'Deluxe', 'Remasterizada'))
            )
            """;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de SQLite.", e);
        }

        Connection conexion = DriverManager.getConnection(URL);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            cerrar(conexion);
            throw e;
        }
        return conexion;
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
        try (Connection conexion = getConnection();
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute(CREAR_TABLA_CLIENTES);
            sentencia.execute(CREAR_TABLA_DISCOS);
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
