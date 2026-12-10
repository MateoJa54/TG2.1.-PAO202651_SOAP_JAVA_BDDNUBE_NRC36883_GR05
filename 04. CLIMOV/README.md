# CLIMOV - Cliente móvil (Android) para EURECABANK

Tu parte del proyecto. **No borres ni modifiques nada fuera de esta carpeta**
(salvo que el responsable te lo pida).

## Qué tienes que hacer

Una app Android que consuma el mismo servicio SOAP `WSEUREKABANK` que la
consola. Debe autenticarse, listar cuentas, consultar movimientos, depositar,
retirar, transferir y consultar costos de mantenimiento.

## La referencia que debes seguir

`04. CLICON\EUREKABANK_SOAP_JAVA_CON\` es el cliente de consola **ya terminado y
verificado**: de ahí copia el modelo de datos, los nombres de las operaciones y el
tratamiento de errores.

Como plantilla de Android puede servir el cliente `04. CLIMOV` del proyecto TI.1.1 (sin base de datos)
(pídeselo al responsable del grupo; no está en este repositorio).
**Úsalo como plantilla de Android**, no de negocio.

## Ojo: Android NO usa JAX-WS

En Android no hay `jakarta.jws` ni Metro. El proyecto del docente lo resuelve
**escribiendo el sobre SOAP a mano** y mandándolo por HTTP
(`SoapXml` + `HttpSoapTransport` + la interfaz `SoapTransport`). Haz lo mismo:

- Construyes tú el sobre SOAP con los nombres de elemento del XSD.
- Envías por HTTP POST a `http://<host>:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`
  con `Content-Type: text/xml; charset=utf-8` y `SOAPAction: ""`.
- Parseas la respuesta: el sobre trae `<return>` con los elementos del tipo.

El **contrato es el mismo**: `04. SERVIDOR\contrato\WSEUREKABANK.wsdl` y
`WSEUREKABANK_schema.xsd`. Léelos para saber exactamente qué elementos van y en
qué orden (recuerda: los tipos de respuesta van **en orden alfabético** y los
tipos de entrada **en orden de parámetros**).

## Datos para probar

- Endpoint en el emulador: `http://10.0.2.2:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`
  (`10.0.2.2` es el `localhost` de tu máquina visto desde el emulador).
  En un dispositivo físico, la IP de tu PC en la red local.
- Usuario de prueba: `cromero` / `Cromero2026` (el cliente envía el SHA-256)
- DNI de ejemplo: `06914897` · Cuenta de ejemplo: `00200002`

## Reglas que no se negocian

- No inventes nombres de operación, de parámetro ni de código de respuesta.
  Todo sale de `01. UML\00. CONTRATO\CONTRATO_CONGELADO_EURECABANK.md`.
- La contraseña viaja como **SHA-256 hex** (en Android, `MessageDigest`).
- No uses `double` para importes: `BigDecimal` con 2 decimales y `HALF_UP`.
- El cliente **nunca** inventa el texto de un error: muestra el `codigo` y el
  `mensaje` que devuelve el servidor, tal cual.
- **CORS no aplica en Android** (no es un navegador), pero sí necesitas
  `usesCleartextTraffic` o una configuración de red para HTTP en claro.
- El token va en cada petición autenticada, **al último parámetro**, igual que
  en la consola.

## Cómo se prueba

- Pruebas unitarias (JUnit) del armado del sobre SOAP y del parseo de la
  respuesta: mira `app\src\test\java\ec\edu\monster\pruebas\SoapXmlTest.java`
  del proyecto de referencia. Nada de red en las pruebas unitarias.
- Comprobar que el servidor responde: `curl.exe -s -o NUL -w "HTTP %{http_code}" "http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK?wsdl"` (debe dar 200). El capitulo 5 del manual tecnico trae un ejemplo de peticion SOAP por operacion.
- Prueba manual desde el emulador contra el servidor ya desplegado.

## Entregables de tu parte

- `04. CLIMOV\CLIMOV\` (o como lo llames) con el proyecto Gradle, el código y
  las pruebas.
- El diagrama de clases del cliente móvil **no forma parte de la entrega del
  grupo**. El `DC_Cliente_Movil.oom` anterior era una copia del modelo de la
  consola y se archivó en `01. UML\03. DIAGRAMAS\04_CLASES\_descartados\`. Si
  el docente lo pide, hay que modelar el código real de `04. CLIMOV` (7 clases
  Android) y registrarlo en `04_CLASES.prj`.
- Avisa al responsable para que actualice el diagrama de arquitectura
  (`DA_EUREKABANK_SOAP_JAVA.eam`) con tu componente y su enlace SOAP.

## Estado de implementación

La app Android se llama **BanQuito_SoapJava** y el código está en Java bajo
`04. CLIMOV\CLIMOV\app\src\main\java\ec\edu\monster\`:

- `MainActivity`: acceso, configuración de URL y pantalla para seleccionar las operaciones.
- `controlador\ControladorBanco`: autenticación, sesión y coordinación de las 9 operaciones.
- `ws\ClienteSoap` y `ws\SoapXml`: HTTP POST SOAP 1.1 y parseo de respuestas.
- `modelo\RespuestaSoap` y `util\HashClave`: sobre de respuesta y SHA-256 hexadecimal.

La URL se puede editar desde la pantalla de acceso y se conserva en el dispositivo.
El valor inicial para el emulador es `http://10.0.2.2:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`.
En un teléfono se debe poner `http://<IP-DE-LA-PC>:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`.

Desde `04. CLIMOV\CLIMOV`:

```powershell
\.\gradlew.bat testDebugUnitTest assembleDebug
```

El APK de depuración queda en `app\build\outputs\apk\debug\app-debug.apk`.
Las pruebas unitarias revisan el formato/orden SOAP, los parámetros sin namespace según
el XSD, listas anidadas, rechazo de DTD y el hash SHA-256. Se instaló y abrió en el AVD
`Medium_Phone_API_37.0`. El WSDL local respondió HTTP 200; durante la prueba de autenticación
Payara devolvió `ERR-001` porque no pudo conectar con MySQL, por lo que hace falta iniciar
la base de datos para completar las pruebas bancarias de extremo a extremo. En esta máquina
MySQL de pruebas responde en 3306 y Payara está configurado para ese puerto.

## Mashup móvil QR, conversión y agencias

La aplicación conserva sus operaciones bancarias y agrega tres pantallas:

- **Pago QR**: Google Code Scanner o ingreso manual del contenido. Verifica el comercio con `consultarComercioQr`; el pago se envía solo después de confirmar en pantalla y usa una clave de idempotencia.
- **Conversión de saldo**: consulta la cuenta con SOAP y obtiene la tasa y fecha de Frankfurter. Es informativa y no cambia el saldo. Según los datos de la BDD, las monedas `01` y `02` se mapean a PEN y USD.
- **Agencias y rutas**: obtiene las agencias activas con `listarAgencias`, muestra sus coordenadas en Leaflet/OpenStreetMap, solicita ubicación al tocar el botón y consulta rutas alternativas a OSRM. Si se deniega el permiso, se puede tocar el mapa para indicar el origen.

Desde el emulador, conserva el endpoint SOAP `10.0.2.2` de la pantalla de acceso. El lector QR puede descargar su módulo de Google Play Services en el primer uso. Frankfurter, los mosaicos del mapa y OSRM necesitan internet.

Para probar, inicia sesión y abre **QR, conversión y agencias**. El pago requiere un QR activo de comercio; las tres integraciones requieren Payara/MySQL para SOAP.
