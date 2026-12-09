document.addEventListener("DOMContentLoaded", function () {
    const cepInput = document.getElementById("cep");
    if (!cepInput) return;

    cepInput.addEventListener("blur", function () {
        const cep = cepInput.value.replace(/\D/g, "");
        if (cep.length !== 8) return;

        fetch(`https://viacep.com.br/ws/${cep}/json/`)
            .then(resp => resp.json())
            .then(dados => {
                if (dados.erro) {
                    alert("CEP não encontrado no ViaCEP.");
                    return;
                }
                const logradouro = document.getElementById("logradouro");
                const bairro = document.getElementById("bairro");
                const cidade = document.getElementById("cidade");
                const uf = document.getElementById("uf");

                if (logradouro) logradouro.value = dados.logradouro || "";
                if (bairro) bairro.value = dados.bairro || "";
                if (cidade) cidade.value = dados.localidade || "";
                if (uf) uf.value = dados.uf || "";
            })
            .catch(() => console.warn("Falha ao consultar ViaCEP."));
    });
});
