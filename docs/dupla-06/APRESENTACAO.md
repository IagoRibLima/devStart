# Roteiro de apresentação e execução — Dupla 06

> Guia para apresentar o código no computador do professor.
> Módulo: **Pesquisa de Satisfação (V8)** — rotas `GET` e `POST /modulos/avaliacoes`.

## 1. Checklist antes da apresentação

- [ ] Confirmar que o computador do professor tem **Java 21** (`java -version`).
- [ ] Testar a aplicação **antes** da aula, de preferência no mesmo computador.
- [ ] Levar duas opções: rodar pelo código-fonte e rodar pelo `.jar`.
- [ ] Levar esta documentação e o link do repositório.
- [ ] **Não** levar/commitar `data/`, `target/` nem arquivos de IDE.

### Se o Java não estiver instalado

Não tente instalar no meio da apresentação. Use outro notebook ou instale antes o
**Eclipse Temurin JDK 21**. O comando `java -version` precisa mostrar `21.x`.

## 2. Como abrir o sistema

### Opção A — rodando pelo código (precisa de internet na primeira vez)

No **PowerShell**, dentro da pasta do projeto:

```powershell
java -version
```

Se aparecer Java 21, siga:

```powershell
# Se ainda não clonou:
git clone https://github.com/IagoRibLima/devStart.git
cd devStart

# Entrar na branch da dupla 06:
git checkout feature/dupla06-pesquisa-satisfacao
git pull

# MUITO IMPORTANTE: apagar banco local antigo, se existir
if (Test-Path data) { Remove-Item data -Recurse -Force }

# Subir a aplicação:
.\mvnw.cmd spring-boot:run
```

Espere aparecer no terminal algo como:

```text
Started DevstartApplication
Tomcat started on port 8080
```

Depois abra no navegador:

| URL | O que é |
|---|---|
| `http://localhost:8080/` | Cadastro de inscrição |
| `http://localhost:8080/inscricoes` | Lista de inscrições |
| **`http://localhost:8080/modulos/avaliacoes`** | **Nossa pesquisa de satisfação** |
| `http://localhost:8080/h2-console` | Console do banco (opcional) |

Para parar: volte ao terminal e aperte **Ctrl + C**.

### Opção B — rodando pelo `.jar` (não precisa de Maven nem internet)

No **seu** computador, gere o jar:

```powershell
.\mvnw.cmd clean package -DskipTests
```

O arquivo fica em:

```text
target\devstart-0.0.1-SNAPSHOT.jar
```

Copie esse arquivo para um pen drive. No computador do professor, com Java 21:

```powershell
java -jar devstart-0.0.1-SNAPSHOT.jar
```

Abra as mesmas URLs (`http://localhost:8080/...`).

Se a porta 8080 estiver ocupada:

```powershell
java -jar devstart-0.0.1-SNAPSHOT.jar --server.port=8081
```

E abra `http://localhost:8081/modulos/avaliacoes`.

### Por que apagar a pasta `data/` antes?

O projeto usa **Flyway** para criar o banco. A `main` atual já tem migrações maiores que a V8
(inclusive V14). Se a pasta `data/` tiver um banco antigo de outra apresentação, o Flyway pode
reclamar que a V8 chegou “fora de ordem”. Apagar `data/` faz o banco ser recriado do zero, com
todas as migrações na ordem certa. A pasta **não é versionada**, então isso não altera o projeto.

### Problemas comuns e solução rápida

| Problema | Causa provável | Solução |
|---|---|---|
| `java` não é reconhecido | Java não instalado/configurado | Instalar Temurin 21 ou usar outro PC |
| Erro do Flyway “migration not applied” | Pasta `data/` antiga | Fechar a aplicação, apagar `data/` e rodar de novo |
| 404 em `/modulos/avaliacoes` | Branch errada ou aplicação antiga aberta | Conferir `git branch` e reiniciar |
| Porta 8080 em uso | Outra aplicação rodando | Usar `--server.port=8081` |
| Primeira execução demora | Maven baixando dependências | Aguardar; precisa de internet |
| Página sem estilo | CSS ainda carregando/cache | Atualizar com Ctrl + F5 |

## 3. Divisão da apresentação

Tempo total sugerido: **10 a 12 minutos**.

| Ordem | Quem | Parte | Tempo |
|---|---|---|---|
| 1 | **Você (Diego)** | Abertura, objetivo e rotas | 1 min |
| 2 | **Você (Diego)** | Migração V8, entidade, formulário e repositório | 3 min |
| 3 | **Gustavo** | Controller, template e validações | 3 min |
| 4 | **Os dois** | Demonstração ao vivo | 3 min |
| 5 | **Gustavo** | Testes automatizados e qualidade | 1 min |
| 6 | **Você (Diego)** | Fechamento, arquivos compartilhados e riscos | 1 min |

> Se preferirem inverter, o roteiro funciona igual: um fica responsável pela camada de banco
> (migração, entidade, repositório) e o outro pela camada web (controller, template, testes).

## 4. Roteiro com falas prontas

### 4.1 Abertura — Você (Diego)

**Abrir:** nada ainda; só falar olhando para a turma.

**Fala sugerida:**

> “Boa tarde. Somos a dupla 06, e nossa funcionalidade é a **Pesquisa de Satisfação**.
> Ela permite que uma inscrição já existente dê uma nota de 1 a 5 e deixe um comentário opcional.
> O sistema mostra a média geral, o total de avaliações e as últimas avaliações.
> Nossas rotas são `GET` e `POST /modulos/avaliacoes`, e cada inscrição pode avaliar **uma única vez**.
> Não alteramos nenhum arquivo compartilhado do projeto.”

### 4.2 Banco, entidade, formulário e repositório — Você (Diego)

**Abrir:** `src/main/resources/db/migration/V8__criar_tabela_avaliacao.sql`

**O que explicar:**

- `id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY` → chave primária automática.
- `inscricao_id BIGINT NOT NULL` + `FOREIGN KEY` → só existe avaliação de uma inscrição real.
- `UNIQUE (inscricao_id)` → garante **uma avaliação por inscrição**.
- `nota INT NOT NULL` + `CHECK (nota BETWEEN 1 AND 5)` → a nota só pode ser 1, 2, 3, 4 ou 5.
- `comentario VARCHAR(500)` → opcional, até 500 caracteres.
- `data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP` → data automática.

**Fala sugerida:**

> “Aqui está a migração V8. Criamos uma tabela separada, `avaliacao`, para não mexer na tabela
> `inscricao`, que é compartilhada com outras duplas. O `inscricao_id` é chave estrangeira e também
> tem `UNIQUE`: isso garante no próprio banco que cada inscrição avalie só uma vez. A nota tem
> `CHECK` de 1 a 5, então mesmo um POST forjado não consegue gravar nota inválida.”

**Abrir:** `src/main/java/br/edu/fatec/devstart/model/Avaliacao.java`

**O que explicar:**

- `@Entity` e `@Table(name = "avaliacao")` ligam a classe à tabela.
- `@Id` + `@GeneratedValue(strategy = IDENTITY)` → id automático.
- `@ManyToOne` + `@JoinColumn(name = "inscricao_id", ...)` → ligação com `Inscricao`.
- `@NotNull`, `@Min(1)`, `@Max(5)`, `@Size(max = 500)` → validação no Java.
- `@PrePersist` → preenche a data antes de salvar.

**Fala sugerida:**

> “A entidade `Avaliacao` espelha exatamente o SQL. Como o projeto usa `ddl-auto=validate`, se o
> nome ou o tipo de uma coluna estivesse diferente, a aplicação nem subiria. Usamos `@ManyToOne`
> unidirecional para ligar à inscrição sem precisar alterar a classe `Inscricao`.”

**Abrir:** `src/main/java/br/edu/fatec/devstart/model/AvaliacaoForm.java`

**Fala sugerida:**

> “Este é o formulário. Ele é separado da entidade porque o navegador manda apenas o
> `inscricaoId`, a nota e o comentário. O controller procura a inscrição real no banco antes de
> montar a entidade. Assim o usuário não consegue “colar” uma entidade pronta no POST.”

**Abrir:** `src/main/java/br/edu/fatec/devstart/repository/AvaliacaoRepository.java`

**O que explicar:**

- `extends JpaRepository<Avaliacao, Long>` → já ganha `save`, `findAll`, `count`, `findById`.
- `existsByInscricaoId(Long)` → o Spring gera a consulta sozinho.
- `@Query("select coalesce(avg(a.nota), 0.0) ...")` → média; `COALESCE` evita nulo.
- `join fetch a.inscricao` → traz o nome da inscrição junto, evitando consultas extras.

**Fala sugerida:**

> “O repositório tem três consultas principais: verificar se a inscrição já avaliou, calcular a
> média e listar as avaliações recentes. O `COALESCE` é importante porque, sem avaliações, o
> `AVG` retorna nulo; com ele, retorna zero e a tela mostra `0,0` sem erro.”

### 4.3 Controller e template — Gustavo

**Abrir:** `src/main/java/br/edu/fatec/devstart/controller/AvaliacaoController.java`

**O que explicar no GET (linhas 52 a 68):**

- `@Controller` + `@RequestMapping("/modulos/avaliacoes")` → classe cuidando da rota.
- `@GetMapping` → monta a página.
- `InscricaoRepository.findAll(Sort.by("id"))` → lista para o `<select>`.
- `calcularMediaGeral()` → média; `Math.round(...)` → 1 casa decimal.
- `model.addAttribute(...)` → envia dados para o Thymeleaf.
- `return VIEW` → abre `templates/modulos/avaliacoes/avaliacoes.html`.

**Fala sugerida:**

> “No GET, buscamos as inscrições ordenadas por id, calculamos a média, arredondamos para uma casa
> decimal e enviamos tudo para o template pelo `Model`. O retorno é o nome da view, e o Thymeleaf
> monta o HTML.”

**O que explicar no POST (linhas 70 a 113):**

- `@Valid @ModelAttribute("avaliacaoForm") AvaliacaoForm` → recebe e valida o formulário.
- `BindingResult` → guarda os erros de validação.
- `resultado.hasErrors()` → mensagem amigável e redirect.
- `findById` → confirma se a inscrição existe.
- `existsByInscricaoId` → impede duplicidade.
- `saveAndFlush` → grava e força o banco a validar o `UNIQUE`.
- `catch (DataIntegrityViolationException)` → proteção para duas requisições ao mesmo tempo.
- `RedirectAttributes` → mensagens que sobrevivem ao redirect.
- `return "redirect:/modulos/avaliacoes"` → Post/Redirect/Get.

**Fala sugerida:**

> “O POST valida de novo no servidor, porque o POST pode ser forjado. Primeiro o Bean Validation
> confere nota e comentário; depois o controller confere se a inscrição existe e se ela já avaliou.
> O `saveAndFlush` força o banco a validar o `UNIQUE` na hora. Se duas pessoas enviarem juntas, o
> `catch` captura a violação e mostra a mesma mensagem amigável, sem erro 500. No fim, sempre
> redirecionamos: é o padrão Post/Redirect/Get, então apertar F5 não duplica a avaliação.”

**Abrir:** `src/main/resources/templates/modulos/avaliacoes/avaliacoes.html`

**O que explicar:**

- `th:action="@{/modulos/avaliacoes}"` → envia para a rota certa.
- `<select name="inscricaoId">` → mostra `ID – Nome`, sem e-mail e sem telefone.
- `th:each="inscricao : ${inscricoes}"` → uma opção por inscrição.
- `<select name="nota">` com `#numbers.sequence(1,5)` → só 1 a 5.
- `<textarea maxlength="500">` → comentário opcional.
- `th:if="${mensagemSucesso}"` / `mensagemErro` → mensagens flash.
- `th:if="${#lists.isEmpty(inscricoes)}"` → aviso e botão desabilitado sem inscrições.
- `mediaGeralFormatada`, `totalAvaliacoes`, `ultimasAvaliacoes` → resumo e tabela.

**Fala sugerida:**

> “O template segue o padrão visual do projeto. O select mostra somente `ID – Nome`, sem dados
> pessoais. A nota é um select de 1 a 5, o comentário é opcional e tem `maxlength`. Quando não há
> inscrições, aparece um aviso e o envio fica desabilitado. As mensagens de sucesso e erro vêm dos
> flash attributes do controller.”

**Abrir:** `src/main/resources/static/css/avaliacoes.css`

**Fala sugerida:**

> “O CSS é próprio e pequeno. Reaproveita as variáveis de cor do `style.css` e usa classes com
> prefixo `av-` para não conflitar com as outras duplas.”

### 4.4 Demonstração ao vivo — os dois

**Antes de começar:** aplicação rodando e navegador em `http://localhost:8080/`.

| Passo | Quem faz | O que fazer | O que falar |
|---|---|---|---|
| 1 | Diego | Abrir `/` e cadastrar duas inscrições fictícias | “Vou cadastrar duas inscrições fictícias para a demonstração.” |
| 2 | Diego | Abrir `/inscricoes` | “Elas já estão no banco; a nossa página só lê essa tabela.” |
| 3 | Gustavo | Abrir `/modulos/avaliacoes` | “Sem avaliações, a média é `0,0` e o total é `0`.” |
| 4 | Gustavo | Escolher a primeira inscrição, nota **5**, comentário e enviar | “A avaliação foi gravada e a média subiu para `5,0`.” |
| 5 | Diego | Avaliar a segunda com nota **4** | “Agora a média é `4,5` e o total é `2`.” |
| 6 | Gustavo | Tentar avaliar a primeira de novo | “O sistema bloqueia: cada inscrição avalia uma única vez.” |
| 7 | Diego | Mostrar o teste de nota inválida (DevTools ou teste automatizado) | “O servidor também valida; não confiamos só na tela.” |
| 8 | Gustavo | Mostrar a tabela de últimas avaliações | “Aqui aparecem só nome, nota e comentário, sem e-mail nem telefone.” |

**Dica para o passo 7:** se não quiser mexer no DevTools ao vivo, mostre o teste automatizado
`deveRejeitarNotasForaDaFaixaUmACinco` ou explique que o `CHECK` do banco e o `@Min/@Max` do Java
bloqueiam notas 0 e 6. É mais seguro do que arriscar uma edição ao vivo.

### 4.5 Testes e qualidade — Gustavo

**Abrir:** `src/test/java/br/edu/fatec/devstart/AvaliacaoTests.java`

**Fala sugerida:**

> “Temos sete testes automatizados. Eles usam H2 em memória e deixam o Flyway aplicar todas as
> migrações, então não dependem do banco local. Cobrimos: página abrindo, avaliação válida,
> média com várias notas, notas 0 e 6, inscrição nula, avaliação repetida e inscrição inexistente.
> O build completo roda 116 testes e passa sem falhar.”

Se o professor pedir para rodar:

```powershell
.\mvnw.cmd test -Dtest=AvaliacaoTests
```

### 4.6 Fechamento — Você (Diego)

**Fala sugerida:**

> “Para concluir: a funcionalidade atende às duas rotas obrigatórias, valida na tela, no Java e no
> banco, calcula a média sem erro quando não há avaliações e não alterou nenhum arquivo
> compartilhado. O único ponto de atenção é a ordem das migrações: em um banco novo funciona
> normalmente; em um banco antigo com V14 já aplicada, é preciso recriar a pasta `data/` ou habilitar
> `spring.flyway.out-of-order=true`, decisão do responsável pela integração. Obrigado!”

## 5. Mapa rápido do código (cola)

| Arquivo | O que é | Frase-chave |
|---|---|---|
| `V8__criar_tabela_avaliacao.sql` | Cria a tabela | “FK, UNIQUE e CHECK garantem a regra no banco.” |
| `Avaliacao.java` | Entidade JPA | “Espelha o SQL; `ddl-auto=validate` confere.” |
| `AvaliacaoForm.java` | Dados do formulário | “Separa o que vem do navegador da entidade.” |
| `AvaliacaoRepository.java` | Consultas | “`exists`, `AVG` com `COALESCE` e `join fetch`.” |
| `AvaliacaoController.java` | Rotas GET/POST | “Valida de novo e usa Post/Redirect/Get.” |
| `avaliacoes.html` | Tela Thymeleaf | “Select `ID – Nome`, nota 1–5 e mensagens.” |
| `avaliacoes.css` | Estilo | “Pequeno, com prefixo `av-` e variáveis globais.” |
| `AvaliacaoTests.java` | Testes | “H2 em memória + Flyway, 7 cenários.” |

## 6. Perguntas prováveis do professor

**“Por que criar outra tabela em vez de colocar a nota em `inscricao`?”**
Porque `inscricao` é compartilhada por várias duplas e a avaliação é opcional. A tabela separada
evita conflito e mantém a responsabilidade do módulo isolada.

**“Por que `UNIQUE` se o Java já verifica?”**
Porque duas requisições simultâneas podem passar pela verificação. O banco é a garantia final.

**“Por que `CHECK` se o formulário só oferece 1 a 5?”**
O POST pode ser forjado fora do navegador. O `CHECK` protege o dado no banco.

**“O que acontece sem avaliações?”**
O `AVG` retorna nulo; o `COALESCE` devolve zero; a tela mostra `0,0` e total `0`.

**“Por que `AvaliacaoForm` e não a entidade direto?”**
Para validar o `inscricaoId` como número e depois buscar a inscrição real. Evita que o navegador
mande uma entidade arbitrária.

**“O que é Post/Redirect/Get?”**
O POST grava e redireciona para o GET. Assim, atualizar a página não reenvia o formulário.

**“Como os testes não sujam o banco local?”**
Cada classe usa um H2 em memória via `@TestPropertySource`; o Flyway roda do zero nesse banco.

**“Vocês mexeram em arquivos de outras duplas?”**
Não. Todos os arquivos da dupla 06 são novos; a única integração é ler a tabela `inscricao`.

**“E se o banco já tiver migrações maiores?”**
Em banco novo funciona. Em banco antigo, recriar `data/` ou usar
`spring.flyway.out-of-order=true` (decisão do responsável pela integração).

## 7. Ordem ideal para mostrar o código

Se o professor pedir um “tour” pelo código, abra nesta ordem:

1. Migração V8
2. `Avaliacao.java`
3. `AvaliacaoForm.java`
4. `AvaliacaoRepository.java`
5. `AvaliacaoController.java`
6. `avaliacoes.html`
7. `AvaliacaoTests.java`

Essa ordem conta a história: **banco → modelo → consulta → rota → tela → teste**.
