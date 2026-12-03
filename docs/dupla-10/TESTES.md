# Dupla 10 — Roteiro de testes

Todos os exemplos usam somente dados fictícios.

## Testes automatizados

Com a aplicação parada, no PowerShell:

```powershell
.\mvnw.cmd test
```

A classe `IndicadoresTests` usa H2 em memória (`devstart_indicadores_test`), separado do banco local, e verifica:

| Teste | O que conferem |
|---|---|
| `deveMostrarIndicadoresCalculados` | GET mostra a página e os números corretos para 3 inscrições fictícias |
| `deveSalvarRetratoDosIndicadores` | POST salva uma linha com os números e a data |
| `naoDeveSalvarQuandoNaoHaInscricoes` | POST sem inscrição mostra erro e não grava nada |

Resultado esperado: `BUILD SUCCESS`, com os testes da dupla 10 e os demais testes do projeto passando.

## Teste funcional

1. Suba a aplicação:

```powershell
.\mvnw.cmd spring-boot:run
```

2. Em `http://localhost:8080/`, cadastre três participantes fictícios:

| Nome | E-mail | Nível | Aceita certificado |
|---|---|---|---|
| Ana Souza | ana.souza@exemplo.com | Nunca escrevi uma linha de código | sim |
| Bruno Lima | bruno.lima@exemplo.com | Conheço o básico de lógica, sem projetos | não |
| Carla Diaz | carla.diaz@exemplo.com | Já consigo criar páginas simples | sim |

3. Acesse `http://localhost:8080/modulos/indicadores`.

**Resultado esperado:** 3 inscrições, 1 iniciante, 1 básico, 1 intermediário, 2 que aceitam certificado e 67% no card de percentual. O histórico aparece vazio.

4. Clique em **Salvar indicadores**.

**Resultado esperado:** volta para o painel com a mensagem verde "Indicadores salvos com sucesso." e o histórico passa a ter 1 linha com os mesmos números e a data/hora do clique.

5. Cadastre mais uma inscrição, recarregue o painel (números mudam) e clique em salvar de novo.

**Resultado esperado:** o histórico agora tem 2 linhas, a mais recente primeiro.

## Teste de validação / exceção

Para testar sem apagar o banco local, use um banco vazio: pare a aplicação, apague a pasta `data/` com a aplicação parada e suba de novo (isso recria o banco pelas migrações — não faça isso em banco de dados de outra pessoa).

1. Com o banco vazio, acesse `http://localhost:8080/modulos/indicadores`.

**Resultado esperado:** todos os números em zero e percentual 0%, sem erro de divisão por zero.

2. Clique em **Salvar indicadores** sem ter nenhuma inscrição.

**Resultado esperado:** volta para o painel com a mensagem vermelha "Não tem inscrição cadastrada. Nada foi salvo." e o histórico continua vazio.

3. Verificação no H2 Console (`http://localhost:8080/h2-console`, JDBC `jdbc:h2:file:./data/devstartdb_migracoes`, usuário `sa`, senha em branco):

```sql
SELECT * FROM indicador_salvo ORDER BY data_salvamento DESC, id DESC;
```

**Resultado esperado:** só aparecem as linhas dos cliques em que existia inscrição; nenhuma linha do clique com banco vazio.

## Roteiro resumido para apresentação

1. Abrir o painel e mostrar os cards com os números calculados a partir das inscrições.
2. Clicar em salvar e mostrar a linha nova no histórico.
3. Cadastrar outra inscrição, recarregar e mostrar os números mudando.
4. Com banco vazio, tentar salvar e mostrar a mensagem de erro e o histórico vazio.
5. Rodar `.\mvnw.cmd test` e mostrar os três testes da dupla passando.
