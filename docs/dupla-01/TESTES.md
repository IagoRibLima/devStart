# Roteiro de testes — Dupla 01 (Localizador de Inscrições)

Todos os exemplos usam **exclusivamente dados fictícios**.

## Testes automatizados

    ./mvnw test

No Windows: `.\mvnw.cmd test`

Para rodar só os testes do módulo:

    ./mvnw "-Dtest=PesquisaControllerTest,HistoricoPesquisaTest" test

A classe `PesquisaControllerTest` usa um banco H2 **em memória** (`devstart_pesquisa_test`, não altera a pasta
`data/`) com as migrações Flyway. A classe `HistoricoPesquisaTest` testa a entidade sem subir o Spring.

| Cenário | Teste |
|---|---|
| Busca por nome (funcional) | `devePesquisarPorNome` |
| Busca por parte do e-mail | `devePesquisarPorParteDoEmail` |
| Ignora maiúsculas e minúsculas | `pesquisaIgnoraMaiusculasEMinusculas` |
| Remove espaços nas pontas do termo | `termoComEspacosEhTratadoAntesDaPesquisa` |
| Pesquisa sem resultado | `buscaSemResultadoApresentaMensagemClara` |
| Termo vazio | `termoVazioNaoCausaErro` |
| Termo só com espaços | `termoSomenteComEspacosNaoCausaErro` |
| Parâmetro `termo` ausente | `parametroAusenteNaoCausaErro` |
| Termo acima de 150 caracteres | `termoMaiorQueOLimiteNaoCausaErro` |
| Termo com exatamente 150 caracteres é aceito | `termoNoLimiteEhAceito` |
| Pesquisa grava histórico com a quantidade | `pesquisaGravaHistoricoComQuantidadeDeResultados` |
| Formulário sem histórico | `formularioSemHistoricoMostraMensagem` |
| Formulário lista pesquisas recentes | `formularioMostraPesquisasRecentes` |
| Formulário exibe mensagem de erro | `formularioMostraMensagemDeErroRecebida` |
| Construtores da entidade | `HistoricoPesquisaTest` (2 testes) |

**Resultado esperado:** `Failures: 0, Errors: 0` e `BUILD SUCCESS`.

## Preparação

1. Subir a aplicação: `./mvnw spring-boot:run`.
2. Em `http://localhost:8080/`, cadastrar dois participantes fictícios:
   - `Maria Oliveira` — `maria.oliveira@exemplo.com`
   - `Lucas Almeida` — `lucas.almeida@exemplo.com`
3. Acessar `http://localhost:8080/modulos/pesquisa`.

## 1. Testes funcionais

### Cenário A — busca por nome
1. Digitar `Maria` no campo **Nome ou e-mail** e clicar em **Pesquisar**.

**Esperado:** abre `/modulos/pesquisa/resultados?termo=Maria`, mostra "Termo pesquisado: Maria" e uma tabela com
Maria Oliveira (nome, e-mail e nível). Lucas Almeida não aparece.

### Cenário B — busca por parte do e-mail
1. Pesquisar `lucas.alm`.

**Esperado:** a tabela mostra Lucas Almeida. Pesquisar `exemplo.com` mostra os dois participantes.

### Cenário C — maiúsculas e minúsculas
1. Pesquisar `MARIA` e depois `maria`.

**Esperado:** as duas pesquisas encontram Maria Oliveira (a busca não diferencia maiúsculas de minúsculas).

### Cenário D — histórico de pesquisas
1. Clicar em **Nova pesquisa** (ou acessar `/modulos/pesquisa`).

**Esperado:** a seção **Pesquisas recentes** lista as pesquisas feitas, da mais recente para a mais antiga, no formato
`termo (N resultado(s))`, por exemplo `maria (1 resultado(s))`. São exibidas no máximo 10. Antes de qualquer pesquisa,
aparece "Nenhuma pesquisa realizada ainda.".

No H2 Console (`http://localhost:8080/h2-console`, JDBC `jdbc:h2:file:./data/devstartdb_migracoes`, usuário `sa`,
senha em branco), `SELECT * FROM historico_pesquisa ORDER BY data_hora DESC;` mostra uma linha por pesquisa válida,
com o termo, a quantidade de resultados e a data/hora.

## 2. Testes de validação e exceção

### Cenário E — pesquisa sem resultado
1. Pesquisar `Inexistente`.

**Esperado:** a página de resultados mostra "Nenhuma inscrição encontrada para **Inexistente**.", sem tabela e sem
erro. No histórico, a pesquisa aparece como `Inexistente (0 resultado(s))`.

### Cenário F — termo vazio
1. Clicar em **Pesquisar** com o campo vazio (ou só com espaços). Também é possível acessar
   `/modulos/pesquisa/resultados` sem o parâmetro `termo`.

**Esperado:** volta para `/modulos/pesquisa` com o aviso "Informe um nome ou e-mail para pesquisar.", sem erro 500.
Nada é gravado no histórico.

### Cenário G — termo acima de 150 caracteres
1. No formulário, tentar digitar ou colar mais de 150 caracteres: o campo tem `maxlength="150"` e não aceita além
   do limite.
2. Para testar a validação do back-end, acessar diretamente a URL com um termo de 151 caracteres, por exemplo
   `/modulos/pesquisa/resultados?termo=` seguido da letra `a` repetida 151 vezes (coberto também por
   `termoMaiorQueOLimiteNaoCausaErro`).

**Esperado:** volta para `/modulos/pesquisa` com o aviso "O termo de pesquisa deve ter no máximo 150 caracteres.", sem erro 500. Nada é
gravado no histórico. Um termo com exatamente 150 caracteres é aceito normalmente.

## 3. Roteiro resumido para apresentação

1. Pesquisar um nome e mostrar o resultado.
2. Pesquisar parte de um e-mail em maiúsculas e mostrar que também encontra.
3. Pesquisar um termo inexistente e mostrar a mensagem.
4. Enviar o campo vazio e mostrar o aviso.
5. Voltar à página inicial do módulo e mostrar o histórico com as quantidades de resultados.
