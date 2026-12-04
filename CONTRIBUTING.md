# Como contribuir

São 12 equipes trabalhando no mesmo repositório (as duplas 01 a 11 e a equipe 12, individual). Estas regras
existem para evitar conflitos e para que os PRs sejam aprovados rápido. **Leia antes de começar.**

## Resumo

1. A `main` é protegida: **ninguém faz push direto**. Tudo entra por Pull Request, depois da revisão do responsável pela integração.
2. Cada dupla trabalha **somente na sua branch** e cria **somente a sua migração** (tabela abaixo).
3. Atualize sua branch com a `main` **com frequência**.
4. Prefira **PRs pequenos**: primeiro a migração, depois o restante da funcionalidade.

## Branch, migração e rotas de cada dupla

| Dupla | Funcionalidade | Branch | Migração | Rotas obrigatórias |
|---|---|---|---|---|
| 01 | Localizador de inscrições | `feature/01-localizador-de-inscricoes` | `V3__` | `GET /modulos/pesquisa` · `GET /modulos/pesquisa/resultados` |
| 02 | Edição cadastral com auditoria | `feature/02-edicao-cadastral-com-auditoria` | `V4__` | `GET` e `POST /modulos/cadastros/{id}/editar` |
| 03 | Agenda da masterclass | `feature/03-agenda-da-masterclass` | `V5__` | `GET /modulos/agenda` · `GET /modulos/agenda/novo` · `POST /modulos/agenda` |
| 04 | Controle de presença | `feature/04-controle-de-presenca` | `V6__` | `GET /modulos/presencas` · `POST /modulos/presencas/{inscricaoId}` |
| 05 | Emissão de certificado | `feature/05-emissao-de-certificado` | `V7__` | `GET /modulos/certificados` · `POST /modulos/certificados/emitir/{inscricaoId}` · `GET /modulos/certificados/{id}/imprimir` |
| 06 | Pesquisa de satisfação | `feature/06-pesquisa-de-satisfacao` | `V8__` | `GET /modulos/avaliacoes` · `POST /modulos/avaliacoes` |
| 07 | Central de comunicados | `feature/07-central-de-comunicados` | `V9__` | `GET /modulos/comunicados` · `GET /modulos/comunicados/novo` · `POST /modulos/comunicados` |
| 08 | Solicitações de suporte | `feature/08-solicitacoes-de-suporte` | `V10__` | `GET /modulos/suporte` · `POST /modulos/suporte` · `POST /modulos/suporte/{id}/resolver` |
| 09 | Lista de interesses | `feature/09-lista-de-interesses` | `V11__` | `GET /modulos/interesses` · `POST /modulos/interesses` |
| 10 | Painel de indicadores | `feature/10-painel-de-indicadores` | `V12__` | `GET /modulos/indicadores` · `POST /modulos/indicadores/salvar` |
| 11 | Relatório CSV de inscrições | `feature/11-relatorio-csv-de-inscricoes` | `V13__` | `GET /modulos/relatorios` · `GET /modulos/relatorios/csv` |
| 12 | Registro de dúvidas (individual) | `feature/12-registro-de-duvidas` | `V14__` | `GET /modulos/duvidas` · `GET /modulos/duvidas/nova` · `POST /modulos/duvidas` · `POST /modulos/duvidas/{id}/responder` |

As rotas devem seguir **exatamente** o contrato acima. A equipe 12 tem um único integrante; onde este guia diz
"dupla", vale também para ela.

## Organização dos arquivos

Para que as duplas não mexam nos mesmos arquivos, cada funcionalidade fica no seu próprio espaço:

```
src/main/java/br/edu/fatec/devstart/
├── controller/AgendaController.java          ← um controller por funcionalidade
├── model/AtividadeAgenda.java
└── repository/AtividadeAgendaRepository.java
src/main/resources/
├── db/migration/V5__criar_tabela_agenda.sql  ← somente a migração da dupla
├── templates/modulos/agenda/lista.html       ← pasta própria de templates
└── static/css/agenda.css                     ← CSS próprio, só se necessário
```

(Os nomes acima são exemplos.)

### Arquivos compartilhados

Os arquivos abaixo **não podem ser substituídos** por outra versão. São permitidas apenas alterações
pontuais, combinadas antes com as outras duplas:

- `Inscricao.java`, `InscricaoRepository.java`, `HomeController.java`
- `index.html`, `inscricoes.html`, `style.css`, `script.js`
- `application.properties`, `pom.xml`
- `V1__` e `V2__`, e qualquer migração que já esteja na `main`

Mudanças na tabela `inscricao` afetam várias duplas (02, 04, 05, 06, 08, 09, 10, 11 e 12). Combinem no grupo antes.

## Primeira vez

```bash
git clone https://github.com/IagoRibLima/devStart.git
cd devStart
git checkout feature/XX-nome-da-funcionalidade
```

> Trabalhem **direto neste repositório** (vocês são colaboradores). **Não façam fork.**

## Dia a dia

```bash
# 1. Traga o que entrou na main para a sua branch
git checkout main
git pull
git checkout feature/XX-nome-da-funcionalidade
git merge main            # resolva conflitos aqui, na sua branch

# 2. Faça commits pequenos
git add .
git commit -m "feat: cria formulário da agenda"

# 3. Envie
git push
```

Se a aplicação não subir depois de puxar a `main` (erro do Flyway), pare a aplicação, apague a pasta `data/`
e rode de novo.

### Padrão de mensagens de commit

| Prefixo | Quando usar |
|---|---|
| `feat:` | nova funcionalidade |
| `fix:` | correção de bug |
| `refactor:` | melhoria de código sem mudar comportamento |
| `test:` | testes |
| `docs:` | documentação (ALTERACOES.md, TESTES.md) |
| `style:` | formatação/CSS, sem mudar lógica |

## Abrindo o Pull Request

1. No GitHub, clique em **Compare & pull request** (base: `main` ← compare: sua branch).
2. Preencha o template que aparece.
3. Antes de abrir, rode `./mvnw test` e suba a aplicação para conferir que **ela continua iniciando**.
4. Aguarde a revisão. Responda os comentários e faça as correções na mesma branch (o PR atualiza sozinho).
5. O merge é feito pelo responsável pela integração, com squash (1 commit por PR).

As migrações serão mergeadas **na ordem V3 → V14**, porque o Flyway não aceita uma versão menor chegando
depois de uma maior. Por isso, abram cedo um PR só com a migração.

> A `V8__` (dupla 06) ainda não entrou, e a `main` já tem até a `V14__`. Quando ela for mergeada, quem tiver um
> banco local antigo verá o erro do Flyway `Detected resolved migration not applied to database`: pare a
> aplicação, apague a pasta `data/` e rode de novo.

## Entregas obrigatórias da dupla (enunciado)

Dentro de `docs/dupla-XX/`:

- `ALTERACOES.md`: arquivos criados, alterações pontuais em arquivos compartilhados e justificativa da migração
- `TESTES.md`: roteiro do teste funcional e do teste de validação/exceção

E ao menos **um teste de sucesso e um teste inválido/excepcional** demonstráveis.

## O que reprova um PR

- A aplicação não sobe ou `./mvnw test` falha
- Migração com número diferente do reservado, ou alteração de migração já mergeada
- Arquivo compartilhado substituído inteiro
- Rotas diferentes do contrato
- Arquivos do banco (`data/`) commitados
- Dados reais (nomes, e-mails, telefones): use **somente dados fictícios**
- Código de debug, código comentado sem motivo ou mudanças fora do escopo da dupla
