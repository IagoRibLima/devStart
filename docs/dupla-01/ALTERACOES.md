# Dupla 01 — Localizador de Inscrições (V3)

Integrantes: @CyriusBN e @VitorPaulino12 · Branch: `feature/01-localizador-de-inscricoes`

## 1. Justificativa da migração Flyway (`V3`)

Arquivo: `src/main/resources/db/migration/V3__criar_historico_pesquisa.sql`

Para registrar as pesquisas feitas no localizador foi criada a tabela `historico_pesquisa`. A tabela é independente
(sem chave estrangeira) e **a tabela `inscricao` não foi alterada**: o módulo apenas lê as inscrições existentes.

| Campo | Tipo | Restrições |
|---|---|---|
| `id` | BIGINT | Chave primária gerada automaticamente. |
| `termo_busca` | VARCHAR(150) | Obrigatório. Termo pesquisado, já sem espaços nas pontas. |
| `quantidade_resultados` | INT | Obrigatório. Quantidade de inscrições encontradas. |
| `data_hora` | TIMESTAMP | Obrigatório. Data e hora da pesquisa. |

Impacto nas demais equipes: nenhum. Nenhuma coluna foi adicionada em tabela compartilhada.

## 2. Funcionalidades

- Pesquisa de inscrições por **parte do nome ou do e-mail**, sem diferenciar maiúsculas e minúsculas.
- Registro de **toda pesquisa válida** no histórico, com o termo, a quantidade de resultados e a data/hora.
- Exibição das **10 pesquisas mais recentes** na página do localizador.
- Mensagem clara quando nenhuma inscrição é encontrada.
- Validação do termo: vazio, só com espaços ou acima de 150 caracteres não é pesquisado.

## 3. Arquivos criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração | `src/main/resources/db/migration/V3__criar_historico_pesquisa.sql` | Cria a tabela `historico_pesquisa` |
| Model | `src/main/java/br/edu/fatec/devstart/model/HistoricoPesquisa.java` | Entidade JPA do histórico |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/HistoricoPesquisaRepository.java` | Persistência do histórico e consulta das pesquisas mais recentes (`findAllByOrderByDataHoraDesc`) |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/PesquisaController.java` | Rotas do módulo, validação do termo e gravação do histórico |
| Template | `src/main/resources/templates/modulos/pesquisa.html` | Formulário de pesquisa e lista de pesquisas recentes |
| Template | `src/main/resources/templates/modulos/resultados.html` | Tabela de resultados (nome, e-mail e nível) ou mensagem de "nenhuma inscrição" |
| CSS | `src/main/resources/static/css/pesquisa.css` | Estilo do alerta do módulo, carregado junto com o `style.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/controller/PesquisaControllerTest.java` | 14 testes de integração (funcionais e de validação/exceção), com H2 em memória |
| Testes | `src/test/java/br/edu/fatec/devstart/model/HistoricoPesquisaTest.java` | 2 testes de unidade da entidade do histórico |
| Documentação | `docs/dupla-01/ALTERACOES.md` e `docs/dupla-01/TESTES.md` | Registro das decisões e roteiro de testes |

## 4. Rotas (contrato)

| Método | Rota | O que faz |
|---|---|---|
| GET | `/modulos/pesquisa` | Exibe o formulário e as pesquisas recentes |
| GET | `/modulos/pesquisa/resultados?termo=...` | Pesquisa as inscrições, grava o histórico e exibe os resultados |

A pesquisa usa `GET` porque apenas consulta dados: o endereço dos resultados pode ser atualizado ou compartilhado sem
reenvio de formulário.

## 5. Decisões de projeto

- **Uma única consulta derivada do Spring Data.** A busca usa
  `findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase`, passando o mesmo termo para nome e e-mail.
- **Termo tratado antes de pesquisar.** Os espaços nas pontas são removidos (`trim`); é esse termo tratado que é
  pesquisado, exibido e gravado no histórico.
- **Histórico sem relacionamento.** O histórico guarda apenas o termo e a quantidade, não as inscrições encontradas,
  para não criar dependência com a tabela `inscricao`.

## 6. Regras de validação e tratamento de erros

- Termo ausente, vazio ou só com espaços: redireciona para `/modulos/pesquisa` com a mensagem
  "Informe um nome ou e-mail para pesquisar."; nada é gravado no histórico.
- Termo acima de 150 caracteres: redireciona para `/modulos/pesquisa` com a mensagem
  "O termo de pesquisa deve ter no máximo 150 caracteres."; nada é gravado no histórico. O limite é o mesmo da coluna `termo_busca`;
  o campo do formulário também tem `maxlength="150"`, e a validação no back-end cobre o acesso direto pela URL.
- Nenhuma inscrição encontrada: a página de resultados mostra "Nenhuma inscrição encontrada para **termo**.", sem erro;
  a pesquisa é registrada no histórico com 0 resultados.

## 7. Arquivos compartilhados

Única alteração em arquivo compartilhado: **um método adicionado** em `InscricaoRepository.java` (mesclar, não
sobrescrever):

```java
// Dupla 01 - busca por nome ou e-mail
List<Inscricao> findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(String nome, String email);
```

Os demais arquivos compartilhados (`Inscricao.java`, `HomeController.java`, `index.html`, `inscricoes.html`,
`style.css`, `script.js`, `application.properties`, `pom.xml`, `V1__` e `V2__`) permanecem intactos.

## 8. Instruções de integração

1. Parar a aplicação e preservar uma cópia da pasta `data/`.
2. Copiar os arquivos da tabela da seção 3 para as mesmas pastas do projeto coletivo.
3. Adicionar o método da seção 7 ao `InscricaoRepository.java`, mantendo os métodos de outras duplas.
4. Conferir que a migração se chama `V3__criar_historico_pesquisa.sql` (V maiúsculo e dois sublinhados).
5. Rodar `./mvnw test` e depois `./mvnw spring-boot:run`. Não é necessária nenhuma configuração extra: o Flyway aplica
   a `V3` automaticamente ao subir a aplicação.
6. Acessar `http://localhost:8080/modulos/pesquisa` e executar o roteiro do `TESTES.md`.

Observação sobre o Flyway: se o banco local já tiver migrações posteriores aplicadas (por exemplo, criado antes da
entrada da `V3`), o Flyway pode reclamar de ordem ao iniciar. Nesse caso, parar a aplicação e apagar a pasta `data/`
para recriar o banco do zero (isso apaga os dados locais; não fazer em banco de outra pessoa).

A pasta `data/` não deve ser commitada. O acesso ao módulo é feito diretamente pela rota; incluir um link na página
inicial compartilhada deve ser combinado com as demais duplas.
