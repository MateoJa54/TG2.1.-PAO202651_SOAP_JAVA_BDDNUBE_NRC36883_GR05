<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<% request.setAttribute("titulo", "Movimientos"); request.setAttribute("activo", "movimientos"); request.setAttribute("css", "banca"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Movimientos</h1>
    <p>Consulta el historial de una cuenta.</p>
</div>

<section class="panel" aria-labelledby="t-consulta">
    <h2 id="t-consulta">Elegir cuenta</h2>
    <form method="get" action="${base}/movimientos" class="formulario">
        <label>Cuenta
            <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuenta"/><jsp:param name="sel_valor" value="${cuenta}"/><jsp:param name="sel_todas" value="si"/></jsp:include>
        </label>
        <button type="submit" class="boton">Consultar</button>
    </form>
</section>

<p class="alerta error" role="alert" ${(empty error or param.cuenta == null) ? 'hidden' : ''}>${error}</p>

<%
    List<String[]> filas = (List<String[]>) request.getAttribute("filas");
    if (filas != null && !filas.isEmpty()) {
%>
<section class="panel panel-sin-relleno separado" aria-labelledby="t-historial">
    <div class="panel-cab"><h2 id="t-historial">Historial</h2></div>
    <div class="tabla-scroll">
        <table class="tabla-apilada">
            <thead>
            <tr>
                <th scope="col">Número</th>
                <th scope="col">Fecha</th>
                <th scope="col">Tipo</th>
                <th scope="col">Acción</th>
                <th scope="col" class="monto">Importe</th>
            </tr>
            </thead>
            <tbody>
            <% for (String[] fila : filas) { %>
            <tr>
                <td data-etiqueta="Número"><%= fila[0] %></td>
                <td data-etiqueta="Fecha"><%= fila[1] %></td>
                <td data-etiqueta="Tipo"><%= fila[2] %></td>
                <td data-etiqueta="Acción"><%= fila[3] %></td>
                <td data-etiqueta="Importe" class="monto"><%= fila[4] %></td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</section>
<% } else if (filas != null) { %>
<div class="vacio">
    <svg class="ico" aria-hidden="true"><use href="#i-recibo"/></svg>
    <strong>Sin movimientos todavía</strong>
    <p>Cuando la cuenta registre depósitos, retiros o pagos, aparecerán aquí.</p>
</div>
<% } %>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
