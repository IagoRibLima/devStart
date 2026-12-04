package br.edu.fatec.devstart.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Presenca;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import br.edu.fatec.devstart.repository.PresencaRepository;

/**
 * Camada de regras de negócio do controle de presença.
 */
@Service
public class PresencaService {

	private final InscricaoRepository inscricaoRepository;
	private final PresencaRepository presencaRepository;

	public PresencaService(
			InscricaoRepository inscricaoRepository,
			PresencaRepository presencaRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.presencaRepository = presencaRepository;
	}

	// Lista quem já teve a presença confirmada (mais recentes primeiro)
	@Transactional(readOnly = true)
	public List<Presenca> listarPresentes() {
		return presencaRepository.findPresentes();
	}

	// Lista quem ainda não teve a presença confirmada
	@Transactional(readOnly = true)
	public List<Inscricao> listarAusentes() {
		return presencaRepository.findAusentes();
	}

	/**
	 * Registra a presença de uma inscrição.
	 * - Inscrição inexistente: lança InscricaoNaoEncontradaException.
	 * - Presença já registrada: lança PresencaDuplicadaException (nada é gravado).
	 */
	@Transactional
	public Presenca registrarPresenca(Long inscricaoId) {
		Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
				.orElseThrow(() -> new InscricaoNaoEncontradaException(inscricaoId));

		if (presencaRepository.existsByInscricaoId(inscricaoId)) {
			throw new PresencaDuplicadaException(inscricao.getNome());
		}

		Presenca presenca = new Presenca();
		presenca.setInscricao(inscricao);

		try {
			return presencaRepository.saveAndFlush(presenca);
		} catch (DataIntegrityViolationException ex) {
			// Última defesa: a constraint UNIQUE do banco barrou uma corrida entre dois envios
			throw new PresencaDuplicadaException(inscricao.getNome());
		}
	}

	/** Lançada quando o ID informado não corresponde a nenhuma inscrição. */
	public static class InscricaoNaoEncontradaException extends RuntimeException {

		private static final long serialVersionUID = 1L;

		public InscricaoNaoEncontradaException(Long id) {
			super("Não encontramos nenhuma inscrição cadastrada com o ID " + id + ".");
		}
	}

	/** Lançada quando a presença da inscrição já foi registrada antes. */
	public static class PresencaDuplicadaException extends RuntimeException {

		private static final long serialVersionUID = 1L;

		public PresencaDuplicadaException(String nome) {
			super("A presença de " + nome + " já foi registrada. Nenhum novo registro foi criado.");
		}
	}
}
