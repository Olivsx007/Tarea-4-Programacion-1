

CREATE DATABASE IF NOT EXISTS almacenitlafinal
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE almacenitlafinal;

CREATE TABLE IF NOT EXISTS usuarios (
    idUser INT NOT NULL AUTO_INCREMENT,
    UserName VARCHAR(140) NOT NULL,
    Nombre VARCHAR(140) NOT NULL,
    Apellido VARCHAR(140) NOT NULL,
    Telefono VARCHAR(140) NOT NULL,
    Email VARCHAR(140) NOT NULL,
    Password VARCHAR(140) NOT NULL,
    PRIMARY KEY (idUser)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS productos (
    idProducto INT NOT NULL AUTO_INCREMENT,
    NombreProducto VARCHAR(140) NOT NULL,
    MarcaProducto VARCHAR(140) NOT NULL,
    CategoriaProducto VARCHAR(140) NOT NULL,
    PrecioProducto INT NOT NULL,
    StockProducto INT NOT NULL,
    PRIMARY KEY (idProducto)
) ENGINE=InnoDB;

-- Usuario ficticio de prueba para el primer inicio de sesión.
-- Usuario: estudiante.demo | Contraseña: Demo123!
INSERT INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password)
SELECT 'estudiante.demo', 'Estudiante', 'Demo', '8090000000', 'estudiante.demo@itla.edu.do', 'Demo123!'
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE UserName = 'estudiante.demo'
);

-- Verificación de las tablas y del usuario de prueba.
SELECT idUser, UserName, Nombre, Apellido, Telefono, Email FROM usuarios;
SELECT * FROM productos;
