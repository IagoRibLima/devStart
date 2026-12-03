package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.IndicadorSalvo;

public interface IndicadorSalvoRepository
		extends JpaRepository<IndicadorSalvo, Long> {

	// histórico: o salvamento mais recente aparece primeiro
	List<IndicadorSalvo> findAllByOrderByDataSalvamentoDescIdDesc();
}
