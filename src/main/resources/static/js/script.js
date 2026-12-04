/* ==========================================================================
   1. SELEÇÃO DE ELEMENTOS DO DOM (Document Object Model)
   ========================================================================== */
// Capturamos o formulário e o botão de envio através dos IDs definidos no HTML
const form = document.getElementById('lead-form');
const btnSubmit = document.getElementById('btn-submit');

/* ==========================================================================
   2. ESCUTA DE EVENTOS (Event Listener)
   ========================================================================== */
// Adicionamos um ouvinte para interceptar o momento em que o usuário tenta enviar o formulário
form.addEventListener('submit', function (event) {
    
    // ATENÇÃO ALUNOS: Por padrão, o formulário recarrega a página ao ser enviado.
    // O comando abaixo impede esse comportamento padrão para que o JS possa validar os dados primeiro.
    event.preventDefault();

    /* ==========================================================================
       3. CAPTURA DOS VALORES DOS CAMPOS
       ========================================================================== */
    const nomeInput = document.getElementById('nome');
    const emailInput = document.getElementById('email');
    const nivelSelect = document.getElementById('nivel');
    const certificadoCheckbox = document.getElementById('aceita-certificado');

    // Pegamos os valores digitados e removemos espaços extras nas pontas com .trim()
    const nomeValue = nomeInput.value.trim();
    const emailValue = emailInput.value.trim();
    const nivelValue = nivelSelect.value;
    const querCertificado = certificadoCheckbox.checked;

    /* ==========================================================================
       4. VALIDAÇÕES CUSTOMIZADAS DO JAVASCRIPT
       ========================================================================== */
    
    // Validação 1: Verificar se o nome completo tem pelo menos duas palavras (Nome e Sobrenome)
    if (nomeValue.split(' ').length < 2) {
        alert('Por favor, insira seu nome completo (Nome e Sobrenome).');
        nomeInput.focus(); // Coloca o cursor do teclado direto no campo com erro
        return; // Interrompe a execução da função para o formulário não ser enviado
    }

    // Validação 2: Validação básica extra de segurança para o e-mail
    if (!emailValue.includes('@') || !emailValue.includes('.')) {
        alert('Por favor, insira um e-mail válido.');
        emailInput.focus();
        return;
    }

    /* ==========================================================================
       5. SIMULAÇÃO DE SUCESSO (Preparação para o Back-End com Spring Boot)
       ========================================================================== */
    // Mudamos o texto do botão para dar um feedback visual de "carregando"
    btnSubmit.innerText = "Enviando inscrição...";
    btnSubmit.disabled = true; // Desabilita o botão para evitar múltiplos cliques

    // Simulamos um atraso de rede de 1.5 segundos (como se estivesse salvando no banco de dados)
    setTimeout(() => {
        
        // Criamos uma mensagem personalizada baseada nas escolhas do usuário
        let mensagemSucesso = `🎉 Inscrição realizada com sucesso, ${nomeValue}!\n\n`;
        mensagemSucesso += `Enviamos o link de acesso da Masterclass para: ${emailValue}\n`;
        
        if (querCertificado) {
            mensagemSucesso += `🎁 Seu certificado de participação já está garantido após o evento!`;
        }

        // Exibe o alerta final de sucesso
        alert(mensagemSucesso);

        // Limpa todos os campos do formulário após o sucesso
        form.reset();

        // Restaura o botão ao estado original
        btnSubmit.innerText = "Quero Garantir Minha Vaga 🚀";
        btnSubmit.disabled = false;

    }, 1500);

});