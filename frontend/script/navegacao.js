document.addEventListener("DOMContentLoaded", function () {

    document.querySelectorAll(".nav-btn").forEach(button => {

        button.addEventListener("click", function () {

            const texto = this.innerText.trim();

            if (texto === "Início") {
                window.location.href = "/home.html";
            }

            if (texto === "Login") {
                window.location.href = "/login.html";
            }

            if (texto === "Cadastro") {
                window.location.href = "/cadastro.html";
            }

            if (texto === "Sobre") {
                window.location.href = "/sobre.html";
            }

            if (texto === "Eventos") {
                window.location.href = "/eventos.html";
            }

            if (texto === "Buscar") {
                window.location.href = "/buscar.html";
            }

        });

    });

});