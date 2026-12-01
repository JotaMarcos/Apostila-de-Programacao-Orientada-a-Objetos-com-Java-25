# ADR 0004: API protegida como OAuth 2.0 Resource Server com JWT

- **Status:** aceita
- **Contexto:** a API é consumida por aplicativos de vendedores e pelo painel administrativo; sessões em servidor dificultam escala horizontal.
- **Decisão:** validar tokens JWT sem estado, com autorização por escopos (`pedidos:leitura`, `pedidos:escrita`, `catalogo:escrita`). Em desenvolvimento, chave simétrica HS256 lida de variável de ambiente; em produção, provedor de identidade (por exemplo, Keycloak) com chaves assimétricas publicadas via JWKS (`spring.security.oauth2.resourceserver.jwt.issuer-uri`).
- **Consequências:** escala sem afinidade de sessão; rotação de chaves delegada ao provedor de identidade; tokens de curta duração e revogação por expiração.
