package br.edu.fatec.devstart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.IndicadorSalvo;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.IndicadorSalvoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

@Service
public class IndicadoresService {

	private final InscricaoRepository inscricaoRepository;
	private final IndicadorSalvoRepository indicadorSalvoRepository;

	public IndicadoresService(
			InscricaoRepository inscricaoRepository,
			IndicadorSalvoRepository indicadorSalvoRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.indicadorSalvoRepository = indicadorSalvoRepository;
	}

	// um findAll e acabou, o banco já fez a parte chata
	public IndicadorSalvo calcular() {
		List<Inscricao> inscricoes = inscricaoRepository.findAll();

		long iniciante = 0;
		long basico = 0;
		long intermediario = 0;
		long aceitaCertificado = 0;

		for (Inscricao inscricao : inscricoes) {
			// shortcut: só os 3 níveis do formulário; se aparecer outro, cria outra coluna
			if ("iniciante".equals(inscricao.getNivel())) {
				iniciante++;
			} else if ("basico".equals(inscricao.getNivel())) {
				basico++;
			} else if ("intermediario".equals(inscricao.getNivel())) {
				intermediario++;
			}
			if (inscricao.isAceitaCertificado()) {
				aceitaCertificado++;
			}
		}

		IndicadorSalvo indicadores = new IndicadorSalvo();
		indicadores.setDataSalvamento(LocalDateTime.now());
		indicadores.setTotalInscricoes((long) inscricoes.size());
		indicadores.setTotalIniciante(iniciante);
		indicadores.setTotalBasico(basico);
		indicadores.setTotalIntermediario(intermediario);
		indicadores.setTotalAceitaCertificado(aceitaCertificado);
		indicadores.setPercentualCertificado(
				inscricoes.isEmpty() ? 0
						: (int) Math.round(aceitaCertificado * 100.0 / inscricoes.size()));
		return indicadores;
	}

	@Transactional(readOnly = true)
	public List<IndicadorSalvo> listarHistorico() {
		return indicadorSalvoRepository.findAllByOrderByDataSalvamentoDescIdDesc();
	}

	// vazio = não tinha inscrição, então não grava nada
	@Transactional
	public Optional<IndicadorSalvo> salvar() {
		IndicadorSalvo indicadores = calcular();
		if (indicadores.getTotalInscricoes() == 0) {
			return Optional.empty();
		}
		return Optional.of(indicadorSalvoRepository.save(indicadores));
	}
}
