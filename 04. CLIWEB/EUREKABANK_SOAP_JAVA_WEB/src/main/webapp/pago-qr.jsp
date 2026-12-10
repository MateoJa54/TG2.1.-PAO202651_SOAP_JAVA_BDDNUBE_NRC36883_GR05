<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "Pagar con QR"); request.setAttribute("activo", "pago"); request.setAttribute("css", "qr"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Pagar con QR</h1>
    <p>Escanea el código QR del comercio, comprueba su nombre y confirma el monto antes de pagar.</p>
</div>

<p class="alerta error" role="alert" ${empty error ? 'hidden' : ''}>${error}</p>

<section class="panel qr-resultado" aria-labelledby="t-comprobante" ${empty exito ? 'hidden' : ''}>
    <h2 id="t-comprobante">Comprobante</h2>
    <p class="alerta exito" role="status">${exito}</p>
    <dl class="datos">
        <div><dt>Referencia</dt><dd>${referencia}</dd></div>
        <div><dt>Comercio</dt><dd>${nombreComercio}</dd></div>
        <div><dt>Monto pagado</dt><dd class="monto">${montoPagado} ${moneda == '01' ? 'Soles' : moneda == '02' ? 'Dólares' : moneda}</dd></div>
        <div><dt>Saldo nuevo</dt><dd class="monto">${saldoNuevo}</dd></div>
    </dl>
</section>

<div class="qr-disposicion">
    <section class="panel lector-qr" aria-labelledby="t-lector">
        <h2 id="t-lector">Escanear código</h2>
        <div class="visor" id="visor">
            <video id="video" class="lector" playsinline muted hidden></video>
            <div class="visor-reposo"><svg class="ico" aria-hidden="true"><use href="#i-qr"/></svg><span>La cámara está apagada</span></div>
            <div class="marco" aria-hidden="true"><i></i><i></i><i></i><i></i></div>
        </div>
        <div class="visor-acciones">
            <button type="button" class="boton" id="btn-camara"><svg class="ico" aria-hidden="true"><use href="#i-camara"/></svg><span>Usar cámara</span></button>
            <label class="boton secundario subir">Subir imagen del QR
                <input type="file" id="archivo-qr" accept="image/*" class="sr-only">
            </label>
            <p class="ayuda" id="estado-lector" role="status" aria-live="polite"></p>
            <a class="enlace" href="${base}/comercios-qr.jsp">Ver los QR de los comercios de prueba</a>
        </div>
    </section>

    <section class="panel" aria-labelledby="t-pago">
        <h2 id="t-pago">Pago</h2>
        <p class="ayuda" ${empty comercio ? '' : 'hidden'}>Escanea el QR del comercio con la cámara o sube su imagen. Aquí aparecerá a quién le vas a pagar.</p>
        <form method="post" action="${base}/pago-qr" id="form-pago">
            <input type="hidden" name="clave" value="${clave}">
            <input type="hidden" id="contenido-qr" name="contenidoQr" value="${contenidoQr}">
            <div class="formulario" id="pago-datos" ${empty comercio ? 'hidden' : ''}>
                <div class="comercio-verificado">
                    <span>Pagas a</span>
                    <strong class="comercio-nombre">${comercio}</strong>
                    <span>Moneda: ${moneda == '01' ? 'Soles' : moneda == '02' ? 'Dólares' : moneda}</span>
                </div>
                <label>Cuenta de origen
                    <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuentaOrigen"/><jsp:param name="sel_valor" value="${cuentaOrigen}"/><jsp:param name="sel_moneda" value="${moneda}"/></jsp:include>
                </label>
                <label>Monto
                    <input type="text" name="monto" value="${monto}" inputmode="decimal" placeholder="0.00" required>
                </label>
                <div class="acciones">
                    <button type="submit" name="accion" value="pagar" class="boton">Pagar</button>
                </div>
            </div>
            <%-- Lo envía qr.js al leer un código. Va después de Pagar para que Enter pague. --%>
            <button type="submit" id="btn-verificar" name="accion" value="consultar" formnovalidate hidden></button>
        </form>
    </section>
</div>

<script src="https://cdn.jsdelivr.net/npm/jsqr@1.4.0/dist/jsQR.js"
        integrity="sha256-vEDIoVGWI2sjFNsIVvcsoLSZgM1UE7jIUqc0n1/uCFk=" crossorigin="anonymous" defer></script>
<script src="${base}/js/qr.js?v=7" defer></script>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
