# ALTERACOES.md — Dupla 01 · Localizador de Inscrições (V3)

## Arquivos novos

```
src/main/resources/db/migration/V3__criar_historico_pesquisa.sql
src/main/java/br/edu/fatec/devstart/model/HistoricoPesquisa.java
src/main/java/br/edu/fatec/devstart/repository/HistoricoPesquisaRepository.java
src/main/java/br/edu/fatec/devstart/controller/PesquisaController.java
src/main/resources/templates/modulos/pesquisa.html
src/main/resources/templates/modulos/resultados.html
src/main/resources/static/css/pesquisa.css
src/test/java/br/edu/fatec/devstart/controller/PesquisaControllerTest.java
```

## Alteração em arquivo existente (mesclar, não sobrescrever)

Em `InscricaoRepository.java`, adicionar apenas:

```java
List<Inscricao> findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(String nome, String email);
```

## Migração V3

Cria a tabela `historico_pesquisa` (não altera a tabela `inscricao`). Se já existir uma V3 de outra dupla aplicada, renomear este arquivo para o próximo número livre.

## Rotas

| Método | Rota                           |
|--------|--------------------------------|
| GET    | `/modulos/pesquisa`            |
| GET    | `/modulos/pesquisa/resultados` |

## Passos de integração

1. Copiar os arquivos novos.
2. Adicionar o método ao `InscricaoRepository.java`.
3. Subir a aplicação (Flyway aplica a V3).
4. Rodar `./mvnw test`.
