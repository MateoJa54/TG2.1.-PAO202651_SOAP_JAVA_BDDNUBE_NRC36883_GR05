# EURECABANK - Servidor SOAP (Java / Jakarta EE)

Servidor web SOAP del banco EURECABANK. Publica las nueve operaciones del
contrato congelado `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md`
sobre MySQL 8.4.

| Item | Valor |
|---|---|
| Servicio | `WSEUREKABANK` |
| Estilo SOAP | SOAP 1.1 `document` / `literal` / `wrapped` |
| Namespace | `http://ws.monster.edu.ec/` |
| Contexto (WAR) | `EUREKABANK_SOAP_JAVA` |
| Endpoint | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK` |
| WSDL | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl` |
| XSD | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?xsd=1` |
| Base de datos | MySQL 8.4, esquema `eurekabank` (17 tablas) |

El contrato de referencia esta en `04. SERVIDOR/contrato/`
(`WSEUREKABANK.wsdl` + `WSEUREKABANK_schema.xsd`): el servidor publica un
WSDL con los mismos nombres de operaciones, parametros, tipos y elementos.

---

## 1. Estructura de paquetes

```
04. SERVIDOR/EUREKABANK_SOAP_JAVA/
├── pom.xml
└── src
    ├── main
    │   ├── java/ec/edu/monster
    │   │   ├── controladores/ws
    │   │   │   ├── WSEUREKABANK.java        interfaz SEI del contrato
    │   │   │   └── WSEUREKABANKImpl.java     fachada @WebService, solo delega
    │   │   ├── seguridad
    │   │   │   ├── TokenServicio.java        registro de tokens (UUID + TTL)
    │   │   │   ├── ServicioAutenticacion.java autenticacion y cierre de sesion
    │   │   │   └── FiltroCors.java           filtro CORS
    │   │   ├── servicios
    │   │   │   ├── ServicioCuentas.java      listarCuentasPorCliente, consultarCuenta
    │   │   │   ├── ServicioMovimientos.java  consultarMovimientos, deposito, retiro, transferencia
    │   │   │   ├── ServicioCostos.java       consultarCostosMantenimiento
    │   │   │   └── FabricaRespuestas.java    fabrica de sobres de respuesta
    │   │   ├── modelos                      SOLO atributos, constructores, getters y setters
    │   │   │   ├── RespuestaBase.java        sobre comun (estado, codigo, mensaje)
    │   │   │   ├── RespuestaAutenticacion.java
    │   │   │   ├── RespuestaCuentas.java
    │   │   │   ├── RespuestaCuenta.java
    │   │   │   ├── RespuestaMovimientos.java
    │   │   │   ├── RespuestaMovimiento.java
    │   │   │   ├── RespuestaTransferencia.java
    │   │   │   ├── RespuestaCostos.java
    │   │   │   ├── CuentaDTO.java
    │   │   │   ├── MovimientoDTO.java
    │   │   │   └── CodigoRespuesta.java      enum con los 17 codigos y su mensaje literal
    │   │   ├── datos
    │   │   │   ├── ProveedorConexion.java    conexiones JDBC por entorno
    │   │   │   ├── UnidadTrabajo.java        puerto de la transaccion
    │   │   │   ├── UnidadTrabajoJdbc.java    transaccion con commit y rollback
    │   │   │   └── <Nombre>DAO.java          repositorios JDBC ( ClienteDAO, CuentaDAO,
    │   │   │                                 MovimientoDAO, UsuarioDAO, ParametroDAO,
    │   │   │                                 TipoMovimientoDAO, MonedaDAO, CostoDAO,
    │   │   │                                 LogSessionDAO )
    │   │   └── utilidades
    │   │       ├── Codigos.java              constantes de los mensajes
    │   │       ├── FormatoDinero.java        BigDecimal de escala 2, HALF_UP
    │   │       ├── HashClave.java            SHA-256 hexadecimal y comparacion en tiempo constante
    │   │       └── Textos.java               comprobacion de textos vacios
    │   ├── resources/eurekabank.properties   configuracion por defecto
    │   └── webapp
    │       ├── index.html                    pagina de verificacion
    │       └── WEB-INF
    │           ├── web.xml                    servlet de JAX-WS, filtro CORS
    │           ├── beans.xml
    │           └── sun-jaxws.xml              descriptor de implementacion del endpoint
    └── test/java/ec/edu/monster/pruebas      318 pruebas JUnit 5
```

Cada repositorio tiene su interfaz (`IClienteDAO`, `ICuentaDAO`, ...) y su
implementacion JDBC (`ClienteDAO`, `CuentaDAO`, ...). Las interfaces son los
puertos que usan los servicios: las pruebas unitarias los sustituyen por
dobles en memoria y nunca tocan la base de datos.

---

## 2. Configuracion

El orden de resolucion de cada valor es: **variable de entorno -> propiedad
del sistema -> `eurekabank.properties` -> valor por defecto**.

| Variable de entorno | Propiedad del sistema | Clave en `eurekabank.properties` | Defecto |
|---|---|---|---|
| `EUREKABANK_DB_URL` | `eurekabank.db.url` | `eurekabank.db.url` | `jdbc:mysql://127.0.0.1:3306/eurekabank?...` |
| `EUREKABANK_DB_USUARIO` | `eurekabank.db.usuario` | `eurekabank.db.usuario` | `eurekabank_app` |
| `EUREKABANK_DB_CLAVE` | `eurekabank.db.clave` | `eurekabank.db.clave` | `EurekaBank2026!` |
| `EUREKABANK_TOKEN_MINUTOS` | `eurekabank.token.minutos` | `eurekabank.token.minutos` | `30` |
| `EUREKABANK_ORIGENES_CORS` | `eurekabank.cors.origenes` | `eurekabank.cors.origenes` | `*` |

Para MySQL en Docker (puerto publicado 3306):

```bash
export EUREKABANK_DB_URL="jdbc:mysql://127.0.0.1:3306/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil"
export EUREKABANK_DB_USUARIO="eurekabank_app"
export EUREKABANK_DB_CLAVE="EurekaBank2026!"
```

En Windows, lo mismo con `$env:EUREKABANK_DB_URL = "..."` antes de arrancar
Payara (el dominio hereda las variables del proceso que lo levanta).

---

## 3. Compilar

Maven no esta en el `PATH`; se usa el de NetBeans:

```bash
"C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -B clean package
```

Genera `target/EUREKABANK_SOAP_JAVA.war`. Compila con `release 17` (funciona
con cualquier JDK 17 o superior; en el laboratorio, Temurin 25).

---

## 4. Desplegar en Payara

```bash
"C:\payara7\bin\asadmin.bat" start-domain domain1
"C:\payara7\bin\asadmin.bat" deploy --name EUREKABANK_SOAP_JAVA --contextroot EUREKABANK_SOAP_JAVA target\EUREKABANK_SOAP_JAVA.war
```

Comprobar y recoger:

```bash
curl http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl
"C:\payara7\bin\asadmin.bat" undeploy EUREKABANK_SOAP_JAVA
"C:\payara7\bin\asadmin.bat" stop-domain domain1
```

El `WEB-INF/sun-jaxws.xml` es necesario: el `WSServlet` de Payara no publica
el endpoint sin ese descriptor (declara la clase de implementacion y la ruta).

---

## 5. Probar con curl

### 5.1 Autenticar

La clave que viaja por el cable es el SHA-256 hexadecimal de la clave real
(decision D7 del contrato congelado: el cliente envia el hash y el servidor lo
compara contra `usuario.vch_emplclave`). SHA-256 de `Cromero2026`:

```
891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4
```

```bash
curl -s -X POST http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK \
  -H 'Content-Type: text/xml; charset=utf-8' -H 'SOAPAction: ""' \
  --data-binary '<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
  <soapenv:Body>
    <ns2:autenticar xmlns:ns2="http://ws.monster.edu.ec/">
      <usuario>cromero</usuario>
      <clave>891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4</clave>
    </ns2:autenticar>
  </soapenv:Body>
</soapenv:Envelope>'
```

Respuesta:

```xml
<ns2:autenticarResponse xmlns:ns2="http://ws.monster.edu.ec/"><return>
  <codigo>200</codigo><estado>OK</estado><mensaje>Autenticación exitosa</mensaje>
  <empleado>0001</empleado><expiracion>2026-11-03T19:47:05</expiracion>
  <nombreEmpleado>Carlos Alberto Romero Castillo</nombreEmpleado>
  <rol>Procesos</rol><token>7a431a69-9152-4435-a48c-93b1f67ec912</token>
</return></ns2:autenticarResponse>
```

### 5.2 Las nueve operaciones

| # | Operacion | Parametros | Ejemplo de peticion (`<ns2:...>`) |
|---|---|---|---|
| 1 | `autenticar` | `usuario`, `clave` | `<usuario>cromero</usuario><clave>891337e9...</clave>` |
| 2 | `cerrarSesion` | `token` | `<token>7a431a69-...</token>` |
| 3 | `listarCuentasPorCliente` | `cedula`, `token` | `<cedula>06914897</cedula><token>7a431a69-...</token>` |
| 4 | `consultarCuenta` | `cuenta`, `token` | `<cuenta>00200002</cuenta><token>7a431a69-...</token>` |
| 5 | `consultarMovimientos` | `cuenta`, `token` | `<cuenta>00200002</cuenta><token>7a431a69-...</token>` |
| 6 | `realizarDeposito` | `cuenta`, `monto`, `token` | `<cuenta>00200002</cuenta><monto>100.00</monto><token>7a431a69-...</token>` |
| 7 | `realizarRetiro` | `cuenta`, `monto`, `token` | `<cuenta>00200002</cuenta><monto>100.00</monto><token>7a431a69-...</token>` |
| 8 | `realizarTransferencia` | `cuentaOrigen`, `cuentaDestino`, `monto`, `token` | `<cuentaOrigen>00200002</cuentaOrigen><cuentaDestino>00200001</cuentaDestino><monto>50.00</monto><token>7a431a69-...</token>` |
| 9 | `consultarCostosMantenimiento` | `cuenta`, `token` | `<cuenta>00200002</cuenta><token>7a431a69-...</token>` |

Plantilla de sobre (SOAP 1.1, `document/literal/wrapped`):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
  <soapenv:Body>
    <ns2:realizarDeposito xmlns:ns2="http://ws.monster.edu.ec/">
      <cuenta>00200002</cuenta><monto>100.00</monto><token>7a431a69-...</token>
    </ns2:realizarDeposito>
  </soapenv:Body>
</soapenv:Envelope>
```

### 5.3 Respuestas de error

El servidor nunca lanza una excepcion al cliente por una regla de negocio: el
sobre llega con `estado=ERROR` y el codigo del catalogo.

| Situacion | Codigo | Mensaje |
|---|---|---|
| Faltan datos (token vacio, cuenta vacia, monto nulo) | `DAT-001` | Los datos de la petición están incompletos o son incorrectos |
| Usuario o clave incorrectos | `AUTH-001` | El usuario o la contraseña son incorrectos |
| Usuario inactivo | `AUTH-002` | El usuario se encuentra inactivo |
| Token inexistente | `AUTH-003` | El token de sesión no es válido |
| Token expirado | `AUTH-004` | El token de sesión ha expirado, inicie sesión nuevamente |
| Cliente inexistente | `CLI-001` | El cliente solicitado no existe |
| Cuenta inexistente | `CTA-001` | La cuenta solicitada no existe |
| Cuenta no ACTIVA | `CTA-002` | La cuenta no se encuentra en estado ACTIVO |
| Origen y destino iguales | `CTA-003` | La cuenta origen y la cuenta destino no pueden ser iguales |
| Monedas distintas | `CTA-004` | La cuenta de destino pertenece a una moneda distinta |
| Saldo insuficiente | `SAL-001` | El saldo de la cuenta es insuficiente para la operación |
| Monto <= 0 o con mas de 2 decimales | `MON-001` | El monto debe ser mayor que cero y con máximo dos decimales |
| Moneda no soportada | `MON-002` | La moneda de la cuenta no está soportada por el sistema |
| Fallo interno | `ERR-001` | Ocurrió un error interno, intente nuevamente |

---

## 6. Pruebas

```bash
"C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -B clean package
```

318 pruebas JUnit 5 repartidas en 20 clases:

| Area | Clases | Que cubren |
|---|---|---|
| Catalogo | `CodigoRespuestaTest`, `FabricaRespuestasTest` | Los 17 codigos con su mensaje literal, los 9 mensajes de exito |
| Importes | `FormatoDineroTest` | Escala 2, `HALF_UP`, 0.01, negativos, porcentajes |
| Seguridad | `HashClaveTest`, `TokenServicioTest`, `ServicioAutenticacionTest`, `FiltroCorsTest` | SHA-256, comparacion en tiempo constante, TTL de 30 min con reloj falso, token valido / inexistente / expirado, orden de validacion 6.2 y 6.4 |
| Servicios | `ServicioCuentasTest`, `ServicioMovimientosTest`, `ServicioCostosTest` | Orden de validacion 6.1, las 14 reglas de negocio, ITF, cargo por movimiento, umbral de 15 operaciones, proyeccion de costos |
| Fachada | `WSEUREKABANKImplTest` | Las 9 operaciones devuelven el sobre, un fallo interno se convierte en `ERR-001` |
| Contrato | `ComparacionContratoTest` | El esquema publicado coincide con el contrato congelado |
| Integracion | `DaoIntegracionTest`, `TransaccionIntegracionTest` | Los 9 repositorios contra la base de datos real, rollback de la transaccion, el saldo nunca queda negativo |
| Extremo a extremo | `ExtremoExtremoTest` | El servicio publicado con Metro, llamado por HTTP y SOAP de verdad |

Las pruebas de integracion y de extremo a extremo **se saltan** (no fallan)
cuando no hay base de datos de pruebas:

```bash
export EUREKABANK_DB_URL="jdbc:mysql://127.0.0.1:3306/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil"
export EUREKABANK_DB_USUARIO="eurekabank_app"
export EUREKABANK_DB_CLAVE="EurekaBank2026!"
```

Para dejar la base de datos como estaba:

```sql
CALL sp_cargar_datos_prueba();
```

Prueba de extremo a extremo sin Payara, con la salida completa por pantalla:

```bash
mvn test-compile
java -cp "target/classes;target/test-classes;<dependencias>" ec.edu.monster.pruebas.PruebaExtremoExtremo
```

---

## 7. Decisiones de implementacion

1. **Orden de validacion.** Se sigue literalmente la seccion 6 del contrato:
   primero el token (`DAT-001`, `AUTH-003`, `AUTH-004`), despues los datos de la
   operacion (`DAT-001`), despues el monto (`MON-001`), y por ultimo los datos
   del banco (`CTA-001`, `CTA-002`, `CTA-004`, `SAL-001`, `MON-002`). Si una
   peticion viola dos reglas, gana la primera de la lista.
2. **Un token que no llega es `DAT-001`; un token que no existe es
   `AUTH-003`.** Son dos codigos distintos en el contrato y asi se responden.
   Un token expirado se conserva en el registro para poder cerrar la sesion en
   `logsession` (seccion 6.4).
3. **La clave viaja hasheada.** El servidor acepta el SHA-256 hexadecimal de la
   clave (decision D7 del contrato congelado) y, por compatibilidad, tambien
   acepta la clave en claro, a la que le aplica el SHA-256 antes de comparar.
   La comparacion es siempre con `MessageDigest.isEqual`.
4. **`RespuestaBase` es concreta, no abstracta.** La operacion `cerrarSesion`
   devuelve el tipo `RespuestaBase` (XSD congelado: `cerrarSesionResponse` con
   `return` de tipo `tns:respuestaBase`, y `respuestaBase` sin `abstract` en el
   esquema), asi que el servidor necesita poder instanciarlo.
5. **ITF.** `itf = redondeo(monto x parametro '001' / 100, 2)`, con el
   parametro `001` = `0.08` (porcentaje). Una transferencia de `50.00` paga
   `0.04` y deja un movimiento `007` en la cuenta origen.
6. **Cargo por movimiento.** Si el numero del movimiento supera el parametro
   `002` (15 operaciones sin costo), se cobra el `costomovimiento` de la moneda
   y se registra un movimiento `010`. En una cuenta origen y una destino se
   aplica a cada una por separado.
7. **Transaccion.** Cada movimiento es una transaccion: `SELECT ... FOR UPDATE`
   sobre la cuenta, comprobacion del saldo, `UPDATE` de `cuenta` e `INSERT` en
   `movimiento`, con `commit`. Si algo falla, `rollback` completo: el saldo
   nunca queda negativo ni cambia a medias.
8. **Costos de mantenimiento e interes.** `consultarCostosMantenimiento` solo
   los **proyecta** (reglas RB-10, RB-11 y RB-12): el cobro y el abono reales
   los hace un proceso batch que queda fuera del alcance de este servicio.
9. **`modelos` sin anotaciones.** Los POJOs son planos: solo atributos,
   constructores, getters y setters. El orden de los elementos en el esquema
   publicado es el que genera JAXB por defecto (alfabetico), no el del XSD
   escrito a mano; los nombres coinciden.
10. **Registros en `java.util.logging`.** No hay `System.out.println` en el
    codigo de produccion.
