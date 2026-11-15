// =====================================================================
// EDITOR WYSIWYG DE EVENTIA
// Apoyo mínimo en JavaScript para el componente EditorTexto.razor.
// No usa librerías externas: se basa en contenteditable y document.execCommand,
// que es lo que soportan todos los navegadores del laboratorio.
// =====================================================================
window.eventiaEditor = {

    // Aplica un formato (negrita, cursiva, lista...) al texto seleccionado.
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

    // Devuelve el HTML actual del editor (lo que se guardará en la BD).
    obtenerHtml: function (idEditor) {
        const editor = document.getElementById(idEditor);
        return editor ? editor.innerHTML : "";
    },

    // Carga contenido existente (por ejemplo al editar una solicitud).
    establecerHtml: function (idEditor, html) {
        const editor = document.getElementById(idEditor);
        if (editor) editor.innerHTML = html || "";
    },

    // Cuenta los caracteres visibles, sin las etiquetas HTML.
    contarTexto: function (idEditor) {
        const editor = document.getElementById(idEditor);
        if (!editor) return 0;
        return (editor.innerText || "").trim().length;
    },

    // Pegar siempre como texto plano: evita que se cuele el formato
    // (y las etiquetas raras) de Word o de una página web.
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
