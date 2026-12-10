<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<% request.setAttribute("titulo", "Cuentas"); request.setAttribute("activo", "cuentas"); request.setAttribute("css", "banca"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Cuentas</h1>
    <p>Revisa todas las cuentas del banco o busca las de un cliente por su cédula.</p>
</div>

<section class="panel" aria-labelledby="t-buscar">
    <h2 id="t-buscar">Buscar cliente</h2>
    <form method="get" action="${base}/cuentas" class="formulario">
        <label>Cédula del cliente
            <input type="text" name="cedula" inputmode="numeric" value="${cedula}" required>
        </label>
        <button type="submit" class="boton">Buscar</button>
    </form>
</section>

<p class="alerta error" role="alert" ${(empty error or param.cedula == null) ? 'hidden' : ''}>${error}</p>

<%
    List<String[]> filas = (List<String[]>) request.getAttribute("filas");
    if (filas != null && !filas.isEmpty()) {
%>
<section class="panel panel-sin-relleno separado" aria-labelledby="t-resultado">
    <div class="panel-cab"><h2 id="t-resultado">Cuentas de <%= request.getAttribute("nombreCliente") != null ? request.getAttribute("nombreCliente") : "el cliente" %></h2></div>
    <div class="tabla-scroll">
        <table class="tabla-apilada">
            <thead>
            <tr>
                <th scope="col">Código</th>
                <th scope="col">Moneda</th>
                <th scope="col" class="monto">Saldo</th>
                <th scope="col">Estado</th>
            </tr>
            </thead>
            <tbody>
            <% for (String[] fila : filas) { %>
            <tr>
                <td data-etiqueta="Código"><%= fila[0] %></td>
                <td data-etiqueta="Moneda"><%= fila[1] %></td>
                <td data-etiqueta="Saldo" class="monto"><%= fila[2] %></td>
                <td data-etiqueta="Estado"><%= fila[3] %></td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</section>
<% } else if (filas != null) { %>
<div class="vacio">
    <svg class="ico" aria-hidden="true"><use href="#i-cuentas"/></svg>
    <strong>El cliente no tiene cuentas registradas</strong>
    <p>Revisa la cédula e inténtalo de nuevo.</p>
</div>
<% } %>

<% if (request.getParameter("cedula") == null) { %>
<jsp:include page="/cuentas-disponibles"><jsp:param name="sel_vista" value="tabla"/></jsp:include>
<% } else { %>
<p><a class="enlace" href="${base}/cuentas">Ver todas las cuentas</a></p>
<% } %>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
