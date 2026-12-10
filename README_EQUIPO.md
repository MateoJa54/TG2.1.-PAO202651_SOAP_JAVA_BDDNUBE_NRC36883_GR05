# Guía del equipo — EURECABANK (TI2.1 SOAP en Java con BDD)

**Grupo GR03** · Proyecto `TI2.1 SOAP_JAVA_CONBDD_EURECABANK_GR03`
Materia: Arquitectura de Software · ESPE

Este documento repart el trabajo del grupo: qué hace cada persona, qué material recibe cada
cliente, cómo se hace la entrega y qué se revisa el día de la defensa.

---

## 1. Reparto del trabajo

| Persona | Alcance | Carpeta |
|---|---|---|
| **Mateo** (responsable) | Contrato congelado, ERS, ECUD, MER, BDD con Docker, los 39 diagramas PowerDesigner, el servidor SOAP y el cliente de consola, el manual técnico y la coordinación del grupo | `01. UML/`, `02. MER/`, `03. BDD/`, `04. SERVIDOR/`, `04. CLICON/`, `05. DOCUMENTACION/` |
| **Compañero 1** | Cliente de escritorio (Java Swing o JavaFX) | `04. CLIESC/` |
| **Compañero 2** | Cliente web (HTML/JS o Angular) | `04. CLIWEB/` |
| **Compañero 3** | Cliente móvil (Android) | `04. CLIMOV/` |

### Qué aporta cada uno

**Mateo**
- `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md`: el contrato que define las 9
  operaciones, los 17 códigos con su mensaje literal, las 14 reglas de negocio, los 11 casos de uso,
  los 7 actores, los paquetes Java, las variables de entorno y la semilla de usuarios.
- `01. UML/01. ERS/`: Especificación de Requerimientos de Software (IEEE 830 / ISO-IEEE 29148).
- `01. UML/02. ECUD/`: Especificación de Casos de Uso y de Diseño, con una ficha por CU (11).
- `02. MER/`: modelo entidad-relación en conceptual, lógico y físico, validado contra el DDL.
- `03. BDD/`: base de datos MySQL 8.4 con 5 scripts idempotentes, `docker-compose.yml` y guías.
- `01. UML/03. DIAGRAMAS/`: 39 modelos PowerDesigner (12 de casos de uso, 12 de actividad,
  12 de secuencia, 2 de clases y 1 de arquitectura) y sus PNG.
- `04. SERVIDOR/`: el servicio SOAP en Java/Jakarta EE, con 318 pruebas.
- `04. CLICON/`: el cliente de consola en Java, con 330 pruebas.
- `05. DOCUMENTACION/`: el manual técnico.

**Compañero 1 — cliente de escritorio**
- Aplicación Java de escritorio que consume las 9 operaciones del servicio.
- Paquetes `modelo`, `ws`, `controlador`, `vista` (el mismo patrón que la consola, que ya está
  hecho y sirve de referencia).
- Debe leer el WSDL/XSD local, no descargarlo del servidor.

**Compañero 2 — cliente web**
- Aplicación web que consume las 9 operaciones.
- El servicio ya tiene el filtro CORS: para el cliente web hay que declarar
  `http://localhost:4200` en `EUREKABANK_ORIGENES_CORS` (o dejar `*`).
- La clave viaja hasheada con SHA-256, igual que en la consola.

**Compañero 3 — cliente móvil**
- Aplicación Android que consume las 9 operaciones.
- El token tiene TTL de 30 minutos: hay que renewarlo o volver a autenticarse cuando caduque
  (`AUTH-004`).

---

## 2. Qué recibe cada cliente

Los tres clientes hablan con el mismo servicio, así que los tres necesitan lo mismo:

| Material | Dónde está | Para qué |
|---|---|---|
| **Contrato WSDL** | `04. SERVIDOR/contrato/WSEUREKABANK.wsdl` | Generar el stub del cliente |
| **Esquema XSD** | `04. SERVIDOR/contrato/WSEUREKABANK_schema.xsd` | Tipos de datos y sobre de respuesta |
| **Copia local del contrato** | `04. CLICON/EUREKABANK_SOAP_JAVA_CON/src/main/resources/wsdl/` | Igual, pero ya en un classpath: sirve de plantilla |
| **Carpeta lista para copiar** | `04. CLIESC/`, `04. CLIWEB/`, `04. CLIMOV/` | Cada compañero trabaja dentro de su carpeta |
| **Diagrama de arquitectura** | `01. UML/03. DIAGRAMAS/05_ARQUITECTURA/DA_EUREKABANK_SOAP_JAVA.eam` | Ver dónde encaja su client |
| **Diagrama de clases del servidor** | `01. UML/03. DIAGRAMAS/04_CLASES/DC_Servidor.oom` | Saber qué devuelve el servicio, exactamente |
| **Manual técnico** | `05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx` | Sección 4: las 9 operaciones con un ejemplo de petición SOAP en XML cada una |
| **Contrato congelado** | `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md` | La verdad: códigos, mensajes, orden de validación |

### Reglas que los clientes deben respetar

1. **Nunca reimplementar reglas de negocio.** El servidor devuelve siempre el sobre
   `RespuestaBase { estado, codigo, mensaje }`; el cliente solo lo muestra. El código y el
   mensaje se muestran tal cual llegan, con el formato `[CODIGO] mensaje`.
2. **El token va siempre en el último parámetro**, salvo en `autenticar`, que lo produce.
3. **La clave viaja hasheada** con SHA-256 hexadecimal. El servidor compara contra
   `usuario.vch_emplclave` con `MessageDigest.isEqual`.
4. **El WSDL es local**, no se descarga del servidor: así el cliente compila con el servidor
   apagado. La guía original usa `jaxws-maven-plugin` contra `localhost:8080` y eso no es
   replicable.
5. **Los importes se manejan con `BigDecimal`**, escala 2 y `HALF_UP`. Nunca `double`.
6. **Endpoint:** `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`.
7. Si se apunta a otro servidor, la URL se cambia en el cliente (argumento, `-Dws.url` o variable
   de entorno `WS_URL`), nunca en el WSDL.

---

## 3. Convenciones de trabajo

- **El contrato congelado manda.** Si un cliente necesita un cambio, se escribe en
  `01. UML/00. CONTRATO/` y se actualizan el ERS, el ECUD, los diagramas y el código el mismo día.
- **Mensajes literales.** Un mensaje de error que no sea idéntico al del catálogo es un defecto.
- **En `modelos` solo atributos, constructores, getters y setters.** La lógica vive en los
  servicios (servidor) o en los controladores (clientes).
- **Codificación UTF-8** en todos los archivos, incluidos los `.docx`, los `.sql` y los `.java`.
- **Nombres de paquete** `ec.edu.monster.*` en el servidor y `ec.edu.monster.consola.*` en la
  consola. Para los clientes: `ec.edu.monster.escritorio`, `ec.edu.monster.web`,
  `ec.edu.monster.movil`.
- **No se edita lo de otro.** Cada uno trabaja en su carpeta; los cambios en el servidor o en el
  contrato se coordinan con el responsable.

### Convención de commits

Formato: `<tipo>(<ámbito>): <descripción en imperativo y en minúsculas>`

Tipos: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`.

Ámbitos: `contrato`, `ers`, `ecud`, `mer`, `bdd`, `diagramas`, `servidor`, `consola`, `cliesc`,
`cliweb`, `climov`, `documentacion`.

Ejemplos:

```
feat(consola): agregar la opción 7 de costos de mantenimiento
fix(servidor): respetar la clave de BD definida pero vacía en EUREKABANK_DB_CLAVE
docs(documentacion): regenerar el manual técnico con los 39 diagramas
feat(bdd): crear el usuario eurekabank_app con privilegio mínimo
```

Reglas: un commit hace una cosa; el mensaje va en imperativo y sin punto final; si el commit
cambia el contrato, el cuerpo lo explica. **No se hace `push` sin avisar al responsable.**

---

## 4. Checklist de la defensa

Antes de presentar, cada uno tiene que poder responder sí a todo lo de su parte:

### Contrato y documentos (Mateo)
- [ ] Las 9 operaciones, con sus parámetros y su tipo de respuesta.
- [ ] Los 17 códigos con su mensaje literal, y por qué el servidor nunca lanza excepciones.
- [ ] El orden de validación y por qué importa (gana la regla que aparece primero).
- [ ] Las 14 reglas de negocio: ITF, costo por movimiento, umbral de 15 operaciones, costo de
      mantenimiento, interés proyectado y la transacción con `SELECT ... FOR UPDATE`.
- [ ] Por qué el cargo por mantenimiento y el interés solo se proyectan (RB-12).
- [ ] La diferencia entre `DAT-001`, `AUTH-003` y `AUTH-004`.

### Base de datos (Mateo)
- [ ] Levantar la base con Docker o con MySQL local, y explicar la diferencia de puertos.
- [ ] Mostrar las 17 tablas en DBeaver con el usuario `eurekabank_app`.
- [ ] Explicar por qué el usuario de aplicación tiene privilegio mínimo.

### Servidor (Mateo)
- [ ] Compilar con `mvn clean package` y desplegar con `asadmin deploy`.
- [ ] Mostrar el WSDL publicado y compararlo con el contrato congelado.
- [ ] Probar una operación con `curl` y enseñar la respuesta.
- [ ] Explicar el orden de validación y dónde está, en el código.
- [ ] Mostrar `mvn -o clean test` → 318 pruebas en verde.

### Consola (Mateo)
- [ ] Compilar con el servidor apagado y explicar por qué lleva el WSDL local.
- [ ] Recorrer el menú: autenticarse, listar cuentas, consultar una cuenta, consultar movimientos,
      depósito, retiro, transferencia, costos y salir.
- [ ] Mostrar un error del servidor tal como lo devuelve (con su código y su mensaje).

### Diagramas (Mateo)
- [ ] Abrir `SOAP_JAVA_CONBDD_GR03.sws` y mostrar las cinco familias.
- [ ] Explicar por qué hay un modelo por caso de uso y qué son las relaciones `<<include>>`.
- [ ] Señalar el diagrama de clases del servidor y comprobarlo contra el código.

### Cliente de escritorio / web / móvil (cada compañero)
- [ ] Su cliente se conecta al servidor y se autentica.
- [ ] Al menos tres operaciones funcionando: una de consulta, una de movimiento y una de error.
- [ ] Explica qué hace con el token y qué pasa cuando caduca (`AUTH-004`).
- [ ] Muestra el mensaje de error del servidor tal cual, sin reescribirlo.
- [ ] Su cliente compila y arranca con el WSDL local.

### Todos
- [ ] Todos los `.docx` abiertos con los índices actualizados (Ctrl+E, F9).
- [ ] El manual técnico y el diagrama de arquitectura abiertos y listos para proyectar.
- [ ] El dominio de Payara se queda como se lo encontró.

---

## 5. Contacto interno

- Contrato congelado (operaciones, codigos de respuesta, reglas de negocio y decisiones de
  arquitectura): `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md`
- Manual técnico (incluye los ejemplos SOAP de las 9 operaciones):
  `05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx`
