(() => {
    "use strict";

    const video = document.getElementById("video");
    if (!video) return;

    const visor = document.getElementById("visor");
    const boton = document.getElementById("btn-camara");
    const archivo = document.getElementById("archivo-qr");
    const estado = document.getElementById("estado-lector");
    const campo = document.getElementById("contenido-qr");
    const formulario = document.getElementById("form-pago");
    const verificar = document.getElementById("btn-verificar");
    const lienzo = document.createElement("canvas");
    const pincel = lienzo.getContext("2d", { willReadFrequently: true });
    const PREFIJO = "EUREKABANK|PAY|";
    let flujo = null;

    const avisar = mensaje => { estado.textContent = mensaje; };

    // Devuelve el texto del QR que haya en la imagen, o null.
    const decodificar = (fuente, ancho, alto) => {
        const escala = Math.min(1, 1000 / Math.max(ancho, alto));
        lienzo.width = Math.round(ancho * escala);
        lienzo.height = Math.round(alto * escala);
        pincel.fillStyle = "#fff";
        pincel.fillRect(0, 0, lienzo.width, lienzo.height);
        pincel.drawImage(fuente, 0, 0, lienzo.width, lienzo.height);
        const imagen = pincel.getImageData(0, 0, lienzo.width, lienzo.height);
        const codigo = window.jsQR(imagen.data, imagen.width, imagen.height);
        return codigo ? codigo.data : null;
    };

    const detener = () => {
        if (flujo) flujo.getTracks().forEach(pista => pista.stop());
        flujo = null;
        video.srcObject = null;
        video.hidden = true;
        visor.classList.remove("activo");
        boton.querySelector("span").textContent = "Usar cámara";
    };

    const aceptar = texto => {
        if (!texto.startsWith(PREFIJO)) {
            avisar("Ese código QR no es de un comercio de EurekaBank.");
            return false;
        }
        detener();
        campo.value = texto;
        avisar("Código leído. Verificando el comercio…");
        formulario.requestSubmit(verificar);
        return true;
    };

    const mirar = () => {
        if (!flujo) return;
        if (video.readyState >= 2 && video.videoWidth) {
            const texto = decodificar(video, video.videoWidth, video.videoHeight);
            if (texto && aceptar(texto)) return;
        }
        window.setTimeout(mirar, 200);
    };

    const motivo = error => {
        switch (error.name) {
            case "NotAllowedError":
                return "El navegador tiene bloqueada la cámara. Permítela en el icono junto a la dirección y revisa Windows > Privacidad > Cámara.";
            case "NotFoundError":
                return "No se encontró ninguna cámara en este equipo.";
            case "NotReadableError":
                return "Otra aplicación está usando la cámara. Ciérrala e inténtalo de nuevo.";
            default:
                return "No se pudo abrir la cámara (" + error.name + ").";
        }
    };

    boton.addEventListener("click", async () => {
        if (flujo) {
            detener();
            avisar("");
            return;
        }
        if (!window.isSecureContext || !navigator.mediaDevices?.getUserMedia) {
            avisar("El navegador solo permite la cámara en https o en http://localhost. Abre la página con localhost o sube una imagen del QR.");
            return;
        }
        if (!window.jsQR) {
            avisar("No se cargó el lector de QR. Revisa la conexión a internet.");
            return;
        }
        boton.disabled = true;
        try {
            flujo = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" }, audio: false });
            video.srcObject = flujo;
            video.hidden = false;
            await video.play();
            visor.classList.add("activo");
            boton.querySelector("span").textContent = "Apagar cámara";
            avisar("Pon el código QR delante de la cámara.");
            mirar();
        } catch (error) {
            detener();
            avisar(motivo(error));
        } finally {
            boton.disabled = false;
        }
    });

    archivo.addEventListener("change", async () => {
        const elegido = archivo.files[0];
        if (!elegido) return;
        try {
            if (!window.jsQR) throw new Error("sin lector");
            const imagen = await createImageBitmap(elegido);
            const texto = decodificar(imagen, imagen.width, imagen.height);
            if (texto) aceptar(texto);
            else avisar("No se encontró un código QR en esa imagen.");
        } catch (error) {
            avisar("No se pudo leer la imagen.");
        }
        archivo.value = "";
    });

    window.addEventListener("pagehide", detener);

    // Con el comercio ya verificado, lo siguiente es escribir la cuenta.
    if (!document.getElementById("pago-datos").hidden) {
        formulario.elements.cuentaOrigen.focus();
    }
})();
