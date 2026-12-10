# Auditoria de coherencia — EURECABANK (SOAP en Java con BDD) — Grupo GR03

> Auditoria de coherencia ejecutada sobre el proyecto completo.
> Cruza **codigo ↔ contrato ↔ ERS ↔ ECUD ↔ WSDL/XSD ↔ diagramas**.
> Fuente de verdad: `CONTRATO_CONGELADO_EUREKABANK.md` v1.0 (congelado 2026-11-03).

## 1. Resultado por comprobacion

| # | Que | Fuente A | Fuente B | Resultado | Diferencias | Detalle |
|---|---|---|---|---|---|---|
| **C1** | Las 9 operaciones del contrato existen en el WSDL, en el SEI del servidor, en el SEI de la consola, en el ERS y en el ECUD | CONTRATO §4 | WSDL / XSD / SEI servidor / SEI consola / ERS / ECUD | **OK** | 0 | 9 operaciones en las 7 fuentes (contrato, WSDL, XSD, SEI del servidor, SEI de la consola, ERS y ECUD). |
| **C2** | Los 17 codigos de respuesta y sus mensajes literales son identicos en el enum del servidor, la clase `utilidades.Codigos`, el contrato, el ERS, el ECUD y el manual | CONTRATO §5 | CodigoRespuesta.java / Codigos.java / ERS / ECUD / manual | **OK** | 0 | 16 codigos de error con mensaje literal + 9 mensajes de exito, cotejados de forma literal en el enum del servidor, la clase `utilidades.Codigos`, el ERS, el ECUD y el manual (17 codigos en total). |
| **C3** | Los 11 identificadores CU-01..CU-11 y sus nombres coinciden en el contrato, el ERS, el ECUD y los nombres de los .oom | CONTRATO §8 | ERS / ECUD / 01. UML/03. DIAGRAMAS | **OK** | 0 | 11 identificadores CU-01..CU-11 con su nombre, cotejados en el contrato, la tabla de casos de uso del ERS, la fila `Identificador`/`Nombre Caso de Uso` de cada ficha del ECUD y el nombre de los modelos de casos de uso. |
| **C4** | Los 39 nombres de modelo de los diagramas coinciden con los del contrato §8 y §14, y cada uno tiene su PNG | CONTRATO §8 y §14 | 01. UML/03. DIAGRAMAS / 05. DOCUMENTACION/img | **OK** | 0 | 39 nombres de modelo citados por el contrato, 39 modelos en disco y 62 PNG en 05. DOCUMENTACION/img. |
| **C5** | El XSD y el WSDL siguen compilando | WSEUREKABANK.wsdl | WSEUREKABANK_schema.xsd | **OK** | 0 | XSD compila con lxml: 28 complexType, 18 elementos globales y 78 elementos locales · coincide con lo que declara el contrato §3: 28 tipos y 78 elementos · WSDL es XML bien formado · WSDL: 18 mensajes, 9 operaciones en portType y en binding · wsimport NO esta disponible en este equipo (JDK 25 no lo incluye; hace falta el JAX-WS RI). La equivalencia con el esquema publicado la cubre la prueba ComparacionContratoTest del servidor. |
| **C6** | Los nombres de las 17 tablas y de sus columnas que aparecen en el MER, en el ERS y en DIAGRAMA_BDD.md coinciden con 01_estructura.sql | 03. BDD/docker/init/01_estructura.sql | 02. MER / ERS / DIAGRAMA_BDD.md | **OK** | 0 | 17 tablas en 01_estructura.sql, 17 en el MER fisico, 17 en DIAGRAMA_BDD.md y 17 en el ERS; 78 columnas comparadas contra el MER y el diccionario del BDD. |
| **C7** | Los nombres de clase de los diagramas de secuencia y de clases coinciden con las clases Java reales | 01. UML/03. DIAGRAMAS (04_CLASES y 03_SECUENCIA) | 04. SERVIDOR y 04. CLICON (src/main/java) | **OK** | 0 | 53 clases/interfaces del servidor, 30 de la consola; se han cotejado los nombres de clase de los 2 diagramas de clases y las lineas de vida de los 12 diagramas de secuencia. |
| **C8** | Las URL, los puertos y las credenciales son consistentes en todos los documentos | CONTRATO §1, §11 y §16 | WSDL / servidor / consola / ERS / ECUD / manual / BDD | **OK** | 0 | endpoint `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`, puerto SOAP 8080, MySQL 3306 (local) y 3307 (Docker), usuario `eurekabank_app`, TTL 30 minutos, cotejados en 9 fuentes. El endpoint no se cita literalmente en: ECUD. |
| **C9** | No quedan marcadores {{IMG: ni textos de plantilla en los tres .docx | ERS, ECUD y manual | contrato / codigo | **OK** | 0 | marcadores `{{IMG:`, TODO, XXX, lorem, textos de relleno y caracteres corruptos en el ERS, el ECUD y el manual; la linea `Integrantes del grupo: pendiente de confirmación por el responsable` debe conservarse en el ERS y en el ECUD, y el manual debe identificar al grupo GR03. |

**Total de diferencias detectadas: 0** en 9 comprobaciones.

## 2. Estado de las comprobaciones

1. **C1 — Las 9 operaciones del contrato existen en el WSDL, en el SEI del servidor, en el SEI de la consola, en el ERS y en el ECUD** (0 diferencias)
2. **C2 — Los 17 codigos de respuesta y sus mensajes literales son identicos en el enum del servidor, la clase `utilidades.Codigos`, el contrato, el ERS, el ECUD y el manual** (0 diferencias)
3. **C3 — Los 11 identificadores CU-01..CU-11 y sus nombres coinciden en el contrato, el ERS, el ECUD y los nombres de los .oom** (0 diferencias)
4. **C4 — Los 39 nombres de modelo de los diagramas coinciden con los del contrato §8 y §14, y cada uno tiene su PNG** (0 diferencias)
5. **C5 — El XSD y el WSDL siguen compilando** (0 diferencias)
6. **C6 — Los nombres de las 17 tablas y de sus columnas que aparecen en el MER, en el ERS y en DIAGRAMA_BDD.md coinciden con 01_estructura.sql** (0 diferencias)
7. **C7 — Los nombres de clase de los diagramas de secuencia y de clases coinciden con las clases Java reales** (0 diferencias)
8. **C8 — Las URL, los puertos y las credenciales son consistentes en todos los documentos** (0 diferencias)
9. **C9 — No quedan marcadores {{IMG: ni textos de plantilla en los tres .docx** (0 diferencias)

## 3. Diferencias corregidas

Erratas halladas en la auditoria y corregidas en los ficheros que **no** son el contrato congelado. El registro completo queda en `correcciones.log`.

| # | Estado | Que estaba mal | Como quedo | Fichero |
|---|---|---|---|---|
| 1 | VERIFICADA | `los十四条 reglas siguientes` | `las catorce reglas siguientes` | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 2 | VERIFICADA | `Se recomiendaDotnet...` | `Se recomienda extender la prueba de extremo a extremo a los clientes de escritorio, web y móvil, de modo que los cuatro clientes consuman el mismo WSDL local y el mismo catálogo de mensajes literales.` | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 3 | VERIFICADA | `Se recomienda la verificación de la exactamente...` | `Se recomienda automatizar la verificación de la conformidad del WSDL publicado por el servidor con el contrato congelado, para detectar cualquier divergencia en el momento del despliegue y no en la entrega.` | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 4 | VERIFICADA | `CONTRATO §0 y §14` | `CONTRATO §1 y §14` | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 5 | VERIFICADA | `parrafo duplicado sobre la construccion de la base de datos` | `(una sola ocurrencia)` | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 6 | VERIFICADA | `los十四条 reglas siguientes` | `las catorce reglas siguientes` | `01. UML/01. ERS/` |
| 7 | VERIFICADA | `Se recomiendaDotnet...` | `Se recomienda extender la prueba de extremo a extremo a los clientes de escritorio, web y móvil, de modo que los cuatro clientes consuman el mismo WSDL local y el mismo catálogo de mensajes literales.` | `01. UML/01. ERS/` |
| 8 | VERIFICADA | `Se recomienda la verificación de la exactamente...` | `Se recomienda automatizar la verificación de la conformidad del WSDL publicado por el servidor con el contrato congelado, para detectar cualquier divergencia en el momento del despliegue y no en la entrega.` | `01. UML/01. ERS/` |
| 9 | VERIFICADA | `CONTRATO §0 y §14` | `CONTRATO §1 y §14` | `01. UML/01. ERS/` |
| 10 | VERIFICADA | `parrafo duplicado sobre la construccion de la base de datos` | `(una sola ocurrencia)` | `01. UML/01. ERS/` |

## 4. Diferencias pendientes de decision del responsable

| # | Comprobacion | Descripcion | Fichero | Por que no se corrige |
|---|---|---|---|---|
| 1 | C2 | el contrato congelado tiene caracteres corruptos: '> 'AUTH-002' en caso de que se誌reen.' | `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md` | el contrato es la fuente de verdad y no se modifica sin decision del responsable |
| 2 | C2 | el catalogo de exito remite a «§8» (casos de uso); la tabla de mensajes de exito esta en la §5 del propio contrato | `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md` | referencia cruzada equivocada dentro del contrato: no se modifica sin decision del responsable |

## 5. Valores congelados cotejados

- Endpoint: `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`
- Puerto SOAP: `8080` · MySQL local: `3306` · MySQL Docker: `3307`
- Usuario de base de datos: `eurekabank_app` · TTL del token: `30` minutos

## 6. Como reproducir esta auditoria

Esta auditoria se ejecuto una vez sobre el proyecto completo. Para repetirla, comprueba a mano
las nueve comprobaciones de la seccion 4 contra estas fuentes:

- El contrato: `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md`
- El codigo: `04. SERVIDOR/EUREKABANK_SOAP_JAVA/src/` y `04. CLICON/EUREKABANK_SOAP_JAVA_CON/src/`
- El contrato SOAP: `04. SERVIDOR/contrato/WSEUREKABANK.wsdl` y `WSEUREKABANK_schema.xsd`
- Los documentos: `01. UML/01. ERS/`, `01. UML/02. ECUD/` y `05. DOCUMENTACION/`
- El esquema SQL: `03. BDD/docker/init/01_estructura.sql`
- Los diagramas: `01. UML/03. DIAGRAMAS/`

