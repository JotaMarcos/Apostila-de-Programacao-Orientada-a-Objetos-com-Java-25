// Gera um JWT HS256 de desenvolvimento sem dependências externas.
// Uso: java ferramentas/GerarToken.java "pedidos:leitura pedidos:escrita catalogo:escrita" [minutos]
// Exemplo de arquivo-fonte compacto com método main de instância (Java 25, JEP 512).

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

final Base64.Encoder b64 = Base64.getUrlEncoder().withoutPadding();

String codificar(String json) {
    return b64.encodeToString(json.getBytes(StandardCharsets.UTF_8));
}

String assinar(String conteudo, String segredo) throws Exception {
    var mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    return b64.encodeToString(mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8)));
}

void main(String[] args) throws Exception {
    var escopos = args.length > 0 ? args[0] : "pedidos:leitura pedidos:escrita catalogo:escrita";
    var minutos = args.length > 1 ? Long.parseLong(args[1]) : 60;
    var segredo = Objects.requireNonNullElse(System.getenv("JWT_SEGREDO"),
            "segredo-de-desenvolvimento-com-32-caracteres-ou-mais");
    var agora = Instant.now().getEpochSecond();
    var cabecalho = codificar("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
    var corpo = codificar("""
            {"iss":"rionegro-auth","sub":"operador-dev","scope":"%s","iat":%d,"exp":%d}"""
            .formatted(escopos, agora, agora + minutos * 60));
    var assinatura = assinar(cabecalho + "." + corpo, segredo);
    IO.println(cabecalho + "." + corpo + "." + assinatura);
}
