-- ============================================================================
-- ArteMuro - Script de creación de base de datos y datos iniciales de prueba
-- Motor: MySQL 8.x
-- ============================================================================

CREATE DATABASE IF NOT EXISTS artemuro_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE artemuro_db;

DROP TABLE IF EXISTS ordenes_vinilo;
DROP TABLE IF EXISTS ordenes_pintura;
DROP TABLE IF EXISTS ordenes_decoracion;
DROP TABLE IF EXISTS clientes;

-- ----------------------------------------------------------------------------
-- Tabla de clientes
-- ----------------------------------------------------------------------------
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT uq_clientes_codigo UNIQUE (codigo),
    CONSTRAINT chk_clientes_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Tabla principal de órdenes de decoración
-- ----------------------------------------------------------------------------
CREATE TABLE ordenes_decoracion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL,
    tipo ENUM('PINTURA', 'VINILO') NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cantidad_sectores INT NOT NULL,
    estado ENUM('Pendiente', 'En proceso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
    cliente_id INT NOT NULL,
    CONSTRAINT uq_ordenes_codigo UNIQUE (codigo),
    CONSTRAINT chk_ordenes_codigo CHECK (codigo REGEXP '^MUR-[0-9]{4}$'),
    CONSTRAINT chk_ordenes_sectores CHECK (cantidad_sectores BETWEEN 1 AND 100),
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Detalle de órdenes de tipo Pintura
-- ----------------------------------------------------------------------------
CREATE TABLE ordenes_pintura (
    orden_id INT PRIMARY KEY,
    metros_cuadrados INT NOT NULL,
    superficie ENUM('lisa', 'rugosa') NOT NULL,
    CONSTRAINT chk_pintura_metros CHECK (metros_cuadrados BETWEEN 1 AND 500),
    CONSTRAINT fk_pintura_orden FOREIGN KEY (orden_id)
        REFERENCES ordenes_decoracion(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Detalle de órdenes de tipo Vinilo
-- ----------------------------------------------------------------------------
CREATE TABLE ordenes_vinilo (
    orden_id INT PRIMARY KEY,
    material ENUM('papel', 'PVC') NOT NULL,
    acabado ENUM('mate', 'brillante') NOT NULL,
    CONSTRAINT fk_vinilo_orden FOREIGN KEY (orden_id)
        REFERENCES ordenes_decoracion(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- Datos iniciales de prueba
-- ============================================================================

INSERT INTO clientes (id, codigo, nombre, correo) VALUES
    (1, 'ENT-0001', 'Cafetería Bruma Austral', 'contacto@brumaaustral.cl'),
    (2, 'ENT-0002', 'Estudio Creativo Nexo', 'proyectos@estudionexo.cl'),
    (3, 'ENT-0003', 'Librería Mirador Sur', 'hola@miradorsur.cl');

INSERT INTO ordenes_decoracion (id, codigo, tipo, descripcion, cantidad_sectores, estado, cliente_id) VALUES
    (1, 'MUR-0001', 'PINTURA', 'Mural geométrico fachada principal', 2, 'Pendiente', 1),
    (2, 'MUR-0002', 'VINILO', 'Señalética artística pasillo vitrina', 3, 'En proceso', 2),
    (3, 'MUR-0003', 'PINTURA', 'Ilustración botánica salón lectura', 4, 'Finalizada', 3),
    (4, 'MUR-0004', 'VINILO', 'Gráfica decorativa muro caja', 2, 'Pendiente', 1);

INSERT INTO ordenes_pintura (orden_id, metros_cuadrados, superficie) VALUES
    (1, 10, 'rugosa'),
    (3, 25, 'lisa');

INSERT INTO ordenes_vinilo (orden_id, material, acabado) VALUES
    (2, 'PVC', 'brillante'),
    (4, 'papel', 'mate');
