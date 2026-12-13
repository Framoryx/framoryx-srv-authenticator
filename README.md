# framoryx-srv-authenticator

Serviço de identidade e usuários do Framoryx.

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
