# ADR 0001: Monólito modular como estilo arquitetural do núcleo de pedidos

- **Status:** aceita
- **Contexto:** a distribuidora tem uma única equipe, domínio ainda em descoberta e forte necessidade de consistência entre pedido e estoque. Microsserviços desde o início trariam transações distribuídas, mais infraestrutura e maior custo operacional.
- **Decisão:** implementar catálogo, estoque, pedidos e expedição como módulos de uma única aplicação Spring Boot, com fronteiras verificadas pelo Spring Modulith (`ApplicationModules.verify()`) e comunicação entre módulos por API pública ou eventos.
- **Consequências:** transações ACID locais entre pedido e estoque; implantação única; possibilidade de extrair um módulo para serviço próprio quando houver motivo mensurável (escala, cadência de entrega ou equipe). Exige disciplina de fronteiras, garantida por testes de arquitetura no pipeline.
