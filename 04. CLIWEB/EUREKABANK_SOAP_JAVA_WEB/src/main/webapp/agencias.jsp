<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("titulo", "Agencias y rutas"); request.setAttribute("activo", "agencias"); request.setAttribute("css", "mapa"); request.setAttribute("leaflet", Boolean.TRUE); %>
<%@ include file="/WEB-INF/fragmentos/cabecera.jspf" %>

<div class="pagina-cab">
    <h1>Agencias y rutas</h1>
    <p>Encuentra la agencia más cercana y compara las rutas desde tu ubicación.</p>
</div>

<div class="barra-accion">
    <button id="btn-ubicacion" type="button" class="boton secundario">Usar mi ubicación</button>
</div>

<div id="mapa-app" class="mapa-app"
     data-api-url="${apiUrl}"
     data-osrm-url="${osrmUrl}">
    <aside class="mapa-panel" aria-label="Agencias y rutas">
        <div class="panel-seccion">
            <h2>Agencias activas</h2>
            <p id="estado-mapa" class="texto-ayuda" role="status">Cargando agencias…</p>
            <label class="sr-only" for="buscar-agencia">Buscar agencia o ciudad</label>
            <input id="buscar-agencia" type="search" placeholder="Buscar agencia o ciudad">
            <div id="lista-agencias" class="lista-agencias"></div>
        </div>
        <div class="panel-seccion rutas-seccion">
            <div class="titulo-rutas">
                <div>
                    <h2>Rutas</h2>
                    <p id="origen-estado" class="texto-ayuda">Comparte tu ubicación para calcular rutas.</p>
                </div>
                <button id="btn-rutas" type="button" class="boton secundario" disabled>Calcular rutas</button>
            </div>
            <div id="resultados-rutas" class="resultados-rutas"></div>
            <ol id="pasos-ruta" class="pasos-ruta" aria-label="Instrucciones de ruta"></ol>
        </div>
    </aside>
    <div id="mapa" class="mapa" role="region" aria-label="Mapa de agencias"></div>
</div>
<p class="nota-mapa">Si no permites compartir tu ubicación, puedes tocar el mapa para marcar tu punto de origen.</p>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"
        integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=" crossorigin=""></script>
<script src="${base}/js/mapa.js?v=9" defer></script>
<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
