# ADR 0002: Eventos de integração com outbox transacional e RabbitMQ (exchange fanout)

- **Status:** aceita
- **Contexto:** o serviço de otimização precisa saber de cada pedido confirmado sem acoplar o monólito à sua disponibilidade. Publicar no broker dentro da transação do banco cria o problema da escrita dupla (dual write).
- **Decisão:** registrar o evento na tabela `event_publication` na mesma transação do pedido (Spring Modulith) e externalizá-lo após o commit para a exchange fanout `pedidos.confirmados`. Consumidores criam filas próprias ligadas à exchange e são idempotentes. Mensagens rejeitadas seguem para DLQ.
- **Consequências:** entrega pelo menos uma vez (at-least-once), consistência eventual entre serviços, novos consumidores sem alteração do publicador. Exige consumidores idempotentes, monitoramento de DLQ e procedimento de reprocessamento.
