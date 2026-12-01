import module java.base;

sealed interface Forma permits Circulo, Retangulo {}
record Circulo(double raio) implements Forma {}
record Retangulo(double largura, double altura) implements Forma {}

double area(Forma forma) {
    return switch (forma) {
        case Circulo c -> Math.PI * c.raio() * c.raio();
        case Retangulo(double l, double a) -> l * a;
    };
}

void main() {
    List<Forma> formas = List.of(new Circulo(1.5), new Retangulo(2, 3));
    for (Forma f : formas) {
        IO.println(String.format(Locale.ROOT, "%s -> area %.2f", f, area(f)));
    }
}
