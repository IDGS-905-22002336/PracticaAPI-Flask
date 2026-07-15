-- DROP DATABASE IF EXISTS sistema_biblioteca;
CREATE DATABASE sistema_biblioteca;
USE sistema_biblioteca;

CREATE TABLE libros (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    editorial VARCHAR(100),
    anio_publicacion INT NOT NULL,
    disponible BOOLEAN DEFAULT TRUE
);

INSERT INTO libros (titulo, autor, editorial, anio_publicacion, disponible) VALUES
('Perfectos Mentirosos', 'Alex Mirez', 'Wattpad By Montena', 2020, 1),
('A través de mi ventana', 'Ariana Godoy', 'Alfaguara', 2019, 1),
('Antes de diciembre', 'Joana Marcús', 'Montena', 2021, 1),
('Boulevard', 'Flor M. Salvador', 'Editorial Naranja', 2020, 0),
('Heist', 'Alex Mirez', 'Wattpad By Montena', 2021, 1),
('Asistente de un Vampiro', 'Joana Marcús', 'Wattpad', 2022, 1),
('Fleur: Mi desesperada decisión', 'Flor M. Salvador', 'Montena', 2022, 0);

SELECT * FROM libros;