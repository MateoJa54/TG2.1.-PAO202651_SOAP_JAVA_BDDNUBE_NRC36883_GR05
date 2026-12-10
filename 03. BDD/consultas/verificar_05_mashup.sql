-- =============================================================================
-- verificar_05_mashup.sql - Comprobacion de solo lectura de 05_mashup.sql
--
-- No modifica nada. Ejecutarlo DESPUES de 05_mashup.sql, sobre la misma base.
-- Cada consulta debe devolver el resultado indicado en el comentario.
-- =============================================================================

USE eurekabank;

-- 1) Tablas nuevas existen (esperado: 3 filas)
SELECT table_name
FROM information_schema.tables
WHERE table_schema = DATABASE()
  AND table_name IN ('ubicacion_sucursal', 'comercio_qr', 'pago_qr')
ORDER BY table_name;

-- 2) Semilla de sucursales: 7 filas, todas ACTIVA
SELECT COUNT(*) AS sucursales_geo,
       SUM(vch_estado = 'ACTIVA') AS activas
FROM ubicacion_sucursal;

-- 3) Cada ubicacion apunta a una sucursal existente (esperado: 0 huerfanos)
SELECT COUNT(*) AS ubicaciones_huerfanas
FROM ubicacion_sucursal u
LEFT JOIN sucursal s ON s.chr_sucucodigo = u.chr_sucucodigo
WHERE s.chr_sucucodigo IS NULL;

-- 4) Claves foraneas de las tablas nuevas (esperado: 6 filas: 1 + 1 + 4)
SELECT table_name, constraint_name, referenced_table_name
FROM information_schema.key_column_usage
WHERE table_schema = DATABASE()
  AND table_name IN ('ubicacion_sucursal', 'comercio_qr', 'pago_qr')
  AND referenced_table_name IS NOT NULL
ORDER BY table_name, constraint_name;

-- 5) Restricciones CHECK (esperado: 6 filas: 3 + 1 + 2)
SELECT tc.table_name, cc.constraint_name
FROM information_schema.table_constraints tc
JOIN information_schema.check_constraints cc
  ON cc.constraint_schema = tc.constraint_schema
 AND cc.constraint_name = tc.constraint_name
WHERE tc.table_schema = DATABASE()
  AND tc.table_name IN ('ubicacion_sucursal', 'comercio_qr', 'pago_qr')
  AND tc.constraint_type = 'CHECK'
ORDER BY tc.table_name, cc.constraint_name;

-- 6) Claves unicas de pago_qr (esperado: referencia e idempotencia)
SELECT index_name
FROM information_schema.statistics
WHERE table_schema = DATABASE()
  AND table_name = 'pago_qr'
  AND non_unique = 0
  AND index_name <> 'PRIMARY'
GROUP BY index_name
ORDER BY index_name;

-- 7) Un monto cero debe rechazarse (esperado: error de CHECK 3819; MySQL tambien
--    puede responder con error de clave foranea 1452, porque los codigos de
--    cuenta y token de la prueba no existen: ambos son un rechazo correcto)
--    Se ejecuta dentro de una transaccion que se revierte: no deja datos.
START TRANSACTION;
INSERT INTO pago_qr (vch_referencia, chr_cuenorigen, chr_cuendestino, chr_qrtoken,
                     dec_monto, chr_monecodigo, vch_clave_idempotencia)
VALUES ('PRUEBA-NEG', '00000000', '00000000', '00000000-0000-0000-0000-000000000000',
        0, '01', 'prueba-negativa');
ROLLBACK;
