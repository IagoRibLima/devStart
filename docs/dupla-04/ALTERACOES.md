# Dupla 04 — Controle de Presença

## 1. Justificativa da Migração Flyway (`V6`)

Arquivo criado: `src/main/resources/db/migration/V6__criar_tabela_presenca.sql`

Para registrar a presença dos inscritos e permitir consultar presentes e ausentes **sem impactar as demais equipes**, optou-se por criar uma tabela dedicada `presenca`, ligada à tabela `inscricao` por chave estrangeira (`inscricao_id -> inscricao.id`), **sem alterar a estrutura da tabela compartilhada `inscricao`**.

### Decisões técnicas
- **Ausente = sem linha em `presenca`.** Não é preciso criar um registro para cada inscrito: quem não tem linha na tabela está ausente. Assim, novas inscrições entram automaticamente como ausentes.
- **`UNIQUE (inscricao_id)`:** a regra "uma presença por inscrição" fica garantida pelo próprio banco, inclusive contra dois envios simultâneos. A aplicação também verifica antes de gravar para devolver uma mensagem amigável.
- **Sem dependência de certificado ou de tabelas futuras:** a única FK aponta para `inscricao`, que existe desde a `V1`.
- **Zero impacto nas outras duplas:** `Inscricao.java` e `InscricaoRepository.java` permanecem intactos. As consultas de presentes e ausentes ficam no `PresencaRepository`.
- **Data/hora da confirmação (`data_presenca`):** preenchida automaticamente, útil para exibição e para futuras consultas de outros módulos.

## 2. Arquivos Criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração Flyway | `src/main/resources/db/migration/V6__criar_tabela_presenca.sql` | Cria a tabela `presenca` com FK para `inscricao(id)` e `UNIQUE (inscricao_id)` |
| Model (Entidade) | `src/main/java/br/edu/fatec/devstart/model/Presenca.java` | Entidade JPA com relacionamento `@OneToOne` para `Inscricao` e data de confirmação |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/PresencaRepository.java` | `existsByInscricaoId`, consulta de presentes (join fetch) e de ausentes (`not exists`) |
| Service | `src/main/java/br/edu/fatec/devstart/service/PresencaService.java` | Regras de negócio: inscrição inexistente, presença duplicada e gravação transacional |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/PresencaController.java` | Rotas `GET /modulos/presencas` e `POST /modulos/presencas/{inscricaoId}` |
| Template HTML | `src/main/resources/templates/modulos/presencas/lista.html` | Totais, tabela de ausentes (com botão "Marcar presente") e tabela de presentes |
| Template HTML | `src/main/resources/templates/modulos/presencas/nao-encontrado.html` | Página amigável para inscrição inexistente (404) ou ID inválido (400) |
| CSS | `src/main/resources/static/css/presencas.css` | Estilos do módulo (prefixo `pres-`), reutilizando as variáveis do `style.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/PresencaControleTests.java` | Testes funcional, de validação e de exceção |
| Documentação | `docs/dupla-04/ALTERACOES.md` e `docs/dupla-04/TESTES.md` | Decisões técnicas e roteiro de testes |

## 3. Arquivos Compartilhados

**Nenhum arquivo compartilhado foi modificado.** `Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`, `index.html`, `inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml`, `V1__` e `V2__` permanecem intactos.
