package br.com.ekan.beneficiarios.beneficiario.domain;

import org.junit.jupiter.api.Test;

import static br.com.ekan.beneficiarios.beneficiario.datahelper.BeneficiarioDataHelper.AGORA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentoTest {

    @Test
    void deveCriarDocumentoComDataDeInclusaoIgualDeAtualizacao() {
        Documento documento = new Documento(TipoDocumento.RG, "12.345.678-9", AGORA);

        assertThat(documento.getTipoDocumento()).isEqualTo(TipoDocumento.RG);
        assertThat(documento.getDescricao()).isEqualTo("12.345.678-9");
        assertThat(documento.getDataInclusao()).isEqualTo(AGORA);
        assertThat(documento.getDataAtualizacao()).isEqualTo(AGORA);
    }

    @Test
    void deveRemoverEspacosDaDescricao() {
        Documento documento = new Documento(TipoDocumento.RG, "  123  ", AGORA);

        assertThat(documento.getDescricao()).isEqualTo("123");
    }

    @Test
    void deveRejeitarDescricaoNula() {
        assertThatThrownBy(() -> new Documento(TipoDocumento.RG, null, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarDescricaoEmBranco() {
        assertThatThrownBy(() -> new Documento(TipoDocumento.RG, "  ", AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarDescricaoMaiorQueLimite() {
        assertThatThrownBy(() -> new Documento(TipoDocumento.RG, "a".repeat(256), AGORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("255");
    }

    @Test
    void deveRejeitarTipoNulo() {
        assertThatThrownBy(() -> new Documento(null, "123", AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
