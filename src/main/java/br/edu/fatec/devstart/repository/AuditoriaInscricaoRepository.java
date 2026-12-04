package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.AuditoriaInscricao;

/**
 * Repositório JPA responsável por salvar e consultar os registros de auditoria das inscrições.
 */
public interface AuditoriaInscricaoRepository
		extends JpaRepository<AuditoriaInscricao, Long> {

	// Busca o histórico de alterações de uma inscrição, da mais recente para a mais antiga
	List<AuditoriaInscricao> findByInscricaoIdOrderByDataAlteracaoDescIdDesc(Long inscricaoId);
}
