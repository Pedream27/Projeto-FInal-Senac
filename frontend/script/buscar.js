document.addEventListener("DOMContentLoaded", () => {
    let tipoAtual = "terreiro"; // Padrão inicial

    const botoesFiltro = document.querySelectorAll(".btn-filtro");
    const campoBusca = document.getElementById("campoBusca");
    const formBusca = document.getElementById("formBusca");
    const containerResultados = document.getElementById("resultadosContainer");

    const configTipos = {
        terreiro: {
            endpoint: "http://localhost:8080/api/entidades?tipo=ILE_TERREIRO",
            placeholder: "Pesquisar terreiros em Pelotas...",
            rotaDetalhe: "perfil-evento.html?tipo=entidade&id="
        },
        artista: {
            endpoint: "http://localhost:8080/api/entidades?tipo=ARTISTA",
            placeholder: "Pesquisar artistas culturais...",
            rotaDetalhe: "perfil-evento.html?tipo=entidade&id="
        },
        evento: {
            endpoint: "http://localhost:8080/api/eventos",
            placeholder: "Pesquisar xirês, batuques e eventos...",
            rotaDetalhe: "perfil-evento.html?tipo=evento&id="
        }
    };

    // Alternar abas de filtro
    botoesFiltro.forEach(botao => {
        botao.addEventListener("click", () => {
            botoesFiltro.forEach(b => b.classList.remove("ativo"));
            botao.classList.add("ativo");

            tipoAtual = botao.getAttribute("data-tipo");
            campoBusca.placeholder = configTipos[tipoAtual].placeholder;
            campoBusca.value = "";
            containerResultados.innerHTML = "";
        });
    });

    // Submeter busca
    formBusca.addEventListener("submit", async (e) => {
        e.preventDefault();
        const termo = campoBusca.value.trim().toLowerCase();

        containerResultados.innerHTML = "<p>Buscando informações...</p>";

        try {
            const config = configTipos[tipoAtual];
            const response = await fetch(config.endpoint);

            if (!response.ok) {
                throw new Error("Erro na requisição da API");
            }

            const dados = await response.json();

            // Filtro pelo termo digitado (por nome/título ou descrição)
            const filtrados = dados.filter(item => {
                const nome = (item.nome || item.titulo || "").toLowerCase();
                const descricao = (item.descricao || "").toLowerCase();
                return nome.includes(termo) || descricao.includes(termo);
            });

            renderizarResultados(filtrados, config);

        } catch (erro) {
            console.error(erro);
            containerResultados.innerHTML = "<p style='color: #7a0c0c;'>Erro ao carregar dados da busca.</p>";
        }
    });

    function renderizarResultados(itens, config) {
        containerResultados.innerHTML = "";

        if (itens.length === 0) {
            containerResultados.innerHTML = "<p>Nenhum resultado encontrado.</p>";
            return;
        }

        itens.forEach(item => {
            const card = document.createElement("div");
            card.classList.add("card-resultado");

            const titulo = item.nome || item.titulo;
            const subtexto = item.endereco || item.local || item.descricao || "";
            
            // Foto padrão ou foto da galeria
            let foto = "./imagens/LOGOp.png";
            if (item.galeriaFotos && item.galeriaFotos.length > 0) {
                foto = `http://localhost:8080${item.galeriaFotos[0]}`;
            } else if (item.fotos && item.fotos.length > 0) {
                foto = `http://localhost:8080${item.fotos[0]}`;
            }

            card.innerHTML = `
                <img src="${foto}" alt="${titulo}" onerror="this.src='./imagens/LOGOp.png'">
                <h3>${titulo}</h3>
                <p>${subtexto.length > 60 ? subtexto.substring(0, 57) + '...' : subtexto}</p>
            `;

            // Adiciona o evento de clique que vai para a página correta
            card.addEventListener("click", () => {
                // Junta a rotaDetalhe (ex: "perfil-evento.html?tipo=evento&id=") com o ID do item
                window.location.href = `${config.rotaDetalhe}${item.id}`;
            });

            containerResultados.appendChild(card);
        });
    }
});