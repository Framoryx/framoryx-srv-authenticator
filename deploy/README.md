# Configuração de implantação

O arquivo [config.yaml](config.yaml) sobrescreve os valores do chart compartilhado workload, versão 0.1.0, mantido em Framoryx/framoryx-platform. A configuração do serviço permanece neste repositório; os manifests reutilizáveis ficam no chart.

## Estado inicial

A implantação está desabilitada. A conta 000000000000, a região do endereço ECR e o digest formado por zeros são marcadores a substituir pelos dados reais e pelo digest de uma imagem aprovada. O destino hml-1 e o namespace framoryx-hml precisam existir e ser autorizados no Argo CD. Esta entrega não provisiona AWS.

O Dockerfile atual é um placeholder e precisa ser substituído por uma imagem executável compatível com as restrições de segurança do chart. O Service é interno, a exposição e o HPA ficam desabilitados. Os recursos são valores técnicos iniciais propostos e aguardam medição da JVM e das operações de banco e criptografia.

O serviço ainda não dispõe de Actuator. As probes TCP verificam somente se a porta está aceitando conexões; elas não comprovam prontidão do banco ou funcionamento das operações. Não há liveness inicial para evitar reinícios em cascata por um indicador insuficiente. A política de health deverá evoluir junto da aplicação.

## Preparação do ambiente

O Secret externo authenticator-runtime deve fornecer DB_URL, DB_USERNAME, DB_PASSWORD, CRYPTO_ENCRYPTION_KEY_V1 e CRYPTO_BLIND_INDEX_KEY. O ConfigMap contém parâmetros operacionais sem segredos. O par de chaves deve ser gerado para o ambiente; fixtures de teste não devem ser usadas em execução.

A configuração inicial utiliza a versão v1 da chave de criptografia e mantém OpenAPI desabilitado. O schema e as permissões de PostgreSQL precisam permitir as migrações existentes, incluindo pg_trgm. A autenticação Basic ainda é provisória, conforme descrito no [README do serviço](../README.md).

## Evolução

Antes de deployment.enabled=true, publicar uma imagem executável e a versão do chart, atualizar imagem e destino, disponibilizar Secret e PostgreSQL, renderizar os manifests e exercitar os endpoints com dados de teste. O chart referencia Secrets existentes e cria a ServiceAccount sem montagem automática de token. O cadastro da identidade AWS e a distribuição segura dos dados pertencem à plataforma.

A CI de configuração usa o workflow compartilhado da plataforma fixado em uma revisão Git. Ao atualizar o chart, atualize a revisão do workflow e platform-ref juntos. Essa validação também renderiza a configuração ativa em memória, mesmo quando a implantação está desabilitada.
