window.addEventListener("DOMContentLoaded", () => {
    "use strict";

    document.querySelectorAll("[data-qr]").forEach(hoja => {
        const lienzo = hoja.querySelector("canvas");
        const boton = hoja.querySelector("button");
        if (typeof qrcode !== "function") {
            boton.disabled = true;
            hoja.querySelector(".ayuda").textContent = "No se cargó el generador de QR. Revisa la conexión a internet.";
            return;
        }
        const qr = qrcode(0, "M");
        qr.addData(hoja.dataset.qr);
        qr.make();
        const modulos = qr.getModuleCount();
        const margen = 4;
        const lado = 10;
        lienzo.width = lienzo.height = (modulos + margen * 2) * lado;
        const pincel = lienzo.getContext("2d");
        pincel.fillStyle = "#fff";
        pincel.fillRect(0, 0, lienzo.width, lienzo.height);
        pincel.fillStyle = "#000";
        for (let fila = 0; fila < modulos; fila++) {
            for (let col = 0; col < modulos; col++) {
                if (qr.isDark(fila, col)) pincel.fillRect((col + margen) * lado, (fila + margen) * lado, lado, lado);
            }
        }
        boton.addEventListener("click", () => {
            const enlace = document.createElement("a");
            enlace.href = lienzo.toDataURL("image/png");
            enlace.download = hoja.dataset.archivo;
            enlace.click();
        });
    });
});
