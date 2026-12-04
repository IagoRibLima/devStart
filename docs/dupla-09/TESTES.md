# Roteiro de testes · Dupla 09 · Lista de interesses

Use **somente dados fictícios**.

## Testes automatizados

```bash
./mvnw test          # Windows: .\mvnw.cmd test
```

A classe `ListaInteressesTests` roda num H2 em memória próprio, com as migrações aplicadas do zero e
`ddl-auto=validate` conferindo a entidade contra a tabela. Cenários cobertos:

| Teste | O que confere |
|---|---|
| `paginaSemRegistrosMostraAsQuatroTrilhasZeradas` | página abre sem dados, quatro trilhas com 0 e 0% |
| `registraTrilhaEAtualizaContagens` | **funcional**: registra Backend e a contagem vira 1 (100%) |
| `contaVariasInscricoesPorTrilha` | a página mostra 2 em Dados, 1 em Frontend, 0 nas demais |
| `registrarDeNovoTrocaATrilhaSemDuplicar` | trocar a trilha não cria segundo registro |
| `repetirAMesmaTrilhaNaoAlteraNada` | enviar a mesma trilha de novo não muda nada |
| `rejeitaTrilhaDesconhecida` | **validação**: `MOBILE` → 400, nada gravado |
| `rejeitaInscricaoInexistente` | **exceção**: ID 99999 → 404, nada gravado |
| `rejeitaCamposVaziosOuIdNaoNumerico` | campos vazios / `abc` → 400 |
| `rejeitaTrilhaMuitoLongaSemRepetirOTextoNaResposta` | trilha com 20 mil caracteres → 400, resposta não cresce |
| `rejeitaIdComMaisDe18Digitos` | ID longo demais → 400 "Inscrição inválida" |
| `aceitaTrilhaComEspacosEMinusculas` | ` outras ` com espaços e minúsculas é aceita |
| `enviosSimultaneosNaMesmaInscricaoRespondemConflito` | dois envios ao mesmo tempo → 409, sem erro 500 e sem duplicar |
| `paginaSemInscricoesOfereceLinkParaInscrever` | sem inscrições, mostra link para o formulário de inscrição |
| `rotaComBarraFinalTambemResponde` | `/modulos/interesses/` também abre a página |
| `mensagemDeSucessoApareceDepoisDoRedirect` | a mensagem verde aparece depois do redirect |
| `erroDeValidacaoMantemTotaisELista` | com erro, a página continua mostrando totais e lista |
| `trocarDeTrilhaAtualizaADataDoRegistro` | trocar a trilha atualiza `data_registro` |
| `listaMostraOsRegistrosMaisRecentesPrimeiro` | ordem da tabela: mais recente primeiro |
| `excluirInscricaoRemoveOInteresse` | `ON DELETE CASCADE` não deixa interesse órfão |
| `bancoRecusaTrilhaForaDaListaESegundoInteresseNaMesmaInscricao` | `CHECK` e `UNIQUE` da V11 valem mesmo gravando direto no banco |
| `conversaoDeTextoParaTrilha` | conversão de texto para trilha (maiúsculas, espaços, nulo, inválido) |

O teste de envios simultâneos usa `@MockitoSpyBean` no `InteresseRepository` para fazer a consulta devolver
"nenhum interesse" mesmo já existindo um, que é o que acontece quando dois envios chegam juntos.

## Demonstração ao vivo

Pré-condição: aplicação rodando (`./mvnw spring-boot:run`) e duas inscrições fictícias feitas em
`http://localhost:8080/`, por exemplo `Maria Ficticia` e `Joao Ficticio`. Os IDs `#1` e `#2` abaixo supõem
um banco novo; se o banco já tiver dados, use os IDs mostrados em `/inscricoes`.

> No Windows use `curl.exe` (como nos comandos abaixo): no PowerShell, `curl` sozinho é um apelido do
> `Invoke-WebRequest` e não aceita `-i`, `-X` e `-d`.

### 1. Teste funcional: registrar trilha e ver contagens

1. Abrir `http://localhost:8080/modulos/interesses`. As quatro trilhas aparecem com **0**.
2. Selecionar `#1 · Maria Ficticia`, marcar **Backend** e clicar em **Registrar interesse**.
3. **Esperado:** alerta verde "Interesse em Backend registrado para a inscrição #1."; Backend com **1 (100%)**;
   a tabela "Interesses registrados" mostra Maria com o selo Backend.
4. Selecionar `#2 · Joao Ficticio`, marcar **Dados** e registrar.
5. **Esperado:** Backend 1 (50%), Dados 1 (50%), total "2 inscrições".
6. (Opcional) Registrar Maria de novo em **Frontend**: a mensagem diz que a trilha foi alterada, Backend volta
   a 0 e o total continua 2.
7. Conferir no H2 Console: `SELECT * FROM interesse;`

### 2. Teste de validação: trilha desconhecida

O formulário só oferece as quatro opções, então a trilha inválida precisa ser enviada à mão. Opções:

- No navegador: F12 → aba Elements → trocar o `value` de um dos rádios para `MOBILE`, marcá-lo e enviar.
- Ou pelo terminal:

  ```bash
  curl.exe -i -X POST http://localhost:8080/modulos/interesses -d "inscricaoId=1&trilha=MOBILE"
  ```

**Esperado:** HTTP **400**, alerta vermelho "Trilha desconhecida: MOBILE. Escolha Frontend, Backend, Dados
ou Outras." e os totais continuam iguais.

### 3. Teste de exceção: inscrição inexistente

```bash
curl.exe -i -X POST http://localhost:8080/modulos/interesses -d "inscricaoId=99999&trilha=BACKEND"
```

(ou trocar o `value` de uma opção do select para `99999` pelo F12)

**Esperado:** HTTP **404**, mensagem "Não existe inscrição com o ID 99999. Nenhum interesse foi registrado."
e nada é gravado em `interesse`.

### 4. Extra: envio sem escolher nada

Clicar em **Registrar interesse** sem selecionar inscrição nem trilha.
**Esperado:** HTTP 400, "Selecione a inscrição" e "Selecione uma trilha de interesse" abaixo dos campos.
