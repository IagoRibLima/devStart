# DevStart Academy

Projeto Spring Boot do Projeto Integrador (2026). Inclui o cadastro/listagem
de inscrições já construídos em sala (V1/V2) e a funcionalidade da Dupla 01
— Localizador de inscrições (V3).

## Pré-requisitos

- **Java 21** instalado (`java -version` para conferir).
- Não precisa instalar Maven separado: o projeto já traz o Maven Wrapper
  (`mvnw` / `mvnw.cmd`), que baixa a versão certa automaticamente.
- Conexão com a internet na primeira execução (para baixar as dependências).

## Como rodar

Clone o repositório e, dentro da pasta do projeto, rode:

**Windows (PowerShell ou cmd):**
```
.\mvnw.cmd spring-boot:run
```

**Linux/Mac:**
```
./mvnw spring-boot:run
```

Na primeira vez que a aplicação sobe, o Flyway cria o banco H2 do zero (pasta
`data/`, não versionada no Git) e aplica as migrações `V1`, `V2` e `V3` em
ordem. Isso é esperado e não precisa de nenhuma ação manual.

## Acessos (depois que subir)

| URL | O que é |
|---|---|
| http://localhost:8080/ | Formulário de inscrição |
| http://localhost:8080/inscricoes | Listagem de inscrições |
| http://localhost:8080/modulos/pesquisa | Localizador de inscrições (Dupla 01) |
| http://localhost:8080/h2-console | Console do banco H2 |

No H2 Console, usar:
- **JDBC URL:** `jdbc:h2:file:./data/devstartdb_migracoes`
- **Usuário:** `SA`
- **Senha:** (em branco)

## Rodar os testes

```
./mvnw test
```
(no Windows, `.\mvnw.cmd test`)

## Observações

- A porta padrão é **8080**. Se já tiver algo rodando nela, altere
  `server.port` em `src/main/resources/application.properties`.
- O arquivo de migração `V1__criartabelainscrição.sql` tem acentos no nome
  (propositalmente, por isso o nome). Se o Git ou algum programa renomear
  esse arquivo trocando os acentos por outra coisa (ex.: `#U00e7`), a
  aplicação para de subir com um erro do Flyway dizendo que a migração não
  bate com o histórico do banco. Nesse caso, basta renomear o arquivo de
  volta para `V1__criartabelainscrição.sql`, sem alterar o conteúdo.
- A pasta `data/` (arquivos do banco H2) não é versionada — cada pessoa que
  clonar o projeto terá seu próprio banco, recriado do zero pelas migrações.
