# Dupla 08 — Solicitações de Suporte (V10)

## 1. Justificativa da migração Flyway (`V10`)

Arquivo: `src/main/resources/db/migration/V10__criar_tabela_solicitacao_suporte.sql`

Para registrar as solicitações de suporte dos participantes foi criada a tabela `solicitacao_suporte`, ligada à tabela
`inscricao` por chave estrangeira (`fk_solicitacao_suporte_inscricao`: `inscricao_id -> inscricao.id`). A tabela
`inscricao` **não foi alterada**.

Colunas:
- `id`: chave primária gerada automaticamente.
- `inscricao_id`: participante que abriu a solicitação (obrigatório, FK).
- `assunto`: assunto da solicitação (até 100 caracteres, obrigatório).
- `descricao`: descrição do problema (até 1000 caracteres, obrigatório).
- `resolvida`: indica se a solicitação já foi resolvida (obrigatório; começa como falso).
- `data_abertura`: data e hora do registro (obrigatório).
- `data_resolucao`: data e hora em que foi marcada como resolvida (vazio enquanto aberta).

Relacionamento: um participante pode abrir várias solicitações (N:1 de `solicitacao_suporte` para `inscricao`).

Impacto nas demais duplas: nenhum. Nenhuma coluna foi adicionada em tabela compartilhada, e as demais duplas não
precisam alterar seus módulos.

Observação sobre a ordem das migrações: a `V10` chega à `main` **depois** da `V14` (Dupla 12) já ter sido mergeada.
Bancos criados do zero aplicam todas as versões em ordem (V1 … V10 … V14) sem problema. Já um banco local antigo, que
já registrou a `V14` no histórico do Flyway, recusará a `V10` por ser uma versão menor. Nesse caso, pare a aplicação,
apague a pasta `data/` (que não é versionada) e rode de novo para recriar o banco.

## 2. Arquivos criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração | `db/migration/V10__criar_tabela_solicitacao_suporte.sql` | Cria a tabela `solicitacao_suporte` e a FK para `inscricao` |
| Model | `model/SolicitacaoSuporte.java` | Entidade JPA com `@ManyToOne` para `Inscricao` e o método `resolver()` |
| Repository | `repository/SolicitacaoSuporteRepository.java` | Persistência, listagem ordenada, contagem de abertas e busca do participante por e-mail |
| Controller | `controller/SuporteController.java` | Rotas do módulo, validações e tratamento de erros |
| Template | `templates/modulos/suporte/lista.html` | Formulário, contador de abertas e lista das solicitações com a ação de resolver |
| CSS | `static/css/suporte.css` | Estilos do módulo, reaproveitando `style.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/SuporteTests.java` | Testes automatizados (funcionais e de exceção) |
| Documentação | `docs/dupla-08/ALTERACOES.md` e `docs/dupla-08/TESTES.md` | Registro das decisões e roteiro de testes |

## 3. Rotas (contrato)

| Método | Rota | O que faz |
|---|---|---|
| GET | `/modulos/suporte` | Exibe o formulário, o total de solicitações abertas e a lista de solicitações |
| POST | `/modulos/suporte` | Registra uma nova solicitação |
| POST | `/modulos/suporte/{id}/resolver` | Marca a solicitação como resolvida |

## 4. Decisões de projeto

- **Página única.** Formulário e listagem ficam na mesma view (`modulos/suporte/lista`), como pede o contrato de rotas
  (não há rota `/novo`).
- **Participante identificado pelo e-mail cadastrado.** O formulário recebe o e-mail e localiza a inscrição
  correspondente (sem diferenciar maiúsculas/minúsculas e ignorando espaços nas pontas). Isso evita listar nome e
  e-mail de todos os inscritos na página. Se houver e-mails repetidos na tabela `inscricao`, usa-se a inscrição mais
  antiga (menor `id`).
- **Consulta no próprio repositório do módulo.** A busca por e-mail foi implementada em `SolicitacaoSuporteRepository`
  (consulta JPQL sobre `Inscricao`), para não alterar o `InscricaoRepository`, que é arquivo compartilhado.
- **Ordem da listagem.** Abertas primeiro e, dentro de cada grupo, as mais recentes primeiro
  (`findAllByOrderByResolvidaAscDataAberturaDesc`).
- **Data de resolução.** O método `resolver()` da entidade marca a solicitação como resolvida e grava a data/hora,
  mantendo a regra num único lugar.
- **Respostas por redirecionamento.** Após registrar ou resolver, o sistema redireciona para `/modulos/suporte` com
  mensagem (flash), evitando reenvio do formulário ao atualizar a página.

## 5. Regras de validação e tratamento de erros

As validações são feitas na ordem abaixo, sobre o texto sem espaços nas pontas; a primeira que falhar é exibida.
Em todos os erros de formulário a página é reexibida (HTTP 200) com os valores digitados e **nada é gravado**.

1. E-mail vazio: "Informe o e-mail do participante."
2. Assunto vazio: "Informe o assunto da solicitação."
3. Assunto acima de 100 caracteres: "O assunto deve ter no máximo 100 caracteres."
4. Descrição vazia: "Informe a descrição da solicitação."
5. Descrição acima de 1000 caracteres: "A descrição deve ter no máximo 1000 caracteres."
6. E-mail sem inscrição: "Participante não encontrado. Confira o e-mail informado."

Sucesso: grava assunto e descrição sem espaços nas pontas e exibe "Solicitação de suporte registrada com sucesso.".

Ação de resolver:
- Solicitação inexistente: redireciona com "Solicitação não encontrada.".
- Solicitação já resolvida: redireciona com "Esta solicitação já foi resolvida." e não altera o registro.
- Caso contrário: redireciona com "Solicitação marcada como resolvida.".

## 6. Limitações conhecidas

- O escopo da atividade não inclui autenticação. Por isso o sistema **não consegue garantir** que quem abre a
  solicitação é de fato o participante cujo e-mail foi informado, nem restringir quem pode marcá-la como resolvida.
  Em um sistema real, o participante seria obtido da sessão autenticada e a resolução ficaria restrita à equipe de
  suporte.

## 7. Arquivos compartilhados

**Nenhum arquivo compartilhado foi alterado** (`Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`,
`index.html`, `inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml` e migrações já
existentes). O módulo apenas **lê** a tabela `inscricao` para localizar o participante.

## 8. Instruções de integração

1. Parar a aplicação.
2. Conferir que a migração se chama `V10__criar_tabela_solicitacao_suporte.sql` (V maiúsculo).
3. Se o banco local já tiver migrações posteriores aplicadas (por exemplo, `V14`), apagar a pasta `data/`.
4. Rodar `./mvnw test` e depois `./mvnw spring-boot:run`.
5. Acessar `http://localhost:8080/modulos/suporte` e executar o roteiro do `TESTES.md`.
