# DevStart Academy

Projeto Spring Boot do Projeto Integrador de Programação Web (Fatec, 2026).
Parte do cadastro e da listagem de inscrições construídos em sala (migrações V1/V2), e cada uma das
11 duplas adiciona uma funcionalidade (migrações V3 a V13).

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
| http://localhost:8080/h2-console | Console do banco H2 |

As funcionalidades das duplas ficam em `http://localhost:8080/modulos/...`.

No H2 Console, use:

- **JDBC URL:** `jdbc:h2:file:./data/devstartdb_migracoes`
- **Usuário:** `sa`
- **Senha:** (em branco)

## Rodar os testes

```bash
./mvnw test
```

No Windows: `.\mvnw.cmd test`

## Como contribuir

Leia o [CONTRIBUTING.md](CONTRIBUTING.md) antes de começar. Lá estão a branch e a migração de cada
dupla e o passo a passo para abrir um Pull Request.

## Observações

- A porta padrão é `8080`. Se já houver algo rodando nela, altere `server.port` em `src/main/resources/application.properties`.
- A pasta `data/` (arquivos do banco H2) **não é versionada**: cada pessoa que clonar o projeto terá o próprio banco, recriado pelas migrações.
- Se a aplicação não subir com um erro do Flyway dizendo que uma migração não bate com o histórico
  (por exemplo, depois de alguém editar uma migração já aplicada), apague a pasta `data/` com a aplicação
  parada e rode de novo. O banco será recriado do zero.
- Migrações já mergeadas na `main` **nunca** devem ser editadas. Correções vão em uma nova migração.
