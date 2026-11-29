package br.com.ekan.beneficiarios.beneficiario.domain;

import java.util.List;
import java.util.UUID;

/**
 * Porta de persistencia do agregado {@link Beneficiario}. Fica no dominio
 * para que o service dependa apenas da abstracao; a implementacao JPA
 * esta em infra.
 */
public interface BeneficiarioRepository {

    Beneficiario salvar(Beneficiario beneficiario);

    List<Beneficiario> listarTodosOrdenadosPorNome();

    Beneficiario buscarPorId(UUID idBeneficiario);

    Beneficiario buscarPorCpf(String cpf);

    boolean existePorCpf(String cpf);

    void remover(Beneficiario beneficiario);
}
