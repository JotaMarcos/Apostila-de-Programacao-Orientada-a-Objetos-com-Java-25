import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/** Compara threads de plataforma e virtuais em 10 000 tarefas bloqueantes de 100 ms. */
void main() throws Exception {
    medir("plataforma (pool de 200)", Executors.newFixedThreadPool(200));
    medir("virtuais (uma por tarefa)", Executors.newVirtualThreadPerTaskExecutor());
}

void medir(String nome, java.util.concurrent.ExecutorService executor) throws Exception {
    var inicio = Instant.now();
    try (executor) { // ExecutorService é AutoCloseable desde o Java 19: aguarda o término
        IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> {
            Thread.sleep(Duration.ofMillis(100)); // simula E/S bloqueante (banco, HTTP)
            return i;
        }));
    }
    IO.println("%-26s %5d ms".formatted(nome, Duration.between(inicio, Instant.now()).toMillis()));
}
