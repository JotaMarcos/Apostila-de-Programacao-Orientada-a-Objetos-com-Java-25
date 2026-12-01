import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Gatherers;

record Venda(String bairro, String sku, int quantidade, BigDecimal valor) { }

void main() {
    var vendas = List.of(
            new Venda("Centro", "ACAI-POLPA-1KG", 10, new BigDecimal("289.00")),
            new Venda("Flores", "FARINHA-UARINI-1KG", 5, new BigDecimal("99.50")),
            new Venda("Centro", "CASTANHA-500G", 2, new BigDecimal("64.00")),
            new Venda("Adrianopolis", "ACAI-POLPA-1KG", 4, new BigDecimal("115.60")),
            new Venda("Flores", "ACAI-POLPA-1KG", 1, new BigDecimal("28.90")));

    // Coletor de agrupamento com redução: faturamento por bairro, em ordem alfabética
    Map<String, BigDecimal> porBairro = vendas.stream().collect(Collectors.groupingBy(
            Venda::bairro, TreeMap::new,
            Collectors.reducing(BigDecimal.ZERO, Venda::valor, BigDecimal::add)));
    IO.println("Faturamento por bairro: " + porBairro);

    // Gatherer (Java 24): processa a sequência em lotes de tamanho fixo
    vendas.stream().map(Venda::sku).gather(Gatherers.windowFixed(2))
            .forEach(lote -> IO.println("Lote: " + lote));
}
