<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "Operación"); request.setAttribute("activo", "operacion"); request.setAttribute("css", "banca"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Operación</h1>
    <p>Registra un depósito, un retiro o una transferencia entre cuentas.</p>
</div>

<p class="alerta error" role="alert" ${empty error ? 'hidden' : ''}>${error}</p>
<div class="alerta exito" role="status" ${empty resultado ? 'hidden' : ''}>${resultado}. ${saldo}</div>

<section class="panel" aria-labelledby="t-operacion">
    <h2 id="t-operacion">Registrar operación</h2>
    <form method="post" action="${base}/operacion" class="formulario operacion" id="form-operacion">
        <label>Operación
            <select name="operacion">
                <option value="deposito" ${param.operacion == 'deposito' ? 'selected' : ''}>Depósito</option>
                <option value="retiro" ${param.operacion == 'retiro' ? 'selected' : ''}>Retiro</option>
                <option value="transferencia" ${param.operacion == 'transferencia' ? 'selected' : ''}>Transferencia</option>
            </select>
        </label>
        <label>Cuenta
            <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuenta"/><jsp:param name="sel_valor" value="${cuenta}"/></jsp:include>
        </label>
        <label id="campo-destino">Cuenta de destino
            <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuentaDestino"/><jsp:param name="sel_valor" value="${cuentaDestino}"/><jsp:param name="sel_requerido" value="no"/></jsp:include>
        </label>
        <label>Monto
            <input type="text" name="monto" value="${empty resultado ? monto : ''}" inputmode="decimal" placeholder="0.00" required>
        </label>
        <button type="submit" class="boton">Ejecutar</button>
    </form>
    <p class="nota">El monto debe ser mayor que cero. En un retiro o transferencia, el saldo debe alcanzar.</p>
</section>

<script src="${base}/js/operacion.js?v=1" defer></script>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
