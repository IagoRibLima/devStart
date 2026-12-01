package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.AuditoriaInscricao;

public interface AuditoriaInscricaoRepository
		extends JpaRepository<AuditoriaInscricao, Long> {

	List<AuditoriaInscricao> findByInscricaoIdOrderByDataAlteracaoDescIdDesc(Long inscricaoId);
}
