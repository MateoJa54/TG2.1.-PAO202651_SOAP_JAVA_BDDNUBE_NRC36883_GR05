# CLIESC - Cliente de escritorio (Swing) de EURECABANK

Aplicación de escritorio que consume el servicio SOAP `WSEUREKABANK` con las 9 operaciones
del contrato: autenticarse, listar cuentas, consultar movimientos, depositar, retirar,
transferir y consultar costos de mantenimiento.

El proyecto Maven está en `EUREKABANK_SOAP_JAVA_ESC/`.

## Requisitos

- JDK 17 o superior (NetBeans > Herramientas > Java Platforms).
- NetBeans con Maven integrado. La primera vez necesita internet para bajar las dependencias.
- El servidor SOAP desplegado y la base de datos arriba (ver el `README.md` de la raíz).

## Abrir y ejecutar en NetBeans

1. `Archivo > Abrir proyecto` y elegir la carpeta `EUREKABANK_SOAP_JAVA_ESC`.
2. `Ejecutar proyecto` (F6). Se abre la ventana de inicio de sesión.
3. `Probar` (Alt+F6) corre las pruebas unitarias; no necesitan servidor.

La dirección del servicio por defecto es `http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK`.
Para otro servidor, cambia `exec.appArgs` en `nbactions.xml`.

## Estructura

`ws` (interfaz SOAP escrita a mano) · `cliente` (adaptador) · `modelo` · `controlador` ·
`vista` (Swing) · `util`. Es la misma organización que el cliente de consola. El contrato
(`WSEUREKABANK.wsdl` y su `.xsd`) va copiado en `src/main/resources/wsdl/`, así que compila con
el servidor apagado.

## Reglas

- Los modelos son POJOs planos: solo atributos, constructores, getters y setters.
- Los importes son `BigDecimal` con 2 decimales y `HALF_UP`.
- El cliente muestra el `codigo` y el `mensaje` del servidor tal cual llegan.
- La clave viaja como SHA-256 hexadecimal.

Los usuarios y datos de prueba están en el `README.md` de la raíz.
