# CONTRATO CONGELADO — WSEUREKABANK v2.0

> **Documento de verdad única.** Todo el proyecto (BDD, ERS, ECUD, WSDL/XSD, diagramas
> PowerDesigner, servidor Java y cliente consola) debe derivar **exclusivamente** de este archivo.
> Si algo discrepa, este archivo gana. Cambiarlo exige actualizar los 5 artefactos en el mismo día.
>
> Congelado: **2026-11-03** (v1.0) · **2026-12-07** (v2.0) · Versión: **2.0** · Estado: **APROBADO**
>
> **Cambios de v2.0 respecto a v1.0:** tres operaciones del mashup (`listarAgencias`, `consultarComercioQr`, `pagarConQr`), tres tablas nuevas (`ubicacion_sucursal`, `comercio_qr`, `pago_qr`), dos códigos nuevos (`QR-001`, `QR-002`), los casos de uso CU-12 y CU-13, las reglas RB-15 a RB-18 y la base de datos en Amazon RDS. La copia íntegra de v1.0 queda en `CONTRATO_CONGELADO_EUREKABANK_v1.0.md`.

---

## 1. Identificación del servicio

| Ítem | Valor |
|---|---|
| Nombre del servicio | `WSEUREKABANK` |
| Estilo SOAP | `document` / `literal` / **wrapped** |
| `targetNamespace` | `http://ws.monster.edu.ec/` |
| Puerto HTTP | 8080 |
| Contexto (nombre del WAR) | `EUREKABANK_SOAP_JAVA` |
| **Endpoint de producción local** | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK` |
| URL del WSDL | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl` |
| Archivos del contrato | `04. SERVIDOR/contrato/WSEUREKABANK.wsdl` y `04. SERVIDOR/contrato/WSEUREKABANK_schema.xsd` |
| Base de datos | MySQL 8.4 en Amazon RDS, esquema `eurekabank` |

---

## 2. Modelo de datos (20 tablas: 17 de la guía y 3 del mashup)

| Tabla | PK | FK | Propósito |
|---|---|---|---|
| `empleado` | `chr_emplcodigo` char(4) | — | Maestro de empleados (14 filas de prueba) |
| `usuario` | `chr_emplcodigo` char(4) | → `empleado` | Credenciales. `vch_emplusuario` único, `vch_emplclave` = SHA-256 hex (64) |
| `permiso` | (`chr_emplcodigo`,`int_moducodigo`) | → `usuario`, `modulo` | Permisos por módulo (6 módulos) |
| `modulo` | `int_moducodigo` int | — | Catálogo de módulos (Procesos, Tablas, Consultas, Reportes, Util, Seguridad) |
| `cliente` | `chr_cliecodigo` char(5) | — | Clientes del banco (20 filas), `chr_cliedni` char(8) |
| `sucursal` | `chr_sucucodigo` char(3) | — | 7 sucursales |
| `moneda` | `chr_monecodigo` char(2) | — | `01` = Soles, `02` = Dólares |
| `cuenta` | `chr_cuencodigo` char(8) | → `cliente`, `moneda`, `sucursal`, `empleado` | Saldo `dec_cuensaldo`, estado `vch_cuenestado` ∈ {ACTIVO, ANULADO, CANCELADO}, `int_cuencontmov` |
| `movimiento` | (`chr_cuencodigo`,`int_movinumero`) | → `cuenta`, `empleado`, `tipomovimiento` | Libro de movimientos; `chr_cuenreferencia` para transferencias |
| `tipomovimiento` | `chr_tipocodigo` char(3) | — | 10 tipos, `vch_tipoaccion` ∈ {INGRESO, SALIDA} |
| `cargomantenimiento` | `chr_monecodigo` | → `moneda` | `dec_cargMontoMaximo` (umbral), `dec_cargImporte` (costo fijo) |
| `costomovimiento` | `chr_monecodigo` | → `moneda` | `dec_costimporte` (costo por movimiento) |
| `interesmensual` | `chr_monecodigo` | → `moneda` | `dec_inteimporte` (porcentaje mensual) |
| `parametro` | `chr_paracodigo` char(3) | — | `001` = ITF (0.08), `002` = Nº operaciones sin costo (15) |
| `contador` | `vch_conttabla` | — | Secuencias de PK por tabla |
| `logsession` | `ID` autoinc | → `empleado` | `fec_ingreso`, `fec_salida`, `ip`, `hostname` |
| `asignado` | `chr_asigcodigo` char(6) | → `empleado`, `sucursal` | Asignación empleado-sucursal |
| `ubicacion_sucursal` | `chr_sucucodigo` char(3) | → `sucursal` | Latitud y longitud WGS84 (`dec_latitud`, `dec_longitud`), teléfono, horario, servicios y estado `ACTIVA` / `INACTIVA` de cada sucursal (mashup, 1 a 1 con `sucursal`) |
| `comercio_qr` | `chr_qrtoken` char(36) (UUID) | → `cuenta` | Código QR de un comercio: token, cuenta receptora `chr_cuencodigo`, nombre comercial, expiración opcional y estado `ACTIVO` / `INACTIVO` (mashup) |
| `pago_qr` | `int_pagonumero` autoinc | → `cuenta` (origen y destino), `comercio_qr`, `moneda` | Pago con código QR: referencia única `vch_referencia`, monto, moneda, estado `COMPLETADO` / `ANULADO` y clave de idempotencia única `vch_clave_idempotencia` (mashup) |

> Las coordenadas de la semilla de `ubicacion_sucursal` son **aproximadas** al centro de cada ciudad y **no están verificadas**: no son direcciones reales (ver RB-18). Las tablas nuevas están en `03. BDD/docker/init/05_mashup.sql`.

### Valores de `tipomovimiento` (congelados)

| Código | Descripción | Acción |
|---|---|---|
| `001` | Apertura de Cuenta | INGRESO |
| `002` | Cancelar Cuenta | SALIDA |
| `003` | Deposito | INGRESO |
| `004` | Retiro | SALIDA |
| `005` | Interes | INGRESO |
| `006` | Mantenimiento | SALIDA |
| `007` | ITF | SALIDA |
| `008` | Transferencia | INGRESO |
| `009` | Transferencia | SALIDA |
| `010` | Cargo por Movimiento | SALIDA |

### Valores de `parametro` (congelados)

| Código | Descripción | Valor | Interpretación |
|---|---|---|---|
| `001` | ITF - Impuesto a las Transacciones Financieras | `0.08` | **Porcentaje**: ITF = round(monto × 0.08 / 100, 2) |
| `002` | Número de Operaciones Sin Costo | `15` | El movimiento N es sin costo si N ≤ 15 |

---

## 3. Sobre de respuesta

Todo lo que devuelve el servicio es un `RespuestaBase` **extendido** con un tipo específico.

**`RespuestaBase`** (atributos, en este orden):

| Atributo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `estado` | `string` | sí | `OK` o `ERROR` |
| `codigo` | `string` | sí | Código de resultado (§5) |
| `mensaje` | `string` | sí | Mensaje literal en español (§5) |

Tipos derivados (todos heredan de `RespuestaBase`):

| Tipo | Atributos propios |
|---|---|
| `RespuestaAutenticacion` | `token` (string), `empleado` (string), `nombreEmpleado` (string), `expiracion` (string ISO-8601), `rol` (string) |
| `RespuestaCuentas` | `cedula` (string), `nombreCliente` (string), `cuentas` (`CuentaDTO[]`, `maxOccurs=unbounded`) |
| `RespuestaCuenta` | `cuenta` (`CuentaDTO`) |
| `RespuestaMovimientos` | `cuenta` (string), `movimientos` (`MovimientoDTO[]`, `maxOccurs=unbounded`) |
| `RespuestaMovimiento` | `movimiento` (`MovimientoDTO`), `saldoNuevo` (decimal), `costoAplicado` (decimal), `itfAplicado` (decimal) |
| `RespuestaTransferencia` | `numeroOrigen` (int), `numeroDestino` (int), `saldoOrigen` (decimal), `saldoDestino` (decimal), `itfAplicado` (decimal) |
| `RespuestaCostos` | `saldoActual` (decimal), `costoMantenimiento` (decimal), `costoMovimiento` (decimal), `interesProyectado` (decimal), `limiteMantenimiento` (decimal), `operacionesSinCosto` (int) |
| `RespuestaAgencias` | `agencias` (`AgenciaDTO[]`, `maxOccurs=unbounded`) |
| `RespuestaComercioQr` | `comercio` (`ComercioQrDTO`) |
| `RespuestaPagoQr` | `pago` (`PagoQrDTO`), `saldoNuevo` (decimal) |

**Tipos de entidad:**

| Tipo | Atributos |
|---|---|
| `CuentaDTO` | `codigo` (string), `moneda` (string), `descripcionMoneda` (string), `saldo` (decimal), `estado` (string), `codigoCliente` (string), `nombreCliente` (string), `codigoSucursal` (string), `fechaCreacion` (string ISO-8601 `yyyy-MM-dd`), `clave` (string), `operacionesRealizadas` (int) |
| `MovimientoDTO` | `numero` (int), `fecha` (string ISO-8601 `yyyy-MM-dd`), `tipoCodigo` (string), `tipoDescripcion` (string), `tipoAccion` (string), `importe` (decimal), `referencia` (string), `empleado` (string) |
| `AgenciaDTO` | `ciudad` (string), `codigo` (string), `direccion` (string), `horario` (string), `latitud` (decimal), `longitud` (decimal), `nombre` (string), `servicios` (string), `telefono` (string) |
| `ComercioQrDTO` | `estado` (string), `moneda` (string), `nombre` (string), `token` (string) |
| `PagoQrDTO` | `cuentaDestino` (string), `cuentaOrigen` (string), `estado` (string), `fecha` (string ISO-8601 `yyyy-MM-dd'T'HH:mm:ss`), `moneda` (string), `monto` (decimal), `nombreComercio` (string), `referencia` (string), `tokenQr` (string) |

> **Correspondencia con el XSD (obligatoria, no negociable):**
> - `decimal` ↔ `xs:decimal` ↔ Java `BigDecimal`.
> - `int` ↔ `xs:int` ↔ Java `Integer`.
> - `string` ↔ `xs:string` ↔ Java `String`.
> - **Los campos de fecha y hora son `xs:string` con formato ISO-8601**, NO `xs:date`/`xs:dateTime`.
>   Razón: los modelos son POJOs planos sin anotaciones JAXB (regla del docente: en `modelos` solo
>   atributos, constructores, getters y setters) y JAXB no puede deserializar un `xs:dateTime` a un
>   campo `String`. Es el mismo criterio que usa el proyecto `TI.1.1` del docente
>   (`expiracion` es `xs:string` en su XSD).
> - **El XSD usa `elementFormDefault="unqualified"`** (no cualificado). Con elementos cualificados,
>   los POJOs planos no deserializan porque los hijos llegan con namespace y el mapeo por defecto de
>   JAXB los espera sin namespace. El `TI.1.1` usa el criterio inverso (nocualificado) y funciona.
> - Los elementos globales (`autenticar`, `autenticarResponse`, …) sí van con namespace `tns:`.
> - El contenedor de respuesta es `<return>` (no campos planos): Metro **rechaza** la forma plana
>   cuando un parámetro y un campo del sobre comparten nombre (`cuenta`, `cedula`).
> - El tipo base del XSD se llama `RespuestaBaseTipo` y los derivados usan `xs:extension`.
>   La herencia en Java (`RespuestaAutenticacion extends RespuestaBase`) sí propaga los campos
>   heredados, porque ambas clases están en el mismo contexto JAXB.
> - El nombre de la clase Java **no** tiene por qué coincidir con el nombre del tipo del XSD:
>   el servidor y el cliente usan **POJOs escritos a mano**, no las clases generadas por `wsimport`.
>   **Pero el XSD usa exactamente el nombre que genera Metro** (la inicial del nombre de la clase
>   Java en minúscula), de modo que el WSDL **publicado por el servidor sea idéntico** al contrato
>   escrito a mano:
>   `RespuestaBase`→`respuestaBase`, `RespuestaAutenticacion`→`respuestaAutenticacion`,
>   `RespuestaCuentas`→`respuestaCuentas`, `RespuestaCuenta`→`respuestaCuenta`,
>   `RespuestaMovimientos`→`respuestaMovimientos`, `RespuestaMovimiento`→`respuestaMovimiento`,
>   `RespuestaTransferencia`→`respuestaTransferencia`, `RespuestaCostos`→`respuestaCostos`,
>   `CuentaDTO`→`cuentaDTO`, `MovimientoDTO`→`movimientoDTO`, `AgenciaDTO`→`agenciaDTO`, `ComercioQrDTO`→`comercioQrDTO`, `PagoQrDTO`→`pagoQrDTO`, `RespuestaAgencias`→`respuestaAgencias`, `RespuestaComercioQr`→`respuestaComercioQr`, `RespuestaPagoQr`→`respuestaPagoQr`.
>   Los tipos de petición y respuesta de operación se llaman como la operación
>   (`autenticar`, `autenticarResponse`, …). Es el mismo criterio que usa el `TI.1.1`.
> - **Orden de los elementos en el XML**: los tipos de **respuesta y entidad**
>   (`respuestaBase`, `respuestaAutenticacion`, `respuestaCuentas`, `respuestaCuenta`,
>   `respuestaMovimientos`, `respuestaMovimiento`, `respuestaTransferencia`, `respuestaCostos`,
>   `cuentaDTO`, `movimientoDTO`) declaran sus elementos **en orden alfabético**, porque es el
>   orden en que JAXB los serializa cuando no hay `@XmlType(propOrder)` (que el docente no
>   permite en `modelos`). Los tipos de **entrada** (`autenticar`, `realizarTransferencia`, …)
>   mantienen el **orden de los parámetros** de la operación, que lo firma la interfaz SEI.
>   Verificado: el esquema que publica el servidor coincide con este contrato en
>   **28 tipos y 78 elementos, con 0 diferencias** (v1.0). El esquema de v2.0 tiene 40 tipos complejos: la comparación con el contrato debe repetirse (pendiente).
> - Todos los elementos **locales** llevan `minOccurs="0"` (como en el esquema publicado por
>   Metro); los **globales** no pueden llevarlo (lo prohíbe la especificación XSD).
> - `respuestaBase` **no** es abstracta en el XSD (porque `cerrarSesion` devuelve
>   `tns:respuestaBase` y JAXB necesita una clase instanciable). En Java, `RespuestaBase` es
>   una clase concreta con los tres atributos comunes.

> En Java los atributos viajan en **minúscula camelCase** (`codigo`, `saldo`, `numero`) y los nombres
> de clase son exactamente los de arriba. El `estado` y el `codigo` **siempre** se llenan, incluso en error.

---

## 4. Operaciones (13)

Convención: el **token va siempre al último parámetro**, salvo en `autenticar` (que lo produce).

| # | Operación | Parámetros | Tipo de respuesta | CU |
|---|---|---|---|---|
| 1 | `autenticar` | `usuario` (string), `clave` (string) | `RespuestaAutenticacion` | CU-01 |
| 2 | `cerrarSesion` | `token` (string) | `RespuestaBase` | CU-01 |
| 3 | `listarCuentasPorCliente` | `cedula` (string), `token` (string) | `RespuestaCuentas` | CU-03 |
| 4 | `consultarCuenta` | `cuenta` (string), `token` (string) | `RespuestaCuenta` | CU-03 |
| 5 | `consultarMovimientos` | `cuenta` (string), `token` (string) | `RespuestaMovimientos` | CU-04 |
| 6 | `realizarDeposito` | `cuenta` (string), `monto` (decimal), `token` (string) | `RespuestaMovimiento` | CU-05 |
| 7 | `realizarRetiro` | `cuenta` (string), `monto` (decimal), `token` (string) | `RespuestaMovimiento` | CU-06 |
| 8 | `realizarTransferencia` | `cuentaOrigen` (string), `cuentaDestino` (string), `monto` (decimal), `token` (string) | `RespuestaTransferencia` | CU-07 |
| 9 | `consultarCostosMantenimiento` | `cuenta` (string), `token` (string) | `RespuestaCostos` | CU-08 |
| 10 | `listarAgencias` | `token` (string) | `RespuestaAgencias` | CU-12 |
| 11 | `consultarComercioQr` | `contenidoQr` (string), `token` (string) | `RespuestaComercioQr` | CU-13 |
| 12 | `pagarConQr` | `contenidoQr` (string), `cuentaOrigen` (string), `monto` (decimal), `claveIdempotencia` (string), `token` (string) | `RespuestaPagoQr` | CU-13 |
| 13 | `listarCuentas` | `token` (string) | `RespuestaCuentas` | CU-03 |

> **Añadida en v2.1 (2026-12-07):** `listarCuentas` devuelve todas las cuentas, sin `cedula`, `nombreCliente` en el sobre ni la `clave` de cada cuenta. Valida solo el token y responde `Cuentas consultadas correctamente`. Es compatible con los clientes de v2.0.

> Las operaciones 10 a 13 son autenticadas: el token va al último parámetro y se valida como en las operaciones 3 a 9 (§6.5 y §6.6).

---

## 5. Catálogo de códigos y mensajes (congelado)

**Regla:** el `mensaje` del sobre es **exactamente** la cadena de esta tabla. El ERS, el ECUD, el
`enum` del servidor y el cliente deben usar la misma cadena, sin variantes.

| Código | Categoría | HTTP | Mensaje literal (obligatorio) |
|---|---|---|---|
| `200` | Éxito | 200 | *(varía por operación — ver §8)* |
| `DAT-001` | Error de datos | 400 | `Los datos de la petición están incompletos o son incorrectos` |
| `AUTH-001` | Autenticación | 401 | `El usuario o la contraseña son incorrectos` |
| `AUTH-002` | Autenticación | 403 | `El usuario se encuentra inactivo` |
| `AUTH-003` | Autorización | 401 | `El token de sesión no es válido` |
| `AUTH-004` | Autorización | 401 | `El token de sesión ha expirado, inicie sesión nuevamente` |
| `CTA-001` | Cuenta | 404 | `La cuenta solicitada no existe` |
| `CTA-002` | Cuenta | 409 | `La cuenta no se encuentra en estado ACTIVO` |
| `CTA-003` | Cuenta | 400 | `La cuenta origen y la cuenta destino no pueden ser iguales` |
| `CTA-004` | Cuenta | 409 | `La cuenta de destino pertenece a una moneda distinta` |
| `CLI-001` | Cliente | 404 | `El cliente solicitado no existe` |
| `SAL-001` | Saldo | 409 | `El saldo de la cuenta es insuficiente para la operación` |
| `MON-001` | Monto | 400 | `El monto debe ser mayor que cero y con máximo dos decimales` |
| `MON-002` | Moneda | 409 | `La moneda de la cuenta no está soportada por el sistema` |
| `LIM-001` | Límite | 409 | `El monto supera el límite máximo de mantenimiento de la cuenta` |
| `QR-001` | QR | 400 | `El código QR no es válido` |
| `QR-002` | QR | 409 | `El código QR está inactivo, expirado o su comercio no está disponible` |
| `SER-001` | Servicio | 503 | `El servicio no está disponible en este momento` |
| `ERR-001` | Sistema | 500 | `Ocurrió un error interno, intente nuevamente` |

### Mensajes de éxito por operación

| Operación | `mensaje` con `codigo` 200 |
|---|---|
| `autenticar` | `Autenticación exitosa` |
| `cerrarSesion` | `Sesión cerrada correctamente` |
| `listarCuentasPorCliente` | `Cuentas consultadas correctamente` |
| `consultarCuenta` | `Cuenta consultada correctamente` |
| `consultarMovimientos` | `Movimientos consultados correctamente` |
| `realizarDeposito` | `Depósito realizado correctamente` |
| `realizarRetiro` | `Retiro realizado correctamente` |
| `realizarTransferencia` | `Transferencia realizada correctamente` |
| `consultarCostosMantenimiento` | `Costos de mantenimiento consultados correctamente` |
| `listarAgencias` | `Agencias consultadas correctamente` |
| `consultarComercioQr` | `Código QR válido` |
| `pagarConQr` | `Pago realizado correctamente` |
| `pagarConQr` (clave de idempotencia ya registrada) | `El pago ya fue registrado anteriormente`, con `codigo` 200 y sin mover saldos (RB-17) |

---

## 6. Orden de validación (obligatorio, idéntico en ERS, ECUD, diagramas y código)

### 6.1 Operaciones autenticadas (3 a 9)

```
1. DAT-001  → falta el token (null/vacío)
2. AUTH-003 → el token no existe en el registro de sesiones
3. AUTH-004 → el token expiró (TTL vencido)
4. DAT-001  → falta un parámetro propio de la operación (cuenta, cedula, monto, cuentaDestino)
5. MON-001  → monto ≤ 0 o con más de 2 decimales   [solo 6, 7, 8]
6. CTA-003  → cuenta origen = cuenta destino       [solo 8]
7. CTA-001  → la cuenta no existe
8. CTA-002  → la cuenta no está en estado ACTIVO
9. CTA-004  → la cuenta destino es de otra moneda   [solo 8]
10. SAL-001 → saldo insuficiente                    [solo 7, 8]
11. MON-002 → la moneda de la cuenta no está soportada
12. Éxito o error de persistencia → ERR-001
```

> El orden importa: si una petición viola dos reglas, **gana la que aparece primero en la lista**.
> Los flujos alternativos del ECUD deben respetar esta precedencia.

### 6.2 `autenticar`

```
1. DAT-001  → usuario o clave vacíos
2. AUTH-001 → el usuario no existe o el hash SHA-256 no coincide
3. AUTH-002 → `usuario.vch_emplestado` ∈ {ANULADO, CANCELADO}
4. Éxito    → genera token (TTL 30 min), inserta `logsession`
```

### 6.3 `listarCuentasPorCliente`

```
1. DAT-001 → cedula vacía o token vacío
2. AUTH-003 / AUTH-004 → validación de token
3. CLI-001 → no existe cliente con ese DNI
4. Éxito   → devuelve todas sus cuentas (incluidas no ACTIVO, con su estado visible)
```

### 6.4 `cerrarSesion`

```
1. DAT-001 → token vacío
2. AUTH-003 → el token no existe
3. AUTH-004 → el token expiró (igualmente se cierra la sesión en `logsession`)
4. Éxito    → marca `logsession.fec_salida` y descarta el token
```

---

### 6.5 `listarAgencias`

```
1. DAT-001 → token vacío
2. AUTH-003 / AUTH-004 → validación de token
3. Éxito   → solo las agencias con estado ACTIVA (RB-18)
```

### 6.6 `consultarComercioQr` y `pagarConQr`

Orden de `consultarComercioQr`:

```
1. DAT-001 → contenidoQr o token vacíos
2. AUTH-003 / AUTH-004 → validación de token
3. QR-001  → el contenido no tiene el formato EUREKABANK|PAY|<token> o el token no existe
4. QR-002  → el código está INACTIVO o expirado, o la cuenta receptora no está ACTIVO
5. Éxito   → nombre y moneda del comercio
```

Orden de `pagarConQr` (el orden lo fija el código, `ServicioPagosQr`):

```
1. DAT-001 → contenidoQr, cuentaOrigen o claveIdempotencia vacíos, monto nulo o clave de más de 64 caracteres
2. AUTH-003 / AUTH-004 → validación de token
3. Idempotencia → si claveIdempotencia ya existe en pago_qr, se devuelve el pago anterior con 200 (RB-17)
4. MON-001 → monto ≤ 0 o con más de 2 decimales
5. QR-001 / QR-002 → validación del código QR (pasos 3 y 4 de consultarComercioQr)
6. CTA-003 → la cuenta origen es la misma que la cuenta receptora del comercio
7. CTA-001 → la cuenta origen no existe
8. CTA-002 → la cuenta origen no está en estado ACTIVO
9. CTA-004 → la moneda de la cuenta origen es distinta de la del comercio
10. SAL-001 → saldo insuficiente
11. MON-002 → la moneda de la cuenta no está soportada
12. Éxito o error de persistencia → ERR-001
```

## 7. Reglas de negocio (congeladas)

| Regla | Enunciado | Fuente |
|---|---|---|
| **RB-01** | Todo importe se maneja con `BigDecimal`, escala 2, redondeo `HALF_UP`. Nunca `double`/`float`. | BDD `decimal(12,2)` |
| **RB-02** | Un movimiento es una transacción única: actualiza `cuenta.dec_cuensaldo`, `cuenta.int_cuencontmov` e inserta en `movimiento`. Si algo falla, **rollback completo**. | Integridad referencial |
| **RB-03** | El saldo se bloquea con `SELECT ... FOR UPDATE` antes de operar; el saldo nunca queda negativo. | Consistencia |
| **RB-04** | `int_movinumero` = `cuenta.int_cuencontmov` anterior + 1. | `cuenta.int_cuencontmov` |
| **RB-05** | **Depósito**: saldo += monto; movimiento tipo `003` (INGRESO); `chr_cuenreferencia` = NULL. | `tipomovimiento` |
| **RB-06** | **Retiro**: saldo −= monto; movimiento tipo `004` (SALIDA); `chr_cuenreferencia` = NULL; exige saldo suficiente. | `tipomovimiento` |
| **RB-07** | **Transferencia**: saldo origen −= monto, saldo destino += monto, **en una sola transacción**. Dos movimientos: `009` (SALIDA) en el origen con `chr_cuenreferencia` = cuenta destino, y `008` (INGRESO) en el destino con `chr_cuenreferencia` = cuenta origen. Cada cuenta usa su propio contador. | `tipomovimiento` |
| **RB-08** | **ITF**: solo en transferencias. `itf = round(monto × valor(parametro '001') / 100, 2)`. Si `itf > 0`, se registra un movimiento `007` (SALIDA) adicional en la cuenta origen y se descuenta del saldo. | `parametro 001` |
| **RB-09** | **Costo por movimiento**: si el número de movimiento N supera `parametro '002'` (15), se cobra `costomovimiento.dec_costimporte` de la moneda de la cuenta y se registra movimiento `010` (SALIDA). El movimiento N es sin costo si N ≤ 15. | `parametro 002` + `costomovimiento` |
| **RB-10** | **Costo de mantenimiento**: se aplica (proyecta) cuando `cuenta.dec_cuensaldo ≤ cargomantenimiento.dec_cargMontoMaximo`; importe = `cargomantenimiento.dec_cargImporte`. | `cargomantenimiento` |
| **RB-11** | **Interés mensual (proyectado)**: `round(saldo × interesmensual.dec_inteimporte / 100, 2)`. | `interesmensual` |
| **RB-12** | El **cobro efectivo** del mantenimiento y el **abono** del interés mensual los ejecuta un **proceso batch externo** fuera del alcance de este servicio; el servicio solo los **proyecta** en `consultarCostosMantenimiento`. | Límite de alcance documentado |
| **RB-13** | La autenticación compara el **hash SHA-256** recibido contra `usuario.vch_emplclave` con `MessageDigest.isEqual` (comparación en tiempo constante). | Seguridad |
| **RB-14** | El token es un UUID aleatorio, con TTL de **30 minutos**, almacenado en un `ConcurrentHashMap` en memoria. Cada sesión abierta inserta una fila en `logsession`; `cerrarSesion` la cierra con `fec_salida`. | `logsession` |
| **RB-15** | **Código QR**: su contenido es `EUREKABANK|PAY|<token UUID>`. El token solo localiza el comercio y **no autoriza un pago por sí mismo**. | `comercio_qr` |
| **RB-16** | **Pago QR sin ITF ni costo**: no aplica ITF (RB-08 es solo de transferencias) ni cargo por movimiento (RB-09). Se registra en el libro de movimientos como transferencia (`009` SALIDA en la cuenta origen y `008` INGRESO en la cuenta del comercio) y además en `pago_qr`, en una sola transacción (RB-02). | `pago_qr` |
| **RB-17** | **Idempotencia**: `claveIdempotencia` es única en `pago_qr`. Si ya existe, se devuelve el pago anterior con código 200 y sin mover saldos. | `uq_pago_qr_idempotencia` |
| **RB-18** | **Agencias**: `listarAgencias` devuelve solo las sucursales con `ubicacion_sucursal.vch_estado = 'ACTIVA'`. Las coordenadas de la semilla son aproximadas y no verificadas: no son direcciones reales y deben confirmarse antes de presentarlas. | `05_mashup.sql` |

---

## 8. Casos de uso (13)

| CU | Nombre | Operación(es) | Códigos de error propios | Modelos |
|---|---|---|---|---|
| **CU-01** | Autenticarse en el sistema | `autenticar`, `cerrarSesion` | DAT-001, AUTH-001, AUTH-002, AUTH-003, AUTH-004 | `CU_01_Autenticarse.oom` / `DA_01_Autenticarse.oom` / `DS_01_Autenticarse.oom` |
| **CU-02** | Validar la sesión del usuario | transversal (ops 3–9) | AUTH-003, AUTH-004 | `CU_02_ValidarSesion.oom` / `DA_02_ValidarSesion.oom` / `DS_02_TokenInvalido.oom` |
| **CU-03** | Consultar las cuentas de un cliente | `listarCuentasPorCliente`, `consultarCuenta` | CLI-001, CTA-001, CTA-002 | `CU_03_ConsultarCuentas.oom` / `DA_03_ConsultarCuentas.oom` / `DS_03_ConsultarCuentas.oom` |
| **CU-04** | Consultar los movimientos de una cuenta | `consultarMovimientos` | CTA-001, CTA-002 | `CU_04_ConsultarMovimientos.oom` / `DA_04_ConsultarMovimientos.oom` / `DS_04_ConsultarMovimientos.oom` |
| **CU-05** | Realizar un depósito | `realizarDeposito` | MON-001, CTA-001, CTA-002, MON-002 | `CU_05_RealizarDeposito.oom` / `DA_05_RealizarDeposito.oom` / `DS_05_RealizarDeposito.oom` |
| **CU-06** | Realizar un retiro | `realizarRetiro` | MON-001, CTA-001, CTA-002, SAL-001, MON-002 | `CU_06_RealizarRetiro.oom` / `DA_06_RealizarRetiro.oom` / `DS_06_RealizarRetiro.oom` |
| **CU-07** | Realizar una transferencia | `realizarTransferencia` | MON-001, CTA-001, CTA-002, CTA-003, CTA-004, SAL-001, MON-002 | `CU_07_RealizarTransferencia.oom` / `DA_07_RealizarTransferencia.oom` / `DS_07_RealizarTransferencia.oom` |
| **CU-08** | Consultar los costos de mantenimiento | `consultarCostosMantenimiento` | CTA-001, CTA-002, MON-002 | `CU_08_ConsultarCostosMantenimiento.oom` / `DA_08_ConsultarCostosMantenimiento.oom` / `DS_08_ConsultarCostosMantenimiento.oom` |
| **CU-09** | Generar la respuesta estructurada | transversal (todas) | — | `CU_09_RespuestaEstructurada.oom` / `DA_09_RespuestaEstructurada.oom` / `DS_09_RespuestaEstructurada.oom` |
| **CU-10** | Gestionar token inválido o expirado | transversal (ops 3–9) | AUTH-003, AUTH-004 | `CU_10_TokenInvalidoExpirado.oom` / `DA_10_TokenInvalidoExpirado.oom` / `DS_10_SesionExpirada.oom` |
| **CU-11** | Gestionar errores de negocio | transversal (todas) | CTA-001..004, CLI-001, SAL-001, MON-001/002, LIM-001, DAT-001, ERR-001 | `CU_11_ErroresNegocio.oom` / `DA_11_ErroresNegocio.oom` / `DS_11_ErrorNegocio.oom` |
| **CU-12** | Consultar agencias y su ubicación | `listarAgencias` | AUTH-003, AUTH-004 | Pendiente: `CU_12`, `DA_12`, `DS_12` |
| **CU-13** | Pagar con código QR | `consultarComercioQr`, `pagarConQr` | DAT-001, AUTH-003, AUTH-004, MON-001, QR-001, QR-002, CTA-001..004, SAL-001, MON-002 | Pendiente: `CU_13`, `DA_13`, `DS_13` |

> **Los CU-01 a CU-11 tienen ficha propia en el ECUD y modelo propio en las 3 familias de diagramas.** CU-12 y CU-13 (mashup, v2.0) todavía no tienen modelos ni ficha: quedan pendientes.
> Esto replica exactamente el patrón del proyecto `TI.1.1` del docente (11 CU, 11 fichas, 12 `.oom`
> por familia). Los CU transversales (02, 09, 10, 11) se dibujan con `<<include>>` hacia los CU que
> los usan, pero **sí** tienen ficha y modelo propio.
>
> Además: `CU_Sistema.oom` (diagrama general de casos de uso), `DA_00_Sistema_General.oom` y
> `DS_12_Sistema_General.oom`.

---

## 9. Actores (congelados)

| Actor | Código | Tipo | Descripción |
|---|---|---|---|
| Cliente Bancario | `ACT-001` | humano | Persona con cuenta en EURECABANK; opera por el ATM/ventanilla, represented por los clientes de software |
| Cliente de Software Consola | `ACT-002` | sistema | `04. CLICON/EUREKABANK_SOAP_JAVA_CON` — **responsabilidad de Mateo** |
| Cliente de Software Escritorio | `ACT-003` | sistema | `04. CLIESC/` — responsabilidad del compañero 1 |
| Cliente de Software Web | `ACT-004` | sistema | `04. CLIWEB/` — responsabilidad del compañero 2 |
| Cliente de Software Móvil | `ACT-005` | sistema | `04. CLIMOV/` — responsabilidad del compañero 3 |
| Base de Datos EUREKABANK | `ACT-006` | sistema externo | Amazon RDS for MySQL 8.4 con el esquema `eurekabank` (20 tablas) |
| Proceso Batch de Mantenimiento | `ACT-007` | sistema externo | Proceso que cobra mantenimiento y abona interés (fuera de alcance, ver RB-12) |

---

## 10. Estructura del servidor (paquetes Java, congelada)

```
ec.edu.monster
├── controladores.ws
│   └── WSEUREKABANK                  ← fachada @WebService, SIN lógica de negocio
├── seguridad
│   ├── TokenServicio                 ← registro de tokens (ConcurrentHashMap) + TTL
│   └── ServicioAutenticacion         ← valida usuario/clave contra la tabla `usuario`
├── servicios
│   ├── ServicioCuentas               ← listarCuentasPorCliente, consultarCuenta
│   ├── ServicioMovimientos           ← consultarMovimientos, deposito, retiro, transferencia
│   ├── ServicioCostos                ← consultarCostosMantenimiento
│   ├── ServicioAgencias              ← listarAgencias (v2.0)
│   └── ServicioPagosQr               ← consultarComercioQr, pagarConQr (v2.0)
├── modelos                          ← SOLO atributos, constructores, getters y setters
│   ├── RespuestaBase, RespuestaAutenticacion, RespuestaCuentas, RespuestaCuenta,
│   │   RespuestaMovimientos, RespuestaMovimiento, RespuestaTransferencia, RespuestaCostos,
│   │   RespuestaAgencias, RespuestaComercioQr, RespuestaPagoQr (v2.0)
│   ├── CuentaDTO, MovimientoDTO, AgenciaDTO, ComercioQrDTO, PagoQrDTO
│   └── CodigoRespuesta               ← enum con los 19 códigos de §5 (incluido 200)
├── datos
│   ├── ProveedorConexion             ← DataSource por variables de entorno
│   ├── ClienteDAO, CuentaDAO, MovimientoDAO, UsuarioDAO, ParametroDAO,
│   │   TipoMovimientoDAO, MonedaDAO, CostoDAO, LogSessionDAO,
│   │   AgenciaDAO, ComercioQrDAO, PagoQrDAO (v2.0)
└── utilidades
    ├── Codigos                        ← constantes de mensajes
    └── FormatoDinero                  ← formateo BigDecimal a 2 decimales
```

**Reglas del docente que no se negocian:**
- En `modelos` **solo** atributos, constructores, getters y setters. Cero lógica.
- La lógica de negocio vive en `servicios`; el acceso a datos en `datos`; la fachada no decide nada.
- `@WebService(serviceName="WSEUREKABANK", portName="WSEUREKABANKPort", ...)`, estilo `document/literal wrapped`.
- Cada operación devuelve **siempre** el sobre; nunca lanza excepciones al cliente por regla de negocio.

---

## 11. Configuración (variables de entorno, congelada)

| Variable | Defecto | Uso |
|---|---|---|
| `EUREKABANK_DB_PERFIL` | `local` (o la línea `eurekabank.db.perfil` de `eurekabank.properties`) | `local` o `nube`; con `nube` los datos de RDS salen de `eurekabank-nube.properties`, fuera del repositorio |
| `EUREKABANK_DB_URL` | `jdbc:mysql://127.0.0.1:3306/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil` (desarrollo local) | URL del JDBC. En la entrega apunta al endpoint de Amazon RDS del grupo, que no se publica en el repositorio |
| `EUREKABANK_DB_USUARIO` | `eurekabank_app` | Usuario de aplicación |
| `EUREKABANK_DB_CLAVE` | `EurekaBank2026!` (clave de desarrollo; **debe rotarse** antes de cualquier uso real) | Clave de aplicación |
| `EUREKABANK_TOKEN_MINUTOS` | `30` | TTL del token de sesión |
| `EUREKABANK_ORIGENES_CORS` | `*` | Orígenes permitidos (el cliente web necesita `http://localhost:4200`) |

---

## 12. Semilla de usuarios (congelada) — contraseña = SHA-256 hex de la clave entre paréntesis

| `chr_emplcodigo` | `vch_emplusuario` | `vch_emplclave` (SHA-256) | Clave real | Estado |
|---|---|---|---|---|
| `0001` | `cromero` | `891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4` | `Cromero2026` | ACTIVO |
| `0002` | `lcastro` | `d4b83a0cf9194ca8c9d5cb3f714596cfeb6543df33b618f9b05ef174df87aea4` | `Castro2026` | ACTIVO |
| `0003` | `creyes` | `32b3491336522e073489725b5daf298cd749007a` | *(sin clave conocida — ANULADO)* | ANULADO |
| `0004` | `aramos` | `f0bd8805123716f1d5237930643ae643b43c7f378ff8d387090eacfa73a128ee` | `Ramos2026` | ACTIVO |
| `0005` | `cvalencia` | `c8a50f632c3c4baf27fc05facb1883104e1d16ef` | *(sin clave conocida — ACTIVO)* | ACTIVO |
| `0006` | `rcruz` | `c6a5a412bea19bfa4133c0a15a97c20ddd49dc519330e07d82bdd9db926cc0ac` | `Cruz2026` | ACTIVO |
| `0007` | `ediaz` | `3718e00ac45cec21633e2211af9b77cd0a193698` | *(sin clave conocida — ANULADO)* | ANULADO |
| `0008` | `csarmiento` | `4503389bee2ee5ed2daf0125d825d7e364215989cce0f15804e67ac0fbce9adc` | `Sarmiento2026` | ANULADO |
| `0009` | `lpachas` | `386796f4e78be3c0ee919f1d97805e891fd076a940ba7e09db5601d94797b088` | `Pachas2026` | ACTIVO |
| `0010` | `htello` | `c35eb4169bb3099e24bf0590f0b3a6f3bab1a1d0cee46b182e8fb639e51b71e0` | `Tello2026` | ACTIVO |
| `0011` | `pcarrasco` | `558c296936404a839676a427bc1e63e94db38f5404d489cbe2bde9ab79a51c85` | `Carrasco2026` | ACTIVO |

> Los usuarios `creyes`, `cvalencia`, `ediaz` conservan el hash del *dump* de la guía (SHA-1 de 40
> caracteres). **No son utilizables** para autenticarse porque el sistema exige SHA-256 de 64
> caracteres (RB-13): la comparación falla y se devuelve `AUTH-001`. Se conservan para que la tabla
> tenga el mismo contenido que la guía. `creyes` y `ediaz` además están `ANULADO`, lo que activa
> `AUTH-002` en caso de que se prueben.

---

## 13. Estructura del cliente de consola (paquetes, congelada)

```
ec.edu.monster.consola
├── Main                              ← arranque, menú principal
├── cliente
│   └── ClienteWSEUREKABANK           ← stub JAX-WS generado desde el WSDL local
├── controlador
│   ├── ControladorAutenticacion
│   ├── ControladorCuentas
│   ├── ControladorMovimientos
│   └── ControladorCostos
├── modelo
│   └── SesionUsuario                 ← token, empleado, expiración
├── vista
│   ├── VistaAutenticacion, VistaCuentas, VistaMovimientos, VistaCostos, VistaMenu
└── util
    ├── Consola, Teclado, Formato, ExcepcionServicio
```

**Reglas:**
- El WSDL **local** va en `src/main/resources/wsdl/WSEUREKABANK.wsdl` + `WSEUREKABANK_schema.xsd`.
  El cliente **compila con el servidor apagado** (corrige el defecto de la guía, que usa
  `jaxws-maven-plugin` contra `localhost:8080`).
- La dirección del servicio se resuelve así: argumento `arg0` → `-Dws.url` → variable de entorno
  `WS_URL` → defecto `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`.
- Timeouts: conexión 5 s, lectura 30 s.
- La consola **no** usa las operaciones 10 a 12 (el mashup solo va en web y móvil). Su copia del WSDL debe ser la v2.0 para que ambos clientes compartan el mismo contrato (pendiente de verificar).
- `WebServiceException` → `ExcepcionServicio` con mensaje de `SER-001`.

---

## 14. Reglas de los diagramas PowerDesigner

| Aspecto | Regla |
|---|---|
| Casos de uso | `01_CASOS_USO/`: **12 `.oom`** = `CU_Sistema.oom` (general, con todos los actores y las relaciones `<<include>>`) + `CU_01_Autenticarse.oom` … `CU_11_ErroresNegocio.oom` (uno por CU). |
| Actividad | `02_ACTIVIDAD/`: **12 `.oom`** = `DA_00_Sistema_General.oom` + `DA_01_Autenticarse.oom` … `DA_11_ErroresNegocio.oom`. |
| Secuencia | `03_SECUENCIA/`: **12 `.oom`** = `DS_01_Autenticarse.oom` … `DS_11_ErrorNegocio.oom` + `DS_12_Sistema_General.oom`. Un modelo por CU con el flujo principal; los CU 02, 09, 10 y 11 muestran el flujo de error. |
| Clases | `04_CLASES/`: **2 `.oom`** = `DC_Servidor.oom` (paquetes del servidor, sección de clases) + `DC_Cliente_Consola.oom` (paquetes de la consola). Deben ser **verificables contra el código real**: los nombres de clase, atributos y métodos se toman del Java implementado, no inventados. |
| Arquitectura | `05_ARQUITECTURA/`: **1 `.eam`** = `DA_EUREKABANK_SOAP_JAVA.eam`: 3 áreas (Consumidores / Controlador-Payara / Modelo-MySQL), 4 aplicaciones cliente (consola, escritorio, web, móvil), enlace SOAP y enlace JDBC. |
| MER | `02. MER/02. LOGICO/ML_EUREKABANK.ldm` (20 entidades con atributos, PK, FK y cardinalidades: 17 de la guía y 3 del mashup) + `02. MER/03. FISICO/MF_EUREKABANK.pdm` (20 tablas con tipos MySQL 8.4, PK, FK, índices y CHECK). El conceptual va en `02. MER/01. CONCEPTUAL/`. |
| Rutas | Todos los `.prj` y el `.sws` con **rutas relativas**. Cero rutas absolutas. Nombre del workspace: `SOAP_JAVA_CONBDD_GR03.sws` en la raíz del proyecto. |
| Figuras | Cada modelo se exporta a imagen desde PowerDesigner y se incrusta en el ERS, el ECUD y el manual con su pie numerado. |
| Estado v2.0 | **Pendiente de PowerDesigner:** los modelos `.cdm`/`.ldm`/`.pdm` y los `.oom` de CU-12 y CU-13 deben abrirse y actualizarse en PowerDesigner 16.5; el diagrama de clases de cliente web y móvil (`DC_Cliente_Web`, `DC_Cliente_Movil`) debe incluir el mashup. |
| Archivos por carpeta | Cada familia de diagramas lleva su `<FAMILIA>.prj` y `<FAMILIA>.pjb` (proyecto PowerDesigner) al que se registran sus modelos. |

### Plantilla de la ficha del ECUD (obligatoria, replicada del `TI.1.1` del docente)

Cada ficha es **una tabla** con estas filas, en este orden:

| Fila | Contenido |
|---|---|
| Nombre Caso de Uso | Nombre del CU |
| Identificador | `CU-01` … `CU-11` |
| Descripción | Párrafo de 3–5 líneas: qué hace, con qué operación SOAP, qué devuelve |
| Meta | Objetivo del CU desde el punto de vista del usuario |
| Estado / Versión | `Activo` / `1.0` |
| Autores | Los nombres del grupo (los del `TI.1.1` son *Eduardo García, Brayan Jacome, Mateo Iza*; **confirma con Mateo los de este grupo** y usa esos si no hay respuesta) |
| Fecha creación / Fecha modificación | `DD/MM/AAAA` (usar `03/11/2026`) |
| Datos de entrada | Lista `parámetro: descripción` |
| Datos de salida | Lista `resultado: descripción` (extensión sobre el `TI.1.1`) |
| Precondiciones | Lista de condiciones que deben cumplirse |
| Post condiciones | `Éxito: ...` / `Fallo: ...` |
| Gráfico | `Ilustración N. Caso de Uso de <nombre>` + la imagen del modelo |
| Flujo básico | Tabla de dos columnas `Actor` / `Sistema` con los pasos numerados 1..n |
| Flujo Alternativo | `FA-01 <condición> (paso n): <código> <mensaje literal>` … (un FA por cada código de error del CU) |
| Casos de uso incluidos | `<<include>>` hacia los CU que usa |
| Casos de uso extendidos | `<<extend>>` o vacío |
| Pruebas de aceptación | 2–4 condiciones verificables (extensión sobre el `TI.1.1`) |

Reglas de la plantilla:
- El **orden de los pasos** del flujo básico debe coincidir con el **orden de validación** de §6.
- Los **mensajes literales** de los FA son los de §5, **idénticos**, sin variantes.
- Cada "Gráfico" lleva su modelo en `01_CASOS_USO` y su imagen incrustada en el propio ECUD.
- El documento lleva **Índice de tablas** e **Índice de ilustraciones** como campos de Word (TOC), con los títulos `Tabla N. ECUD – CU-01: <nombre>` e `Ilustración N. Caso de Uso de <nombre>`.

---

## 15. Trazabilidad de requisitos (semilla para el ERS)

| RF | Nombre | CU | Operación |
|---|---|---|---|
| RF-01 | Autenticar usuario | CU-01 | `autenticar` |
| RF-02 | Cerrar sesión | CU-01 | `cerrarSesion` |
| RF-03 | Validar token de sesión | CU-02 | transversal |
| RF-04 | Listar cuentas por cliente | CU-03 | `listarCuentasPorCliente` |
| RF-05 | Consultar una cuenta | CU-03 | `consultarCuenta` |
| RF-06 | Consultar movimientos | CU-04 | `consultarMovimientos` |
| RF-07 | Realizar depósito | CU-05 | `realizarDeposito` |
| RF-08 | Realizar retiro | CU-06 | `realizarRetiro` |
| RF-09 | Realizar transferencia | CU-07 | `realizarTransferencia` |
| RF-10 | Consultar costos de mantenimiento | CU-08 | `consultarCostosMantenimiento` |
| RF-11 | Emitir respuesta estructurada | CU-09 | transversal |
| RF-12 | Consultar agencias y su ubicación | CU-12 | `listarAgencias` |
| RF-13 | Identificar comercio por código QR | CU-13 | `consultarComercioQr` |
| RF-14 | Pagar con código QR | CU-13 | `pagarConQr` |

---

## 16. Entorno de pruebas (congelado para todos los agentes)

| Recurso | Valor |
|---|---|
| **MySQL 8.4 de pruebas** | Instancia Amazon RDS del grupo, esquema `eurekabank`. Las pruebas de integración usan `EUREKABANK_DB_USUARIO` y recargan datos con `sp_cargar_datos_prueba()` como administrador (`EUREKABANK_DB_ADMIN_USUARIO` / `EUREKABANK_DB_ADMIN_CLAVE`). Credenciales por variables de entorno, nunca en el repositorio |
| Driver | `com.mysql.cj.jdbc.Driver` (mysql-connector-j 8.4.0) |
| URL de pruebas | Valor de `EUREKABANK_DB_URL` (endpoint RDS con SSL) |
| Maven | `"C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"` (**no** está en el PATH) |
| JDK | Temurin 25 → compilar con `<maven.compiler.release>17</maven.compiler.release>` |
| Payara | `C:\payara7\bin\asadmin.bat`, dominio `domain1` |
| PowerDesigner | `C:\Program Files (x86)\Sybase\PowerDesigner 16` (32 bits) |
| **Docker** | **No instalado** en la estación. `03. BDD/docker-compose.yml` queda para los compañeros; el esquema del grupo se despliega con los scripts `00` a `05` sobre RDS |
