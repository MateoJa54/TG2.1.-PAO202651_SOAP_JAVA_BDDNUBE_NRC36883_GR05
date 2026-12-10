package ec.edu.monster.controlador;

import ec.edu.monster.modelo.RespuestaSoap;
import ec.edu.monster.util.HashClave;
import ec.edu.monster.ws.ClienteSoap;
import ec.edu.monster.ws.IServicioSoap;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;

/** Coordina la autenticación y las nueve operaciones disponibles en el contrato. */
public final class ControladorBanco {
    public static final String[] OPERACIONES = {
            "Listar cuentas de cliente", "Consultar cuenta", "Consultar movimientos",
            "Realizar depósito", "Realizar retiro", "Realizar transferencia", "Consultar costos de mantenimiento"
    };
    private final IServicioSoap cliente;
    private String token;

    public ControladorBanco(String endpoint) { this(new ClienteSoap(endpoint)); }

    /** Reutiliza una sesión autenticada en otra pantalla de la aplicación. */
    public ControladorBanco(String endpoint, String token) {
        this(new ClienteSoap(endpoint));
        if (token == null || token.isBlank()) throw new IllegalArgumentException("La sesión no es válida.");
        this.token = token;
    }

    /** Constructor de prueba para inyectar un transporte SOAP falso, sin red. */
    public ControladorBanco(IServicioSoap cliente) { this.cliente = cliente; }

    public RespuestaSoap autenticar(String usuario, String clave) throws Exception {
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("usuario", usuario.trim());
        args.put("clave", HashClave.sha256(clave));
        RespuestaSoap response = cliente.llamar("autenticar", args);
        Object receivedToken = response.getDatos().get("token");
        if ("OK".equalsIgnoreCase(response.getEstado()) && receivedToken != null)
            token = String.valueOf(receivedToken);
        return response;
    }

    /** Cierra la sesión activa; se mantiene separado de las operaciones bancarias. */
    public RespuestaSoap cerrarSesion() throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("token", token);
        RespuestaSoap response = cliente.llamar("cerrarSesion", args);
        token = null;
        return response;
    }

    public RespuestaSoap ejecutar(int indice, String... input) throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        String operacion;
        switch (indice) {
            case 0:
                args.put("cedula", value(input, 0)); args.put("token", token);
                operacion = "listarCuentasPorCliente"; break;
            case 1:
                args.put("cuenta", value(input, 0)); args.put("token", token);
                operacion = "consultarCuenta"; break;
            case 2:
                args.put("cuenta", value(input, 0)); args.put("token", token);
                operacion = "consultarMovimientos"; break;
            case 3:
                args.put("cuenta", value(input, 0)); args.put("monto", amount(value(input, 1)));
                args.put("token", token); operacion = "realizarDeposito"; break;
            case 4:
                args.put("cuenta", value(input, 0)); args.put("monto", amount(value(input, 1)));
                args.put("token", token); operacion = "realizarRetiro"; break;
            case 5:
                args.put("cuentaOrigen", value(input, 0)); args.put("cuentaDestino", value(input, 1));
                args.put("monto", amount(value(input, 2))); args.put("token", token);
                operacion = "realizarTransferencia"; break;
            case 6:
                args.put("cuenta", value(input, 0)); args.put("token", token);
                operacion = "consultarCostosMantenimiento"; break;
            default: throw new IllegalArgumentException("Selecciona una operación válida.");
        }
        RespuestaSoap response = cliente.llamar(operacion, args);
        if ("AUTH-003".equals(response.getCodigo()) || "AUTH-004".equals(response.getCodigo())) token = null;
        return response;
    }

    public boolean haySesion() { return token != null && !token.isEmpty(); }
    public String tokenActual() { return token; }

    /** Lista las cuentas disponibles para selección en los módulos móviles. */
    public RespuestaSoap listarCuentas() throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("token", token);
        return revisarCaducidad(cliente.llamar("listarCuentas", args));
    }

    /** Consulta las agencias activas usando la operación del contrato SOAP v2.0. */
    public RespuestaSoap listarAgencias() throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("token", token);
        return revisarCaducidad(cliente.llamar("listarAgencias", args));
    }

    /** Verifica que un contenido QR corresponde a un comercio activo. */
    public RespuestaSoap consultarComercioQr(String contenidoQr) throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("contenidoQr", requerido(contenidoQr));
        args.put("token", token);
        return revisarCaducidad(cliente.llamar("consultarComercioQr", args));
    }

    /** Envía el pago QR solo después de la confirmación explícita en pantalla. */
    public RespuestaSoap pagarConQr(String contenidoQr, String cuentaOrigen, String monto,
            String claveIdempotencia) throws Exception {
        exigirSesion();
        LinkedHashMap<String, String> args = new LinkedHashMap<>();
        args.put("contenidoQr", requerido(contenidoQr));
        args.put("cuentaOrigen", requerido(cuentaOrigen));
        args.put("monto", amount(requerido(monto)));
        args.put("claveIdempotencia", requerido(claveIdempotencia));
        args.put("token", token);
        RespuestaSoap response = cliente.llamar("pagarConQr", args);
        revisarCaducidad(response);
        return response;
    }

    private RespuestaSoap revisarCaducidad(RespuestaSoap response) {
        if ("AUTH-003".equals(response.getCodigo()) || "AUTH-004".equals(response.getCodigo())) token = null;
        return response;
    }

    private static String requerido(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("Completa todos los campos requeridos.");
        return value.trim();
    }
    private void exigirSesion() { if (!haySesion()) throw new IllegalStateException("Inicia sesión para continuar."); }
    private static String value(String[] values, int index) {
        if (index >= values.length || values[index] == null || values[index].trim().isEmpty())
            throw new IllegalArgumentException("Completa todos los campos requeridos.");
        return values[index].trim();
    }
    private static String amount(String value) {
        BigDecimal decimal = new BigDecimal(value.replace(',', '.')).setScale(2, RoundingMode.HALF_UP);
        if (decimal.signum() <= 0) throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        return decimal.toPlainString();
    }
}
