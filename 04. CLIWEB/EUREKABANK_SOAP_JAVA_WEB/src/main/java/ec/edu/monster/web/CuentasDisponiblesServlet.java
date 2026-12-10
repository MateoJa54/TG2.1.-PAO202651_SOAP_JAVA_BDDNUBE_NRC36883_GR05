package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.modelo.CuentaDTO;
import ec.edu.monster.web.modelo.RespuestaCuentas;
import ec.edu.monster.web.util.ExcepcionServicio;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Pinta las cuentas del banco dentro de otra página, como lista desplegable o
 * como tabla.
 *
 * <p>Las páginas lo incluyen con {@code jsp:include}, así los saldos se leen
 * después de ejecutar la operación y no antes. Si el servidor no responde, el
 * fragmento deja un campo de texto para escribir el código a mano.
 */
public class CuentasDisponiblesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private IClienteEUREKABANK cliente;

    @Override
    public void init() throws ServletException {
        cliente = ConfiguracionWeb.cliente(getServletContext());
    }

    /** Atiende GET y POST: el include conserva el método de la página que lo llama. */
    @Override
    protected void service(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        List<CuentaDTO> cuentas = null;
        try {
            RespuestaCuentas sobre = cliente.listarCuentas(SesionWeb.tokenDe(peticion));
            if ("OK".equals(sobre.getEstado())) {
                cuentas = sobre.getCuentas();
            }
        } catch (ExcepcionServicio e) {
            getServletContext().log("No se pudieron listar las cuentas: " + e.getCodigo(), e);
        }
        peticion.setAttribute("listaCuentas", cuentas);
        String vista = "tabla".equals(peticion.getParameter("sel_vista")) ? "tabla" : "selector";
        peticion.getRequestDispatcher("/WEB-INF/fragmentos/cuentas-" + vista + ".jsp")
                .include(peticion, respuesta);
    }
}
