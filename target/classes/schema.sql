CREATE TABLE IF NOT EXISTS producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    precio DOUBLE NOT NULL
);

INSERT INTO producto (nombre, precio) VALUES ('Teclado Mecánico', 85.50);
INSERT INTO producto (nombre, precio) VALUES ('Ratón Ergonómico', 45.00);
INSERT INTO producto (nombre, precio) VALUES ('Monitor 4K', 320.00);
INSERT INTO producto (nombre, precio) VALUES ('Auriculares Gamer', 120.00);
INSERT INTO producto (nombre, precio) VALUES ('Cable HDMI 2.1', 15.00);
