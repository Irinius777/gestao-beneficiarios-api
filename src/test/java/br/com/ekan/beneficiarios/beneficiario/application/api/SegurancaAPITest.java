package br.com.ekan.beneficiarios.beneficiario.application.api;

import br.com.ekan.beneficiarios.beneficiario.application.service.BeneficiarioService;
import br.com.ekan.beneficiarios.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BeneficiarioAPI.class)
@Import(SecurityConfig.class)
class SegurancaAPITest {

    private static final String URL = "/beneficiario";

    private static final String JSON_VALIDO = """
            {
              "nome": "Maria da Silva",
              "cpf": "529.982.247-25",
              "telefone": "(11) 99999-9999",
              "dataNascimento": "1990-05-20"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BeneficiarioService beneficiarioService;

    @Test
    void deveRetornar401SemCredenciais() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized());

        verify(beneficiarioService, never()).listar();
    }

    @Test
    void deveRetornar401SemCredenciaisAoCadastrar() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized());

        verify(beneficiarioService, never()).criar(any());
    }

    @Test
    void deveRetornar401ComSenhaInvalida() throws Exception {
        mockMvc.perform(get(URL).with(httpBasic("admin", "senha-errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveAceitarCredenciaisValidas() throws Exception {
        when(beneficiarioService.listar()).thenReturn(List.of());

        mockMvc.perform(get(URL).with(httpBasic("admin", "admin")))
                .andExpect(status().isOk());
    }
}
