document.addEventListener("DOMContentLoaded", () => {
    // --- 1. LÓGICA DE VERIFICAÇÃO DE LOGIN (Header) ---
    const loginBtn = document.getElementById("loginBtn");
    const cadastroBtn = document.getElementById("cadastroBtn");
    const usuarioBtn = document.getElementById("usuarioBtn");
    const usuarioNome = localStorage.getItem("usuarioNome");

    if (loginBtn && cadastroBtn && usuarioBtn) {
        if (usuarioNome) {
            loginBtn.style.display = "none";
            cadastroBtn.style.display = "none";
            usuarioBtn.style.display = "block";
            usuarioBtn.textContent = usuarioNome;
        } else {
            loginBtn.style.display = "block";
            cadastroBtn.style.display = "block";
            usuarioBtn.style.display = "none";
        }
    }

    // --- 2. LÓGICA DE SELEÇÃO DOS OBJETIVOS (Círculos) ---
    let objetivoSelecionado = null;
    const circles = document.querySelectorAll(".circle");

    circles.forEach(circle => {
        circle.addEventListener("click", () => {
            // Remove a seleção de todos e marca apenas o clicado
            circles.forEach(c => c.style.backgroundColor = ""); // ou remova/adicione uma classe CSS `.active`
            circles.forEach(c => c.style.color = "");
            
            circle.style.backgroundColor = "#0056b3"; // Exemplo de feedback visual rápido
            circle.style.color = "#fff";

            objetivoSelecionado = circle.getAttribute("data-obj");
        });
    });

    // --- 3. LÓGICA DE ENVIO DO FORMULÁRIO (API Spring Boot) ---
    const registroForm = document.getElementById("registroForm");

    if (registroForm) {
        registroForm.addEventListener("submit", async (e) => {
            e.preventDefault(); // Evita o recarregamento da página

            // Coleta os valores dos inputs
            const nome = document.getElementById("nome").value;
            const email = document.getElementById("email").value;
            const nomeSocial = document.getElementById("nomeSocial").value;
            const telefone = document.getElementById("telefone").value;
            const senha = document.getElementById("senha").value;
            const confirmaSenha = document.getElementById("confirmaSenha").value;

            // Validação simples de senha
            if (senha !== confirmaSenha) {
                alert("As senhas não coincidem!");
                return;
            }

            // Monta o objeto correspondente ao seu DTO (RegistroRequest)
            const dadosRegistro = {
                nome: nome,
                email: email,
                nomeSocial: nomeSocial,
                telefone: telefone,
                senha: senha,
                objetivo: objetivoSelecionado // Certifique-se de que sua API aceita este campo
            };

            try {
                // Requisição POST para o Spring Boot
                const response = await fetch("http://localhost:8080/api/auth/registrar", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(dadosRegistro)
                });

                if (response.ok) {
                    const resultado = await response.json(); // Retorna o AuthResponse (com token, etc.)
                    
                    // Salva dados no navegador para o header reconhecer
                    localStorage.setItem("usuarioNome", nome);
                    if (resultado.token) {
                        localStorage.setItem("token", resultado.token);
                    }

                    alert("Cadastro realizado com sucesso!");
                    window.location.href = "home.html"; // Redireciona para a home
                } else {
                    const erroTexto = await response.text();
                    alert("Erro ao cadastrar: " + (erroTexto || "Verifique os dados informados."));
                }
            } catch (error) {
                console.error("Erro de conexão com a API:", error);
                alert("Não foi possível conectar ao servidor. Verifique se a API está rodando.");
            }
        });
    }
});