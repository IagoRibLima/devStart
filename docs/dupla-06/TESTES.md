# Dupla 06 — Roteiro de testes

Antes: subir a aplicação e cadastrar em `http://localhost:8080/` pelo menos duas inscrições
**fictícias** (nome, e-mail e nível inventados). Não é necessário e-mail verdadeiro.

## Teste funcional (sucesso)

1. Abrir `http://localhost:8080/modulos/avaliacoes`.
2. Resultado esperado: média `0,0`, total `0` e o formulário habilitado.
3. Escolher uma inscrição no `<select>` (formato `ID – Nome`), nota `5` e escrever um comentário.
4. Clicar em **Enviar avaliação**.
5. Resultado esperado: volta para a mesma página com a mensagem "Avaliação de … registrada com
   sucesso", média `5,0`, total `1` e a avaliação na tabela "Últimas avaliações".
6. Repetir com outra inscrição e nota `4`: a média deve passar a `4,5` e o total para `2`.

## Teste de validação / exceção

1. **Nota fora da faixa:** forjar o POST com nota `0` ou `6` (por exemplo, alterando o valor no
   inspetor do navegador ou usando uma ferramenta HTTP).
   - Esperado: mensagem amigável de erro, nenhuma linha nova e HTTP sem erro 500.
2. **Avaliação repetida:** enviar novamente para a mesma inscrição.
   - Esperado: mensagem "Esta inscrição já enviou uma avaliação…", total inalterado.
3. **Inscrição inexistente:** forjar o POST com `inscricaoId=99999`.
   - Esperado: mensagem "Inscrição não encontrada…", nada gravado.
4. **Sem inscrições:** com o banco vazio (ou apagando as inscrições), abrir a página.
   - Esperado: aviso claro, campos e botão desabilitados, média `0,0` sem erro.
5. **Comentário acima de 500 caracteres:** o navegador bloqueia pelo `maxlength`; forçando o POST,
   o servidor rejeita com mensagem amigável.

## Testes automatizados

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

Classe: `src/test/java/br/edu/fatec/devstart/AvaliacaoTests.java`.

Ela usa H2 **em memória** (`jdbc:h2:mem:devstart_avaliacao_test`) e deixa o Flyway aplicar todas as
migrações, inclusive a V8. Casos cobertos: GET 200, média 0 sem avaliações, sucesso com média,
média de várias avaliações, notas 0/6, inscrição nula, avaliação repetida e inscrição inexistente.

## Conferência manual da migração (opcional)

No H2 Console (`http://localhost:8080/h2-console`), com a JDBC URL do banco usado:

```sql
SELECT * FROM avaliacao;
SELECT COUNT(*) AS total, COALESCE(AVG(nota), 0) AS media FROM avaliacao;
```
