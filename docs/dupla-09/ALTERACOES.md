# Dupla 09 · V11 · Lista de interesses

Permite escolher **uma trilha de interesse por inscrição** (Frontend, Backend, Dados ou Outras) e mostra o
total de inscrições em cada trilha.

Rotas (contrato): `GET /modulos/interesses` · `POST /modulos/interesses`

## 1. Migração `V11__criar_tabela_interesse.sql`

Cria a tabela `interesse`:

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | `BIGINT` identity | chave primária |
| `inscricao_id` | `BIGINT NOT NULL` | FK para `inscricao(id)` com `ON DELETE CASCADE`; `UNIQUE` |
| `trilha` | `VARCHAR(20) NOT NULL` | `CHECK` em `FRONTEND`, `BACKEND`, `DADOS`, `OUTRAS` |
| `data_registro` | `TIMESTAMP NOT NULL` | padrão `CURRENT_TIMESTAMP`; atualizada quando a trilha muda |

### Por que uma tabela nova, e não uma coluna em `inscricao`

- **Não altera a tabela compartilhada.** `inscricao` é usada pelas duplas 02, 04, 05, 06, 08, 10 e 11. Uma
  tabela à parte não muda `Inscricao.java` nem as consultas de ninguém. É o mesmo padrão das duplas 02, 04 e 05.
- **`UNIQUE (inscricao_id)`** garante no banco a regra "uma trilha por inscrição" (relação 1:1).
- **`CHECK` na trilha**: mesmo que alguém grave direto pelo H2 Console, só entram as quatro opções.
  A lista é a mesma do enum `TrilhaInteresse`.
- **`ON DELETE CASCADE`**: o interesse só faz sentido junto com a inscrição. Se uma inscrição for removida,
  o interesse dela vai junto, sem ficar órfão e sem a FK bloquear a exclusão.

A migração só cria objetos novos e depende apenas de `V1` (tabela `inscricao`), então não interfere nas
migrações das outras duplas. Foi testada junto com as que já estão na `main` (V4, V5, V6, V7, V9, V12, V13
e V14), com o banco criado do zero.

## 2. Arquivos criados

| Camada | Arquivo |
|---|---|
| Migração | `src/main/resources/db/migration/V11__criar_tabela_interesse.sql` |
| Model (entidade) | `src/main/java/br/edu/fatec/devstart/model/Interesse.java` |
| Model (enum) | `src/main/java/br/edu/fatec/devstart/model/TrilhaInteresse.java` |
| Model (formulário) | `src/main/java/br/edu/fatec/devstart/model/InteresseForm.java` |
| Model (linha do quadro de totais) | `src/main/java/br/edu/fatec/devstart/model/TotalTrilha.java` |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/InteresseRepository.java` |
| Service | `src/main/java/br/edu/fatec/devstart/service/InteresseService.java` |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/InteresseController.java` |
| Template | `src/main/resources/templates/modulos/interesses/lista.html` |
| CSS | `src/main/resources/static/css/interesses.css` (classes com prefixo `interesses-`) |
| Testes | `src/test/java/br/edu/fatec/devstart/ListaInteressesTests.java` |
| Docs | `docs/dupla-09/ALTERACOES.md`, `docs/dupla-09/TESTES.md` |

## 3. Arquivos compartilhados

**Nenhum foi alterado.** `Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`, `index.html`,
`inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml` e as migrações existentes
ficam como estão. A integração é só copiar os arquivos acima.

## 4. Regras implementadas

- Trilha desconhecida (ex.: `MOBILE`) → rejeitada com **400** e mensagem no campo; nada é gravado.
- Inscrição inexistente → rejeitada com **404** e mensagem; nada é gravado.
- Campos vazios ou ID não numérico → **400** com mensagens nos campos.
- Trilha com mais de 20 caracteres → **400** sem repetir o texto enviado na resposta (`@Size` no formulário).
- Dois envios simultâneos para a mesma inscrição → o `UNIQUE` barra o segundo e a página responde **409**
  com mensagem, em vez de erro 500.
- Registrar de novo para a mesma inscrição **troca** a trilha (não duplica). Repetir a mesma trilha não muda nada.
- O quadro de totais sempre mostra as quatro trilhas, inclusive zeradas; o percentual não divide por zero.
- Sucesso usa Post-Redirect-Get (recarregar a página não reenvia o formulário).
