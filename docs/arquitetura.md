# Arquitetura do serviço de identidade e usuários

Revisão documental: 21/12/2026. Este documento descreve o código versionado e separa funcionalidades existentes de integração e implantação ainda pendentes. A presença de uma biblioteca no build não comprova que seu fluxo esteja configurado.

## Estado e fronteiras

| Área | Situação verificável |
|---|---|
| Cadastro, consulta própria e listagem administrativa | Implementados em `/users`, sem prefixo de versão na URL |
| Autenticação | HTTP Basic provisório, sem sessão de servidor; usuário identificado por e-mail |
| Autorização | Papéis USER/ADMIN; listagem exige ADMIN; cadastro não promove administradores |
| OAuth2/OIDC e tokens | Starters presentes; não há configuração de emissão de tokens ou fluxo integrado aprovado neste repositório |
| Dados | JPA/Flyway para PostgreSQL; testes de integração atuais usam H2 em modo PostgreSQL |
| Proteção dos dados | Adaptadores de hash de senha, proteção de campos pessoais e índices para busca; chaves externas exigidas |
| Imagem executável | Pendente; o Dockerfile atual executa `top` |
| Kubernetes/Argo CD | Valores declarativos desabilitados, sem comprovação de implantação |
| Observabilidade | Dependências OpenTelemetry e instrumentação do datasource presentes; não há configuração própria de MDC, logs JSON, atributos de jornada em spans ou exportação validada neste serviço |
| CI da aplicação | Não há workflow versionado de build, testes, cobertura ou scans da aplicação; existe somente validação de configuração de implantação |

O desenho abaixo é a visão de containers do escopo implementado. PostgreSQL é o destino de execução configurável; sua presença no desenho não representa uma instalação provisionada. Não existem integrações de código deste serviço com BFF, mídia, worker, S3 ou RabbitMQ.

```mermaid
flowchart LR
    person["Pessoa ou cliente HTTP"]
    admin["Cliente com papel ADMIN"]
    auth["Serviço de identidade e usuários<br/>Kotlin · Spring MVC · Spring Security<br/>HTTP Basic provisório"]
    database[("PostgreSQL<br/>Usuários e índices de busca<br/>Destino configurado, implantação pendente")]
    person -->|"POST /users e GET /users/me"| auth
    admin -->|"GET /users"| auth
    auth -->|"JDBC / JPA e migrações Flyway"| database
```

TLS de entrada e identidade entre serviços ainda precisam de composição e validação próprias para este componente. O mTLS da coordenação mídia/worker não se aplica automaticamente ao autenticador. As credenciais Basic exigem transporte protegido antes de exposição fora de um ambiente controlado.

## Componentes e direção das dependências

A interface HTTP usa MVC; a organização interna separa domínio, aplicação e adaptadores por portas. São aspectos complementares. A localização de um componente no desenho indica responsabilidade, sem afirmar que já exista uma suíte de validação automática da arquitetura.

```mermaid
flowchart TD
    security["Spring Security<br/>SecurityFilterChain e UserDetailsServiceAdapter"]
    rest["UserControllerImpl<br/>DTOs, validação e mapeamento REST"]
    inputs["Portas de entrada<br/>RegisterUser, FindUser e ListUsers"]
    services["Serviços de aplicação<br/>Cadastro, consulta e listagem"]
    domain["Domínio de usuário<br/>Value objects, estado e papéis"]
    outputs["Portas de saída<br/>UserRepositoryPort e PasswordHasherPort"]
    adapters["Adaptadores JPA e PasswordEncoder<br/>Proteção de campos e mapeamento"]
    database[("Banco relacional")]
    security -->|"Autenticação consulta usuário"| inputs
    security -->|"Autoriza requisição"| rest
    rest --> inputs
    services -.->|"Implementam"| inputs
    services --> domain
    services --> outputs
    adapters -.->|"Implementam"| outputs
    adapters --> database
```

A composição é feita em `infrastructure/config`; os serviços são registrados por `UseCaseConfiguration`. O domínio não recebe entidades JPA ou DTOs HTTP. O tratamento REST usa `ProblemDetail`, com respostas próprias de autenticação e acesso negado no filtro de segurança.

## Jornada de cadastro existente

```mermaid
sequenceDiagram
    actor Client as Cliente HTTP
    participant Security as Spring Security
    participant Rest as Controller REST
    participant Service as RegisterUserService
    participant Repository as UserRepositoryPort / JPA
    participant Hasher as PasswordHasherPort
    participant Database as Banco
    Client->>Security: POST /users
    Security->>Rest: Cadastro permitido sem autenticação
    Rest->>Service: Comando validado e mapeado
    Service->>Repository: Consultar e-mail ou documento existentes
    Repository->>Database: Busca pelos índices
    Database-->>Repository: Resultado
    Repository-->>Service: Existência
    alt Usuário já existente
        Service-->>Rest: UserAlreadyExistsException
        Rest-->>Client: 409 via tratamento REST
    else Novo usuário
        Service->>Hasher: Gerar hash da senha
        Hasher-->>Service: PasswordHash
        Service->>Repository: Salvar usuário com estado e papel do cadastro
        Repository->>Database: Persistir campos protegidos e índices
        Database-->>Repository: Registro salvo
        Repository-->>Service: Usuário
        Service-->>Rest: Usuário cadastrado
        Rest-->>Client: 201 e Location /users/me
    end
```

`GET /users/me` usa a identidade autenticada, e não um identificador arbitrário recebido do cliente. `GET /users` exige ADMIN tanto na política HTTP quanto na autorização do método. A listagem oferece filtros, paginação e ordenação; e-mail, documento e telefone são filtros exatos. Documento e telefone são mascarados na resposta, que não inclui hash da senha ou material de chaves.

## Operação e evidências

As fontes da descrição são [build.gradle.kts](../build.gradle.kts), [configuração da aplicação](../src/main/resources/application.yaml), [configuração de segurança](../src/main/kotlin/com/clau/framoryx/srv/authenticator/infrastructure/config/SecurityConfiguration.kt), [controller](../src/main/kotlin/com/clau/framoryx/srv/authenticator/adapter/in/rest/controller/IUserController.kt), [serviço de cadastro](../src/main/kotlin/com/clau/framoryx/srv/authenticator/application/service/RegisterUserService.kt) e testes versionados em `src/test`. A auditoria documental não equivale à execução desses testes.

Para execução local e parâmetros obrigatórios, consulte o [README](../README.md). Para o contrato de valores do chart e seus bloqueios, consulte o [guia de implantação](../deploy/README.md). As migrações são separadas por fornecedor; H2 em modo PostgreSQL não comprova a operação de `pg_trgm` nem substitui uma prova com PostgreSQL real.

## Pendências antes da integração e do deploy

- Definir e implementar o fluxo definitivo de autenticação, emissão/validação de tokens e concessão de administradores. Os starters OAuth2 não encerram essa decisão.
- Estabelecer o contrato consumido pelos demais serviços e o tratamento de identidade, autorização e transporte na fronteira externa.
- Criar imagem executável, testes em PostgreSQL real e CI de aplicação com gates apropriados; os checks de configuração atuais não os substituem.
- Configurar e comprovar logs estruturados, contexto de jornada, atributos de spans e exportação. A biblioteca compartilhada de observabilidade permanece no backlog, assim como a biblioteca de regras ArchUnit.
- Acrescentar health e métricas com Actuator antes de substituir as probes TCP por prontidão funcional. Métricas de banco e resiliência não são comprovadas pelo build atual.
- Preparar chaves do ambiente, permissões das migrações, estratégia operacional de rotação e recuperação e medição de recursos. Não reutilizar fixtures de teste.
- Publicar chart e imagem aprovados, preencher referências reais e validar o destino Argo CD antes de habilitar a implantação.

Essas pendências delimitam trabalho futuro; não aprovam por si só novos componentes ou uma arquitetura de autenticação específica.
