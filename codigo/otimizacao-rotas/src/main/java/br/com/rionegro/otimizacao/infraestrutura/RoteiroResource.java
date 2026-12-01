package br.com.rionegro.otimizacao.infraestrutura;

import br.com.rionegro.otimizacao.aplicacao.ParadaPendente;
import br.com.rionegro.otimizacao.aplicacao.PlanejamentoDeRoteiros;
import br.com.rionegro.otimizacao.aplicacao.Roteiro;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Path("/api/roteiros")
public class RoteiroResource {

    public record ParadaDoRoteiro(int ordem, UUID pedidoId, String bairro, int volumes) {
    }

    public record RoteiroResposta(UUID id, LocalDate data, int paradas, double distanciaTotalKm,
                                  List<ParadaDoRoteiro> sequencia) {
    }

    private final PlanejamentoDeRoteiros planejamento;

    RoteiroResource(PlanejamentoDeRoteiros planejamento) {
        this.planejamento = planejamento;
    }

    @POST
    public Response planejar(@QueryParam("data") @NotNull LocalDate data) {
        return planejamento.planejar(data)
                .map(r -> Response.created(URI.create("/api/roteiros/" + r.id)).entity(resposta(r)).build())
                .orElseGet(() -> Response.noContent().build());
    }

    @GET
    @Path("/{id}")
    public RoteiroResposta consultar(@PathParam("id") UUID id) {
        Roteiro roteiro = Roteiro.findById(id);
        if (roteiro == null) {
            throw new NotFoundException("Roteiro " + id + " não encontrado");
        }
        return resposta(roteiro);
    }

    private static RoteiroResposta resposta(Roteiro r) {
        List<ParadaPendente> paradas = ParadaPendente.list("roteiroId = ?1 order by ordem", r.id);
        var sequencia = paradas.stream()
                .map(p -> new ParadaDoRoteiro(p.ordem, p.pedidoId, p.bairro, p.volumes)).toList();
        return new RoteiroResposta(r.id, r.dataEntrega, r.quantidadeParadas,
                Math.round(r.distanciaTotalKm * 100) / 100.0, sequencia);
    }
}
