# Configuração de implantação

O arquivo [config.yaml](config.yaml) sobrescreve os valores do chart compartilhado workload, versão 0.1.0, mantido em Framoryx/framoryx-platform. A configuração do serviço permanece neste repositório; os manifests reutilizáveis ficam no chart.

## Estado inicial

A implantação está desabilitada. A conta 000000000000, a região do endereço ECR e o digest formado por zeros são marcadores a substituir pelos dados reais e pelo digest de uma imagem aprovada. O destino hml-1 e o namespace framoryx-hml precisam existir e ser autorizados no Argo CD. Esta entrega não provisiona AWS.

O Dockerfile atual é um placeholder e precisa ser substituído por uma imagem executável compatível com as restrições de segurança do chart. O Service é interno (ClusterIP). A declaração de rota fica habilitada para o acesso direto em HML enquanto não houver BFF; o HPA permanece desabilitado. Os recursos são valores técnicos iniciais propostos e aguardam medição da JVM e das operações de banco e criptografia.

O serviço ainda não dispõe de Actuator. As probes TCP verificam somente se a porta está aceitando conexões; elas não comprovam prontidão do banco ou funcionamento das operações. Não há liveness inicial para evitar reinícios em cascata por um indicador insuficiente. A política de health deverá evoluir junto da aplicação.

## Preparação do ambiente

O Secret externo authenticator-runtime deve fornecer DB_URL, DB_USERNAME, DB_PASSWORD, CRYPTO_ENCRYPTION_KEY_V1 e CRYPTO_BLIND_INDEX_KEY. O ConfigMap contém parâmetros operacionais sem segredos. O par de chaves deve ser gerado para o ambiente; fixtures de teste não devem ser usadas em execução.

A configuração inicial utiliza a versão v1 da chave de criptografia e mantém OpenAPI desabilitado. O schema e as permissões de PostgreSQL precisam permitir as migrações existentes, incluindo pg_trgm. A autenticação Basic ainda é provisória, conforme descrito no [README do serviço](../README.md).

## Evolução

Antes de deployment.enabled=true, publicar uma imagem executável e a versão do chart, atualizar imagem e destino, disponibilizar Secret e PostgreSQL, renderizar os manifests e exercitar os endpoints com dados de teste. O chart referencia Secrets existentes e cria a ServiceAccount sem montagem automática de token. O cadastro da identidade AWS e a distribuição segura dos dados pertencem à plataforma.

A CI de configuração usa o workflow compartilhado da plataforma fixado em uma revisão Git. Ao atualizar o chart, atualize a revisão do workflow e platform-ref juntos. Essa validação também renderiza a configuração ativa em memória, mesmo quando a implantação está desabilitada.

## Limites da validação e fonte arquitetural

O chart `0.1.0` é a versão fixada por este serviço; a evolução do chart usada pelo worker não atualiza este contrato automaticamente. A configuração continua desabilitada até existirem uma imagem executável e um destino validado.

O workflow atual é acionado somente por mudanças em `deploy/config.yaml`, no próprio workflow, ou manualmente. Ele valida valores e renderização; não constrói o JAR ou a imagem, não publica no ECR e não aplica no Argo CD. Não há pipeline de aplicação equivalente à dos serviços de mídia e worker neste repositório.

Não existem manifests próprios de kind nem configuração mTLS de execução para este serviço. Probes TCP e `SPRING_PROFILES_ACTIVE=hml` não comprovam a preparação do ambiente; não há um arquivo de configuração específico desse profile versionado. A [visão de arquitetura](../docs/arquitetura.md) diferencia funcionalidades implementadas, fronteiras ainda sem integração e pendências de operação.

## Rota pública temporária em HML

A configuração declara route.enabled=true para acesso direto à API por HTTPS enquanto o BFF não estiver disponível. O hostname auth.hml.example.invalid é um marcador de exemplo sem DNS operacional. As referências public, gateway-system e https identificam o Gateway/listener planejado; precisam corresponder aos recursos reais quando o Gateway for definido. Nenhum Gateway, certificado ou endereço público é criado por esta mudança.

deployment.enabled=false continua impedindo a geração dos recursos de execução, inclusive HTTPRoute. O validador também renderiza a configuração ativa em memória para verificar o contrato do chart. Uma renderização aprovada não comprova conectividade ou emissão de certificado.

Antes de ativar o deploy, substituir hostname, imagem e digest pelos valores reais, disponibilizar o Gateway HTTPS com certificado e DNS válidos e autorizar as rotas do namespace framoryx-hml. O Service continua ClusterIP atrás do Gateway. A habilitação de HTTPRoute não autoriza tráfego entre namespaces por si só.

A rota deve servir somente a API destinada aos clientes. Endpoints administrativos, métricas e coordenação interna devem permanecer fora da exposição pública; a definição do Gateway e dos listeners precisa preservar essa separação antes da ativação.
