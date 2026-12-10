(() => {
    "use strict";

    const formulario = document.getElementById("form-operacion");
    if (!formulario) return;

    const tipo = formulario.elements.operacion;
    const campoDestino = document.getElementById("campo-destino");
    const destino = formulario.elements.cuentaDestino;
    const boton = formulario.querySelector("button[type=submit]");

    // La cuenta de destino solo existe en una transferencia.
    const ajustar = () => {
        const transferencia = tipo.value === "transferencia";
        campoDestino.hidden = !transferencia;
        destino.required = transferencia;
        destino.disabled = !transferencia;
    };
    tipo.addEventListener("change", ajustar);
    ajustar();

    // Un doble clic no debe registrar la operación dos veces.
    formulario.addEventListener("submit", () => { boton.disabled = true; });
    window.addEventListener("pageshow", () => { boton.disabled = false; });
})();
