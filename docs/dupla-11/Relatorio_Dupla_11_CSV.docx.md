# **Relatório CSV de inscrições**

DevStart Academy · Projeto Integrador de Programação Web · Dupla 11 · Migração V13

Integrantes: Mateus Corrêa  e  Matheus Augusto

Branch: feature/11-relatorio-csv-de-inscricoes

# **1\. Objetivo**

Implementar, no projeto DevStart Academy (Spring Boot, Thymeleaf, Spring Data JPA, H2 e Flyway), um relatório de inscrições que permite filtrar os participantes por nível e por opção de certificado, exportar o resultado para um arquivo CSV e registrar o histórico de exportações. A funcionalidade é independente dos módulos das demais duplas.

# **2\. Rotas obrigatórias**

| Rota | Parâmetros | Descrição |
| :---- | :---- | :---- |
| GET /modulos/relatorios | nivel e certificado (opcionais) | Exibe a tela com os filtros, a prévia do resultado, o botão de exportar e o histórico das últimas 10 exportações. |
| GET /modulos/relatorios/csv | nivel e certificado (opcionais) | Baixa o arquivo inscricoes.csv com os mesmos filtros da tela e registra a exportação no histórico. |

Valores aceitos: nivel \= iniciante, basico ou intermediario (vazio \= todos); certificado \= sim ou nao (vazio \= todos).

# **3\. Migração Flyway V13 e justificativa**

db/migration/V13\_\_criar\_tabela\_historico\_exportacao.sql

Para registrar o histórico de exportações foi criada a tabela historico\_exportacao, com as colunas: id, filtro\_nivel, filtro\_certificado, total\_registros e data\_exportacao (preenchida automaticamente com a data/hora atual). Também foi criado um índice sobre data\_exportacao para a consulta das exportações mais recentes.

A decisão de criar uma tabela nova, em vez de alterar a tabela compartilhada inscricao, foi tomada para não gerar impacto nas demais duplas:

* a tabela inscricao e a entidade Inscricao permanecem intactas, preservando os contratos compartilhados;

* cada registro descreve uma exportação (um conjunto de filtros e um total de linhas), e não uma inscrição específica, por isso não há chave estrangeira;

* o histórico fica completo e rastreável: cada exportação gera uma nova linha, sem sobrescrever as anteriores.

# **4\. Arquivos criados**

| Camada | Arquivo | Finalidade |
| :---- | :---- | :---- |
| Migração | db/migration/V13\_\_criar\_tabela\_historico\_exportacao.sql | Cria a tabela historico\_exportacao e o índice por data. |
| Model | model/HistoricoExportacao.java | Entidade JPA do histórico de exportações (filtros, total e data/hora). |
| Repository | repository/RelatorioInscricaoRepository.java | Consultas filtradas de Inscricao por nível e certificado, sem alterar o InscricaoRepository compartilhado. |
| Repository | repository/HistoricoExportacaoRepository.java | Salva e consulta as últimas 10 exportações. |
| Service | service/RelatorioInscricaoService.java | Aplica os filtros, gera o CSV (UTF-8, escape de caracteres especiais) e registra o histórico. |
| Controller | controller/RelatorioInscricaoController.java | Rotas GET /modulos/relatorios e GET /modulos/relatorios/csv. |
| Template | templates/modulos/relatorios/index.html | Interface Thymeleaf: filtros, prévia, botão de exportar e histórico. |
| CSS | static/css/relatorios.css | Estilos próprios do módulo, reaproveitando as variáveis do style.css. |
| Testes | RelatorioCsvTests.java | Testes automatizados: funcional e de validação/exceção. |

Arquivos compartilhados alterados: nenhum. Inscricao.java, InscricaoRepository.java, HomeController.java, index.html, inscricoes.html, style.css, script.js, application.properties, pom.xml e as migrações já existentes foram mantidos sem modificação.

# **5\. Como o CSV é gerado**

* Cabeçalho: ID;Nome;E-mail;Telefone;Nível;Certificado.

* Separador de colunas: ponto e vírgula (;), padrão usado pelo Excel em português; quebra de linha CRLF.

* Codificação UTF-8 com BOM no início do arquivo, para que o Excel exiba corretamente acentos como “Nível” e “José”. O cabeçalho HTTP informa text/csv; charset=UTF-8.

* Escape: valores que contenham ponto e vírgula, vírgula, aspas ou quebra de linha são colocados entre aspas, e as aspas internas são duplicadas (padrão RFC 4180). Exemplo: Silva; Ana "Nana" vira "Silva; Ana ""Nana""".

* Filtro sem resultados: a tela exibe a mensagem “Nenhuma inscrição encontrada para os filtros selecionados” e o arquivo exportado contém apenas o cabeçalho (arquivo consistente). A exportação é registrada com 0 linhas.

* Histórico: a cada exportação são gravados o nível filtrado, a opção de certificado, o total de linhas exportadas e a data/hora.

# **6\. Observação sobre o Flyway**

As migrações das demais duplas (V3 a V12) chegam pela branch main em ordem. Caso a aplicação não suba após atualizar a branch com a main, por erro de histórico do Flyway, deve-se parar a aplicação, apagar a pasta data/ (não versionada) e executá-la novamente; o banco é recriado do zero pelas migrações.