package br.edu.fatec.devstart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.edu.fatec.devstart.model.Interesse;
import br.edu.fatec.devstart.model.TrilhaInteresse;

public interface InteresseRepository extends JpaRepository<Interesse, Long> {

	Optional<Interesse> findByInscricaoId(Long inscricaoId);

	@Query("select i from Interesse i join fetch i.inscricao order by i.dataRegistro desc, i.id desc")
	List<Interesse> listarComInscricao();

	@Query("select i.trilha as trilha, count(i) as total from Interesse i group by i.trilha")
	List<TotalPorTrilha> contarPorTrilha();

	interface TotalPorTrilha {
		TrilhaInteresse getTrilha();

		long getTotal();
	}
}
