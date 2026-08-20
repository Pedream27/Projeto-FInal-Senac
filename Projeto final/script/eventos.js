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
                : ''; // Defina uma imagem padrão se necessário

            card.innerHTML = `
                <img 
                    class="evento-imagem"
                    src="${fotoUrl}"
                    alt="${evento.titulo}"
                >
                <span>${evento.titulo}</span>
            `;

            card.addEventListener("click", () => {
                window.location.href = `evento.html?id=${evento.id}`;
            });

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