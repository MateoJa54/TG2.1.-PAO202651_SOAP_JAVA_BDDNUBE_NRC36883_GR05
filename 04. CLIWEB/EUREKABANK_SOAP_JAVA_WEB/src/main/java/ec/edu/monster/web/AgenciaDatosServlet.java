package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorAgencias;
import ec.edu.monster.web.modelo.AgenciaDTO;
import ec.edu.monster.web.modelo.RespuestaAgencias;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Texto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/**
 * Entrega en JSON las agencias activas para el mapa. Pide la lista al servidor
 * SOAP con el token de la sesión.
 */
public class AgenciaDatosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private IClienteEUREKABANK cliente;

    @Override
    public void init() throws ServletException {
        cliente = ConfiguracionWeb.cliente(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        ControladorAgencias controlador = new ControladorAgencias(cliente, sesionUsuario);
        try {
            RespuestaAgencias sobre = controlador.listarAgencias();
            if (!"OK".equals(sobre.getEstado())) {
                respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                escribirError(respuesta, sobre.getMensaje());
                return;
            }
            escribirAgencias(respuesta.getWriter(), sobre);
        } catch (ExcepcionServicio e) {
            respuesta.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            escribirError(respuesta, "No se pudieron cargar las agencias. Inténtalo más tarde.");
        }
    }

    private static void escribirAgencias(PrintWriter salida, RespuestaAgencias sobre) {
        salida.print("[");
        boolean primera = true;
        for (AgenciaDTO agencia : sobre.getAgencias()) {
            if (!primera) {
                salida.print(",");
            }
            primera = false;
            salida.print("{"
                    + "\"codigo\":" + Texto.json(agencia.getCodigo()) + ","
                    + "\"nombre\":" + Texto.json(agencia.getNombre()) + ","
                    + "\"ciudad\":" + Texto.json(agencia.getCiudad()) + ","
                    + "\"direccion\":" + Texto.json(agencia.getDireccion()) + ","
                    + "\"telefono\":" + Texto.json(agencia.getTelefono()) + ","
                    + "\"horario\":" + Texto.json(agencia.getHorario()) + ","
                    + "\"servicios\":" + Texto.json(agencia.getServicios()) + ","
                    + "\"latitud\":" + numero(agencia.getLatitud()) + ","
                    + "\"longitud\":" + numero(agencia.getLongitud())
                    + "}");
        }
        salida.print("]");
        salida.flush();
    }

    private static void escribirError(HttpServletResponse respuesta, String mensaje) throws IOException {
        respuesta.getWriter().print("{\"error\":" + Texto.json(mensaje) + "}");
    }

    private static String numero(BigDecimal valor) {
        return valor == null ? "null" : valor.toPlainString();
    }
}
