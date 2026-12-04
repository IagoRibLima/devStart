# Dupla 03 — Roteiro de testes da Agenda da Masterclass

## 1. Preparação

- Utilizar a aplicação local de desenvolvimento ou uma base de testes autorizada.
- Utilizar exclusivamente dados fictícios.
- Iniciar a aplicação com `.\mvnw.cmd spring-boot:run` no Windows.
- Acessar http://localhost:8080/modulos/agenda.
- Conferir se a migração V5 foi aplicada e se a aplicação iniciou sem erros.

Os resultados a seguir são os resultados esperados. A execução e a confirmação deverão ser realizadas pela dupla.

## 2. Teste funcional — Cadastro

**Objetivo:** verificar se uma atividade válida é cadastrada e exibida na agenda.

1. Acessar `/modulos/agenda`.
2. Clicar em **Nova atividade**.
3. Preencher os campos:

   | Campo | Valor |
   |---|---|
   | Título | Abertura da Masterclass |
   | Início | 10/12/2026 às 19:00 |
   | Duração | 30 minutos |
   | Responsável | Equipe A |

4. Clicar em **Cadastrar atividade**.

**Resultado esperado:** redirecionamento para a agenda, mensagem de sucesso e exibição da atividade cadastrada.

## 3. Teste funcional — Ordenação

**Objetivo:** verificar se a listagem é ordenada pelo início da atividade, independentemente da ordem de cadastro.

Cadastrar as atividades abaixo na ordem indicada, utilizando a data 10/12/2026 em todas:

| Ordem de cadastro | Título | Horário | Duração (min) | Responsável |
|---|---|---|---|---|
| 1 | Encerramento | 21:00 | 15 | Equipe C |
| 2 | Abertura | 19:00 | 30 | Equipe A |
| 3 | Introdução ao Java | 19:30 | 60 | Equipe B |

**Resultado esperado:** entre as três novas atividades, Abertura deve aparecer antes de Introdução ao Java, que deve aparecer antes de Encerramento. Registros anteriores podem aparecer intercalados conforme o horário de início.

## 4. Testes de validação

Para cada cenário, acessar `/modulos/agenda/novo`, preencher os demais campos corretamente e tentar cadastrar a atividade com o valor inválido indicado.

| Cenário | Entrada inválida | Resultado esperado |
|---|---|---|
| Duração zero | `0` | Cadastro rejeitado. |
| Duração negativa | `-10` | Cadastro rejeitado. |
| Título vazio | Campo em branco | Cadastro rejeitado. |
| Título com espaços | Apenas espaços | Cadastro rejeitado pelo back-end. |
| Responsável vazio | Campo em branco | Cadastro rejeitado. |
| Início vazio | Data e horário não informados | Cadastro rejeitado. |

As restrições `required` e `min="1"` do HTML podem impedir o envio diretamente no navegador. O cenário de título contendo apenas espaços e os testes automatizados permitem verificar também as validações do Java.

**Resultado esperado em todos os cenários:** nenhum registro inválido deve ser salvo no banco. Quando a requisição inválida chegar ao Controller, a página deve retornar com o formulário e as mensagens de validação.

## 5. Teste de persistência

1. Cadastrar uma atividade válida.
2. Encerrar a aplicação com `Ctrl + C`.
3. Iniciar novamente a aplicação, sem apagar ou mover o banco local.
4. Acessar `/modulos/agenda`.

**Resultado esperado:** a atividade cadastrada permanece na listagem.

## 6. Verificação no banco de dados

Com a aplicação em execução, acessar http://localhost:8080/h2-console, conectar ao banco H2 configurado no projeto e executar:

```sql
SELECT * FROM atividade_agenda
ORDER BY inicio ASC, id ASC;
```

**Resultado esperado:** as atividades válidas estão armazenadas, ordenadas pelo início, e não existem registros criados pelos cenários inválidos.

## 7. Testes automatizados

Arquivo: `src/test/java/br/edu/fatec/devstart/AgendaControllerTests.java`.

Com a aplicação parada, executar no PowerShell:

```powershell
.\mvnw.cmd "-Dtest=AgendaControllerTests" test
```

| Método de teste | Objetivo |
|---|---|
| `deveCadastrarAtividade()` | Confirmar cadastro válido e redirecionamento. |
| `deveRejeitarDuracaoZero()` | Confirmar erro de validação e ausência de registro inválido. |
| `deveRejeitarTituloVazio()` | Confirmar erro de validação e ausência de registro inválido. |

Os testes utilizam um banco H2 em memória, separado do banco local de desenvolvimento.

**Resultado esperado:** `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` e `BUILD SUCCESS`.

Para verificar também os demais testes do projeto:

```powershell
.\mvnw.cmd test
```

## 8. Roteiro resumido para apresentação

1. Apresentar a agenda e o formulário de cadastro.
2. Cadastrar uma atividade válida e mostrar a confirmação.
3. Cadastrar outra atividade com horário anterior e demonstrar a ordenação.
4. Tentar cadastrar uma atividade com duração zero ou título vazio e demonstrar a rejeição.
5. Mostrar os registros no H2 ou o resultado dos testes automatizados, conforme o tempo disponível.

A integração será considerada validada após a confirmação dos resultados esperados e do funcionamento das funcionalidades anteriores do sistema.
