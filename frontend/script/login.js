document.addEventListener("DOMContentLoaded", () => {
    const formLogin = document.getElementById("formLogin");
    const emailInput = document.getElementById("email");
    const senhaInput = document.getElementById("senha");
    const mensagemErro = document.getElementById("mensagemErro");

    formLogin.addEventListener("submit", async (event) => {
        event.preventDefault();
        
        mensagemErro.style.display = "none";
        mensagemErro.textContent = "";

        const payload = {
            email: emailInput.value.trim(),
            senha: senhaInput.value
        };

        try {
            const response = await fetch("http://localhost:8080/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                throw new Error("Credenciais inválidas. Verifique seu e-mail e senha.");
            }

            const data = await response.json();

            // Salva as credenciais recebidas da API
            localStorage.setItem("token", data.token);
            localStorage.setItem("usuarioNome", data.nome || data.email);

            // Redireciona para a página principal
            window.location.href = "home.html";

        } catch (erro) {
            mensagemErro.textContent = erro.message || "Erro ao conectar com o servidor.";
            mensagemErro.style.display = "block";
        }
    });
});