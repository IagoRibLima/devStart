package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.HistoricoExportacao;

public interface HistoricoExportacaoRepository extends JpaRepository<HistoricoExportacao, Long> {

	List<HistoricoExportacao> findTop10ByOrderByDataExportacaoDescIdDesc();
}