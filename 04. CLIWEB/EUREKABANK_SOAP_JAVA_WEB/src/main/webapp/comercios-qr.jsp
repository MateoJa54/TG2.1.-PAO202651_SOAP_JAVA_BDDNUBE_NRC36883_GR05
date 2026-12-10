<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "QR de comercios"); request.setAttribute("activo", "pago"); request.setAttribute("css", "qr"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>QR de comercios de prueba</h1>
    <p>Datos ficticios de la base. Descarga la imagen y súbela en Pagar con QR, o ábrela en el teléfono y muéstrala a la cámara.</p>
    <p><a class="enlace" href="${base}/pago-qr">Volver a Pagar con QR</a></p>
</div>

<div class="qr-hojas">
    <section class="panel qr-hoja" data-qr="EUREKABANK|PAY|6f1c2a10-0001-4a7b-9c11-000000000001" data-archivo="qr-comercio-prueba-1.png">
        <h2>Comercio de prueba 1</h2>
        <canvas role="img" aria-label="Código QR de Comercio de prueba 1"></canvas>
        <p class="ayuda">Recibe en la cuenta 00100001. Paga desde 00200001 o 00200002.</p>
        <button type="button" class="boton secundario">Descargar imagen</button>
    </section>
    <section class="panel qr-hoja" data-qr="EUREKABANK|PAY|6f1c2a10-0002-4a7b-9c11-000000000002" data-archivo="qr-comercio-prueba-2.png">
        <h2>Comercio de prueba 2</h2>
        <canvas role="img" aria-label="Código QR de Comercio de prueba 2"></canvas>
        <p class="ayuda">Recibe en la cuenta 00200001. Paga desde 00100001 o 00200002.</p>
        <button type="button" class="boton secundario">Descargar imagen</button>
    </section>
</div>

<script src="https://cdn.jsdelivr.net/npm/qrcode-generator@1.4.4/qrcode.js"
        integrity="sha256-GK45n4EYK8nekW6cd7GV3yDMWNby1VpisIWimfG/F4A=" crossorigin="anonymous" defer></script>
<script src="${base}/js/comercios-qr.js?v=5" defer></script>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
