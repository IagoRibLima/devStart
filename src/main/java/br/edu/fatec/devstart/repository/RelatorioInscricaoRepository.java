package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.Inscricao;

public interface RelatorioInscricaoRepository extends JpaRepository<Inscricao, Long> {

	List<Inscricao> findAllByOrderByIdAsc();

	List<Inscricao> findByNivelOrderByIdAsc(String nivel);

	List<Inscricao> findByAceitaCertificadoOrderByIdAsc(boolean aceitaCertificado);

	List<Inscricao> findByNivelAndAceitaCertificadoOrderByIdAsc(String nivel, boolean aceitaCertificado);
}