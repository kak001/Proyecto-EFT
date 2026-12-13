hardsofttech

DROP DATABASE IF EXISTS hardsofttech;
CREATE DATABASE hardsofttech CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hardsofttech;

-- Entidad relacionada: propietario / cliente
CREATE TABLE propietario (
    rut              VARCHAR(12)  NOT NULL,
    nombre_completo  VARCHAR(100) NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    CONSTRAINT pk_propietario PRIMARY KEY (rut),
    CONSTRAINT ck_propietario_rut
        CHECK (rut REGEXP '^[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9Kk]$'),
    CONSTRAINT ck_propietario_nombre   CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
    CONSTRAINT ck_propietario_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- Elemento principal: dispositivo (superclase abstracta)
CREATE TABLE dispositivo (
    codigo            CHAR(7)       NOT NULL,
    modelo            VARCHAR(100)  NOT NULL,
    anio_fabricacion  SMALLINT      NOT NULL,
    categoria_falla   ENUM('HARDWARE','SOFTWARE','AMBOS') NOT NULL,
    descripcion       VARCHAR(1000) NOT NULL,
    estado            ENUM('INGRESADO','EN_DIAGNOSTICO','EN_REPARACION',
                           'LISTO_PARA_RETIRO','ENTREGADO')
                      NOT NULL DEFAULT 'INGRESADO',     -- C6: primer estado
    tipo              ENUM('COMPUTADOR','CELULAR','CONSOLA') NOT NULL,
    rut_propietario   VARCHAR(12)   NOT NULL,
    CONSTRAINT pk_dispositivo PRIMARY KEY (codigo),
    CONSTRAINT fk_dispositivo_propietario
        FOREIGN KEY (rut_propietario) REFERENCES propietario (rut)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_dispositivo_codigo CHECK (codigo REGEXP '^ST-[0-9]{4}$'),
    CONSTRAINT ck_dispositivo_modelo CHECK (CHAR_LENGTH(TRIM(modelo)) > 0),
    CONSTRAINT ck_dispositivo_anio   CHECK (anio_fabricacion BETWEEN 2005 AND 2026),
    CONSTRAINT ck_dispositivo_desc   CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_dispositivo_propietario ON dispositivo (rut_propietario);
CREATE INDEX idx_dispositivo_tipo_estado ON dispositivo (tipo, estado);

-- Subtipos (herencia): cada uno con sus 2 datos propios
CREATE TABLE computador (
    codigo        CHAR(7)  NOT NULL,
    tipo_equipo   ENUM('NOTEBOOK','PC_ESCRITORIO') NOT NULL,
    ram_gb        SMALLINT NOT NULL,
    CONSTRAINT pk_computador PRIMARY KEY (codigo),
    CONSTRAINT fk_computador_dispositivo
        FOREIGN KEY (codigo) REFERENCES dispositivo (codigo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_computador_ram CHECK (ram_gb BETWEEN 2 AND 128)
) ENGINE=InnoDB;

CREATE TABLE celular (
    codigo            CHAR(7) NOT NULL,
    sistema_operativo ENUM('ANDROID','IOS') NOT NULL,
    estado_pantalla   ENUM('INTACTA','TRIZADA','SIN_IMAGEN') NOT NULL,
    CONSTRAINT pk_celular PRIMARY KEY (codigo),
    CONSTRAINT fk_celular_dispositivo
        FOREIGN KEY (codigo) REFERENCES dispositivo (codigo)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE consola (
    codigo              CHAR(7)  NOT NULL,
    marca               ENUM('PLAYSTATION','XBOX','NINTENDO') NOT NULL,
    cantidad_controles  TINYINT  NOT NULL,
    CONSTRAINT pk_consola PRIMARY KEY (codigo),
    CONSTRAINT fk_consola_dispositivo
        FOREIGN KEY (codigo) REFERENCES dispositivo (codigo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_consola_controles CHECK (cantidad_controles BETWEEN 0 AND 4)
) ENGINE=InnoDB;

-- Vista de apoyo para la tabla principal. El costo estimado
-- NO se guarda: se calcula en el modelo (polimorfismo).
CREATE VIEW v_dispositivos AS
SELECT d.codigo, d.tipo, d.modelo, d.estado,
       p.rut, p.nombre_completo AS propietario
FROM dispositivo d
JOIN propietario p ON p.rut = d.rut_propietario;

-- Datos ficticios de prueba
INSERT INTO propietario (rut, nombre_completo, telefono) VALUES
    ('12.345.678-5', 'Camila Rojas Fuentes',    '912345678'),
    ('9.876.543-3',  'Diego Muñoz Parra',       '987654321'),
    ('21.456.789-K', 'Valentina Soto Aravena',  '956781234');

INSERT INTO dispositivo (codigo, modelo, anio_fabricacion, categoria_falla, descripcion, estado, tipo, rut_propietario) VALUES
    ('ST-1001', 'Lenovo IdeaPad 3',   2021, 'HARDWARE', 'No enciende, posible falla de fuente de poder.', 'INGRESADO',      'COMPUTADOR', '12.345.678-5'),
    ('ST-1002', 'iPhone 12',          2020, 'HARDWARE', 'Pantalla trizada tras caída.',                   'EN_DIAGNOSTICO', 'CELULAR',    '9.876.543-3'),
    ('ST-1003', 'PlayStation 5',      2022, 'AMBOS',    'Se sobrecalienta y reinicia durante el juego.',  'EN_REPARACION',  'CONSOLA',    '12.345.678-5'),
    ('ST-2045', 'Samsung Galaxy A52', 2021, 'SOFTWARE', 'Sistema lento y aplicaciones que se cierran.',   'LISTO_PARA_RETIRO','CELULAR',  '21.456.789-K');

INSERT INTO computador (codigo, tipo_equipo, ram_gb) VALUES ('ST-1001', 'NOTEBOOK', 8);
INSERT INTO celular (codigo, sistema_operativo, estado_pantalla) VALUES
    ('ST-1002', 'IOS', 'TRIZADA'),
    ('ST-2045', 'ANDROID', 'INTACTA');
INSERT INTO consola (codigo, marca, cantidad_controles) VALUES ('ST-1003', 'PLAYSTATION', 2);
