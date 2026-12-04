# Dupla 05 — Emissão de Certificado

## 1. Justificativa da Migração Flyway (`V7`)

Arquivo: `src/main/resources/db/migration/V7__criar_tabela_certificado.sql`

Foi criada uma tabela própria `certificado`, ligada a `inscricao` por chave estrangeira (`inscricao_id`), **sem alterar a tabela compartilhada `inscricao`**.

- `inscricao_id` com `UNIQUE`: o próprio banco impede emissão duplicada (1 certificado por inscrição).
- `codigo` com `UNIQUE`: código impresso no certificado.
- `data_emissao`: data/hora da emissão.

## 2. Arquivos criados

| Camada | Arquivo |
|---|---|
| Migração | `src/main/resources/db/migration/V7__criar_tabela_certificado.sql` |
| Model | `src/main/java/br/edu/fatec/devstart/model/Certificado.java` |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/CertificadoRepository.java` |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/CertificadoController.java` |
| Template | `src/main/resources/templates/modulos/certificados/lista.html` |
| Template | `src/main/resources/templates/modulos/certificados/imprimir.html` |
| CSS | `src/main/resources/static/css/certificados.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/CertificadoTests.java` |
| Docs | `docs/dupla-05/ALTERACOES.md` e `TESTES.md` |

## 3. Arquivos compartilhados

**Nenhum arquivo compartilhado foi alterado.**

## 4. Dependência com a Dupla 04 (presença, V6)

A conferência de participação está isolada no método `participacaoConfirmada` do `CertificadoController`. Enquanto a presença (V6) não estiver integrada, ele usa o campo `aceitaCertificado` da inscrição. Quando a Dupla 04 integrar, só esse método muda; as rotas e o contrato de emissão permanecem.
