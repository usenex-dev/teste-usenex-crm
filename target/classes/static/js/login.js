document.addEventListener("DOMContentLoaded", function () {
    const form = document.getElementById("formLogin");
    if (form) {
        form.addEventListener("submit", function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add("was-validated");
        });
    }

    const btnToggle = document.getElementById("toggleSenha");
    const inputSenha = document.getElementById("senha");
    if (btnToggle && inputSenha) {
        btnToggle.addEventListener("click", function () {
            const tipoAtual = inputSenha.getAttribute("type");
            inputSenha.setAttribute("type", tipoAtual === "password" ? "text" : "password");
            btnToggle.textContent = tipoAtual === "password" ? "Ocultar" : "Mostrar";
        });
    }
});
