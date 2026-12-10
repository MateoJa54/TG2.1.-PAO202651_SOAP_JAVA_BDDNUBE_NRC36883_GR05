<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    request.setAttribute("base", request.getContextPath());
    String error = (String) request.getAttribute("error");
    if (error == null && session != null) {
        error = (String) session.getAttribute("error");
        session.removeAttribute("error");
    }
    request.setAttribute("mensajeError", error);
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
    <meta name="color-scheme" content="light">
    <meta name="theme-color" content="#0e3732">
    <title>Ingreso · EurekaBank</title>
    <link rel="stylesheet" href="${base}/css/estilos.css?v=4">
    <link rel="stylesheet" href="${base}/css/acceso.css?v=4">
    <link rel="stylesheet" href="${base}/css/aplicacion.css?v=4">
</head>
<body class="invitado">
<div class="acceso">
    <section class="acceso-marca">
        <a class="marca" href="${base}/login">
            <svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#0b7a68"/><path d="M9.5 10.5h13M9.5 16h9M9.5 21.5h13" stroke="#fff" stroke-width="2.6" stroke-linecap="round" fill="none"/></svg>
            EurekaBank
        </a>
        <div class="acceso-mensaje">
            <h1>Consulta cuentas, opera y paga con QR.</h1>
            <p>Caja del banco: revisa saldos, registra operaciones, convierte montos y encuentra la agencia más cercana.</p>
        </div>
        <img class="ilustracion" src="${base}/img/Monster.png" alt="Monster y Boo, las mascotas de EurekaBank">
    </section>

    <section class="acceso-formulario">
        <div class="acceso-caja">
            <h2>Ingresa a tu cuenta</h2>

            <p class="alerta error" role="alert" ${empty mensajeError ? 'hidden' : ''}>${mensajeError}</p>

            <form method="post" action="${base}/login" class="formulario" id="form-acceso">
                <label>Usuario
                    <input type="text" name="usuario" required autocomplete="username" maxlength="50"
                           autocapitalize="none" spellcheck="false" autofocus>
                </label>
                <label>Contraseña
                    <input type="password" name="clave" required autocomplete="current-password">
                </label>
                <button type="submit" class="boton ancho">Ingresar</button>
            </form>
        </div>
    </section>
</div>
<script>
    document.getElementById("form-acceso").addEventListener("submit", function (e) {
        var b = this.querySelector("button[type=submit]");
        if (b.getAttribute("aria-busy") === "true") { e.preventDefault(); return; }
        b.setAttribute("aria-busy", "true");
    });
</script>
</body>
</html>
