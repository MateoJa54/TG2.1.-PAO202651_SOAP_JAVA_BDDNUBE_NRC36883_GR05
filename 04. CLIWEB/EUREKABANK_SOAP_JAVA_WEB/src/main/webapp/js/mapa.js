(() => {
    "use strict";

    const root = document.getElementById("mapa-app");
    if (!root || typeof L === "undefined") return;

    const estado = document.getElementById("estado-mapa");
    const origenEstado = document.getElementById("origen-estado");
    const lista = document.getElementById("lista-agencias");
    const resultados = document.getElementById("resultados-rutas");
    const pasos = document.getElementById("pasos-ruta");
    const btnRutas = document.getElementById("btn-rutas");
    const mapa = L.map("mapa", { scrollWheelZoom: true }).setView([-0.21, -78.5], 11);
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(mapa);

    const capaAgencias = L.layerGroup().addTo(mapa);
    const capaRuta = L.layerGroup().addTo(mapa);
    let agencias = [];
    let agenciaSeleccionada = null;
    let origen = null;
    let marcadorOrigen = null;
    let rutas = [];
    let rutaSeleccionada = 0;

    const texto = (elemento, valor) => { elemento.textContent = valor ?? ""; };
    const crear = (tag, clase, valor) => {
        const elemento = document.createElement(tag);
        if (clase) elemento.className = clase;
        if (valor !== undefined) elemento.textContent = valor;
        return elemento;
    };

    function mostrarAgencias(filtro = "") {
        lista.replaceChildren();
        capaAgencias.clearLayers();
        const q = filtro.trim().toLocaleLowerCase("es");
        const visibles = agencias.filter(a => `${a.nombre} ${a.ciudad} ${a.direccion}`.toLocaleLowerCase("es").includes(q));
        visibles.forEach(agencia => {
            const lat = Number(agencia.latitud);
            const lon = Number(agencia.longitud);
            if (!Number.isFinite(lat) || !Number.isFinite(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180) return;

            const marcador = L.marker([lat, lon]).addTo(capaAgencias);
            const popup = document.createElement("div");
            const nombre = crear("strong", "", agencia.nombre);
            popup.append(nombre, document.createElement("br"), document.createTextNode(`${agencia.direccion}, ${agencia.ciudad}`));
            marcador.bindPopup(popup);
            marcador.on("click", () => seleccionarAgencia(agencia));

            const boton = crear("button", "agencia-item", agencia.nombre);
            boton.type = "button";
            const detalle = crear("span", "agencia-detalle", `${agencia.direccion} · ${agencia.ciudad}`);
            boton.append(detalle);
            boton.addEventListener("click", () => seleccionarAgencia(agencia));
            lista.append(boton);
        });
        texto(estado, visibles.length ? (visibles.length === 1 ? "1 agencia activa." : `${visibles.length} agencias activas.`) : (agencias.length ? "Ninguna agencia coincide con la búsqueda." : "Todavía no hay agencias activas."));
    }

    function seleccionarAgencia(agencia) {
        agenciaSeleccionada = agencia;
        pasos.replaceChildren();
        resultados.replaceChildren();
        capaRuta.clearLayers();
        rutas = [];
        rutaSeleccionada = 0;
        if (origen) btnRutas.disabled = false;
        mapa.setView([Number(agencia.latitud), Number(agencia.longitud)], 13);
        if (origen) calcularRutas();
    }

    function establecerOrigen(latlng, etiqueta) {
        origen = { lat: latlng.lat, lon: latlng.lng };
        if (marcadorOrigen) marcadorOrigen.remove();
        marcadorOrigen = L.marker(latlng, { title: "Tu ubicación" }).addTo(mapa);
        const popup = document.createElement("span");
        popup.textContent = etiqueta;
        marcadorOrigen.bindPopup(popup);
        texto(origenEstado, etiqueta);
        btnRutas.disabled = !agenciaSeleccionada;
        if (agenciaSeleccionada) calcularRutas();
    }

    function obtenerUbicacion() {
        if (!navigator.geolocation) {
            texto(origenEstado, "Geolocalización no disponible. Haz clic en el mapa para elegir el origen.");
            return;
        }
        texto(origenEstado, "Solicitando permiso de ubicación…");
        navigator.geolocation.getCurrentPosition(
            position => establecerOrigen(L.latLng(position.coords.latitude, position.coords.longitude), "Tu ubicación actual"),
            () => texto(origenEstado, "No se obtuvo la ubicación. Haz clic en el mapa para elegir el origen."),
            { enableHighAccuracy: true, timeout: 10000, maximumAge: 60000 }
        );
    }

    function limpiarRutas() {
        capaRuta.clearLayers();
        resultados.replaceChildren();
        pasos.replaceChildren();
    }

    async function calcularRutas() {
        if (!origen || !agenciaSeleccionada) return;
        limpiarRutas();
        texto(estado, "Consultando alternativas de ruta…");
        btnRutas.disabled = true;
        const destinoLon = Number(agenciaSeleccionada.longitud);
        const destinoLat = Number(agenciaSeleccionada.latitud);
        const base = root.dataset.osrmUrl;
        const url = `${base}${origen.lon},${origen.lat};${destinoLon},${destinoLat}?alternatives=true&overview=full&geometries=geojson&steps=true`;
        try {
            const response = await fetch(url, { headers: { Accept: "application/json" } });
            if (!response.ok) throw new Error("Servicio de rutas no disponible.");
            const data = await response.json();
            if (data.code !== "Ok" || !Array.isArray(data.routes) || data.routes.length === 0) {
                throw new Error("No se encontraron rutas para este trayecto.");
            }
            rutas = data.routes;
            mostrarRutas();
            texto(estado, rutas.length === 1 ? "Se encontró 1 ruta." : `Se encontraron ${rutas.length} rutas.`);
        } catch (error) {
            texto(estado, error.message || "No fue posible calcular la ruta.");
        } finally {
            btnRutas.disabled = false;
        }
    }

    function mostrarRutas() {
        limpiarRutas();
        const masRapida = rutas.reduce((best, r, i) => r.duration < rutas[best].duration ? i : best, 0);
        const masCorta = rutas.reduce((best, r, i) => r.distance < rutas[best].distance ? i : best, 0);
        rutas.forEach((ruta, indice) => {
            const item = crear("button", `ruta-item${indice === rutaSeleccionada ? " seleccionada" : ""}`);
            item.type = "button";
            item.setAttribute("aria-pressed", String(indice === rutaSeleccionada));
            const encabezado = crear("strong", "", `Ruta ${indice + 1}${indice === masRapida && indice === masCorta ? " (la más rápida y la más corta)" : indice === masRapida ? " (la más rápida)" : indice === masCorta ? " (la más corta)" : ""}`);
            const datos = crear("span", "agencia-detalle", `${(ruta.distance / 1000).toFixed(1)} km · ${Math.round(ruta.duration / 60)} min`);
            item.append(encabezado, datos);
            item.addEventListener("click", () => { rutaSeleccionada = indice; pintarRuta(); });
            resultados.append(item);
        });
        pintarRuta();
    }

    function pintarRuta() {
        capaRuta.clearLayers();
        rutas.forEach((ruta, indice) => {
            const seleccionada = indice === rutaSeleccionada;
            const linea = L.geoJSON(ruta.geometry, {
                style: { color: seleccionada ? "#0b7a68" : "#6f8481", weight: seleccionada ? 6 : 3, opacity: seleccionada ? 0.95 : 0.55, dashArray: seleccionada ? null : "7 7" }
            }).addTo(capaRuta);
            if (seleccionada) mapa.fitBounds(linea.getBounds(), { padding: [28, 28] });
        });
        [...resultados.children].forEach((item, indice) => { item.classList.toggle("seleccionada", indice === rutaSeleccionada); item.setAttribute("aria-pressed", String(indice === rutaSeleccionada)); });
        mostrarPasos(rutas[rutaSeleccionada]);
    }

    function mostrarPasos(ruta) {
        pasos.replaceChildren();
        const instrucciones = ruta?.legs?.flatMap(leg => leg.steps || []) || [];
        instrucciones.forEach(step => {
            const nombre = step.name ? ` por ${step.name}` : "";
            const distancia = step.distance > 0 ? ` (${Math.round(step.distance)} m)` : "";
            const maniobra = step.maneuver || {};
            const accion = instruccionesManiobra(maniobra);
            const li = crear("li", "", `${accion}${nombre}${distancia}`);
            pasos.append(li);
        });
    }

    function instruccionesManiobra(maniobra) {
        const giro = { left: "a la izquierda", right: "a la derecha", slight_left: "ligeramente a la izquierda",
            slight_right: "ligeramente a la derecha", sharp_left: "pronunciadamente a la izquierda",
            sharp_right: "pronunciadamente a la derecha", uturn: "en U" };
        const tipo = maniobra.type;
        if (tipo === "depart") return "Inicia el recorrido";
        if (tipo === "arrive") return "Has llegado al destino";
        if (tipo === "turn" || tipo === "end of road" || tipo === "fork") return `Gira ${giro[maniobra.modifier] || ""}`.trim();
        if (tipo === "roundabout" || tipo === "rotary") return "En la rotonda, toma la salida indicada";
        if (tipo === "merge") return "Incorpórate a la vía";
        if (tipo === "on ramp") return "Toma la incorporación";
        if (tipo === "off ramp") return "Toma la salida";
        if (tipo === "new name" || tipo === "continue") return "Continúa";
        return "Continúa por la ruta";
    }

    document.getElementById("btn-ubicacion").addEventListener("click", obtenerUbicacion);
    document.getElementById("buscar-agencia").addEventListener("input", event => mostrarAgencias(event.target.value));
    btnRutas.addEventListener("click", calcularRutas);
    mapa.on("click", event => establecerOrigen(event.latlng, "Origen seleccionado en el mapa"));

    fetch(root.dataset.apiUrl, { headers: { Accept: "application/json" } })
        .then(response => { if (!response.ok) throw new Error("No se pudieron cargar las agencias."); return response.json(); })
        .then(data => {
            agencias = data;
            mostrarAgencias();
            // Encuadra el mapa en las agencias reales, estén donde estén.
            const puntos = capaAgencias.getLayers().map(marcador => marcador.getLatLng());
            if (puntos.length) mapa.fitBounds(L.latLngBounds(puntos), { padding: [32, 32], maxZoom: 13, animate: false });
        })
        .catch(() => texto(estado, "No se pudieron cargar las agencias. Inténtalo de nuevo más tarde."));

    obtenerUbicacion();
})();
