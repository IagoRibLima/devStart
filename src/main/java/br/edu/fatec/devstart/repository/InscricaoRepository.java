package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.Inscricao;

public interface InscricaoRepository
	extends JpaRepository<Inscricao, Long> {

	// Dupla 01 - busca por nome ou e-mail
	List<Inscricao> findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(String nome, String email);
}
