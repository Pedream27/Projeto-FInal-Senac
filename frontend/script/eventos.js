document.addEventListener("DOMContentLoaded", async () => {
    const eventosGrid = document.getElementById("eventosGrid");

    try {
        const response = await fetch("http://localhost:8080/api/eventos");

        if (!response.ok) {
            throw new Error("Erro ao buscar eventos");
        }

        const eventos = await response.json();
        eventosGrid.innerHTML = "";

        eventos.forEach(evento => {
            const card = document.createElement("article");
            card.classList.add("evento");

            // Pega a primeira foto da lista ou define um fallback se estiver vazia
            const fotoUrl = (evento.fotos && evento.fotos.length > 0) 
                ? `http://localhost:8080${evento.fotos[0]}` 
                : '/imagens/placeholder.png'; // Substitua pelo caminho de uma imagem padrão sua

            card.innerHTML = `
                <img 
                    class="evento-imagem"
                    src="${fotoUrl}"
                    alt="${evento.titulo}"
                >
                <span>${evento.titulo}</span>
            `;

            // === AQUI ESTÁ A CORREÇÃO ===
            // Redireciona para o novo HTML (perfil-evento.html) passando o ID e o TIPO
            card.addEventListener("click", () => {
                window.location.href = `perfil-evento.html?id=${evento.id}&tipo=evento`;
            });
            // ============================

            eventosGrid.appendChild(card);
        });

    } catch (error) {
        console.error("Erro:", error);
        eventosGrid.innerHTML = `
            <p class="erro">
                Não foi possível carregar os eventos.
            </p>
        `;
    }
});