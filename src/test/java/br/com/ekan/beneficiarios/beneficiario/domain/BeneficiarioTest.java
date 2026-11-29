package br.com.ekan.beneficiarios.beneficiario.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.AGORA;
import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.CPF;
import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.CPF_SEM_MASCARA;
import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.NASCIMENTO;
import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.TELEFONE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BeneficiarioTest {

    @Test
    void deveCriarBeneficiarioSemDocumentos() {
        Beneficiario beneficiario = new Beneficiario("Maria da Silva", CPF, TELEFONE, NASCIMENTO, AGORA);

        assertThat(beneficiario.getNome()).isEqualTo("Maria da Silva");
        assertThat(beneficiario.getDataNascimento()).isEqualTo(NASCIMENTO);
        assertThat(beneficiario.getDataInclusao()).isEqualTo(AGORA);
        assertThat(beneficiario.getDataAtualizacao()).isEqualTo(AGORA);
        assertThat(beneficiario.getDocumentos()).isEmpty();
    }

    @Test
    void deveRemoverMascaraDoCpfEDoTelefone() {
        Beneficiario beneficiario = new Beneficiario("Maria da Silva", CPF, TELEFONE, NASCIMENTO, AGORA);

        assertThat(beneficiario.getCpf()).isEqualTo(CPF_SEM_MASCARA);
        assertThat(beneficiario.getTelefone()).isEqualTo("11999999999");
    }

    @Test
    void deveRemoverEspacosDoNome() {
        Beneficiario beneficiario = new Beneficiario("  Maria  ", CPF, TELEFONE, NASCIMENTO, AGORA);

        assertThat(beneficiario.getNome()).isEqualTo("Maria");
    }

    @Test
    void deveRejeitarNomeEmBranco() {
        assertThatThrownBy(() -> new Beneficiario("   ", CPF, TELEFONE, NASCIMENTO, AGORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nome");
    }

    @Test
    void deveRejeitarNomeNulo() {
        assertThatThrownBy(() -> new Beneficiario(null, CPF, TELEFONE, NASCIMENTO, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarNomeMaiorQueLimite() {
        assertThatThrownBy(() -> new Beneficiario("a".repeat(151), CPF, TELEFONE, NASCIMENTO, AGORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("150");
    }

    @Test
    void deveRejeitarDataDeNascimentoFutura() {
        LocalDate futura = AGORA.toLocalDate().plusDays(1);

        assertThatThrownBy(() -> new Beneficiario("Maria", CPF, TELEFONE, futura, AGORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("futura");
    }

    @Test
    void deveRejeitarDataDeNascimentoNula() {
        assertThatThrownBy(() -> new Beneficiario("Maria", CPF, TELEFONE, null, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveAdicionarDocumentoComAsDatasDoBeneficiario() {
        Beneficiario beneficiario = new Beneficiario("Maria", CPF, TELEFONE, NASCIMENTO, AGORA);

        beneficiario.adicionaDocumento(TipoDocumento.RG, "12.345.678-9", AGORA);

        assertThat(beneficiario.getDocumentos())
                .singleElement()
                .satisfies(documento -> {
                    assertThat(documento.getTipoDocumento()).isEqualTo(TipoDocumento.RG);
                    assertThat(documento.getDescricao()).isEqualTo("12.345.678-9");
                    assertThat(documento.getDataInclusao()).isEqualTo(AGORA);
                    assertThat(documento.getDataAtualizacao()).isEqualTo(AGORA);
                });
    }

    @Test
    void deveProtegerListaDeDocumentosContraAlteracaoExterna() {
        Beneficiario beneficiario = new Beneficiario("Maria", CPF, TELEFONE, NASCIMENTO, AGORA);

        assertThatThrownBy(() -> beneficiario.getDocumentos().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void deveAlterarDadosPreservandoCpfDataDeInclusaoEDocumentos() {
        Beneficiario beneficiario = new Beneficiario("Maria", CPF, TELEFONE, NASCIMENTO, AGORA);
        beneficiario.adicionaDocumento(TipoDocumento.RG, "12.345.678-9", AGORA);

        beneficiario.altera("Maria Souza", "(11) 98888-8888", LocalDate.of(1992, 8, 10), AGORA.plusDays(1));

        assertThat(beneficiario.getNome()).isEqualTo("Maria Souza");
        assertThat(beneficiario.getTelefone()).isEqualTo("11988888888");
        assertThat(beneficiario.getDataNascimento()).isEqualTo(LocalDate.of(1992, 8, 10));
        assertThat(beneficiario.getDataAtualizacao()).isEqualTo(AGORA.plusDays(1));
        assertThat(beneficiario.getDataInclusao()).isEqualTo(AGORA);
        assertThat(beneficiario.getCpf()).isEqualTo(CPF_SEM_MASCARA);
        assertThat(beneficiario.getDocumentos()).hasSize(1);
    }

    @Test
    void deveRejeitarAlteracaoComNomeEmBranco() {
        Beneficiario beneficiario = new Beneficiario("Maria da Silva", CPF, TELEFONE, NASCIMENTO, AGORA);

        assertThatThrownBy(() -> beneficiario.altera(" ", TELEFONE, NASCIMENTO, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(beneficiario.getNome()).isEqualTo("Maria da Silva");
    }
}
