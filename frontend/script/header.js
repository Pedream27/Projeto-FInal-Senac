document.addEventListener("DOMContentLoaded", function () {
    const usuarioNome = localStorage.getItem("usuarioNome");

    const header = `
        <header class="app-header">
            <a href="home.html" class="logo-link">
                <img class="header-logo" src="./imagens/LOGOp.png" alt="Logo Pelotas Além do Doce">
                <span class="logo-texto">PELOTAS ALÉM DO DOCE</span>
            </a>

            <nav class="header-nav">
                <a href="home.html" class="nav-btn">Início</a>
                <a href="sobre.html" class="nav-btn">Sobre</a>
                <a href="eventos.html" class="nav-btn">Eventos</a>
                <a href="buscar.html" class="nav-btn">Buscar</a>

                ${!usuarioNome ? `
                    <a href="login.html" class="nav-btn btn-login" id="loginBtn">Login</a>
                ` : `
                    <span class="nav-btn usuario-btn" id="usuarioBtn" title="${usuarioNome}">
                        ${usuarioNome}
                    </span>
                    <button type="button" class="nav-btn btn-logout" onclick="logout()">Sair</button>
                `}
            </nav>
        </header>
    `;

    document.body.insertAdjacentHTML("afterbegin", header);
});

// Função global para logout
function logout() {
    localStorage.removeItem("usuarioNome");
    localStorage.removeItem("token");
    window.location.reload();
}