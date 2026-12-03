# Dupla 10 — Painel de Indicadores

Integrantes: dupla 10 (você e Rafael). Branch: `feature/10-painel-de-indicadores`.

## 1. Justificativa da migração Flyway (V12)

Arquivo: `src/main/resources/db/migration/V12__criar_tabela_indicador_salvo.sql`

Foi criada uma tabela própria `indicador_salvo`, sem alterar a tabela compartilhada `inscricao`. Cada linha guarda um retrato dos indicadores no momento do salvamento:

| Campo | Tipo | O que guarda |
|---|---|---|
| `id` | BIGINT | Chave primária gerada automaticamente |
| `data_salvamento` | TIMESTAMP | Data/hora do salvamento (preenchida pelo Java) |
| `total_inscricoes` | BIGINT | Total de inscrições |
| `total_iniciante` | BIGINT | Inscrições com nível iniciante |
| `total_basico` | BIGINT | Inscrições com nível básico |
| `total_intermediario` | BIGINT | Inscrições com nível intermediário |
| `total_aceita_certificado` | BIGINT | Inscrições que aceitam certificado |
| `percentual_certificado` | INTEGER | Percentual de quem aceita certificado (0 a 100) |

Os números são calculados a partir da tabela `inscricao`, que já existe desde a V1. Não há chave estrangeira nova e nenhuma outra dupla precisa mudar código por causa desta tabela.

## 2. Arquivos criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração | `src/main/resources/db/migration/V12__criar_tabela_indicador_salvo.sql` | Cria a tabela do histórico de indicadores |
| Model | `src/main/java/br/edu/fatec/devstart/model/IndicadorSalvo.java` | Entidade JPA; também carrega os números calculados para a tela |
| Repository | `src/main/java/br/edu/fatec/devstart/repository/IndicadorSalvoRepository.java` | Salva e lista o histórico do mais recente para o mais antigo |
| Service | `src/main/java/br/edu/fatec/devstart/service/IndicadoresService.java` | Conta as inscrições em uma única consulta e decide se pode salvar |
| Controller | `src/main/java/br/edu/fatec/devstart/controller/IndicadoresController.java` | Rotas `GET /modulos/indicadores` e `POST /modulos/indicadores/salvar` |
| Template | `src/main/resources/templates/modulos/indicadores/lista.html` | Painel com os números atuais, botão de salvar e histórico |
| CSS | `src/main/resources/static/css/indicadores.css` | Estilos do módulo com prefixo `ind-`, reaproveitando `style.css` |
| Testes | `src/test/java/br/edu/fatec/devstart/IndicadoresTests.java` | Casos de sucesso, de cálculo e de exceção com H2 em memória |
| Documentação | `docs/dupla-10/ALTERACOES.md` e `TESTES.md` | Decisões técnicas e roteiro de testes |

## 3. Arquivos compartilhados

Nenhum arquivo compartilhado foi modificado: `Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`, `index.html`, `inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml`, V1, V2 e as migrações já presentes na `main` permanecem intactos. Nenhuma dependência nova foi adicionada.

## 4. Decisões simples (Ponytail)

- Os números vêm de um único `inscricaoRepository.findAll()` percorrido uma vez; não foram criadas consultas JPQL novas.
- A mesma entidade `IndicadorSalvo` é usada para mostrar os números na tela e para gravar o retrato, evitando uma classe extra só para transportar dados.
- O `POST /salvar` não recebe parâmetros: ele sempre salva os números calculados naquele instante.
- Se não houver inscrição, o service devolve um `Optional` vazio e o controller mostra uma mensagem — nenhuma linha é gravada.
- Limitação conhecida: o cálculo considera apenas os três níveis do formulário (`iniciante`, `basico`, `intermediario`). Se o formulário ganhar outro nível, é preciso criar outra coluna na migração e atualizar o laço do service.

## 5. Integração

A branch foi atualizada com a `main` antes do PR. A V12 segue a numeração reservada para a dupla 10. Como o Flyway aplica as migrações em ordem, o responsável pela integração deve conferir a sequência das migrações das outras duplas antes do merge final. A pasta `data/` não foi commitada e todos os exemplos usam dados fictícios.
