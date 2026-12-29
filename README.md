# Aluguel Social

Sistema para administrar beneficiários do aluguel social, registrar recibos
mensais e emitir documentos para acompanhamento e prestação de contas.

## O que o sistema faz hoje

- Cadastra, consulta, atualiza e exclui beneficiários.
- Registra CPF, contato, endereço, dados bancários e valor autorizado.
- Usa R$ 200,00 como valor autorizado padrão quando o cadastro não informa outro valor.
- Identifica o bairro como Centro ou Zona Rural.
- Registra recibos por beneficiário e competência mensal, no formato `yyyy-MM`.
- Impede dois recibos para o mesmo beneficiário na mesma competência.
- Copia o valor autorizado para o recibo no momento do cadastro.
- Consulta, altera e exclui recibos.
- Exibe a quantidade de beneficiários e a soma dos valores autorizados atuais.
- Emite recibos individuais ou em lote em DOCX e PDF.
- Emite listas por competência em XLSX e PDF, em ordem alfabética.

## Documentos

Os modelos ficam em `src/main/resources/modelos/`.

O recibo em PDF é exportado do mesmo DOCX preenchido. A lista em PDF é
exportada da mesma planilha XLSX preenchida. A lista apresenta os dados em
maiúsculas e numera os beneficiários pela posição na ordem alfabética.

Exemplos de nomes de arquivos para março de 2026

- `03 - LISTA MARÇO 2026.xlsx`
- `03 - Recibos - MARÇO 2026.pdf`
- `03 - Recibo - MARÇO 2026 - Maria Silva.docx`

Os PDFs dependem de Microsoft Word e Excel instalados e configurados no
Windows onde a aplicação executa. A exportação utiliza a automação do Office.
Valide a disponibilidade e o comportamento dessa automação no ambiente final.

## Tecnologias

- Java 17 e Spring Boot
- Spring Web, Spring Data JPA e Bean Validation
- PostgreSQL e Flyway
- Apache POI para DOCX e XLSX
- Maven

## Executar localmente

Pré-requisitos

- Java 17
- Maven ou Maven Wrapper
- PostgreSQL
- Windows com Word e Excel para exportação dos PDFs

Configure a conexão com uma base de desenvolvimento. Os exemplos estão em
`config-examples/application-dev.yaml.example` e
`config-examples/application-prod.yaml.example`.
Os exemplos não são carregados automaticamente pelo Spring.

Para iniciar com o perfil de desenvolvimento

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O perfil `dev` usa `ddl-auto: create` e pode recriar as tabelas na inicialização.
Use uma base exclusiva de desenvolvimento. O seeder do perfil `dev` insere
dados de exemplo quando não existem beneficiários.

O perfil deve ser escolhido explicitamente. A porta depende do perfil ativo.

## Produção e migrations

O perfil `prod` usa `ddl-auto: validate`. A migration inicial está em
`src/main/resources/db/migration/V1__estrutura_inicial.sql` e foi validada
em uma base PostgreSQL temporária e vazia.

**O arquivo `application-prod.yaml` atual está com Flyway desativado.**
O exemplo de produção o habilita para aplicar migrations em uma base nova.
Antes de usar uma base existente, compare o esquema com a V1 e prepare uma
transição específica. Não execute a V1 diretamente sobre tabelas existentes.

Consulte [a preparação do ambiente](docs/preparacao-producao.md).

## Rotas principais

| Método | Rota | Finalidade |
|---|---|---|
| GET, POST | `/api/beneficiarios` | Consultar ou cadastrar beneficiários |
| GET, PUT, DELETE | `/api/beneficiarios/{id}` | Consultar, atualizar ou excluir |
| GET, POST | `/api/recibos` | Consultar ou cadastrar recibos |
| GET, PUT, DELETE | `/api/recibos/{id}` | Consultar, atualizar ou excluir um recibo |
| GET | `/api/recibos/beneficiario/{id}` | Consultar recibos do beneficiário |
| DELETE | `/api/recibos/referencia/{referencia}` | Excluir recibos da competência |
| DELETE | `/api/recibos/beneficiario/{id}` | Excluir recibos do beneficiário |
| GET | `/api/estatistica/dashboard` | Consultar os indicadores atuais |

## Downloads

```http
GET /api/documentos/recibos?referencia=2026-03&formato=pdf
GET /api/documentos/recibos?referencia=2026-03&formato=docx
GET /api/documentos/recibos/beneficiario/1?referencia=2026-03&formato=pdf
GET /api/documentos/lista?referencia=2026-03&formato=xlsx
GET /api/documentos/lista?referencia=2026-03&formato=pdf
```

As exportações usam os recibos já cadastrados na competência. A exportação
em lote reúne os recibos existentes em um único arquivo.
Veja [a geração de documentos](docs/geracao-documentos.md).

A coleção de rotas está em
[`postman/aluguel-social.postman_collection.json`](postman/aluguel-social.postman_collection.json).

## Próximas funcionalidades

As seguintes funcionalidades estão planejadas e ainda precisam ser concluídas
ou definidas

1. **Geração mensal em lote** — criar recibos para todos os beneficiários
   elegíveis de uma competência, evitando duplicidades.
2. **Histórico de beneficiários** — retirar beneficiários dos meses futuros
   preservando os recibos anteriores.
3. **Histórico cadastral por recibo** — preservar os dados usados na emissão
   de cada competência. Atualmente os documentos consultam o cadastro atual.
4. **Indicadores por competência** — consultar a quantidade de recibos e o
   total registrado em um mês específico.
5. **Migração de base existente** — validar uma cópia representativa e definir
   a transição para o histórico do Flyway.
6. **Testes de integração** — ampliar a cobertura do fluxo mensal, dos dados
   históricos e das exportações no ambiente final.

## Testes

```powershell
.\mvnw.cmd "-Dtest=GeradoresDocumentoTest" test
```

Para incluir a exportação real pelo Word e Excel

```powershell
.\mvnw.cmd "-Dtest=GeradoresDocumentoTest" "-DtestarWordPdf=true" "-DtestarExcelPdf=true" test
```

Os testes de exportação pelo Office são opcionais e exigem as aplicações
instaladas no Windows.
