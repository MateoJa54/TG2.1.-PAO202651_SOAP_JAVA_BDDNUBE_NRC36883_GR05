<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, ec.edu.monster.web.modelo.CuentaDTO, ec.edu.monster.web.util.Formato, ec.edu.monster.web.util.Texto" %>
<%
    List<CuentaDTO> cuentas = (List<CuentaDTO>) request.getAttribute("listaCuentas");
    if (cuentas == null) {
%>
<p class="alerta error" role="alert">No se pudieron cargar las cuentas. Comprueba que el servidor del banco esté en marcha.</p>
<% } else { %>
<section class="panel panel-sin-relleno separado" aria-labelledby="t-todas">
    <div class="panel-cab"><h2 id="t-todas">Todas las cuentas</h2></div>
    <div class="tabla-scroll">
        <table class="tabla-apilada">
            <thead>
            <tr>
                <th scope="col">Código</th>
                <th scope="col">Titular</th>
                <th scope="col">Moneda</th>
                <th scope="col" class="monto">Saldo</th>
                <th scope="col">Estado</th>
                <th scope="col">Historial</th>
            </tr>
            </thead>
            <tbody>
            <% for (CuentaDTO c : cuentas) { %>
            <tr>
                <td data-etiqueta="Código"><%= Texto.html(c.getCodigo()) %></td>
                <td data-etiqueta="Titular"><%= Texto.html(c.getNombreCliente()) %></td>
                <td data-etiqueta="Moneda"><%= Texto.html(c.getDescripcionMoneda()) %></td>
                <td data-etiqueta="Saldo" class="monto"><%= Formato.monto(c.getSaldo()) %></td>
                <td data-etiqueta="Estado"><%= Texto.html(c.getEstado()) %></td>
                <td data-etiqueta="Historial"><a class="enlace" href="<%= request.getContextPath() %>/movimientos?cuenta=<%= Texto.html(c.getCodigo()) %>">Ver movimientos</a></td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</section>
<% } %>
