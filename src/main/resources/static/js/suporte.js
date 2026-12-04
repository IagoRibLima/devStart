/* 1. CONTADORES DE CARACTERES (assunto e descrição) */
const ligarContador = (idCampo, idContador) => {
    const campo = document.getElementById(idCampo);
    const contador = document.getElementById(idContador);

    if (!campo || !contador) {
        return;
    }

    const limite = parseInt(campo.getAttribute('maxlength'), 10);

    const atualizarContador = () => {
        const usados = campo.value.length;
        contador.textContent = usados + ' / ' + limite + ' caracteres';
        contador.classList.toggle('suporte-contador-limite', usados >= limite);
    };

    campo.addEventListener('input', atualizarContador);
    atualizarContador();
};

ligarContador('assunto', 'contador-assunto');
ligarContador('descricao', 'contador-descricao');

/* 2. EVITA ENVIO DUPLICADO (duplo clique nos botões de envio) */
document.querySelectorAll('form[data-envio-unico]').forEach((formulario) => {
    formulario.addEventListener('submit', () => {
        const botao = formulario.querySelector('button[type="submit"]');
        if (!botao) {
            return;
        }
        botao.dataset.textoOriginal = botao.textContent;
        botao.disabled = true;
        botao.textContent = 'Enviando...';
    });
});

/* 3. BOTÃO "VOLTAR" DO NAVEGADOR: restaura os botões desabilitados */
window.addEventListener('pageshow', (evento) => {
    if (!evento.persisted) {
        return;
    }
    document.querySelectorAll('form[data-envio-unico] button[type="submit"]').forEach((botao) => {
        botao.disabled = false;
        if (botao.dataset.textoOriginal) {
            botao.textContent = botao.dataset.textoOriginal;
        }
    });
});
