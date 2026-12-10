<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "Convertir saldo"); request.setAttribute("activo", "conversion"); request.setAttribute("css", "banca"); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Convertir saldo</h1>
    <p>Equivalente informativo del saldo de una cuenta. No modifica el saldo del banco.</p>
</div>

<section class="panel" aria-labelledby="t-conversion">
    <h2 id="t-conversion">Elegir cuenta y monedas</h2>
    <form method="get" action="${base}/conversion" class="formulario">
        <label>Cuenta
            <jsp:include page="/cuentas-disponibles"><jsp:param name="sel_nombre" value="cuenta"/><jsp:param name="sel_valor" value="${cuenta}"/></jsp:include>
        </label>
        <div class="fila-dos">
            <label>Moneda de origen
                <select name="origen">
                    <option value="PEN" ${origen == 'PEN' ? 'selected' : ''}>PEN - Sol</option>
                    <option value="USD" ${origen == 'USD' ? 'selected' : ''}>USD - Dólar</option>
                    <option value="EUR" ${origen == 'EUR' ? 'selected' : ''}>EUR - Euro</option>
                    <option value="GBP" ${origen == 'GBP' ? 'selected' : ''}>GBP - Libra</option>
                    <option value="CHF" ${origen == 'CHF' ? 'selected' : ''}>CHF - Franco suizo</option>
                    <option value="CAD" ${origen == 'CAD' ? 'selected' : ''}>CAD - Dólar canadiense</option>
                    <option value="MXN" ${origen == 'MXN' ? 'selected' : ''}>MXN - Peso mexicano</option>
                    <option value="COP" ${origen == 'COP' ? 'selected' : ''}>COP - Peso colombiano</option>
                    <option value="BRL" ${origen == 'BRL' ? 'selected' : ''}>BRL - Real</option>
                </select>
            </label>
            <label>Moneda de destino
                <select name="destino">
                    <option value="PEN" ${destino == 'PEN' ? 'selected' : ''}>PEN - Sol</option>
                    <option value="USD" ${destino == 'USD' ? 'selected' : ''}>USD - Dólar</option>
                    <option value="EUR" ${destino == 'EUR' ? 'selected' : ''}>EUR - Euro</option>
                    <option value="GBP" ${destino == 'GBP' ? 'selected' : ''}>GBP - Libra</option>
                    <option value="CHF" ${destino == 'CHF' ? 'selected' : ''}>CHF - Franco suizo</option>
                    <option value="CAD" ${destino == 'CAD' ? 'selected' : ''}>CAD - Dólar canadiense</option>
                    <option value="MXN" ${destino == 'MXN' ? 'selected' : ''}>MXN - Peso mexicano</option>
                    <option value="COP" ${destino == 'COP' ? 'selected' : ''}>COP - Peso colombiano</option>
                    <option value="BRL" ${destino == 'BRL' ? 'selected' : ''}>BRL - Real</option>
                </select>
            </label>
        </div>
        <button type="submit" class="boton">Convertir</button>
    </form>
</section>

<p class="alerta error" role="alert" ${empty error ? 'hidden' : ''}>${error}</p>

<section class="panel separado" aria-labelledby="t-resultado" ${empty saldo ? 'hidden' : ''}>
    <h2 id="t-resultado">Resultado</h2>
    <dl class="datos">
        <div><dt>Saldo</dt><dd class="monto">${saldo}</dd></div>
        <div><dt>Equivalente</dt><dd class="monto">${equivalente}</dd></div>
        <div><dt>Tasa</dt><dd class="monto">${tasa}</dd></div>
        <div><dt>Fecha de la tasa</dt><dd>${fechaTasa}</dd></div>
    </dl>
</section>

<script>
    // La moneda de origen sigue a la cuenta elegida (01 soles, 02 dólares).
    document.querySelector("select[name=cuenta]")?.addEventListener("change", evento => {
        const moneda = evento.target.selectedOptions[0].dataset.moneda;
        const origen = document.querySelector("select[name=origen]");
        if (moneda === "01") origen.value = "PEN";
        if (moneda === "02") origen.value = "USD";
    });
</script>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
