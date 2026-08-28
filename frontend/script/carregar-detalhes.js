document.addEventListener("DOMContentLoaded", async () => {
    const params = new URLSearchParams(window.location.search);
    const id = params.get("id");
    const tipo = params.get("tipo");

    const tituloPagina = document.getElementById("tituloPagina");
    const subtituloPagina = document.getElementById("subtituloPagina");
    const tituloDescricao = document.getElementById("tituloDescricao");
    const textoDescricao = document.getElementById("textoDescricao");
    const fotoPerfilContainer = document.getElementById("fotoPerfilContainer");
    const galeriaGrid = document.getElementById("galeriaGrid");
    
    // Elementos extras de evento
    const detalhesExtras = document.getElementById("detalhesExtras");
    const eventoData = document.getElementById("eventoData");
    const eventoHorario = document.getElementById("eventoHorario");
    const eventoLocal = document.getElementById("eventoLocal");
    const btnCriar = document.getElementById("btnCriar");

    if (!id || !tipo) {
        tituloPagina.textContent = "Erro";
        textoDescricao.textContent = "Informações inválidas na URL.";
        return;
    }

    // Ajusta o link do botão criar dependendo de onde o usuário está
    if(btnCriar) {
        btnCriar.href = tipo === "evento" ? "criar-evento.html" : "criar-entidade.html";
    }

    const baseUrl = "http://localhost:8080";
    const endpoint = tipo === "evento" ? `${baseUrl}/api/eventos/${id}` : `${baseUrl}/api/entidades/${id}`; 

    // FUNÇÃO PARA CORRIGIR URL DA IMAGEM
    const formatarUrlImagem = (caminho) => {
        if (!caminho) return '/imagens/placeholder.png'; // Imagem padrão
        if (caminho.startsWith('http')) return caminho;
        const cleanPath = caminho.startsWith('/') ? caminho : '/' + caminho;
        return `${baseUrl}${cleanPath}`;
    };

    try {
        const response = await fetch(endpoint);
        if (!response.ok) throw new Error("Não foi possível carregar os dados do servidor.");
        const data = await response.json();

        // 1. PREENCHE OS TEXTOS
        if (tipo === "evento") {
            tituloPagina.textContent = data.titulo || "Evento sem título";
            subtituloPagina.textContent = "Detalhes do Evento";
            tituloDescricao.textContent = "Descrição do Evento";
            textoDescricao.textContent = data.descricao || "Nenhuma descrição disponível.";
            
            if(detalhesExtras) {
                detalhesExtras.style.display = "block";
                eventoData.textContent = data.data || "Data a definir"; 
                eventoHorario.textContent = data.horario || "Horário a definir"; 
                eventoLocal.textContent = data.local || "Local a definir"; 
            }
        } else {
            tituloPagina.textContent = data.nome || data.razaoSocial || "Entidade sem nome";
            subtituloPagina.textContent = data.tipoEntidade || "Perfil Cultural"; 
            tituloDescricao.textContent = "Sobre";
            textoDescricao.textContent = data.descricao || data.historia || "Nenhuma descrição disponível.";
        }

        // 2. VERIFICAÇÃO SEGURA DAS FOTOS (Evita que o JS trave)
        // Confirma se "data.fotos" existe, se é realmente um Array e se tem itens.
        const temFotos = data.fotos && Array.isArray(data.fotos) && data.fotos.length > 0;

        // 3. FOTO PRINCIPAL
        const fotoPrincipal = temFotos ? formatarUrlImagem(data.fotos[0]) : '/imagens/placeholder.png';
        
        fotoPerfilContainer.innerHTML = `
            <img src="${fotoPrincipal}" alt="Foto Principal" 
                 style="width: 100%; height: 100%; object-fit: cover; border-radius: 50%;"
                 onerror="this.src='/imagens/placeholder.png'; this.style.backgroundColor='#d1c4b2';">
        `;

        // 4. GALERIA
        galeriaGrid.innerHTML = ""; 
        if (temFotos) {
            data.fotos.forEach(caminhoFoto => {
                if(!caminhoFoto) return; // Se a foto for nula dentro do array, pula ela
                
                const imgContainer = document.createElement("div");
                imgContainer.classList.add("foto-item");
                
                const imgUrl = formatarUrlImagem(caminhoFoto);
                imgContainer.innerHTML = `
                    <img src="${imgUrl}" alt="Galeria" 
                         style="width: 100%; height: 100%; object-fit: cover; border-radius: 6px;"
                         onerror="this.style.display='none'"> 
                `;
                galeriaGrid.appendChild(imgContainer);
            });
        } else {
            galeriaGrid.innerHTML = `
                <div style="grid-column: span 2; text-align: center; color: #666; padding: 20px; background: #f9f9f9; border-radius: 8px;">
                    Nenhuma foto cadastrada para este ${tipo}.
                </div>
            `;
        }

    } catch (error) {
        console.error("Erro ao carregar detalhes:", error);
        tituloPagina.textContent = "Ops!";
        textoDescricao.textContent = "Ocorreu um erro ao carregar as informações. Verifique se o backend está rodando.";
    }
});