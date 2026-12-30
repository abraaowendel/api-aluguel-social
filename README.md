# Aluguel Social

Sistema para administrar beneficiários do aluguel social, registrar recibos
mensais e emitir documentos para acompanhamento e prestação de contas.

## O que o sistema faz hoje

- Cadastra, consulta, atualiza e exclui beneficiários.
- Registra CPF, contato, endereço, dados bancários e valor autorizado.
- Usa R$ 200,00 como valor autorizado padrão quando o cadastro não informa outro valor.
- Identifica o bairro como Centro ou Zona Rural.
- Registra recibos individuais ou em lote para beneficiários ativos, por competência `yyyy-MM`.
- Impede dois recibos para o mesmo beneficiário na mesma competência.
- Copia o valor autorizado para o recibo no momento do cadastro.
- Consulta, altera e exclui recibos.
- Exibe indicadores de beneficiários ativos e inativos, quantidade e valor dos recibos do mês.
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
- PostgreSQL e Hibernate
- Apache POI para DOCX e XLSX
- Maven

## Executar localmente

Pré-requisitos

- Java 17
- Maven ou Maven Wrapper
- PostgreSQL
- Windows com Word e Excel para exportação dos PDFs

Configure a conexão com uma base de desenvolvimento. Os exemplos estão em
`src/main/resources/application-dev.yaml.example` e
`src/main/resources/application-prod.yaml.example`.
Os exemplos não são carregados automaticamente pelo Spring.

Para iniciar com o perfil de desenvolvimento

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O perfil `dev` usa `ddl-auto: update` para atualizar o esquema com Hibernate.
O seeder do perfil `dev` insere dados de exemplo quando não existem
beneficiários. Use uma base exclusiva de desenvolvimento.

Escolha o perfil em `src/main/resources/application.yaml`, no campo
`spring.profiles.active`, usando `dev` ou `prod`. A porta depende do perfil ativo.

O perfil `prod` usa `ddl-auto: validate`. Para uma base vazia, execute
`database/schema.sql` no PostgreSQL antes de iniciar a aplicação.
O arquivo é um esquema inicial para execução manual e não atualiza bases existentes.

## Próximas etapas

1. Preservar os dados cadastrais utilizados em cada recibo histórico.
2. Planejar alterações de esquema em bases existentes antes de publicar versões novas.
3. Ampliar os testes de integração do fluxo mensal e das exportações.

Para preservar recibos, altere o status do beneficiário para INATIVO.
A exclusão definitiva também remove os recibos vinculados.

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

## Segurança

A API usa autenticação stateless com JWT (access token), refresh token opaco
com rotação e revogação e senhas armazenadas com BCrypt. Todas as rotas são
protegidas por padrão, exceto login, refresh, logout e o shell estático da SPA.

### Variáveis de ambiente

| Variável | Obrigatória | Descrição |
|---|---|---|
| `JWT_SECRET` | Sim | Mínimo de 32 bytes. Gere um valor aleatório, por exemplo com `openssl rand -base64 48`. Nunca versione este valor. |
| `JWT_ISSUER` | Não | Emissor validado nos tokens. Padrão: `aluguel-social-api`. |
| `JWT_AUDIENCE` | Não | Audiência validada nos tokens. Padrão: `aluguel-social-client`. |
| `JWT_ACCESS_EXPIRATION` | Não | Expiração do access token. Padrão: `15m`. |
| `JWT_REFRESH_EXPIRATION` | Não | Expiração do refresh token. Padrão: `7d`. |
| `CORS_ALLOWED_ORIGINS` | Não | Origens autorizadas, separadas por vírgula, com esquema, host e porta (sem barra no final). Exemplo: `https://app.exemplo.gov.br,http://localhost:5173`. Vazio bloqueia qualquer origem cross-origin; `*` é rejeitado. |
| `BOOTSTRAP_ADMIN_LOGIN` | Não | Login do primeiro ADMIN, usado apenas quando não existe nenhum usuário. |
| `BOOTSTRAP_ADMIN_PASSWORD` | Não | Senha do primeiro ADMIN (12 a 72 bytes), usada apenas quando não existe nenhum usuário. |
| `LOGIN_MAX_ATTEMPTS` | Não | Tentativas de login permitidas por login. Padrão: `5`. |
| `LOGIN_MAX_ATTEMPTS_PER_IP` | Não | Tentativas de login permitidas por IP. Padrão: `20`. |
| `LOGIN_RATE_LIMIT_WINDOW` | Não | Janela do rate limiting de login. Padrão: `15m`. |

### Primeiro ADMIN (bootstrap)

1. Inicie com o banco sem usuários e defina as variáveis:
   ```powershell
   $env:JWT_SECRET = "<segredo-aleatorio-com-32-bytes-ou-mais>"
   $env:BOOTSTRAP_ADMIN_LOGIN = "admin"
   $env:BOOTSTRAP_ADMIN_PASSWORD = "<senha-forte-com-12-a-72-bytes>"
   ```
2. Execute a aplicação. O primeiro ADMIN é criado apenas se `tb_usuarios` estiver vazia.
3. Depois do primeiro acesso, remova `BOOTSTRAP_ADMIN_*` do ambiente. Novos usuários
   são gerenciados por `POST /api/usuarios` (somente ADMIN).

### Exemplos de autenticação

Login:
```powershell
curl -X POST http://localhost:8085/auth/login `
  -H "Content-Type: application/json" `
  -d '{"login":"admin","senha":"<senha>"}'
```

Resposta:
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<token-opaco>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

Uso do access token:
```powershell
curl http://localhost:8085/api/beneficiarios `
  -H "Authorization: Bearer <jwt>"
```

Renovação:
```powershell
curl -X POST http://localhost:8085/auth/refresh `
  -H "Content-Type: application/json" `
  -d '{"refreshToken":"<refresh-token>"}'
```

Logout:
```powershell
curl -X POST http://localhost:8085/auth/logout `
  -H "Content-Type: application/json" `
  -d '{"refreshToken":"<refresh-token>"}'
```

### Autorização

| Método em `/api/**` | ADMIN | VISUALIZADOR |
|---|---|---|
| GET | Permitido | Permitido |
| POST | Permitido | Negado (403) |
| PUT | Permitido | Negado (403) |
| PATCH | Permitido | Negado (403) |
| DELETE | Permitido | Negado (403) |

`/api/usuarios/**` é exclusivo de ADMIN. O usuário autenticado consulta os
próprios dados em `GET /auth/me`. Não existe cadastro público de usuários.

### CORS

O CORS é configurado em `SecurityConfig` e integrado à cadeia do Spring Security,
sem configuração duplicada. As origens vêm de `CORS_ALLOWED_ORIGINS`; métodos e
headers permitidos ficam em `app.security.cors` (`application.yaml`). Credenciais
(cookies) não são permitidas porque o access token vai no header Authorization.
O header `Content-Disposition` é exposto para permitir o download de documentos.
O preflight `OPTIONS` é tratado pela cadeia de segurança.

Exemplo para desenvolvimento:
```powershell
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
```

### Tokens e sessão

- O access token é um JWT HS256 com emissor e audiência validados e expiração curta.
- O refresh token é aleatório (256 bits) e apenas o hash SHA-256 fica armazenado.
- Cada renovação rotaciona o refresh token. A reutilização de um token revogado
  revoga toda a família de tokens do usuário.
- O logout revoga a família do refresh token informado.
- O rate limiting de login e as mensagens genéricas reduzem enumeração de usuários.
- CSRF permanece desabilitado porque a API é stateless e não usa cookies nem sessão:
  o access token é enviado explicitamente no header `Authorization`, que não é
  anexado automaticamente pelo navegador em requisições cross-site. Se no futuro
  forem adotados cookies de sessão, o CSRF deve ser reativado.
- Access tokens não são revogados individualmente antes de expirarem; por isso a
  expiração curta deve ser mantida.

### Respostas de erro

A autenticação e a autorização usam o mesmo formato de erro do restante da API
(`code` e `message`): 400 para requisição inválida, 401 para não autenticado,
403 para sem autorização, 404 para recurso inexistente, 405 para método não
permitido, 409 para conflito, 429 para excesso de tentativas (com `Retry-After`)
e 500 para erro interno, sem stack traces ou detalhes internos.

### Testes de segurança

Os testes de integração usam H2 em memória no perfil `test`:

```powershell
mvn test
```

Classes principais: `AuthSecurityIntegrationTest` (login, JWT, refresh, logout,
reutilização e rate limiting) e `AuthorizationSecurityIntegrationTest` (matriz
de roles, endpoints administrativos, CORS e headers de segurança).