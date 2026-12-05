# Equipe 12 — Registro de Dúvidas (V14)

## 1. Justificativa da migração Flyway (`V14`)

Arquivo: `src/main/resources/db/migration/V14__criar_tabela_duvidas.sql`

Para registrar as dúvidas dos participantes foi criada a tabela `duvida`, ligada à tabela `inscricao` por chave
estrangeira (`inscricao_id -> inscricao.id`). A tabela `inscricao` **não foi alterada**.

Colunas:
- `id`: chave primária gerada automaticamente.
- `inscricao_id`: participante que fez a pergunta (obrigatório, FK).
- `texto`: texto da dúvida (até 500 caracteres, obrigatório).
- `respondida`: indica se a dúvida já foi respondida (obrigatório; começa como falso).
- `data_hora_criacao`: data e hora do registro (obrigatório).

Relacionamento: um participante pode fazer várias dúvidas (N:1 de `duvida` para `inscricao`).

Impacto nas demais equipes: nenhum. Nenhuma coluna foi adicionada em tabela compartilhada, e as demais duplas não
precisam alterar seus módulos.

## 2. Arquivos criados

| Camada | Arquivo | Finalidade |
|---|---|---|
| Migração | `db/migration/V14__criar_tabela_duvidas.sql` | Cria a tabela `duvida` e a FK para `inscricao` |
| Model | `model/Duvida.java` | Entidade JPA com `@ManyToOne` para `Inscricao` |
| Repository | `repository/DuvidaRepository.java` | Persistência das dúvidas e busca do participante por e-mail |
| Controller | `controller/DuvidaController.java` | Rotas do módulo, validações e tratamento de erros |
| Template | `templates/modulos/duvidas/duvida.html` | Listagem das dúvidas e ação de responder |
| Template | `templates/modulos/duvidas/nova-duvida.html` | Formulário de nova dúvida |
| CSS | `static/css/duvidas.css` | Estilos do módulo, reaproveitando `style.css` |
| JavaScript | `static/js/duvidas.js` | Contador de caracteres e prevenção de envio duplicado |
| Testes | `src/test/java/br/edu/fatec/devstart/DuvidaTests.java` | 10 testes automatizados (funcionais e de exceção) |
| Documentação | `docs/dupla-12/ALTERACOES.md` e `TESTES.md` | Registro das decisões e roteiro de testes |

## 3. Rotas (contrato)

| Método | Rota | O que faz |
|---|---|---|
| GET | `/modulos/duvidas` | Lista as dúvidas |
| GET | `/modulos/duvidas/nova` | Abre o formulário |
| POST | `/modulos/duvidas` | Registra a dúvida |
| POST | `/modulos/duvidas/{id}/responder` | Marca a dúvida como respondida |

## 4. Decisões de projeto

- **Participante identificado pelo e-mail cadastrado.** O formulário recebe o e-mail e localiza a inscrição
  correspondente (sem diferenciar maiúsculas/minúsculas e ignorando espaços nas pontas). Isso evita listar nome e
  e-mail de todos os inscritos na página. Se houver e-mails repetidos na tabela `inscricao`, usa-se a inscrição mais
  antiga.
- **Consulta no próprio repositório do módulo.** A busca por e-mail foi implementada em `DuvidaRepository` (consulta
  JPQL sobre `Inscricao`), para não alterar o `InscricaoRepository`, que é arquivo compartilhado.
- **Respostas por redirecionamento.** Após registrar ou responder, o sistema redireciona para `/modulos/duvidas` com mensagem
  (flash), evitando reenvio do formulário ao atualizar a página.

## 5. Regras de validação e tratamento de erros

- E-mail vazio: o formulário é reexibido com "Informe o e-mail do participante.".
- E-mail não cadastrado: reexibe com "Participante não encontrado. Confira o e-mail informado.".
- Texto vazio ou só com espaços: reexibe com "Informe o texto da dúvida."; nada é gravado.
- Texto acima de 500 caracteres: reexibe com aviso; nada é gravado.
- Responder dúvida inexistente: redireciona para a listagem com "Dúvida não encontrada.".
- Responder dúvida já respondida: redireciona com "Esta dúvida já foi respondida." e não altera o registro.

Nos erros de formulário, o e-mail e o texto digitados são devolvidos ao campo.

## 6. Limitações conhecidas

- O escopo da atividade não inclui autenticação. Por isso o sistema **não consegue garantir** que quem registra a
  dúvida é de fato o participante cujo e-mail foi informado. Em um sistema real, o participante seria obtido da sessão
  autenticada, e não de um campo do formulário.

## 7. Arquivos compartilhados

**Nenhum arquivo compartilhado foi alterado** (`Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`,
`index.html`, `inscricoes.html`, `style.css`, `script.js`, `application.properties`, `pom.xml`, `V1__` e `V2__`).
O módulo apenas **lê** a tabela `inscricao` para localizar o participante.

## 8. Instruções de integração

1. Parar a aplicação e preservar uma cópia da pasta `data/`.
2. Copiar os arquivos da tabela da seção 2 para as mesmas pastas do projeto coletivo.
3. Conferir que a migração se chama `V14__criar_tabela_duvidas.sql` (V maiúsculo).
4. Rodar `./mvnw test` e depois `./mvnw spring-boot:run`.
5. Acessar `http://localhost:8080/modulos/duvidas` e executar o roteiro do `TESTES.md`.

Observação sobre o Flyway: a `V14` só deve ser aplicada depois das migrações `V3` a `V13`. Se o banco coletivo ainda não
as tiver, o Flyway pode reclamar de ordem. Nesse caso, parar a aplicação e apagar a pasta `data/` para recriar o banco
do zero.