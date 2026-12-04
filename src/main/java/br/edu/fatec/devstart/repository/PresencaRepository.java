package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Presenca;

/**
 * Repositório JPA responsável por salvar e consultar as presenças.
 * Não altera o InscricaoRepository (arquivo compartilhado): as consultas de
 * ausentes usam a entidade Inscricao diretamente por meio de JPQL.
 */
public interface PresencaRepository extends JpaRepository<Presenca, Long> {

	// Verifica se a inscrição já tem presença registrada (evita duplicidade)
	boolean existsByInscricaoId(Long inscricaoId);

	// Presentes: traz a inscrição junto (join fetch) para evitar consultas extras na tela
	@Query("select p from Presenca p join fetch p.inscricao order by p.dataPresenca desc, p.id desc")
	List<Presenca> findPresentes();

	// Ausentes: inscrições que NÃO possuem nenhuma linha na tabela presenca
	@Query("select i from Inscricao i "
			+ "where not exists (select p.id from Presenca p where p.inscricao = i) "
			+ "order by i.nome")
	List<Inscricao> findAusentes();
}
