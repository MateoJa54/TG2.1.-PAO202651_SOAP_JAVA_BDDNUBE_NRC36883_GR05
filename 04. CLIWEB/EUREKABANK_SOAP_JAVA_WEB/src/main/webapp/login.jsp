<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("base", request.getContextPath()); %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
    <meta name="color-scheme" content="light">
    <meta name="theme-color" content="#0C253F">
    <title>Acceso | EurekaBank</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:opsz,wght@9..40,400;9..40,500;9..40,600;9..40,700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${base}/css/estilos.css?v=13">
    <link rel="stylesheet" href="${base}/css/acceso.css?v=13">
    <link rel="stylesheet" href="${base}/css/aplicacion.css?v=13">
</head>
<body class="invitado">
<div class="acceso">
    <section class="acceso-marca">
        <div class="marca fila-marca">
            <span class="marca-icono" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M3 10l9-6 9 6v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
                    <path d="M9 21v-7h6v7"/>
                </svg>
            </span>
            <div class="marca-texto">
                <strong>BanQuito</strong>
                <span class="marca-sub">BANCA MOVIL</span>
            </div>
        </div>
        <div class="acceso-mensaje">
            <h1>Tus servicios bancarios,<br>a un solo toque</h1>
            <p>Conéctate de forma segura para consultar cuentas, movimientos y operaciones.</p>
        </div>
    </section>

    <section class="acceso-formulario">
        <div class="acceso-caja">
            <div class="acceso-caja-titulo">
                <span class="acceso-caja-icono" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                        <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                </span>
                <div>
                    <h2>Iniciar sesión</h2>
                    <p class="acceso-caja-sub">Ingresa tus credenciales para continuar</p>
                </div>
            </div>

            <p class="alerta error" role="alert" ${empty mensajeError ? 'hidden' : ''}>${mensajeError}</p>

            <form method="post" action="${base}/login" class="formulario" id="form-acceso">
                <label>USUARIO
                    <input type="text" name="usuario" required autocomplete="username" maxlength="50"
                           autocapitalize="none" spellcheck="false" autofocus placeholder="Usuario del empleado">
                </label>
                <label>CONTRASEÑA
                    <input type="password" name="clave" required autocomplete="current-password" placeholder="Contraseña">
                </label>
                <button type="submit" class="boton ancho">Iniciar sesión</button>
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