// Código QR de asistencia: el asistente lo muestra y el organizador lo escanea.
// Dibujar usa la librería "qrcode" (cargada desde CDN en App.razor). Escanear usa la API nativa
// BarcodeDetector (Chrome / Edge); si el navegador no la tiene, el organizador escribe el código a mano.
window.eventiaQr = {
    dibujar: async function (idCanvas, texto) {
        const canvas = document.getElementById(idCanvas);
        if (!canvas || !window.QRCode) return;
        await window.QRCode.toCanvas(canvas, texto, { width: 260, margin: 1 });
    },

    _stream: null,
    _activo: false,

    // Devuelve 'ok', 'no-soportado' o 'denegado'.
    iniciarCamara: async function (idVideo, referencia) {
        if (!('BarcodeDetector' in window)) return 'no-soportado';
        try {
            const video = document.getElementById(idVideo);
            this._stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
            video.srcObject = this._stream;
            await video.play();
            const detector = new BarcodeDetector({ formats: ['qr_code'] });
            this._activo = true;
            let ultimo = '', cuando = 0;
            const bucle = async () => {
                if (!this._activo) return;
                try {
                    const codigos = await detector.detect(video);
                    if (codigos.length) {
                        const valor = codigos[0].rawValue, ahora = Date.now();
                        // El mismo código no se reenvía durante 4 s (evita registrar dos veces al apuntar largo rato).
                        if (valor !== ultimo || ahora - cuando > 4000) {
                            ultimo = valor; cuando = ahora;
                            await referencia.invokeMethodAsync('AlDetectar', valor);
                        }
                    }
                } catch (e) { /* un cuadro fallido no detiene el escaneo */ }
                setTimeout(bucle, 400);
            };
            bucle();
            return 'ok';
        } catch (e) {
            return 'denegado';
        }
    },

    detenerCamara: function () {
        this._activo = false;
        if (this._stream) {
            this._stream.getTracks().forEach(t => t.stop());
            this._stream = null;
        }
    }
};
