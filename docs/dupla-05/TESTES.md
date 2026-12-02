# Dupla 05 — Roteiro de testes

Antes: subir a aplicação (`./mvnw spring-boot:run`) e cadastrar em `http://localhost:8080/` duas inscrições fictícias: uma **marcando** a opção de certificado e outra **sem marcar**.

## Teste funcional
1. Abrir `http://localhost:8080/modulos/certificados`.
2. Na inscrição que aceita certificado, clicar em **Emitir**.
3. Resultado esperado: abre a página do certificado com o nome, a data e o código; o botão **Imprimir** abre a janela de impressão.
4. Voltar para a lista: a inscrição agora mostra o botão **Imprimir** no lugar de **Emitir**.

## Teste de validação / exceção
1. Na inscrição **sem** certificado marcado, clicar em **Emitir** → mensagem "Participação não confirmada…" e nenhum certificado criado.
2. Tentar emitir novamente para quem já tem certificado (por exemplo, repetindo o POST) → mensagem "já foi emitido", sem criar outro.
3. Inscrição inexistente: mensagem "Inscrição não encontrada".

## Testes automatizados
`./mvnw test` → classe `CertificadoTests`.
