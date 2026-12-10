# Cómo compilar y ejecutar en tu PC

Sigue los pasos en orden. No necesitas Amazon RDS: cada uno trabaja con su propia base MySQL, con
la misma estructura y los mismos datos de prueba.

## 1. Instalar

- JDK 17 o superior.
- NetBeans (trae Maven).
- Payara Server 7, registrado en NetBeans: `Servicios > Servidores > Agregar servidor`.
- Docker Desktop, o MySQL 8.4 si prefieres instalarlo.
- Android Studio, solo para el cliente móvil.
- Internet la primera vez, para bajar las dependencias.

## 2. Clonar

Clona en una carpeta de ruta corta, por ejemplo `C:\proyectos\eurekabank`. Los nombres de este
proyecto son largos y Windows puede fallar. Si falla con "Filename too long":

```powershell
git config --global core.longpaths true
```

## 3. Levantar la base de datos

Usa una de las dos formas. Ambas cargan los mismos scripts de `03. BDD/docker/init` y quedan en
`127.0.0.1:3306` con el mismo usuario, así que el proyecto no se configura.

**Con Docker** (recomendado). Desde la carpeta `03. BDD`, con Docker Desktop abierto:

```powershell
docker compose up -d
```

La primera vez tarda un poco porque crea las tablas y carga los datos. Si ya tienes un MySQL instalado,
detén su servicio antes, porque usa el mismo puerto. Para volver a los datos iniciales:

```powershell
docker compose down -v
```

```powershell
docker compose up -d
```

**Con MySQL 8.4 instalado.** Desde la raíz del repositorio. Pide la clave de tu usuario `root`:

```powershell
powershell -ExecutionPolicy Bypass -File ".\03. BDD\cargar_bdd.ps1"
```

Debe terminar con `base de datos cargada correctamente (20 tablas)`. Se carga una sola vez. Para empezar
de cero, borra la base (`DROP DATABASE eurekabank;`) y vuelve a ejecutarlo; recargar encima falla cuando
ya hay comercios o pagos QR.

### Cambiar entre la base local y la nube

En `04. SERVIDOR\EUREKABANK_SOAP_JAVA\src\main\resources\eurekabank.properties` cambia una línea y
vuelve a desplegar el servidor:

```
eurekabank.db.perfil=local
```

o `eurekabank.db.perfil=nube`. Los clientes no se tocan.

Para usar `nube` por primera vez, copia `eurekabank-nube.properties.ejemplo` como
`eurekabank-nube.properties` en la misma carpeta y completa la dirección, el usuario y la clave. Ese
archivo no se sube a git. El responsable del grupo tiene que permitir tu IP en el grupo de seguridad de
RDS, y la instancia tiene que estar encendida.

El registro de Payara dice qué base está en uso (`Base de datos, perfil ...`). Si existen las variables
de entorno `EUREKABANK_DB_URL`, `_USUARIO` o `_CLAVE`, mandan sobre los archivos.

## 4. Desplegar el servidor

1. En NetBeans, abre `04. SERVIDOR\EUREKABANK_SOAP_JAVA`.
2. Clic derecho `Clean and Build` y luego `Run`.
3. Comprueba que abre `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl`.

El servidor tiene que estar corriendo antes de usar cualquier cliente.

## 5. Abrir un cliente

- Web: `04. CLIWEB\EUREKABANK_SOAP_JAVA_WEB`, `Run` (F6).
- Escritorio: `04. CLIESC\EUREKABANK_SOAP_JAVA_ESC`, `Run` (F6).
- Consola: `04. CLICON\EUREKABANK_SOAP_JAVA_CON`, `Run` (F6).
- Móvil: en Android Studio abre `04. CLIMOV\CLIMOV`. En el emulador la dirección del servidor es
  `http://10.0.2.2:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`; en un teléfono usa la IP de tu PC.
  Pide Gradle 9.6, el plugin de Android 9.4.1 y `compileSdk 37`, así que usa un Android Studio reciente.

El usuario de prueba está en el `README.md` de la raíz.

## Sin NetBeans

Dentro de la carpeta de cada proyecto Java:

```powershell
mvn clean package
```

## El contrato

La versión vigente es `01. UML\00. CONTRATO\CONTRATO_CONGELADO_EUREKABANK.md`, con 13 operaciones.
El WSDL y el XSD están en `04. SERVIDOR\contrato`. El cliente web ya usa las operaciones nuevas.
Los de consola y escritorio llevan su propia copia en `src\main\resources\wsdl`: si agregan una
operación nueva, copien ahí esos dos archivos.

## Cómo trabajar sin pisarse

Cada uno crea su rama y toca solo la carpeta de su cliente:

```powershell
git switch -c mejora-web
```

```powershell
git add "04. CLIWEB"
```

```powershell
git commit -m "feat(cliweb): describe tu cambio"
```

```powershell
git push -u origin mejora-web
```

Después abren un pull request en GitHub. Los cambios al servidor, a la base o al contrato se
avisan antes al responsable.

No suban contraseñas propias, la dirección de Amazon RDS ni archivos `.pem`.
