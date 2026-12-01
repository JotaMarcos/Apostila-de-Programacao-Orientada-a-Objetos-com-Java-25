# ADR 0003: Quarkus para o serviço de consulta e otimização de rotas

- **Status:** aceita
- **Contexto:** a roteirização é computacionalmente independente do núcleo transacional, tem ciclo de vida próprio e pode escalar horizontalmente em horários de fechamento de lote.
- **Decisão:** implementar o serviço com Quarkus (REST, Hibernate ORM com Panache, SmallRye Reactive Messaging para RabbitMQ), banco PostgreSQL próprio e algoritmo de otimização em classes de domínio sem dependência de framework.
- **Consequências:** inicialização rápida e menor consumo de memória; possibilidade de imagem nativa; duas stacks a manter, mitigadas por contratos de mensagem versionados e testes de contrato.
