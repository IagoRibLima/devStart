# TESTES.md — Dupla 01 · Localizador de Inscrições

## Pré-condição
Ter uma inscrição com nome "Maria Oliveira" cadastrada.

## Teste funcional — busca por nome
1. Acessar `/modulos/pesquisa`.
2. Digitar "Maria" e pesquisar.
3. Esperado: tabela com a inscrição de Maria; termo registrado no histórico.

## Teste de validação/exceção
1. Pesquisar um termo sem correspondência (ex.: "Inexistente").
   - Esperado: mensagem "Nenhuma inscrição encontrada...", sem erro.
2. Enviar o formulário com o campo vazio.
   - Esperado: redireciona para `/modulos/pesquisa` com a mensagem "Informe um nome ou e-mail para pesquisar.", sem erro 500.

## Teste automatizado
```
./mvnw -Dtest=PesquisaControllerTest test
```
