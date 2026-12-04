package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.fatec.devstart.model.Duvida;
import br.edu.fatec.devstart.model.Inscricao;

public interface DuvidaRepository extends JpaRepository<Duvida, Long> {

	@Query("select i from Inscricao i where lower(i.email) = lower(:email) order by i.id")
	List<Inscricao> buscarParticipantesPorEmail(@Param("email") String email);
}