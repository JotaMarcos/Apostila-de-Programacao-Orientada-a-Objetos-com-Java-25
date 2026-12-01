# Apostila de Programação Orientada a Objetos com Java 25

Obra técnica voltada à formação de desenvolvedores Java para o mercado profissional. Parte dos fundamentos da linguagem e da Programação Orientada a Objetos no **Java 25 (LTS)** e avança por boas práticas, princípios SOLID, padrões de projeto, Domain-Driven Design, arquitetura, testes automatizados, segurança, mensageria, observabilidade, conteinerização e entrega contínua. Todo o conteúdo converge para um **projeto integrador real**, executado de ponta a ponta, cujo código-fonte completo, compilado e testado, está neste repositório.

**Autor:** João Marcos Aires Duarte, Professor Especialista em Engenharia de Software.

## Conteúdo

- [Apostila em PDF (A4, 144 páginas, com capa e contracapa)](Apostila%20de%20Programacao%20Orientada%20a%20Objetos%20com%20Java%2025.pdf)
- [Pacote do código-fonte (ZIP)](Codigo%20-%20Programacao%20Orientada%20a%20Objetos%20com%20Java%2025.zip): exemplos e projeto integrador, com o índice que relaciona as 56 listagens do livro aos arquivos
- [`codigo/`](codigo): o mesmo código, navegável diretamente no GitHub

| Parte | Tema |
|---|---|
| I | Plataforma Java 25: JVM, ambiente profissional, fundamentos e novidades do Java 25 |
| II | Orientação a objetos: classes, encapsulamento, herança, polimorfismo, interfaces, módulos e exceções |
| III | APIs essenciais: coleções, generics, streams, concorrência com virtual threads, I/O e JDBC |
| IV | Engenharia de software: código limpo, SOLID, padrões de projeto, DDD, arquitetura e testes |
| V | Projeto integrador: monólito modular, persistência, API REST, segurança, mensageria, Quarkus, testes, observabilidade, CI/CD e operação |

## Projeto integrador: RioNegro Distribuição

Sistema de pedidos e roteirização de entregas para uma distribuidora de produtos regionais de Manaus.

| Componente | Tecnologias |
|---|---|
| `codigo/pedidos-monolito` | Java 25, Spring Boot 4.2, Spring Modulith 2.2, Spring Data JPA (Hibernate 7.4), Flyway, PostgreSQL 18, Spring Security (JWT), RabbitMQ, springdoc-openapi, Micrometer |
| `codigo/otimizacao-rotas` | Java 25, Quarkus 4.0, Hibernate ORM com Panache, SmallRye Reactive Messaging (RabbitMQ), Flyway, Micrometer |
| Integração | Transactional Outbox, exchanges fanout, DLQ, consumidores idempotentes, testes de contrato |
| Qualidade | JUnit 6, AssertJ, Mockito, ArchUnit, Spring Modulith, Testcontainers, Quarkus Dev Services |
| Entrega | Docker (imagens não-root com healthcheck), Docker Compose, GitHub Actions |

### Execução

Requisitos: JDK 25, Maven 3.9+ e Docker.

```bash
cd codigo
(cd pedidos-monolito && mvn verify)     # 26 testes (unidade, web, arquitetura e integração com Testcontainers)
(cd otimizacao-rotas && mvn verify)     # 28 testes (unidade, contrato e integração com Dev Services)
docker compose up -d --build --wait     # PostgreSQL, RabbitMQ e os dois serviços
./ferramentas/demo-ponta-a-ponta.sh     # pedidos -> outbox -> RabbitMQ -> otimização -> rota -> expedição
```

As decisões de arquitetura estão registradas em [`codigo/docs/adr`](codigo/docs/adr).

## Licença

Distribuído sob a [Licença MIT](LICENSE). É permitida a livre utilização, modificação, distribuição e reprodução, para fins educacionais e comerciais, desde que os créditos ao autor sejam mantidos.
