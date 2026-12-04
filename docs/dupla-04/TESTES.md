# Roteiro de Testes — Dupla 04 (Controle de Presença)

Todos os exemplos abaixo utilizam **exclusivamente dados fictícios**.

## Execução dos testes automatizados

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

A classe `PresencaControleTests` executa contra um banco H2 em memória (`devstart_presenca_test`) com as migrações Flyway e validação de schema do Hibernate (`ddl-auto=validate`).

---

## 1. Teste Funcional — Marcar inscrição como presente e conferir a listagem

### Pré-condição
1. Subir a aplicação (`./mvnw spring-boot:run`).
2. Em `http://localhost:8080/`, cadastrar dois participantes fictícios:
   - `Lucas Almeida` — `lucas.almeida@exemplo.com`
   - `Maria Souza` — `maria.souza@exemplo.com`

### Passos
1. Acessar `http://localhost:8080/modulos/presencas` (`GET`).
2. Conferir os totais: 2 inscritos, 0 presentes, 2 ausentes. Os dois aparecem na tabela de **Ausentes**.
3. Na linha de Lucas Almeida, clicar em **Marcar presente** (`POST /modulos/presencas/{inscricaoId}`).

### Resultado esperado
- Redirecionamento para `/modulos/presencas` com alerta verde: *"Presença de Lucas Almeida registrada com sucesso."*
- Totais: 2 inscritos, 1 presente, 1 ausente.
- Lucas Almeida some da tabela de **Ausentes** e aparece em **Presentes** com data/hora da confirmação. Maria Souza continua em **Ausentes**.
- No H2 Console, `SELECT * FROM presenca;` mostra uma linha com o `inscricao_id` de Lucas.

---

## 2. Testes de Validação e Exceção

### Cenário A — Registro duplicado
1. Com Lucas já presente, enviar novamente a presença dele (repetir o `POST /modulos/presencas/{id}`, por exemplo reenviando a requisição pelo navegador ou por `curl -X POST`).

**Resultado esperado:**
- Redirecionamento para `/modulos/presencas` com alerta vermelho: *"A presença de Lucas Almeida já foi registrada. Nenhum novo registro foi criado."*
- A tabela `presenca` continua com **uma única linha** para a inscrição. A constraint `UNIQUE (inscricao_id)` garante isso mesmo contra envios simultâneos.

### Cenário B — Inscrição inexistente
1. Enviar `POST http://localhost:8080/modulos/presencas/99999` (por exemplo, `curl -X POST`).

**Resultado esperado:**
- Resposta HTTP `404 Not Found` com página estilizada: *"Inscrição não encontrada"* e a mensagem *"Não encontramos nenhuma inscrição cadastrada com o ID 99999. Nenhuma presença foi registrada."*
- Nenhuma linha é criada em `presenca`.

### Cenário C — ID não numérico
1. Enviar `POST http://localhost:8080/modulos/presencas/abc`.

**Resultado esperado:**
- Resposta HTTP `400 Bad Request` com página amigável *"Identificador inválido"*, sem exceção não tratada.
