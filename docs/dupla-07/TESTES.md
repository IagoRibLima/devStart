# Dupla 07 - Roteiro de testes

Subir a aplicação com `.\mvnw.cmd spring-boot:run` (ou `./mvnw spring-boot:run` no Linux/Mac) e abrir http://localhost:8080/modulos/comunicados

## Teste funcional: criar, publicar e aparecer na lista

1. Clicar em "Novo comunicado"
2. Preencher:
   - Título: `Aula começa às 20h`
   - Mensagem: `O link da sala será liberado 10 minutos antes.`
   - Deixar marcado "Publicar agora"
3. Clicar em "Salvar comunicado"
4. Esperado: volta pra lista com "Comunicado publicado com sucesso." e o aviso aparece em cima, com data e hora

## Teste de validação 1: título vazio

1. Abrir "Novo comunicado"
2. Deixar o título vazio (ou só com espaço) e escrever qualquer coisa na mensagem
3. Clicar em "Salvar comunicado"
4. Esperado: continua no formulário com "Informe o título do comunicado" embaixo do campo, e nada é salvo

## Teste de validação 2: desativado não aparece na lista pública

1. Na lista, clicar em "Gerenciar"
2. Clicar em "Desativar" no aviso do primeiro teste (a situação muda pra "Desativado")
3. Clicar em "Ver lista pública": o aviso não aparece mais
4. Voltar no "Gerenciar" e clicar em "Ativar": ele volta pra lista

## Outros casos

- Salvar sem marcar "Publicar agora": salva desativado e só aparece no "Gerenciar"
- ID que não existe (`POST /modulos/comunicados/9999/alternar`): mostra "Comunicado não encontrado"
- ID com letra (`POST /modulos/comunicados/abc/alternar`): mostra "Identificador inválido"
- Sem nenhum comunicado: aparece "Nenhum comunicado publicado no momento."

## Testes automatizados

`.\mvnw.cmd test` roda a classe `ComunicadoTests`, com 10 testes.