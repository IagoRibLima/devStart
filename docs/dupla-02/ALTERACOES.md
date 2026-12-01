# Dupla 02 — Edição Cadastral com Auditoria

## 1. Justificativa da Migração Flyway (`V4`)

Arquivo criado: `src/main/resources/db/migration/V4__criar_tabela_auditoria_inscricao.sql`

Para atender ao requisito de editar os dados cadastrais do participante (`nome`, `email` e `telefone`) e registrar a versão anterior junto ao resumo da alteração **sem gerar impacto ou conflito nas demais equipes**, optou-se por criar uma tabela dedicada `auditoria_inscricao` relacionada à tabela `inscricao` via chave estrangeira (`inscricao_id -> inscricao.id`), **sem alterar a estrutura da tabela compartilhada `inscricao`**.

### Vantagens técnicas da decisão
- **Zero impacto nas outras duplas (01 e 03 a 11):** a tabela `inscricao` e a entidade `Inscricao.java` permanecem intactas, preservando todos os contratos compartilhados.
- **Histórico completo (1:N):** cada inscrição pode acumular múltiplas alterações auditadas ao longo do tempo, em vez de sobrescrever apenas a última versão.
- **Rastreabilidade completa:** a tabela registra os valores anteriores (`nome_anterior`, `email_anterior`, `telefone_anterior`), os valores atualizados (`nome_novo`, `email_novo`, `telefone_novo`), o resumo legível da mudança (`resumo_alteracao`) e a data/hora da operação (`data_alteracao`), com índice em `inscricao_id` para consultas ordenadas por data.

## 2. Arquivos Criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração Flyway | `src/main/resources/db/migration/V4__criar_tabela_auditoria_inscricao.sql` | Cria a tabela `auditoria_inscricao`, FK para `inscricao(id)` e índice em `inscricao_id` |
| Model (Entidade) | `src/main/java/br/edu/fatec/devstart/model/AuditoriaInscricao.java` | Entidade JPA mapeada para `auditoria_inscricao` com relacionamento `@ManyToOne` para `Inscricao` |
| Model (Form/DTO) | `src/main/java/br/edu/fatec/devstart/model/EdicaoCadastroForm.java` | Objeto de formulário com validações Bean Validation para `nome`, `email` e `telefone` |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/AuditoriaInscricaoRepository.java` | Persistência e consulta do histórico de auditoria por `inscricao_id` em ordem decrescente |
| Service | `src/main/java/br/edu/fatec/devstart/service/EdicaoCadastroService.java` | Regras de negócio transacionais: comparação de campos, atualização do cadastro e gravação da auditoria |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/EdicaoCadastroController.java` | Rotas obrigatórias `GET/POST /modulos/cadastros/{id}/editar` e rotas intermediárias (`/modulos/cadastros`, `/modulos/cadastros/buscar`, `/modulos/cadastros/{id}`) |
| Template HTML | `src/main/resources/templates/modulos/cadastros/lista.html` | Central do módulo com busca por ID e listagem de participantes com acesso rápido à edição |
| Template HTML | `src/main/resources/templates/modulos/cadastros/editar.html` | Formulário de edição, resumo do registro atual e tabela de histórico de auditoria |
| Template HTML | `src/main/resources/templates/modulos/cadastros/nao-encontrado.html` | Página amigável para ID inexistente (404) ou identificador inválido (400) |
| CSS | `src/main/resources/static/css/cadastros.css` | Estilos específicos do módulo, reutilizando variáveis e identidade visual de `style.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/EdicaoCadastroAuditoriaTests.java` | Testes automatizados funcionais, de validação e de exceção |
| Documentação | `docs/dupla-02/ALTERACOES.md` e `docs/dupla-02/TESTES.md` | Registro das decisões técnicas e roteiro de testes |

## 3. Arquivos Compartilhados

**Nenhum arquivo compartilhado foi modificado.** Todos os arquivos existentes no repositório (`Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`, `index.html`, `inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml`, `V1__` e `V2__`) foram mantidos 100% intactos, adicionando apenas os artefatos próprios da Dupla 02.
