# ADR 0005: Um banco de dados por serviço e esquema versionado com Flyway

- **Status:** aceita
- **Contexto:** compartilhar tabelas entre serviços cria acoplamento de esquema e impede evolução independente.
- **Decisão:** o monólito usa o banco `rionegro`; o serviço de otimização usa o banco `otimizacao`. Toda alteração de esquema é uma migração Flyway versionada, e o Hibernate apenas valida o mapeamento (`ddl-auto=validate`).
- **Consequências:** integração exclusivamente por API e eventos; divergências entre entidade e tabela falham na inicialização e no pipeline, não em produção.
