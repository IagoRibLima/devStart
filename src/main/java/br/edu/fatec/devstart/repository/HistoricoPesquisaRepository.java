package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.HistoricoPesquisa;

public interface HistoricoPesquisaRepository extends JpaRepository<HistoricoPesquisa, Long> {

	List<HistoricoPesquisa> findAllByOrderByDataHoraDesc(Pageable pageable);
}
