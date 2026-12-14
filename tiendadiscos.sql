-- Base de datos SQLite de Disquería Surco (archivo tiendadiscos.db).
-- La app crea las tablas y carga estos datos sola si la base está vacía.
-- Para dejarla como al principio: abrir tiendadiscos.db en DB Browser for SQLite
-- y ejecutar este script en la pestaña "Ejecutar SQL".

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS discos;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id INTEGER PRIMARY KEY,
    rut TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    CHECK (id > 0),
    CHECK (length(trim(nombre)) > 0),
    CHECK (length(telefono) = 9)
);

CREATE TABLE discos (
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
);

INSERT INTO clientes (id, rut, nombre, telefono) VALUES
(1, '19876543-2', 'Camila Rojas', '987654321'),
(2, '20123456-K', 'Matías Soto', '912345678'),
(3, '18765432-1', 'Javiera Muñoz', '956781234');

INSERT INTO discos (codigo, tipo, cancion, artista, anio_lanzamiento, estado, cliente_id, imagen,
                    sello, edicion_limitada, firmado, cantidad_discos, edicion) VALUES
('VN-0001', 'Vinilo', 'Bohemian Rhapsody', 'Queen', 1975, 'Entregado', 1, 'VN-0001.png', 'EMI', 1, 1, NULL, NULL),
('VN-0002', 'Vinilo', 'Imagine', 'John Lennon', 1971, 'Pagado', 1, 'VN-0002.png', 'Apple Records', 0, 0, NULL, NULL),
('VN-0003', 'Vinilo', 'Come Together', 'The Beatles', 1969, 'Reservado', 3, 'VN-0003.png', 'Apple Records', 0, 0, NULL, NULL),
('VN-0004', 'Vinilo', 'Billie Jean', 'Michael Jackson', 1983, 'Reservado', 1, 'VN-0004.png', 'Epic Records', 1, 0, NULL, NULL),
('CD-0001', 'CD', 'Thriller', 'Michael Jackson', 1982, 'Reservado', 2, 'CD-0001.png', NULL, NULL, NULL, 1, 'Estándar'),
('CD-0002', 'CD', 'Karma Police', 'Radiohead', 1997, 'Pagado', 2, 'CD-0002.png', NULL, NULL, NULL, 2, 'Deluxe'),
('CD-0003', 'CD', 'Come As You Are', 'Nirvana', 1992, 'Reservado', 1, 'CD-0003.png', NULL, NULL, NULL, 1, 'Remasterizada'),
('CD-0004', 'CD', 'Wonderwall', 'Oasis', 1995, 'Entregado', 3, 'CD-0004.png', NULL, NULL, NULL, 1, 'Estándar');
