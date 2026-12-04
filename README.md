# DevStart Academy

Projeto Spring Boot do Projeto Integrador de Programação Web (Fatec, 2026).
Parte do cadastro e da listagem de inscrições construídos em sala (migrações V1/V2), e cada equipe adiciona
uma funcionalidade: 11 duplas (migrações V3 a V13) e a equipe 12, individual (migração V14).

**Stack:** Java 21 · Spring Boot · Thymeleaf · Spring Data JPA · H2 · Flyway

## Pré-requisitos

- **Java 21** instalado (confira com `java -version`).
- Não precisa instalar o Maven: o projeto já traz o Maven Wrapper (`mvnw` / `mvnw.cmd`), que baixa a versão certa automaticamente.
- Conexão com a internet na primeira execução, para baixar as dependências.

## Como rodar

Clone o repositório e, dentro da pasta do projeto, rode:

**Linux / Mac**

```bash
./mvnw spring-boot:run
```

**Windows (PowerShell ou cmd)**

```bash
.\mvnw.cmd spring-boot:run
```

Na primeira vez que a aplicação sobe, o Flyway cria o banco H2 do zero (pasta `data/`, que não é versionada
no Git) e aplica as migrações em ordem. Isso é esperado e não precisa de nenhuma ação manual.

## Acessos (depois que subir)

| URL | O que é |
|---|---|
| http://localhost:8080/ | Formulário de inscrição |
| http://localhost:8080/inscricoes | Listagem de inscrições |
| http://localhost:8080/modulos | Página **Módulos**: lista todas as funcionalidades, com links |
| http://localhost:8080/h2-console | Console do banco H2 |

As funcionalidades das equipes ficam em `http://localhost:8080/modulos/...`.

No H2 Console, use:

- **JDBC URL:** `jdbc:h2:file:./data/devstartdb_migracoes`
- **Usuário:** `sa`
- **Senha:** (em branco)

## Funcionalidades

| # | Funcionalidade | Rota principal | O que faz | Migração | Situação |
|---|---|---|---|---|---|
| 01 | Localizador de inscrições | `/modulos/pesquisa` | Busca inscrições e guarda o histórico de pesquisas | V3 | Na `main` |
| 02 | Edição cadastral com auditoria | `/modulos/cadastros` | Edita nome, e-mail e telefone e registra a versão anterior | V4 | Na `main` |
| 03 | Agenda da masterclass | `/modulos/agenda` | Cadastra e lista as atividades em ordem de início | V5 | Na `main` |
| 04 | Controle de presença | `/modulos/presencas` | Marca a presença dos inscritos e mostra presentes e ausentes | V6 | Na `main` |
| 05 | Emissão de certificado | `/modulos/certificados` | Emite um certificado por inscrição e gera a versão para impressão | V7 | Na `main` |
| 06 | Pesquisa de satisfação | `/modulos/avaliacoes` | Registra uma avaliação (nota de 1 a 5) por inscrição e mostra a média geral | V8 | Na `main` |
| 07 | Central de comunicados | `/modulos/comunicados` | Publica e lista avisos gerais da masterclass | V9 | Na `main` |
| 08 | Solicitações de suporte | `/modulos/suporte` | Registra pedidos de suporte e permite marcá-los como resolvidos | V10 | Na `main` |
| 09 | Lista de interesses | `/modulos/interesses` | Escolhe uma trilha por inscrição e mostra o total por trilha | V11 | Na `main` |
| 10 | Painel de indicadores | `/modulos/indicadores` | Mostra indicadores das inscrições e salva retratos do painel | V12 | Na `main` |
| 11 | Relatório CSV de inscrições | `/modulos/relatorios` | Filtra inscrições, exporta em CSV e guarda o histórico de exportações | V13 | Na `main` |
| 12 | Registro de dúvidas (individual) | `/modulos/duvidas` | Registra dúvidas dos participantes e marca as respondidas | V14 | Na `main` |

Todas as rotas de cada equipe estão no [CONTRIBUTING.md](CONTRIBUTING.md). A documentação de cada equipe
(em geral `ALTERACOES.md` e `TESTES.md`) fica em `docs/dupla-XX/`.

### Migrações

`V1` e `V2` são da base construída em sala; `V3` a `V14` são das equipes (uma por equipe, na ordem da tabela).
Todas já estão na `main`.

## Rodar os testes

```bash
./mvnw test
```

No Windows: `.\mvnw.cmd test`

## Como contribuir

Leia o [CONTRIBUTING.md](CONTRIBUTING.md) antes de começar. Lá estão a branch, a migração e as rotas de cada
equipe e o passo a passo para abrir um Pull Request.

## Observações

- A porta padrão é `8080`. Se já houver algo rodando nela, altere `server.port` em `src/main/resources/application.properties`.
- A pasta `data/` (arquivos do banco H2) **não é versionada**: cada pessoa que clonar o projeto terá o próprio banco, recriado pelas migrações.
- Se a aplicação não subir com um erro do Flyway dizendo que uma migração não bate com o histórico
  (por exemplo, depois de alguém editar uma migração já aplicada), apague a pasta `data/` com a aplicação
  parada e rode de novo. O banco será recriado do zero.
- Algumas migrações (como a `V3` e a `V8`) entraram na `main` depois da `V14`. Quem tiver um banco local criado
  antes disso verá o erro do Flyway `Detected resolved migration not applied to database`. A solução é a mesma:
  apague a pasta `data/` com a aplicação parada e rode de novo.
- Migrações já mergeadas na `main` **nunca** devem ser editadas. Correções vão em uma nova migração.
