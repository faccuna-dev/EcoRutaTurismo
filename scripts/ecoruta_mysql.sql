-- =====================================================================
--  EcoRuta Turismo - Script de base de datos (MySQL 8.0 o superior)
--  Asignatura DSY1102 - Evaluación Final Transversal
--
--  ADVERTENCIA: este script BORRA y vuelve a crear las tablas.
--  Ejecutarlo de nuevo deja la base con los datos de prueba originales.
--
--  Cómo ejecutarlo:   mysql -u root -p < scripts/ecoruta_mysql.sql
--  (o abrirlo en MySQL Workbench y ejecutarlo completo)
-- =====================================================================

-- Indica que ESTE ARCHIVO está en UTF-8 (para que tildes y ñ se guarden bien,
-- sin importar la configuración de la consola o del cliente MySQL).
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS ecoruta_turismo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecoruta_turismo;

-- Se borra primero lo que depende de otra tabla (hijas antes que padres)
DROP TABLE IF EXISTS senderismo;
DROP TABLE IF EXISTS kayak;
DROP TABLE IF EXISTS observacion_astronomica;
DROP TABLE IF EXISTS excursion;
DROP TABLE IF EXISTS cliente;

-- ---------------------------------------------------------------------
-- CLIENTE (lado "uno" de la relación uno a muchos)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    rut             VARCHAR(10)  NOT NULL,   -- formato normalizado: 12345678-5
    nombre_completo VARCHAR(60)  NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^9[0-9]{8}$')
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- EXCURSION (datos comunes a todos los tipos)
-- ---------------------------------------------------------------------
CREATE TABLE excursion (
    codigo                 CHAR(7)     NOT NULL,   -- EX-0000
    nombre                 VARCHAR(50) NOT NULL,
    destino                VARCHAR(60) NOT NULL,
    duracion_horas         TINYINT UNSIGNED NOT NULL,
    cantidad_participantes TINYINT UNSIGNED NOT NULL,
    temporada              VARCHAR(5)  NOT NULL,
    estado                 VARCHAR(12) NOT NULL,
    tipo                   VARCHAR(25) NOT NULL,   -- indica en qué tabla hija está el detalle
    rut_cliente            VARCHAR(10) NOT NULL,
    CONSTRAINT pk_excursion PRIMARY KEY (codigo),
    CONSTRAINT fk_excursion_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente (rut) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_excursion_codigo CHECK (codigo REGEXP '^EX-[0-9]{4}$'),
    CONSTRAINT ck_excursion_duracion CHECK (duracion_horas BETWEEN 1 AND 24),
    CONSTRAINT ck_excursion_participantes CHECK (cantidad_participantes BETWEEN 1 AND 20),
    CONSTRAINT ck_excursion_temporada CHECK (temporada IN ('BAJA', 'MEDIA', 'ALTA')),
    CONSTRAINT ck_excursion_estado CHECK (estado IN ('REGISTRADA', 'CONFIRMADA', 'EN_EJECUCION', 'FINALIZADA')),
    CONSTRAINT ck_excursion_tipo CHECK (tipo IN ('SENDERISMO', 'KAYAK', 'OBSERVACION_ASTRONOMICA'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tablas de detalle: una por tipo. Su clave primaria es a la vez
-- clave foránea hacia excursion (relación 1 a 1). Si se borra la
-- excursión, se borra automáticamente su detalle (ON DELETE CASCADE).
-- ---------------------------------------------------------------------
CREATE TABLE senderismo (
    codigo            CHAR(7)     NOT NULL,
    dificultad        VARCHAR(10) NOT NULL,
    desnivel_positivo SMALLINT UNSIGNED NOT NULL,
    CONSTRAINT pk_senderismo PRIMARY KEY (codigo),
    CONSTRAINT fk_senderismo_excursion FOREIGN KEY (codigo)
        REFERENCES excursion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_senderismo_dificultad CHECK (dificultad IN ('FACIL', 'MODERADA', 'DIFICIL')),
    CONSTRAINT ck_senderismo_desnivel CHECK (desnivel_positivo BETWEEN 50 AND 2000)
) ENGINE = InnoDB;

CREATE TABLE kayak (
    codigo             CHAR(7)     NOT NULL,
    modalidad          VARCHAR(10) NOT NULL,
    profundidad_maxima TINYINT UNSIGNED NOT NULL,
    CONSTRAINT pk_kayak PRIMARY KEY (codigo),
    CONSTRAINT fk_kayak_excursion FOREIGN KEY (codigo)
        REFERENCES excursion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_kayak_modalidad CHECK (modalidad IN ('INDIVIDUAL', 'DOBLE')),
    CONSTRAINT ck_kayak_profundidad CHECK (profundidad_maxima BETWEEN 1 AND 30)
) ENGINE = InnoDB;

CREATE TABLE observacion_astronomica (
    codigo               CHAR(7)     NOT NULL,
    cantidad_telescopios TINYINT UNSIGNED NOT NULL,
    tipo_observacion     VARCHAR(15) NOT NULL,
    CONSTRAINT pk_observacion PRIMARY KEY (codigo),
    CONSTRAINT fk_observacion_excursion FOREIGN KEY (codigo)
        REFERENCES excursion (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_observacion_telescopios CHECK (cantidad_telescopios BETWEEN 1 AND 10),
    CONSTRAINT ck_observacion_tipo CHECK (tipo_observacion IN ('PLANETARIA', 'LUNAR', 'CIELO_PROFUNDO'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA (ficticios; se guardan de verdad en la base)
-- Los RUT tienen dígito verificador válido pero no son de personas reales.
-- ---------------------------------------------------------------------
INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
    ('11111111-1', 'Camila Andrea Rojas Soto',    '912345678', 'camila.rojas@correo-ficticio.cl'),
    ('12345678-5', 'Matías Ignacio Vera Núñez',   '987654321', 'matias.vera@correo-ficticio.cl'),
    ('15432198-5', 'Daniela Paz Ortiz Lagos',     '956781234', 'daniela.ortiz@correo-ficticio.cl');

INSERT INTO excursion (codigo, nombre, destino, duracion_horas, cantidad_participantes, temporada, estado, tipo, rut_cliente) VALUES
    ('EX-0001', 'Cumbre Cerro Manquehue',   'Santiago, Región Metropolitana', 5,  6, 'MEDIA', 'REGISTRADA',  'SENDERISMO',              '11111111-1'),
    ('EX-0002', 'Travesía Lago Villarrica', 'Pucón, Región de La Araucanía',  4,  4, 'ALTA',  'CONFIRMADA',  'KAYAK',                   '12345678-5'),
    ('EX-0003', 'Noche de Estrellas Elqui', 'Valle del Elqui, Coquimbo',      3, 10, 'BAJA',  'REGISTRADA',  'OBSERVACION_ASTRONOMICA', '11111111-1'),
    ('EX-0004', 'Sendero Torres del Paine', 'Torres del Paine, Magallanes',  10,  8, 'ALTA',  'EN_EJECUCION','SENDERISMO',              '15432198-5'),
    ('EX-0005', 'Kayak Río Maipo',          'Cajón del Maipo, Santiago',      2,  2, 'BAJA',  'FINALIZADA',  'KAYAK',                   '12345678-5');

INSERT INTO senderismo (codigo, dificultad, desnivel_positivo) VALUES
    ('EX-0001', 'MODERADA', 650),
    ('EX-0004', 'DIFICIL', 1200);

INSERT INTO kayak (codigo, modalidad, profundidad_maxima) VALUES
    ('EX-0002', 'DOBLE', 15),
    ('EX-0005', 'INDIVIDUAL', 4);

INSERT INTO observacion_astronomica (codigo, cantidad_telescopios, tipo_observacion) VALUES
    ('EX-0003', 4, 'CIELO_PROFUNDO');
