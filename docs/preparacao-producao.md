# Preparação do ambiente

O perfil `prod` valida o esquema com Hibernate e aplica as migrations do
Flyway. O perfil `dev` permanece separado e usa criação de tabelas, sem Flyway.
O perfil de desenvolvimento deixou de ser ativado automaticamente.

## Banco novo

1. Prepare uma base PostgreSQL vazia e configure a conexão da aplicação no ambiente de execução.
2. Inicie a aplicação com o perfil `prod`. O Flyway executará
   `db/migration/V1__estrutura_inicial.sql`.
3. Confira a inicialização e a versão aplicada antes de disponibilizar o serviço.

## Banco existente

Não execute a V1 sobre uma base já populada e não habilite baseline automático.
Faça uma cópia de segurança e valide uma cópia do banco. Compare tabelas,
tipos, restrições e dados com a V1. Os scripts antigos em
`docs/migracao-bairro.sql` e `docs/migracao-referencia-mensal.sql` são referências
para versões legadas e não são executados automaticamente.

Prepare uma migration de transição específica para o esquema encontrado,
resolvendo registros duplicados e valores incompatíveis. Somente após comprovar
equivalência à V1, registre a versão inicial no histórico do Flyway pelo
procedimento de baseline. A transição não foi executada em banco existente.

## Validação realizada

A V1 foi aplicada em uma instância PostgreSQL 19 temporária. A aplicação
iniciou com o perfil `prod` e a validação JPA passou. Nenhum banco existente
foi acessado.

## Pendências

- Definir e implementar a geração mensal em lote de recibos.
- Definir a saída de beneficiários preservando o histórico.
- Preservar os dados históricos usados nos documentos de cada competência.
- Definir indicadores financeiros por competência.
- Validar a migração sobre uma cópia representativa da base existente.
- Definir o ambiente de execução dos PDFs. A implementação atual depende de
  Word e Excel no Windows, com uma sessão e instalação compatíveis com a automação.
- Ampliar testes de integração e validar o fluxo completo com dados reais de teste.
