# EURECABANK — Servicios web SOAP en Java con base de datos

> **Para compilar y ejecutar en tu PC sigue [COMPILAR.md](COMPILAR.md).** Algunas cifras de este
> README son de la versión anterior (9 operaciones, 17 tablas).

**Proyecto TI2.1 — SOAP en Java con Base de Datos** · **Grupo GR03**
Materia: Arquitectura de Software · Universidad de las Fuerzas Armadas ESPE

Sistema de servicios web SOAP para el banco ficticio **EURECABANK**: nueve operaciones de banca
minorista (autenticación, cuentas, movimientos, depósito, retiro, transferencia y costos de
mantenimiento) sobre una base de datos **MySQL 8.4** de 17 tablas.

| Dato | Valor |
|---|---|
| Servicio | `WSEUREKABANK` (SOAP 1.1 `document` / `literal` / `wrapped`) |
| Namespace | `http://ws.monster.edu.ec/` |
| Endpoint | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK` |
| WSDL | `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl` |
| Base de datos | MySQL 8.4, esquema `eurekabank`, 17 tablas |
| Usuario de aplicación | `eurekabank_app` / `EurekaBank2026!` |
| Fuente de verdad | `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md` v1.0 |

> El contrato congelado manda sobre cualquier otro artefacto. Si algo discrepa de él, hay que
> corregir el artefacto, no el contrato.

---

## 1. Arquitectura

```
   Consumidores            Controlador                Modelo
  ┌────────────┐        ┌──────────────────┐      ┌────────────────┐
  │ consola    │        │ Payara Server 7  │      │ MySQL 8.4      │
  │ escritorio │──SOAP──│  WAR             │─JDBC─│ eurekabank     │
  │ web        │  HTTP  │ EUREKABANK_SOAP_ │      │ 17 tablas      │
  │ móvil      │        │ JAVA             │      │ eurekabank_app │
  └────────────┘        └──────────────────┘      └────────────────┘
```

- **Estilo SOAP:** `document` / `literal` / **wrapped**, con el contenedor de respuesta `<return>`.
- **Servidor (Jakarta EE 11 / Payara 7):** una sola fachada `WSEUREKABANKImpl` que solo delega.
  Paquetes: `controladores.ws`, `seguridad`, `servicios`, `modelos`, `datos`, `utilidades`.
- **Cliente de consola:** aplicación JavaFX-less de terminal, con cliente SOAP propio (JAX-WS +
  Metro) y **WSDL local**, para que compile con el servidor apagado.
- **Datos:** 17 tablas InnoDB, `BigDecimal` con escala 2 y `HALF_UP`, saldo bloqueado con
  `SELECT ... FOR UPDATE` y transacción única por movimiento.
- **Errores:** el servidor nunca lanza excepciones por reglas de negocio; devuelve siempre el
  sobre `RespuestaBase { estado, codigo, mensaje }` con uno de los 17 códigos del catálogo.

Diagrama de arquitectura completo: modelo `DA_EUREKABANK_SOAP_JAVA.eam` de PowerDesigner

---

## 2. Estructura de carpetas

```
TI2.1 SOAP_JAVA_CONBDD_EURECABANK_GR03/
├─ 01. UML/
│  ├─ 00. CONTRATO/      CONTRATO_CONGELADO_EUREKABANK.md  (fuente de verdad)
│  │                     AUDITORIA_COHERENCIA.md (informe de coherencia)
│  ├─ 01. ERS/           ERS_EUREKABANK_SOAP_JAVA_GR03.docx
│  ├─ 02. ECUD/          ECUD_EUREKABANK_SOAP_JAVA_GR03.docx
│  └─ 03. DIAGRAMAS/     39 modelos PowerDesigner (.oom/.eam)
├─ 02. MER/              Modelo entidad-relación en 3 niveles (CDM, LDM, PDM)
├─ 03. BDD/              docker-compose.yml + docker/init/*.sql + consultas/ + guías
│                        cargar_bdd.ps1 (carga la base de datos en un comando)
├─ 04. SERVIDOR/         Maven WAR EUREKABANK_SOAP_JAVA + contrato (WSDL/XSD congelados)
├─ 04. CLICON/           Maven JAR EUREKABANK_SOAP_JAVA_CON (cliente de consola)
├─ 04. CLIESC/           Maven JAR EUREKABANK_SOAP_JAVA_ESC (cliente de escritorio Swing)
├─ 04. CLIWEB/           Maven WAR EUREKABANK_SOAP_JAVA_WEB (cliente web JSP + servlets)
├─ 04. CLIMOV/           (pendiente) cliente móvil - compañero 3
├─ 05. DOCUMENTACION/
│  └─ MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx   Manual técnico (66 figuras incrustadas)
├─ README.md             Este archivo
├─ README_EQUIPO.md      Qué hace cada persona
├─ ENTREGABLES.md        Inventario final y guion de la presentación
└─ SOAP_JAVA_CONBDD_GR03.sws   Workspace de PowerDesigner (39 diagramas + 3 modelos MER)
```

---

## 3. Requisitos

| Herramienta | Versión | Nota |
|---|---|---|
| JDK | 17 o superior | Temurin 25 en el laboratorio; se compila con `release 17` |
| Maven | 3.9 o superior | En el laboratorio **no está en el PATH**: se usa el de NetBeans |
| MySQL | 8.4 | O Docker Desktop (el Compose publica el 3306 en `127.0.0.1`) |
| Payara Server | 7 | `C:\payara7\bin\asadmin.bat`, dominio `domain1` |
| PowerDesigner | 16.5 de 32 bits | Solo para los diagramas y el MER |
| DBeaver | última versión | Solo para revisar la base de datos |
| ONLYOFFICE Desktop Editors | última versión | Para editar los .docx |
| Python 3 + `python-docx` | 3.12 / 1.2.0 | Solo para regenerar el manual |

Comandos de referencia del laboratorio (PowerShell):

```powershell
# Maven (no está en el PATH)
& "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -v
# Payara
& "C:\payara7\bin\asadmin.bat" start-domain domain1
# MySQL local
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p
```

---

## 4. Levantar todo desde cero, en 6 pasos

### Paso 1 — Preparar el entorno

Instala JDK 17+, Maven 3.9+, MySQL 8.4 (o Docker Desktop), Payara 7, PowerDesigner 16.5 y
ONLYOFFICE. Comprueba el JDK y Maven:

```powershell
java -version
& "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -v
```

### Paso 2 — Levantar la base de datos

**Ruta A, con Docker** (desde `03. BDD`):

```powershell
docker compose up -d
docker compose ps
docker compose logs -f
```

**Ruta B, con MySQL 8.4 local** (desde `03. BDD`):

```powershell
foreach ($f in @("00_esquema.sql","01_estructura.sql","02_datos.sql","03_usuarios_app.sql","04_carga_prueba.sql")) { & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p --default-character-set=utf8mb4 -e "source docker/init/$f" }
```

Verificación (17 tablas, 74 movimientos, 6 cuentas) y detalle de DBeaver en el **manual técnico**,
sección 3.

### Paso 3 — Compilar el servidor SOAP

Desde `04. SERVIDOR/EUREKABANK_SOAP_JAVA`:

```powershell
& "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -B clean package
```

Genera `target/EUREKABANK_SOAP_JAVA.war`.

### Paso 4 — Desplegar el servidor en Payara

En la **misma** ventana de PowerShell, con las variables de entorno apuntando a la base:

```powershell
$env:EUREKABANK_DB_URL = "jdbc:mysql://127.0.0.1:3306/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil"
$env:EUREKABANK_DB_USUARIO = "eurekabank_app"
$env:EUREKABANK_DB_CLAVE = "EurekaBank2026!"
& "C:\payara7\bin\asadmin.bat" start-domain domain1
& "C:\payara7\bin\asadmin.bat" deploy --name EUREKABANK_SOAP_JAVA --contextroot EUREKABANK_SOAP_JAVA target\EUREKABANK_SOAP_JAVA.war
curl http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl
```

El contenedor publica MySQL en `127.0.0.1:3306`; usa la misma URL JDBC que MySQL local.

### Paso 5 — Compilar y ejecutar el cliente de consola

Desde `04. CLICON/EUREKABANK_SOAP_JAVA_CON`:

```powershell
& "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -B clean package
java -jar target\EUREKABANK_SOAP_JAVA_CON.jar
```

Usuario de prueba: `cromero` / `Cromero2026` (el cliente envía el SHA-256 de la clave).

### Paso 6 — Revisar los entregables

Abre `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx`,
`01. UML/02. ECUD/ECUD_EUREKABANK_SOAP_JAVA_GR03.docx` y
`05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx` con ONLYOFFICE, y abre los diagramas
con PowerDesigner (ver sección 6).

---

## 5. Compilar y ejecutar

| Qué | Dónde | Comando |
|---|---|---|
| Servidor (WAR) | `04. SERVIDOR/EUREKABANK_SOAP_JAVA` | `mvn -B clean package` |
| Pruebas del servidor | idem | `mvn -o clean test` → **318 pruebas** |
| Consola (JAR) | `04. CLICON/EUREKABANK_SOAP_JAVA_CON` | `mvn -B clean package` |
| Pruebas de la consola | idem | `mvn -o clean test` → **330 pruebas** |
| Cliente hacia otro servidor | idem | `java -jar target\EUREKABANK_SOAP_JAVA_CON.jar <url>` |

Las pruebas de integración y de extremo a extremo del servidor solo corren si está definida
`EUREKABANK_DB_URL`; sin ella el servidor da 265 pruebas y el resto sigue en verde.

---

## 6. Abrir los diagramas

1. Abre **PowerDesigner 16.5** (32 bits).
2. `File > Open Workspace` → `SOAP_JAVA_CONBDD_GR03.sws` (en la raíz del proyecto).
3. El workspace ya tiene registrados los 5 proyectos de diagramas y los 3 del MER, con rutas
   relativas.

También se puede abrir un `.prj` suelto (`01. UML/03. DIAGRAMAS/01_CASOS_USO/01_CASOS_USO.prj`, …)
o un modelo suelto (`.oom`, `.eam`, `.cdm`, `.ldm`, `.pdm`).

Los 39 diagramas son: 12 de casos de uso, 12 de actividad, 12 de secuencia, 2 de clases y 1 de
arquitectura. Los tres modelos del MER están en `02. MER/`. Cada diagrama va incrustado en el
ERS, el ECUD o el manual con su pie numerado.

---

## 7. Dónde está cada entregable

| Entregable | Ruta |
|---|---|
| Contrato congelado | `01. UML/00. CONTRATO/CONTRATO_CONGELADO_EUREKABANK.md` |
| **ERS** | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| **ECUD** | `01. UML/02. ECUD/ECUD_EUREKABANK_SOAP_JAVA_GR03.docx` |
| **MER** (conceptual, lógico, físico) | `02. MER/01. CONCEPTUAL/`, `02. MER/02. LOGICO/`, `02. MER/03. FISICO/` |
| **BDD** (MySQL 8.4 + Docker) | `03. BDD/` |
| **Diagramas UML** (39 modelos) | `01. UML/03. DIAGRAMAS/` + `SOAP_JAVA_CONBDD_GR03.sws` |
| **Servidor SOAP** | `04. SERVIDOR/EUREKABANK_SOAP_JAVA/` |
| **Consola** | `04. CLICON/EUREKABANK_SOAP_JAVA_CON/` |
| **Manual técnico** | `05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx` |
| Contrato WSDL/XSD | `04. SERVIDOR/contrato/` y `04. CLICON/.../src/main/resources/wsdl/` |

---

## 8. Estado de cada entregable

| # | Entregable | Estado | Evidencia |
|---|---|---|---|
| 1 | Contrato congelado v1.0 | **Completo** | `01. UML/00. CONTRATO/` — 9 operaciones, 17 códigos, 14 RB, 11 CU, 7 actores |
| 2 | MER (3 niveles) | **Completo** | `02. MER/` — 17 entidades, 78 columnas, validado contra el DDL |
| 3 | BDD MySQL 8.4 | **Completo** | `03. BDD/` — 5 scripts idempotentes + `docker-compose.yml` (3306) |
| 4 | ERS | **Completo** | `01. UML/01. ERS/ERS_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 5 | ECUD (11 fichas) | **Completo** | `01. UML/02. ECUD/ECUD_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 6 | 39 diagramas PowerDesigner | **Completo** | `01. UML/03. DIAGRAMAS/` + el workspace `SOAP_JAVA_CONBDD_GR03.sws` |
| 7 | Servidor SOAP | **Completo** | `04. SERVIDOR/` — `mvn -o clean test` → BUILD SUCCESS, 318/318 |
| 8 | Cliente de consola | **Completo** | `04. CLICON/` — `mvn -o clean test` → BUILD SUCCESS, 330/330 |
| 9 | Manual técnico | **Completo** | `05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx` |
| 10 | Cliente de escritorio | **Pendiente** | `04. CLIESC/` vacío — compañero 1 |
| 11 | Cliente web | **Pendiente** | `04. CLIWEB/` vacío — compañero 2 |
| 12 | Cliente móvil | **Pendiente** | `04. CLIMOV/` vacío — compañero 3 |

Las instrucciones de trabajo del equipo (qué hace cada quien, qué recibe cada uno y checklist de
la defensa) están en `README_EQUIPO.md`.

## Prueba rapida del servidor

Con el servidor desplegado en Payara, comprueba que responde con:

```powershell
curl.exe -s -o NUL -w "HTTP %{http_code}
" "http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl"
```

Debe dar `HTTP 200`. Para probar cada operacion con un ejemplo de peticion SOAP, mira el
capitulo 5 del manual tecnico (`05. DOCUMENTACION/MANUAL_EUREKABANK_SOAP_JAVA_GR03.docx`).

## Cargar la base de datos en un solo comando

```powershell
.\03. BDD\cargar_bdd.ps1
```

Crea el esquema, las 17 tablas, la semilla de prueba y el usuario de aplicacion
`eurekabank_app` / `EurekaBank2026!`; despues verifica los conteos y los imprime.
Pide la clave de MySQL de forma segura (no queda en el historial) y es idempotente:
se puede ejecutar otra vez sin romper nada.

Para otro servidor o puerto: `.\03. BDD\cargar_bdd.ps1 -Puerto 3307 -Usuario root`.
Los scripts tambien se pueden cargar uno a uno con `source 03. BDD/docker/init/00_esquema.sql`
desde la raiz del proyecto (barras `/` y ejecutar desde alli).
## Trabajar en NetBeans

No hace falta Maven en el PATH: NetBeans usa el suyo.

- **Cliente de consola**: `Archivo > Abrir proyecto` y elige
  `04. CLICON\EUREKABANK_SOAP_JAVA_CON`. Es un proyecto Maven, NetBeans lo detecta solo.
  Con **Ejecutar (F6)** arranca la consola: la clase principal y la direccion del
  servidor ya estan fijadas en `nbactions.xml` (`ec.edu.monster.consola.Main`).
  Con **Probar (F6)** lanaza las 330 pruebas.
- **Servidor**: es un WAR, no se ejecuta con Run. Registra Payara en el IDE con
  `Herramientas > Servidores > Agregar servidor > GlassFish/Payara Server`
  (instalacion `C:\payara7`, puerto de dominio 4848). Luego, clic derecho en el
  proyecto > **Implementar**. NetBeans lo publica en
  `http://localhost:8080/EUREKABANK_SOAP_JAVA` y ofrece la pagina de control
  `http://localhost:8080/EUREKABANK_SOAP_JAVA/` con los enlaces al WSDL y al XSD.
  Con **Probar (F6)** lanaza las 318 pruebas.
- Si la aplicacion ya esta desplegada con `asadmin`, NetBeans no la despliega otra
  vez: primero `asadmin undeploy EUREKABANK_SOAP_JAVA`.
