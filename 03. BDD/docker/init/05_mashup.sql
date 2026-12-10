-- =============================================================================
-- 05_mashup.sql - EURECABANK / MySQL 8.4 (mashup: geolocalizacion, pagos QR)
--
-- Tablas nuevas para los modulos del taller de mashup:
--   ubicacion_sucursal  coordenadas, horario y servicios de cada sucursal (mapa y rutas)
--   comercio_qr         codigo QR de cada comercio (token UUID, sin datos bancarios)
--   pago_qr             pago desde una cuenta de cliente a un comercio (ACID)
--
-- Idempotente: CREATE TABLE IF NOT EXISTS e INSERT ... ON DUPLICATE KEY UPDATE.
-- Las coordenadas de la semilla son aproximadas al centro de cada ciudad.
-- NO VERIFICADO: deben confirmarse con las direcciones reales antes de presentarlas.
-- =============================================================================

USE eurekabank;
SET NAMES utf8mb4;

-- -----------------------------------------------------------------------------
-- A) ubicacion_sucursal - una fila por sucursal (1 a 1 con sucursal)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ubicacion_sucursal (
    chr_sucucodigo  char(3)       NOT NULL COMMENT 'Sucursal (PK y FK)',
    dec_latitud     decimal(10,7) NOT NULL COMMENT 'Latitud WGS84, -90 a 90',
    dec_longitud    decimal(10,7) NOT NULL COMMENT 'Longitud WGS84, -180 a 180',
    vch_telefono    varchar(20)   DEFAULT NULL,
    vch_horario     varchar(150)  DEFAULT NULL,
    vch_servicios   varchar(500)  DEFAULT NULL,
    vch_estado      varchar(10)   NOT NULL DEFAULT 'ACTIVA',
    PRIMARY KEY (chr_sucucodigo),
    CONSTRAINT fk_ubicacion_sucursal FOREIGN KEY (chr_sucucodigo)
        REFERENCES sucursal (chr_sucucodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_ubicacion_latitud CHECK (dec_latitud BETWEEN -90 AND 90),
    CONSTRAINT chk_ubicacion_longitud CHECK (dec_longitud BETWEEN -180 AND 180),
    CONSTRAINT chk_ubicacion_estado CHECK (vch_estado IN ('ACTIVA','INACTIVA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='Ubicacion geografica y datos de atencion de cada sucursal';

-- -----------------------------------------------------------------------------
-- B) comercio_qr - codigo QR de un comercio, ligado a su cuenta receptora
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS comercio_qr (
    chr_qrtoken     char(36)     NOT NULL COMMENT 'Token UUID que va dentro del QR',
    chr_cuencodigo  char(8)      NOT NULL COMMENT 'Cuenta que recibe los pagos del comercio',
    vch_nombre      varchar(120) NOT NULL COMMENT 'Nombre comercial mostrado al cliente',
    dtt_expiracion  datetime     DEFAULT NULL COMMENT 'Fecha de expiracion; NULL = no expira',
    vch_estado      varchar(10)  NOT NULL DEFAULT 'ACTIVO',
    PRIMARY KEY (chr_qrtoken),
    KEY idx_comercio_qr_cuenta (chr_cuencodigo),
    CONSTRAINT fk_comercio_qr_cuenta FOREIGN KEY (chr_cuencodigo)
        REFERENCES cuenta (chr_cuencodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_comercio_qr_estado CHECK (vch_estado IN ('ACTIVO','INACTIVO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='Codigos QR de los comercios. El QR no autoriza un pago por si mismo';

-- -----------------------------------------------------------------------------
-- C) pago_qr - pago de una cuenta de cliente a un comercio
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pago_qr (
    int_pagonumero          int           NOT NULL AUTO_INCREMENT,
    vch_referencia          varchar(40)   NOT NULL COMMENT 'Referencia visible, p. ej. PQR-20261207-000001',
    chr_cuenorigen          char(8)       NOT NULL,
    chr_cuendestino         char(8)       NOT NULL,
    chr_qrtoken             char(36)      NOT NULL,
    dec_monto               decimal(12,2) NOT NULL,
    chr_monecodigo          char(2)       NOT NULL,
    vch_estado              varchar(15)   NOT NULL DEFAULT 'COMPLETADO',
    vch_clave_idempotencia  varchar(64)   NOT NULL COMMENT 'Evita cobrar dos veces el mismo formulario',
    dtt_fecha               datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (int_pagonumero),
    UNIQUE KEY uq_pago_qr_referencia (vch_referencia),
    UNIQUE KEY uq_pago_qr_idempotencia (vch_clave_idempotencia),
    KEY idx_pago_qr_origen (chr_cuenorigen),
    KEY idx_pago_qr_destino (chr_cuendestino),
    CONSTRAINT fk_pago_qr_origen FOREIGN KEY (chr_cuenorigen)
        REFERENCES cuenta (chr_cuencodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_qr_destino FOREIGN KEY (chr_cuendestino)
        REFERENCES cuenta (chr_cuencodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_qr_qr FOREIGN KEY (chr_qrtoken)
        REFERENCES comercio_qr (chr_qrtoken) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_qr_moneda FOREIGN KEY (chr_monecodigo)
        REFERENCES moneda (chr_monecodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_pago_qr_monto CHECK (dec_monto > 0),
    CONSTRAINT chk_pago_qr_estado CHECK (vch_estado IN ('COMPLETADO','ANULADO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='Pagos con codigo QR. Debito y credito en una sola transaccion';

-- -----------------------------------------------------------------------------
-- D) Semilla de coordenadas de las 7 sucursales (aproximadas, ver cabecera)
-- -----------------------------------------------------------------------------
INSERT INTO ubicacion_sucursal
    (chr_sucucodigo, dec_latitud, dec_longitud, vch_telefono, vch_horario, vch_servicios, vch_estado)
VALUES
    ('001', -6.7714000, -79.8409000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('002', -8.1116000, -79.0288000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('003', -11.9790000, -77.0614000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('004', -12.1196000, -77.0297000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('005', -16.4090000, -71.5375000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('006', -13.5319000, -71.9675000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA'),
    ('007', -5.1945000, -80.6328000, NULL, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, transferencias', 'ACTIVA')
AS n ON DUPLICATE KEY UPDATE
    dec_latitud   = n.dec_latitud,
    dec_longitud  = n.dec_longitud,
    vch_horario   = n.vch_horario,
    vch_servicios = n.vch_servicios,
    vch_estado    = n.vch_estado;

-- -----------------------------------------------------------------------------
-- E) Comercios QR de prueba (datos ficticios, cuentas de prueba de 04_carga_prueba)
-- -----------------------------------------------------------------------------
INSERT INTO comercio_qr
    (chr_qrtoken, chr_cuencodigo, vch_nombre, dtt_expiracion, vch_estado)
VALUES
    ('6f1c2a10-0001-4a7b-9c11-000000000001', '00100001', 'Comercio de prueba 1', NULL, 'ACTIVO'),
    ('6f1c2a10-0002-4a7b-9c11-000000000002', '00200001', 'Comercio de prueba 2', NULL, 'ACTIVO')
AS n ON DUPLICATE KEY UPDATE
    chr_cuencodigo = n.chr_cuencodigo,
    vch_nombre     = n.vch_nombre,
    dtt_expiracion = n.dtt_expiracion,
    vch_estado     = n.vch_estado;

-- Comprobacion (una fila por tabla nueva)
SELECT
    (SELECT COUNT(*) FROM ubicacion_sucursal) AS sucursales_geo,
    (SELECT COUNT(*) FROM comercio_qr)        AS comercios_qr,
    (SELECT COUNT(*) FROM pago_qr)            AS pagos_qr;
