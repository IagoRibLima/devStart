# Dupla 07 - Central de comunicados

Sarah e Murilo

## Migração V9

Arquivo: `src/main/resources/db/migration/V9__criar_tabela_comunicado.sql`

Criamos uma tabela nova, `comunicado`. Ela não tem ligação com a `inscricao`, porque o comunicado é um aviso geral da masterclass e não pertence a nenhum inscrito. Então não precisamos mexer em nenhuma tabela que já existia.

Colunas:

- `id`: chave primária, igual nas outras tabelas
- `titulo`: VARCHAR(150), obrigatório
- `mensagem`: VARCHAR(2000), obrigatório
- `ativo`: BOOLEAN, começa como true. Se estiver false, o comunicado não aparece na lista pública
- `data_criacao`: TIMESTAMP, usado pra ordenar a lista

## Arquivos criados

- `src/main/resources/db/migration/V9__criar_tabela_comunicado.sql`
- `src/main/java/br/edu/fatec/devstart/model/Comunicado.java`
- `src/main/java/br/edu/fatec/devstart/repository/ComunicadoRepository.java`
- `src/main/java/br/edu/fatec/devstart/controller/ComunicadoController.java`
- `src/main/resources/templates/modulos/comunicados/lista.html`
- `src/main/resources/templates/modulos/comunicados/novo.html`
- `src/main/resources/templates/modulos/comunicados/gerenciar.html`
- `src/main/resources/static/css/comunicados.css`
- `src/test/java/br/edu/fatec/devstart/ComunicadoTests.java`
- `docs/dupla-07/ALTERACOES.md` e `docs/dupla-07/TESTES.md`

Não alteramos nenhum arquivo compartilhado.

## Rotas

As da ficha:

- `GET /modulos/comunicados`: lista pública, só com os ativos, do mais novo pro mais antigo
- `GET /modulos/comunicados/novo`: formulário
- `POST /modulos/comunicados`: salva o comunicado (não deixa salvar com título vazio)

Criamos mais duas pra conseguir ativar e desativar:

- `GET /modulos/comunicados/gerenciar`: mostra todos, inclusive os desativados
- `POST /modulos/comunicados/{id}/alternar`: ativa ou desativa um comunicado

Como o desativado não pode aparecer na lista pública, precisava de outra tela pra conseguir ativar ele de novo.

## Decisões

- A validação fica na própria classe `Comunicado` (`@NotBlank` e `@Size`), do mesmo jeito que na `Inscricao`.
- O formulário tem `novalidate`, pra validação acontecer no servidor. Assim dá pra mostrar o erro de título vazio na apresentação.
- O checkbox "Publicar agora" é o campo `ativo`. Se desmarcar, o comunicado é salvo desativado.
- Pra mudar a ordem da lista (mais antigo primeiro) é só trocar `Desc` por `Asc` no `ComunicadoRepository`.
- Não tem envio de e-mail, a ficha não pede.

## Ordem das migrações

A V12 da Dupla 10 entrou na main antes da nossa V9. Em banco novo não tem problema, o Flyway roda a 9 e depois a 12. Mas se o banco já tiver rodado a V12, o Flyway não aceita a V9 e dá erro ("Detected resolved migration not applied to database: 9"). Pra resolver, é só apagar a pasta `data/` que o banco é criado de novo.