# CLIWEB - Cliente web (JSP + Servlets) de EURECABANK

Aplicación web que consume el servicio SOAP `WSEUREKABANK`: login, cuentas, movimientos,
depósito, retiro, transferencia y costos de mantenimiento. Las páginas se protegen con un
filtro de sesión.

El proyecto Maven (WAR) está en `EUREKABANK_SOAP_JAVA_WEB/`.

## Requisitos

- JDK 17 o superior.
- NetBeans con Maven integrado y **Payara Server 7** registrado
  (`Servicios > Servidores > Agregar servidor`). Es una sola vez por PC.
- El servidor SOAP desplegado en el mismo Payara y la base de datos arriba
  (ver el `README.md` de la raíz).

## Abrir y ejecutar en NetBeans

1. `Archivo > Abrir proyecto` y elegir la carpeta `EUREKABANK_SOAP_JAVA_WEB`.
2. Si NetBeans pregunta por el servidor, elegir Payara 7.
3. `Ejecutar proyecto` (F6). Se abre `http://localhost:8080/EUREKABANK_SOAP_JAVA_WEB/`.
4. `Probar` (Alt+F6) corre las pruebas unitarias; no necesitan servidor.

La dirección de la aplicación la fija `WEB-INF/glassfish-web.xml`, igual en todas las PCs.

## Dirección del servicio SOAP

Se cambia en un solo lugar: el parámetro `ws.url` de `WEB-INF/web.xml`. También se puede
sobrescribir con la variable de entorno `WS_URL` o la propiedad `-Dws.url`. Un listener
(`ConfiguracionWeb`) crea el cliente una sola vez y los servlets lo comparten.

## Estructura

`ws` (interfaz SOAP escrita a mano) · `cliente` (adaptador) · `modelo` · `controlador` ·
servlets y filtro en `ec.edu.monster.web` · páginas en `src/main/webapp`. El contrato va copiado
en `src/main/resources/wsdl/`.

## CORS

El navegador solo habla con este cliente, y este habla con el servidor por SOAP, así que no
necesita CORS. Si un cliente de navegador llamara directo al servicio, el origen se declara en
la variable `EUREKABANK_ORIGENES_CORS` del servidor.

## Reglas

- Los modelos son POJOs planos, sin anotaciones ni lógica.
- Los importes son `BigDecimal` con 2 decimales y `HALF_UP`.
- Se muestra el `codigo` y el `mensaje` del servidor tal cual llegan.
- La clave viaja como SHA-256 hexadecimal.

Los usuarios y datos de prueba están en el `README.md` de la raíz.
