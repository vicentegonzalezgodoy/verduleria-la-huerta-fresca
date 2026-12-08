CREATE DATABASE IF NOT EXISTS verduleria_eft
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE verduleria_eft;

CREATE TABLE IF NOT EXISTS proveedor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(10) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,
    zona_origen VARCHAR(100) NOT NULL,
    CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lote_producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_lote VARCHAR(7) CHARACTER SET ascii COLLATE ascii_bin NOT NULL UNIQUE,
    proveedor_id INT NOT NULL,
    tipo ENUM('FRUTA','HORTALIZA') NOT NULL,
    producto VARCHAR(100) NOT NULL,
    peso_inicial_kg DECIMAL(8,3) NOT NULL,
    precio_kg INT NOT NULL,
    estado ENUM('RECIBIDO','EN_EXHIBICION','AGOTADO') NOT NULL DEFAULT 'RECIBIDO',
    madurez ENUM('VERDE','OPTIMA','MADURA'),
    refrigerada BOOLEAN,
    cultivo ENUM('TRADICIONAL','ORGANICO','HIDROPONICO'),
    fecha_recepcion DATE,
    dias_vida_util INT,
    FOREIGN KEY (proveedor_id) REFERENCES proveedor(id),
    CHECK (codigo_lote REGEXP '^LOT-[0-9]{3}$'),
    CHECK (peso_inicial_kg BETWEEN 1 AND 500),
    CHECK (precio_kg BETWEEN 300 AND 15000),
    CHECK ((tipo='FRUTA' AND madurez IS NOT NULL AND refrigerada IS NOT NULL
        AND refrigerada IN (0,1) AND cultivo IS NULL AND fecha_recepcion IS NULL AND dias_vida_util IS NULL)
        OR (tipo='HORTALIZA' AND madurez IS NULL AND refrigerada IS NULL
        AND cultivo IS NOT NULL AND fecha_recepcion IS NOT NULL
        AND dias_vida_util IS NOT NULL AND dias_vida_util BETWEEN 1 AND 30))
) ENGINE=InnoDB;
