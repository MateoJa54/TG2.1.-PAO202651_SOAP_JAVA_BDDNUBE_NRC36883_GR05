<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, ec.edu.monster.web.modelo.CuentaDTO, ec.edu.monster.web.util.Formato, ec.edu.monster.web.util.Texto" %>
<%
    List<CuentaDTO> cuentas = (List<CuentaDTO>) request.getAttribute("listaCuentas");
    String nombre = Texto.html(request.getParameter("sel_nombre"));
    String valor = request.getParameter("sel_valor") == null ? "" : request.getParameter("sel_valor");
    String moneda = request.getParameter("sel_moneda") == null ? "" : request.getParameter("sel_moneda");
    // sel_todas: las consultas de historial también admiten cuentas no activas.
    boolean todas = "si".equals(request.getParameter("sel_todas"));
    String requerido = "no".equals(request.getParameter("sel_requerido")) ? "" : "required";
    if (cuentas == null || cuentas.isEmpty()) {
%>
<input type="text" name="<%= nombre %>" value="<%= Texto.html(valor) %>" <%= requerido %>>
<% } else { %>
<select name="<%= nombre %>" <%= requerido %>>
    <option value="">Elige una cuenta</option>
    <% for (CuentaDTO c : cuentas) {
           if (!moneda.isEmpty() && !moneda.equals(c.getMoneda())) continue;
           boolean activa = "ACTIVO".equals(c.getEstado());
    %>
    <option value="<%= Texto.html(c.getCodigo()) %>" data-moneda="<%= Texto.html(c.getMoneda()) %>"
        <%= c.getCodigo().equals(valor) ? "selected" : "" %> <%= activa || todas ? "" : "disabled" %>><%= Texto.html(c.getCodigo()) %> · <%= Texto.html(c.getNombreCliente()) %> · <%= Texto.html(c.getDescripcionMoneda()) %> <%= Formato.monto(c.getSaldo()) %><%= activa ? "" : " (" + Texto.html(c.getEstado()) + ")" %></option>
    <% } %>
</select>
<% } %>
