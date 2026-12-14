DROP DATABASE IF EXISTS tiendadiscos;
CREATE DATABASE tiendadiscos;
USE tiendadiscos;

CREATE TABLE clientes (
    id INT PRIMARY KEY,
    rut VARCHAR(10) NOT NULL UNIQUE,
    nombre VARCHAR(80) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CHECK (id > 0),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CHECK (CHAR_LENGTH(telefono) = 9)
);

CREATE TABLE discos (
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
);

INSERT INTO clientes (id, rut, nombre, telefono) VALUES
(1, '19876543-2', 'Camila Rojas', '987654321'),
(2, '20123456-K', 'Matías Soto', '912345678'),
(3, '18765432-1', 'Javiera Muñoz', '956781234');

INSERT INTO discos (codigo, tipo, cancion, artista, anio_lanzamiento, estado, cliente_id, imagen,
                    sello, edicion_limitada, firmado, cantidad_discos, edicion) VALUES
('VN-0001', 'Vinilo', 'Bohemian Rhapsody', 'Queen', 1975, 'Entregado', 1, 'VN-0001.png', 'EMI', TRUE, TRUE, NULL, NULL),
('VN-0002', 'Vinilo', 'Imagine', 'John Lennon', 1971, 'Pagado', 1, 'VN-0002.png', 'Apple Records', FALSE, FALSE, NULL, NULL),
('VN-0003', 'Vinilo', 'Come Together', 'The Beatles', 1969, 'Reservado', 3, 'VN-0003.png', 'Apple Records', FALSE, FALSE, NULL, NULL),
('VN-0004', 'Vinilo', 'Billie Jean', 'Michael Jackson', 1983, 'Reservado', 1, 'VN-0004.png', 'Epic Records', TRUE, FALSE, NULL, NULL),
('CD-0001', 'CD', 'Thriller', 'Michael Jackson', 1982, 'Reservado', 2, 'CD-0001.png', NULL, NULL, NULL, 1, 'Estándar'),
('CD-0002', 'CD', 'Karma Police', 'Radiohead', 1997, 'Pagado', 2, 'CD-0002.png', NULL, NULL, NULL, 2, 'Deluxe'),
('CD-0003', 'CD', 'Come As You Are', 'Nirvana', 1992, 'Reservado', 1, 'CD-0003.png', NULL, NULL, NULL, 1, 'Remasterizada'),
('CD-0004', 'CD', 'Wonderwall', 'Oasis', 1995, 'Entregado', 3, 'CD-0004.png', NULL, NULL, NULL, 1, 'Estándar');
