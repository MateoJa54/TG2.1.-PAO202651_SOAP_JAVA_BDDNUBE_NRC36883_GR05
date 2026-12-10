<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "Costos de mantenimiento"); request.setAttribute("activo", "costos"); request.setAttribute("css", "banca"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Costos de mantenimiento</h1>
    <p>Consulta los costos aplicados y los límites de una cuenta.</p>
</div>

<section class="panel" aria-labelledby="t-consulta">
    <h2 id="t-consulta">Elegir cuenta</h2>
    <form method="get" action="${base}/costos" class="formulario">
        <label>Cuenta
            <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuenta"/><jsp:param name="sel_valor" value="${cuenta}"/></jsp:include>
        </label>
        <button type="submit" class="boton">Consultar</button>
    </form>
</section>

<p class="alerta error" role="alert" ${(empty error or param.cuenta == null) ? 'hidden' : ''}>${error}</p>

<section class="panel separado" aria-labelledby="t-resultado" ${empty saldo ? 'hidden' : ''}>
    <h2 id="t-resultado">Resumen de costos</h2>
    <dl class="datos">
        <div><dt>Saldo actual</dt><dd class="monto">${saldo}</dd></div>
        <div><dt>Costo de mantenimiento</dt><dd class="monto">${costoMantenimiento}</dd></div>
        <div><dt>Costo por movimiento</dt><dd class="monto">${costoMovimiento}</dd></div>
        <div><dt>Interés proyectado</dt><dd class="monto">${interesProyectado}</dd></div>
        <div><dt>Límite de mantenimiento</dt><dd class="monto">${limiteMantenimiento}</dd></div>
        <div><dt>Operaciones sin costo</dt><dd class="monto">${operacionesSinCosto}</dd></div>
    </dl>
</section>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
