# Dupla 03 — Agenda da Masterclass

## 1. Objetivo

Implementar o cadastro e a listagem das atividades da masterclass, apresentando a programação em ordem crescente de início, sem depender de um módulo de eventos.

## 2. Funcionalidades

- Cadastro de atividades com título, data e horário de início, duração em minutos e responsável.
- Listagem em ordem crescente de início e, em caso de empate, de ID.
- Validação dos campos obrigatórios e da duração positiva.
- Persistência no banco de dados H2.
- Exibição de mensagens de sucesso e de validação.

## 3. Arquivos da entrega

| Caminho | Responsabilidade |
|---|---|
| `src/main/resources/db/migration/V5__criar_tabela_agenda.sql` | Migração Flyway da agenda. |
| `src/main/java/br/edu/fatec/devstart/model/AtividadeAgenda.java` | Entidade JPA e validações dos campos. |
| `src/main/java/br/edu/fatec/devstart/repository/AtividadeAgendaRepository.java` | Persistência e consulta ordenada. |
| `src/main/java/br/edu/fatec/devstart/controller/AgendaController.java` | Rotas, validação e processamento do cadastro. |
| `src/main/resources/templates/agenda.html` | Página Thymeleaf única, com cadastro e listagem. |
| `src/main/resources/static/css/agenda.css` | Estilização específica da agenda. |
| `src/test/java/br/edu/fatec/devstart/AgendaControllerTests.java` | Testes automatizados de cadastro e validação. |
| `docs/dupla-03/ALTERACOES.md` | Documentação técnica e instruções de integração. |
| `docs/dupla-03/TESTES.md` | Roteiro de testes. |

## 4. Migração Flyway — V5

A migração `V5__criar_tabela_agenda.sql` cria a tabela `atividade_agenda`.

| Campo | Tipo | Restrições |
|---|---|---|
| `id` | BIGINT | Chave primária gerada automaticamente. |
| `titulo` | VARCHAR(150) | Obrigatório. |
| `inicio` | TIMESTAMP | Obrigatório. |
| `duracao_minutos` | INTEGER | Obrigatório e maior que zero. |
| `responsavel` | VARCHAR(150) | Obrigatório. |

A tabela é independente das demais entidades, sem chaves estrangeiras, pois o módulo não exige relacionamentos com inscrições ou eventos. A duração é armazenada em minutos e o início inclui data e horário. O limite de 150 caracteres foi adotado para os campos textuais.

A restrição `CHECK (duracao_minutos > 0)` protege a integridade dos dados no banco. As validações de textos vazios ou compostos apenas por espaços são realizadas no Model Java.

## 5. Rotas implementadas

| Método | Rota | Finalidade |
|---|---|---|
| GET | `/modulos/agenda` | Exibir a listagem. |
| GET | `/modulos/agenda/novo` | Exibir o formulário de cadastro e a listagem. |
| POST | `/modulos/agenda` | Validar e salvar uma atividade. |

O método `findAllByOrderByInicioAscIdAsc()` do Repository realiza a ordenação das atividades. Após um cadastro válido, o Controller redireciona para a listagem e disponibiliza uma mensagem de sucesso. Quando há erros de validação, retorna à página da agenda com o formulário aberto.

## 6. Interface e validações

O cadastro e a listagem utilizam o mesmo arquivo `agenda.html`. O atributo `mostrarFormulario`, enviado pelo Controller, determina se o formulário será exibido. O CSS específico reutiliza as variáveis de cores do projeto-base, sem substituir o `style.css` original.

Os campos título, início, duração e responsável são obrigatórios. O título e o responsável não podem conter apenas espaços e possuem limite de 150 caracteres. A duração deve ser um número inteiro positivo.

As validações são realizadas no HTML e no back-end, com restrições adicionais no banco de dados.

## 7. Instruções de integração

Branch: `feature/03-agenda-da-masterclass`.

1. Conferir se todos os arquivos do módulo foram commitados na branch do grupo e enviados ao GitHub.
2. Verificar a compatibilidade com a versão coletiva mais recente e revisar o Pull Request antes do merge.
3. Preservar os arquivos e funcionalidades dos demais grupos. A implementação não prevê alterações no `HomeController.java`, `Inscricao.java`, `index.html`, `style.css`, `pom.xml`, `application.properties` ou nas migrações V1 e V2.
4. Com a aplicação coletiva encerrada, preservar uma cópia consistente do código e do banco H2 antes da integração.
5. Conferir o histórico de migrações Flyway. A V5 deve ser aplicada conforme a sequência definida pelo professor. Se uma versão posterior já tiver sido aplicada ao banco coletivo, combinar o procedimento de regularização com o responsável pela integração antes de iniciar a aplicação. Não alterar scripts já aplicados, apagar o banco coletivo ou modificar o histórico de migrações por conta própria.
6. Integrar os arquivos do grupo por Pull Request e iniciar a aplicação com `./mvnw spring-boot:run` (Linux/macOS) ou `.\mvnw.cmd spring-boot:run` (Windows).
7. Executar os cenários descritos em `TESTES.md`. Se a integração falhar, seguir o procedimento de recuperação do professor, preservando tanto o código quanto o banco.

Não incluir a pasta `data` nem arquivos locais do banco no commit. O módulo utiliza as dependências existentes no projeto-base.

## 8. Acesso à funcionalidade

Com a aplicação em execução:

- Agenda: http://localhost:8080/modulos/agenda
- Formulário: http://localhost:8080/modulos/agenda/novo

O acesso é realizado diretamente pelas rotas do módulo. A inclusão de um link na página inicial compartilhada deve ser combinada com os demais grupos.
