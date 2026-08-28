document.addEventListener("DOMContentLoaded", () => {

    const loginBtn = document.getElementById("loginBtn");
    const cadastroBtn = document.getElementById("cadastroBtn");
    const usuarioBtn = document.getElementById("usuarioBtn");

    // Verifica se existe usuário logado
    const usuarioNome = localStorage.getItem("usuarioNome");

    // Verifica se os elementos existem na página
    if (!loginBtn || !cadastroBtn || !usuarioBtn) {
        return;
    }

    if (usuarioNome) {

        // Usuário está logado
        loginBtn.style.display = "none";
        cadastroBtn.style.display = "none";

        usuarioBtn.style.display = "block";
        usuarioBtn.textContent = usuarioNome;

    } else {

        // Usuário não está logado
        loginBtn.style.display = "block";
        cadastroBtn.style.display = "block";

        usuarioBtn.style.display = "none";
    }

});