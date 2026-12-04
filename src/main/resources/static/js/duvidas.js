const textoDuvida = document.getElementById('texto');
const contadorTexto = document.getElementById('contador-texto');

if (textoDuvida && contadorTexto) {
    const limite = parseInt(textoDuvida.getAttribute('maxlength'), 10);

    const atualizarContador = () => {
        const usados = textoDuvida.value.length;
        contadorTexto.textContent = usados + ' / ' + limite + ' caracteres';
        contadorTexto.classList.toggle('contador-limite', usados >= limite);
    };

    textoDuvida.addEventListener('input', atualizarContador);
    atualizarContador();
}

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