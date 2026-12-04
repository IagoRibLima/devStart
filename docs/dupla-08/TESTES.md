# Roteiro de testes — Dupla 08 (Solicitações de suporte)

Todos os exemplos usam **exclusivamente dados fictícios**.

## Testes automatizados

    ./mvnw test -Dtest=SuporteTests

No Windows: `.\mvnw.cmd test -Dtest=SuporteTests` (ou `./mvnw test` para a suíte inteira).

A classe `SuporteTests` usa um banco H2 **em memória** próprio (`devstart_suporte_test`, não altera a pasta `data/`)
com as migrações Flyway. Antes de cada teste a tabela `solicitacao_suporte` é esvaziada; depois de cada teste são
apagadas as solicitações e **somente** as inscrições criadas pelo próprio teste (respeitando a chave estrangeira).

| Cenário | Teste |
|---|---|
| Abrir listagem vazia (view, atributos e formulário vazio) | `deveAbrirListagemVazia` |
| Listar solicitações e contar as abertas | `deveListarSolicitacoesEContarAbertas` |
| Abertas antes das resolvidas, mais recentes primeiro | `deveOrdenarAbertasAntesDasResolvidas` |
| Registrar solicitação válida, com trim (funcional) | `deveRegistrarSolicitacaoValidaComTrim` |
| E-mail ignora maiúsculas e espaços | `deveEncontrarParticipanteIgnorandoMaiusculasEEspacos` |
| Assunto com 100 e descrição com 1000 caracteres são aceitos | `deveAceitarAssuntoEDescricaoNosLimitesExatos` |
| E-mail vazio | `naoDevePermitirEmailVazio` |
| Assunto vazio | `naoDevePermitirAssuntoVazio` |
| Assunto com 101 caracteres | `naoDevePermitirAssuntoMaiorQueLimite` |
| Descrição vazia | `naoDevePermitirDescricaoVazia` |
| Descrição com 1001 caracteres | `naoDevePermitirDescricaoMaiorQueLimite` |
| E-mail não cadastrado | `naoDeveRegistrarParaEmailNaoCadastrado` |
| Parâmetro ausente no POST (vira erro de validação, não 400) | `deveTratarParametroAusenteComoCampoVazio` |
| Marcar como resolvida (funcional) | `deveMarcarSolicitacaoComoResolvida` |
| Resolver solicitação inexistente | `deveTratarResolucaoDeSolicitacaoInexistente` |
| Resolver solicitação já resolvida | `naoDeveResolverNovamenteSolicitacaoJaResolvida` |

Nos cenários de validação os testes conferem: HTTP 200, view `modulos/suporte/lista`, atributo `erro` com a mensagem
exata, os valores digitados devolvidos ao formulário (`email`, `assunto`, `descricao`) e **nenhuma** linha gravada.

## 1. Teste funcional — registrar solicitação e marcar como resolvida

### Pré-condição
1. Subir a aplicação: `./mvnw spring-boot:run`.
2. Em `http://localhost:8080/`, cadastrar um participante fictício:
   - Nome: `Marina Duarte`
   - E-mail: `marina.duarte@exemplo.com`

### Passos
1. Abrir `http://localhost:8080/modulos/suporte`.
2. Preencher:
   - E-mail: `marina.duarte@exemplo.com`
   - Assunto: `Link da masterclass não abre`
   - Descrição: `Ao clicar no link recebido por e-mail aparece uma página em branco.`
3. Clicar em **Enviar solicitação**.
4. Na lista, conferir a nova solicitação e clicar em **Marcar como resolvida**.

### Resultado esperado
- Após o envio, redireciona para `/modulos/suporte` com a mensagem "Solicitação de suporte registrada com sucesso.".
- A solicitação aparece com o status **Aberta**, o nome e o e-mail do participante e a data de abertura
  (`dd/MM/yyyy HH:mm`); o contador de abertas aumenta em 1.
- Após clicar em resolver, aparece "Solicitação marcada como resolvida.", o status muda para **Resolvida**, a data de
  resolução é exibida, o botão desaparece da linha e a solicitação vai para o fim da lista.
- No H2 Console, `SELECT * FROM solicitacao_suporte;` mostra `resolvida = TRUE` e `data_resolucao` preenchida.

## 2. Testes de validação e exceção

Em todos os cenários do formulário a página volta com o aviso, os campos continuam preenchidos com o que foi digitado
e **nenhuma linha** é criada na tabela `solicitacao_suporte`.

### Cenário A — e-mail vazio (manual)
Em `/modulos/suporte`, deixar o e-mail em branco (ou só com espaços), preencher assunto e descrição e enviar.

**Esperado:** "Informe o e-mail do participante."

### Cenário B — assunto vazio (manual)
Informar `marina.duarte@exemplo.com`, deixar o assunto em branco e preencher a descrição.

**Esperado:** "Informe o assunto da solicitação."

### Cenário C — assunto com mais de 100 caracteres (automatizado)
O campo tem `maxlength="100"` no navegador; o limite do servidor é coberto por `naoDevePermitirAssuntoMaiorQueLimite`.

**Esperado:** "O assunto deve ter no máximo 100 caracteres." (exatamente 100 caracteres é aceito).

### Cenário D — descrição vazia (manual)
Informar e-mail e assunto válidos e deixar a descrição em branco.

**Esperado:** "Informe a descrição da solicitação."

### Cenário E — descrição com mais de 1000 caracteres (automatizado)
O campo tem `maxlength="1000"`; o limite do servidor é coberto por `naoDevePermitirDescricaoMaiorQueLimite`.

**Esperado:** "A descrição deve ter no máximo 1000 caracteres." (exatamente 1000 caracteres é aceito).

### Cenário F — e-mail não cadastrado (manual)
Informar `ninguem@exemplo.com`, com assunto e descrição válidos.

**Esperado:** "Participante não encontrado. Confira o e-mail informado."

### Cenário G — resolver uma solicitação já resolvida (automatizado)
Coberto por `naoDeveResolverNovamenteSolicitacaoJaResolvida`. Para reproduzir à mão: abrir `/modulos/suporte` em duas
abas, resolver a solicitação na primeira e clicar no botão da segunda.

**Esperado:** a listagem exibe "Esta solicitação já foi resolvida." e a data de resolução não muda.

### Cenário H — resolver uma solicitação inexistente (automatizado)
Coberto por `deveTratarResolucaoDeSolicitacaoInexistente` (`POST /modulos/suporte/99999/resolver`).

**Esperado:** redireciona para a listagem com "Solicitação não encontrada.", sem a tela de erro padrão do Spring.
