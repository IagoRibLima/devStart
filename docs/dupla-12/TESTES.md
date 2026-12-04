# Roteiro de testes — Equipe 12 (Registro de Dúvidas)

Todos os exemplos usam **exclusivamente dados fictícios**.

## Testes automatizados

    ./mvnw test

No Windows: `.\mvnw.cmd test`

A classe `DuvidaTests` usa um banco H2 **em memória** (não altera a pasta `data/`) com as migrações Flyway e cobre:

| Cenário | Teste |
|---|---|
| Abrir formulário | `deveAbrirFormularioDeNovaDuvida` |
| Registrar dúvida e ver na listagem (funcional) | `deveRegistrarDuvidaDeParticipanteExistenteEExibirNaListagem` |
| E-mail ignora maiúsculas e espaços | `deveEncontrarParticipanteIgnorandoMaiusculasEEspacos` |
| Marcar como respondida (funcional) | `deveMarcarDuvidaComoRespondidaEAtualizarListagem` |
| Texto vazio | `naoDevePermitirDuvidaComTextoVazio` |
| Texto acima de 500 caracteres | `naoDevePermitirDuvidaComTextoMaiorQueLimite` |
| E-mail em branco | `naoDevePermitirDuvidaSemEmail` |
| Participante inexistente | `naoDeveRegistrarDuvidaParaParticipanteInexistente` |
| Responder dúvida já respondida | `naoDeveResponderNovamenteDuvidaJaRespondida` |
| Responder dúvida inexistente | `deveTratarRespostaDeDuvidaInexistente` |

## 1. Teste funcional — cadastrar dúvida e marcar como respondida

### Pré-condição
1. Subir a aplicação: `./mvnw spring-boot:run`.
2. Em `http://localhost:8080/`, cadastrar um participante fictício:
   - Nome: `Lucas Almeida`
   - E-mail: `lucas.almeida@exemplo.com`

### Passos
1. Abrir `http://localhost:8080/modulos/duvidas/nova`.
2. Digitar o e-mail `lucas.almeida@exemplo.com` e a dúvida `A masterclass será gravada?`.
3. Clicar em **Enviar dúvida**.
4. Na listagem, conferir a nova linha e clicar em **Marcar como respondida**.

### Resultado esperado
- Após o envio, redireciona para `/modulos/duvidas` com a mensagem "Dúvida registrada com sucesso.".
- A dúvida aparece com a situação **Pendente**, o nome do participante e a data/hora.
- Após clicar em responder, aparece "Dúvida marcada como respondida.", a situação muda para **Respondida** e o botão
  desaparece da linha.
- No H2 Console, `SELECT * FROM duvida;` mostra `respondida = TRUE`.

## 2. Testes de validação e exceção

### Cenário A — texto vazio (manual)
1. Em `/modulos/duvidas/nova`, informar um e-mail cadastrado e deixar o texto em branco (ou só com espaços).
2. Enviar.

**Esperado:** o formulário volta com o aviso "Informe o texto da dúvida.", o e-mail continua preenchido e **nenhuma
linha** é criada na tabela `duvida`.

### Cenário B — e-mail não cadastrado (manual)
1. Em `/modulos/duvidas/nova`, informar `ninguem@exemplo.com` e um texto válido.
2. Enviar.

**Esperado:** o formulário volta com "Participante não encontrado. Confira o e-mail informado." e nada é gravado.

### Cenário C — responder uma dúvida já respondida (automatizado)
Coberto por `naoDeveResponderNovamenteDuvidaJaRespondida`. Para reproduzir à mão: abrir `/modulos/duvidas` em duas abas,
responder a dúvida na primeira e clicar no botão da segunda.

**Esperado:** a listagem exibe "Esta dúvida já foi respondida." e o registro permanece inalterado.

### Cenário D — responder uma dúvida inexistente (automatizado)
Coberto por `deveTratarRespostaDeDuvidaInexistente` (`POST /duvidas/99999/responder`).

**Esperado:** redireciona para a listagem com "Dúvida não encontrada.", sem a tela de erro padrão do Spring.