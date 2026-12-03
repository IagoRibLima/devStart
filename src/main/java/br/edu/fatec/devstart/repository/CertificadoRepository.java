package br.edu.fatec.devstart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.Certificado;

/**
 * Repositório JPA dos certificados emitidos.
 */
public interface CertificadoRepository
		extends JpaRepository<Certificado, Long> {

	// Procura o certificado de uma inscrição (se já foi emitido)
	Optional<Certificado> findByInscricaoId(Long inscricaoId);
}
