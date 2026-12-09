SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS tecnorenta
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tecnorenta;

-- Eliminar primero la tabla hija (equipo) por la clave foránea hacia cliente
DROP TABLE IF EXISTS equipo;
DROP TABLE IF EXISTS cliente;

-- Tabla 1
CREATE TABLE cliente (
                         id_cliente      INT          AUTO_INCREMENT PRIMARY KEY,
                         rut             VARCHAR(12)  NOT NULL UNIQUE,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono        CHAR(9)      NOT NULL,

                         CONSTRAINT chk_cli_rut_no_vacio    CHECK (CHAR_LENGTH(TRIM(rut)) > 0),
                         CONSTRAINT chk_cli_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
                         CONSTRAINT chk_cli_telefono        CHECK (telefono REGEXP '^[0-9]{9}$')
    );

-- Tabla 2
CREATE TABLE equipo (
                        id                INT            AUTO_INCREMENT PRIMARY KEY,
                        codigo            VARCHAR(7)     NOT NULL UNIQUE,
                        tipo              VARCHAR(20)    NOT NULL,
                        dias_arriendo     INT            NOT NULL,
                        valor_base_diario DECIMAL(10, 2) NOT NULL,
                        estado            VARCHAR(15)    NOT NULL DEFAULT 'DISPONIBLE',
                        garantia_activa   BOOLEAN        NOT NULL DEFAULT FALSE,
                        id_cliente        INT            NULL,

    -- Columnas propias de EquipoAudiovisual
                        resolucion        VARCHAR(10)    NULL,
                        incluye_tripode   BOOLEAN        NULL,

    -- Columnas propias de EquipoComputo
                        memoria_ram_gb    INT            NULL,
                        tarjeta_dedicada  BOOLEAN        NULL,

    -- Relación 1 a N con Cliente (C4)
                        CONSTRAINT fk_equipo_cliente
                            FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
                                ON UPDATE CASCADE
                                ON DELETE RESTRICT,

    -- Las mismas reglas que valida el modelo Java (C1, C5, C6)
                        CONSTRAINT chk_eq_codigo     CHECK (codigo REGEXP '^EQ-[0-9]{4}$'),
                        CONSTRAINT chk_eq_tipo       CHECK (tipo IN ('AUDIOVISUAL', 'COMPUTO')),
                        CONSTRAINT chk_eq_dias       CHECK (dias_arriendo BETWEEN 1 AND 30),
                        CONSTRAINT chk_eq_valor      CHECK (valor_base_diario > 0),
                        CONSTRAINT chk_eq_estado     CHECK (estado IN ('DISPONIBLE', 'ARRENDADO', 'EN_MANTENCION')),
                        CONSTRAINT chk_eq_resolucion CHECK (resolucion IS NULL OR resolucion IN ('HD', 'Full HD', '4K')),
                        CONSTRAINT chk_eq_ram        CHECK (memoria_ram_gb IS NULL OR memoria_ram_gb BETWEEN 8 AND 128)
);

-- ------------------------------------------------------------
-- Datos ficticios de ejemplo (C8)
-- ------------------------------------------------------------
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
                                                         ('18456321-9', 'Camila Rojas Soto',       '987654321'),
                                                         ('16234890-K', 'Matías Herrera Muñoz',    '912345678'),
                                                         ('19876543-2', 'Valentina Castro Díaz',   '956781234');

-- Equipos Audiovisuales (id_cliente = 1 tiene 3 equipos para probar descuento R4 del 10%)
INSERT INTO equipo (codigo, tipo, dias_arriendo, valor_base_diario, estado, garantia_activa, id_cliente, resolucion, incluye_tripode) VALUES
        ('EQ-1001', 'AUDIOVISUAL', 5,  25000.00, 'ARRENDADO',     TRUE,  1, '4K',      TRUE),
        ('EQ-1002', 'AUDIOVISUAL', 3,  18000.00, 'ARRENDADO',     FALSE, 1, 'Full HD', FALSE),
        ('EQ-1003', 'AUDIOVISUAL', 10, 15000.00, 'DISPONIBLE',    FALSE, NULL, 'HD',   TRUE),
        ('EQ-1004', 'AUDIOVISUAL', 7,  22000.00, 'EN_MANTENCION', TRUE,  NULL, '4K',   FALSE);

-- Equipos de Cómputo
INSERT INTO equipo (codigo, tipo, dias_arriendo, valor_base_diario, estado, garantia_activa, id_cliente, memoria_ram_gb, tarjeta_dedicada) VALUES
        ('EQ-2045', 'COMPUTO', 15, 35000.00, 'ARRENDADO',  TRUE,  1, 32, TRUE),
        ('EQ-2046', 'COMPUTO', 4,  20000.00, 'ARRENDADO',  FALSE, 2, 16, FALSE),
        ('EQ-2047', 'COMPUTO', 12, 45000.00, 'DISPONIBLE', TRUE,  NULL, 64, TRUE);

-- Consultas de verificación
SELECT * FROM cliente ORDER BY id_cliente;

SELECT e.id, e.codigo, e.tipo, e.dias_arriendo, e.valor_base_diario,
       e.estado, e.garantia_activa, c.rut AS rut_cliente, c.nombre_completo AS cliente,
       e.resolucion, e.incluye_tripode, e.memoria_ram_gb, e.tarjeta_dedicada
FROM equipo e
         LEFT JOIN cliente c ON e.id_cliente = c.id_cliente
ORDER BY e.codigo;