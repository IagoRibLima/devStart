package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.edu.fatec.devstart.model.Avaliacao;

/**
 * Repositório da pesquisa de satisfação. Não altera o InscricaoRepository
 * compartilhado: todas as consultas ficam restritas à tabela avaliacao.
 */
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

	// Regra de uma avaliação por inscrição (verificada antes de salvar)
	boolean existsByInscricaoId(Long inscricaoId);

	// Média geral; COALESCE evita retorno nulo quando ainda não há avaliações
	@Query("select coalesce(avg(a.nota), 0.0) from Avaliacao a")
	Double calcularMediaGeral();

	// Últimas avaliações com a inscrição carregada junto (evita consultas extras)
	@Query("select a from Avaliacao a join fetch a.inscricao "
			+ "order by a.dataCriacao desc, a.id desc")
	List<Avaliacao> listarRecentes();
}
