window.eventiaEditor = {

    aplicar: function (idEditor, comando, valor) {
        const editor = document.getElementById(idEditor);
        if (!editor) return "";
        editor.focus();
        try {
            document.execCommand(comando, false, valor || null);
        } catch (e) {
            console.warn("No se pudo aplicar el formato", comando, e);
        }
        return editor.innerHTML;
    },

    obtenerHtml: function (idEditor) {
        const editor = document.getElementById(idEditor);
        return editor ? editor.innerHTML : "";
    },

    establecerHtml: function (idEditor, html) {
        const editor = document.getElementById(idEditor);
        if (editor) editor.innerHTML = html || "";
    },

    contarTexto: function (idEditor) {
        const editor = document.getElementById(idEditor);
        if (!editor) return 0;
        return (editor.innerText || "").trim().length;
    },

    limpiarPegado: function (idEditor) {
        const editor = document.getElementById(idEditor);
        if (!editor || editor.dataset.pegadoListo === "1") return;
        editor.dataset.pegadoListo = "1";
        editor.addEventListener("paste", function (e) {
            e.preventDefault();
            const texto = (e.clipboardData || window.clipboardData).getData("text/plain");
            document.execCommand("insertText", false, texto);
        });
    }
};
