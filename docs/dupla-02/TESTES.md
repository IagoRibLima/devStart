# Roteiro de Testes — Dupla 02 (Edição Cadastral com Auditoria)

Todos os exemplos abaixo utilizam **exclusivamente dados fictícios**.

## Execução dos testes automatizados

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

A classe `EdicaoCadastroAuditoriaTests` executa contra um banco H2 em memória com as migrações Flyway (`V1`, `V2`, `V4`) e validação de schema do Hibernate (`ddl-auto=validate`), cobrindo todos os cenários abaixo.

---

## 1. Teste Funcional — Editar telefone de inscrição existente e conferir cadastro atualizado e auditoria

### Pré-condição
1. Subir a aplicação (`./mvnw spring-boot:run` ou `.\mvnw.cmd spring-boot:run`).
2. Acessar `http://localhost:8080/` e cadastrar um participante fictício:
   - **Nome:** `Lucas Almeida`
   - **E-mail:** `lucas.almeida@exemplo.com`
   - **Telefone:** `(12) 99111-2222`
   - **Nível:** `Nunca escrevi uma linha de código`
3. Acessar `http://localhost:8080/inscricoes` e verificar o **ID** gerado (ex.: `1`).

### Passos
1. Acessar diretamente `http://localhost:8080/modulos/cadastros/1/editar` (`GET`).
2. Conferir que o formulário exibe os dados cadastrados e que a seção **Histórico de auditoria** mostra `0 alterações`.
3. Alterar o campo **Telefone** para `(12) 98888-7777` e clicar em **Salvar alterações** (`POST /modulos/cadastros/1/editar`).

### Resultado esperado
- Redirecionamento para `/modulos/cadastros/1/editar` com alerta verde: *"Cadastro atualizado com sucesso e alteração registrada na auditoria."*
- No formulário e no card **Registro atual no banco**, o telefone aparece atualizado como `(12) 98888-7777` (nome, e-mail, nível e certificado permanecem preservados).
- Na tabela **Histórico de auditoria**, aparece 1 registro com:
  - **Data / Hora** da alteração;
  - **Versão Anterior:** Telefone `(12) 99111-2222`;
  - **Versão Atualizada:** Telefone `(12) 98888-7777`;
  - **Resumo da Alteração:** `Telefone: '(12) 99111-2222' -> '(12) 98888-7777'`.
- Em `http://localhost:8080/inscricoes` e no H2 Console (`SELECT * FROM inscricao;` e `SELECT * FROM auditoria_inscricao;`), tanto o cadastro atualizado quanto o registro de auditoria estão persistidos.

---

## 2. Testes de Validação e Exceção

### Cenário A — E-mail inválido não altera o registro
1. Acessar `http://localhost:8080/modulos/cadastros/1/editar`.
2. Informar um e-mail inválido, como `email-invalido`, e clicar em **Salvar alterações**.

**Resultado esperado:**
- Resposta HTTP `400 Bad Request` renderizando a própria página de edição de forma amigável (sem tela de erro padrão do Spring).
- Alerta de erro no topo e mensagem abaixo do campo E-mail: *"Informe um e-mail válido"*.
- O card **Registro atual no banco** continua exibindo `lucas.almeida@exemplo.com`.
- Nenhuma linha nova é gravada na tabela `auditoria_inscricao`.

### Cenário B — ID inexistente (`GET` e `POST`)
1. Acessar `http://localhost:8080/modulos/cadastros/99999/editar`.

**Resultado esperado:**
- Resposta HTTP `404 Not Found` com página estilizada amigável exibindo:
  - Título: *"Participante não encontrado"*
  - Mensagem: *"Não encontramos nenhuma inscrição cadastrada com o ID 99999."*
  - Botões de retorno para `/inscricoes` e `/`.
- Em uma requisição `POST /modulos/cadastros/99999/editar`, também retorna HTTP `404 Not Found` com mensagem amigável e **nenhum registro é criado ou alterado** no banco.

### Cenário C — ID não numérico
1. Acessar `http://localhost:8080/modulos/cadastros/abc/editar`.

**Resultado esperado:**
- Resposta HTTP `400 Bad Request` com página amigável informando *"Identificador inválido"*, sem exceção não tratada.
