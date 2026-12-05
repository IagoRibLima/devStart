# Dupla 06 — Pesquisa de satisfação

## 1. Justificativa da migração Flyway (`V8`)

Arquivo: `src/main/resources/db/migration/V8__criar_tabela_avaliacao.sql`

A tabela própria `avaliacao` foi criada ligada à tabela compartilhada `inscricao` por chave
estrangeira, **sem alterar `inscricao`** e sem tocar em nenhuma tabela de outra dupla.

| Recurso | Por que existe |
|---|---|
| `PK (id)` | Identifica cada avaliação. |
| `FK (inscricao_id → inscricao.id)` | Garante que só existe avaliação de uma inscrição real. |
| `UNIQUE (inscricao_id)` | Garante, no banco, no máximo uma avaliação por inscrição. |
| `CHECK (nota BETWEEN 1 AND 5)` | Garante a faixa da nota mesmo se o POST for forjado. |
| `comentario VARCHAR(500) NULL` | Comentário é opcional. |
| `data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP` | Registra quando a avaliação foi enviada. |

O `UNIQUE` também cria um índice para a consulta `existsByInscricaoId`, usada antes de gravar.

## 2. Arquivos criados

| Camada | Arquivo |
|---|---|
| Migração | `src/main/resources/db/migration/V8__criar_tabela_avaliacao.sql` |
| Model | `src/main/java/br/edu/fatec/devstart/model/Avaliacao.java` |
| Model (formulário) | `src/main/java/br/edu/fatec/devstart/model/AvaliacaoForm.java` |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/AvaliacaoRepository.java` |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/AvaliacaoController.java` |
| Template | `src/main/resources/templates/modulos/avaliacoes/avaliacoes.html` |
| CSS | `src/main/resources/static/css/avaliacoes.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/AvaliacaoTests.java` |
| Docs | `docs/dupla-06/ALTERACOES.md` e `docs/dupla-06/TESTES.md` |

## 3. Arquivos compartilhados

**Nenhum arquivo compartilhado foi alterado.** A página é acessada diretamente pela rota
`/modulos/avaliacoes`; não foi necessário mexer em `index.html`, `inscricoes.html`, `style.css`,
`HomeController.java`, `Inscricao.java` ou `InscricaoRepository.java`.

## 4. Como as camadas se conectam

1. **Migração V8** cria a tabela `avaliacao` no H2 quando o Flyway sobe.
2. **`Avaliacao`** mapeia exatamente essa tabela (`@Table(name = "avaliacao")`). Como o projeto usa
   `ddl-auto=validate`, qualquer diferença de nome/tipo entre entidade e SQL faria a aplicação não subir.
3. **`AvaliacaoRepository`** consulta a tabela: verifica duplicidade, calcula a média e lista as
   avaliações recentes com a inscrição já carregada.
4. **`AvaliacaoController`** recebe o formulário, valida de novo no servidor, grava e redireciona
   (Post/Redirect/Get). Lê as inscrições pelo `InscricaoRepository` apenas para o `<select>`.
5. **`avaliacoes.html`** exibe o formulário, a média (1 casa decimal), o total e as últimas avaliações.

## 5. Onde cada regra é garantida

| Regra | Tela (HTML) | Java | Banco |
|---|---|---|---|
| Nota de 1 a 5 | `select` só oferece 1–5 e `required` | `@NotNull @Min(1) @Max(5)` em `AvaliacaoForm` e `Avaliacao` | `CHECK (nota BETWEEN 1 AND 5)` |
| Comentário até 500 | `maxlength="500"` | `@Size(max = 500)` | `VARCHAR(500)` |
| Inscrição existente | `select` só lista inscrições reais | `findById(...).isEmpty()` → mensagem amigável | `FK` para `inscricao(id)` |
| Uma avaliação por inscrição | — | `existsByInscricaoId` + `catch DataIntegrityViolationException` | `UNIQUE (inscricao_id)` |
| Sem inscrições | aviso e campos/botão desabilitados | lista vazia não quebra a média (`COALESCE`) | — |

## 6. Integração rápida

- A funcionalidade depende apenas da tabela `inscricao` (V1/V2), já presente na `main`.
- Nenhuma rota, classe, tabela, template ou classe CSS de outra dupla foi alterada.
- Para acessar: `http://localhost:8080/modulos/avaliacoes`.
- **Atenção (Flyway):** a `main` atual já possui migrações maiores que a V8 (V9 a V14). Em um banco novo a V8 entra na ordem. Em um
  banco antigo que já aplicou migrações maiores, será necessário `spring.flyway.out-of-order=true`
  (decisão do responsável pelo repositório) ou recriar a pasta `data/`.
