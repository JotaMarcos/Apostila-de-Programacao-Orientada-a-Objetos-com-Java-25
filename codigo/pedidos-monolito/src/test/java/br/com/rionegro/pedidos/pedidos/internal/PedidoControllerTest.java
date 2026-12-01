package br.com.rionegro.pedidos.pedidos.internal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.infraestrutura.SegurancaConfig;
import br.com.rionegro.pedidos.infraestrutura.SegurancaPropriedades;
import br.com.rionegro.pedidos.infraestrutura.TratadorDeErros;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PedidoController.class)
@Import({SegurancaConfig.class, TratadorDeErros.class})
@EnableConfigurationProperties(SegurancaPropriedades.class)
class PedidoControllerTest {

    private static final String CORPO = """
            {
              "cnpjCliente": "12345678000190",
              "endereco": {"logradouro": "Av. Constantino Nery, 2000", "bairro": "Flores",
                           "latitude": -3.07, "longitude": -60.02},
              "itens": [{"sku": "ACAI-POLPA-1KG", "quantidade": 2}]
            }""";

    @Autowired MockMvc mvc;
    @MockitoBean RegistroDePedidos registro;

    @Test
    void cria_pedido_e_devolve_201_com_location() throws Exception {
        var pedido = Pedido.registrar("12345678000190",
                new EnderecoEntrega("Av. Constantino Nery, 2000", "Flores", -3.07, -60.02),
                List.of(new ItemPedido("ACAI-POLPA-1KG", 2, new BigDecimal("28.90"))), Clock.systemUTC());
        when(registro.registrar(any())).thenReturn(pedido);

        mvc.perform(post("/api/pedidos").with(jwt().authorities(() -> "SCOPE_pedidos:escrita"))
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pedidos/" + pedido.getId()))
                .andExpect(jsonPath("$.valorTotal").value(57.80))
                .andExpect(jsonPath("$.status").value("CONFIRMADO"));
    }

    @Test
    void exige_token() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void exige_escopo_de_escrita() throws Exception {
        mvc.perform(post("/api/pedidos").with(jwt().authorities(() -> "SCOPE_pedidos:leitura"))
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isForbidden());
    }

    @Test
    void valida_entrada_e_responde_problem_details() throws Exception {
        mvc.perform(post("/api/pedidos").with(jwt().authorities(() -> "SCOPE_pedidos:escrita"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO.replace("12345678000190", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/problem+json"))
                .andExpect(jsonPath("$.erros.cnpjCliente").value("deve conter 14 dígitos"));
    }

    @Test
    void traduz_regra_de_negocio_para_422() throws Exception {
        when(registro.registrar(any())).thenThrow(
                new RegraDeNegocioException("ESTOQUE_INSUFICIENTE", "Saldo insuficiente"));

        mvc.perform(post("/api/pedidos").with(jwt().authorities(() -> "SCOPE_pedidos:escrita"))
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"));
    }
}
