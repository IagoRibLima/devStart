package br.edu.fatec.devstart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Interesse;
import br.edu.fatec.devstart.model.TotalTrilha;
import br.edu.fatec.devstart.model.TrilhaInteresse;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import br.edu.fatec.devstart.repository.InteresseRepository;

@Service
public class InteresseService {

	public enum Resultado {
		CRIADO, ATUALIZADO, SEM_ALTERACAO
	}

	private final InteresseRepository interesseRepository;
	private final InscricaoRepository inscricaoRepository;

	public InteresseService(InteresseRepository interesseRepository, InscricaoRepository inscricaoRepository) {
		this.interesseRepository = interesseRepository;
		this.inscricaoRepository = inscricaoRepository;
	}

	@Transactional(readOnly = true)
	public List<Inscricao> listarInscricoes() {
		return inscricaoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
	}

	@Transactional(readOnly = true)
	public List<Interesse> listarInteresses() {
		return interesseRepository.listarComInscricao();
	}

	@Transactional(readOnly = true)
	public List<TotalTrilha> totaisPorTrilha() {
		Map<TrilhaInteresse, Long> contagem = new EnumMap<>(TrilhaInteresse.class);
		for (TrilhaInteresse trilha : TrilhaInteresse.values()) {
			contagem.put(trilha, 0L);
		}
		for (InteresseRepository.TotalPorTrilha linha : interesseRepository.contarPorTrilha()) {
			contagem.put(linha.getTrilha(), linha.getTotal());
		}

		long totalGeral = contagem.values().stream().mapToLong(Long::longValue).sum();
		List<TotalTrilha> totais = new ArrayList<>();
		for (Map.Entry<TrilhaInteresse, Long> item : contagem.entrySet()) {
			int percentual = totalGeral == 0 ? 0 : (int) Math.round(item.getValue() * 100.0 / totalGeral);
			totais.add(new TotalTrilha(item.getKey(), item.getValue(), percentual));
		}
		return totais;
	}

	@Transactional
	public Resultado registrar(Long inscricaoId, String trilhaInformada) {
		TrilhaInteresse trilha = TrilhaInteresse.deTexto(trilhaInformada)
				.orElseThrow(() -> new TrilhaDesconhecidaException(trilhaInformada));

		Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
				.orElseThrow(() -> new InscricaoNaoEncontradaException(inscricaoId));

		Optional<Interesse> existente = interesseRepository.findByInscricaoId(inscricao.getId());
		if (existente.isEmpty()) {
			interesseRepository.save(new Interesse(inscricao, trilha));
			return Resultado.CRIADO;
		}

		Interesse interesse = existente.get();
		if (interesse.getTrilha() == trilha) {
			return Resultado.SEM_ALTERACAO;
		}
		interesse.setTrilha(trilha);
		interesse.setDataRegistro(LocalDateTime.now());
		interesseRepository.save(interesse);
		return Resultado.ATUALIZADO;
	}

	public static class TrilhaDesconhecidaException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public TrilhaDesconhecidaException(String trilha) {
			super("Trilha desconhecida: " + trilha + ". Escolha Frontend, Backend, Dados ou Outras.");
		}
	}

	public static class InscricaoNaoEncontradaException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public InscricaoNaoEncontradaException(Long inscricaoId) {
			super("Não existe inscrição com o ID " + inscricaoId + ". Nenhum interesse foi registrado.");
		}
	}
}
