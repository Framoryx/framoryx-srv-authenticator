# framoryx-srv-authenticator

Serviço de identidade e usuários do Framoryx, em Kotlin 2.4.21, Spring Boot 4.2.0, Spring MVC e Java 25. As versões são declaradas em [build.gradle.kts](build.gradle.kts).

A [arquitetura e seus diagramas](docs/arquitetura.md) descrevem a fronteira, os componentes, a jornada de cadastro e as pendências de integração. O [guia de implantação](deploy/README.md) detalha a configuração declarativa ainda desabilitada.

## Funcionalidades

- Cadastro de usuários por POST /users.
- Consulta do próprio usuário por GET /users/me.
- Listagem administrativa paginada por GET /users, com filtros e ordenação.
- Papéis USER e ADMIN, hash de senha e criptografia dos campos pessoais com índices de busca.
- Persistência JPA em PostgreSQL e migrações Flyway.

A autenticação HTTP Basic é provisória. Emissão de tokens e promoção de administradores ainda precisam de fluxo próprio. O Dockerfile atual é um placeholder.

## Verificação local

Use Java 25 e execute:

```sh
./gradlew test
```

Os testes de integração atuais usam H2 em modo PostgreSQL. A execução contra PostgreSQL real permanece pendente.

## Configuração

A execução exige DB_URL, DB_USERNAME, DB_PASSWORD, CRYPTO_ENCRYPTION_KEY_V1 e CRYPTO_BLIND_INDEX_KEY. CRYPTO_ACTIVE_KEY_ID seleciona a versão da chave e OPENAPI_ENABLED controla a documentação da API.

As chaves de src/test/resources são fixtures de teste. As chaves do ambiente devem ser fornecidas externamente.

A migração PostgreSQL V3 usa pg_trgm e exige as permissões correspondentes. Registros anteriores à V2 precisam de preenchimento de phone_hash para participar da busca por telefone.

## Qualidade e prontidão

O único workflow versionado é a [validação de configuração de implantação](.github/workflows/deployment-config.yml), executada quando seus caminhos são alterados ou por acionamento manual. Ele usa o chart compartilhado e não executa a suíte JVM, cobertura, scans da aplicação ou implantação. Alterações apenas nesta documentação não acionam esse workflow automaticamente.

Os starters OAuth2 Authorization Server e Resource Server estão presentes no build; os fluxos de emissão e consumo de tokens não estão configurados. O cadastro, a consulta e a listagem existentes usam a política Basic descrita acima. O serviço também possui dependências OpenTelemetry e instrumentação de datasource, mas ainda exige padronização e validação de logs, IDs de jornada, spans e exportação. Não há Actuator nem prova versionada de integração deste serviço com mídia/worker.

A documentação OpenAPI é habilitada por padrão na configuração da aplicação, e desabilitada explicitamente nos valores de HML. Os endpoints atuais não têm prefixo de versão na URL. O contrato de integração e a política de versionamento precisam ser definidos antes de depender deles nos demais componentes.
