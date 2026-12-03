package br.edu.fatec.devstart.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.HistoricoExportacao;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.HistoricoExportacaoRepository;
import br.edu.fatec.devstart.repository.RelatorioInscricaoRepository;

@Service
public class RelatorioInscricaoService {

	private static final String SEPARADOR = ";";
	private static final String QUEBRA_LINHA = "\r\n";
	private static final String BOM_UTF8 = "\uFEFF";
	private static final String CABECALHO = "ID;Nome;E-mail;Telefone;Nível;Certificado";
	private static final int TAMANHO_MAXIMO_NIVEL = 30;

	private final RelatorioInscricaoRepository inscricaoRepository;
	private final HistoricoExportacaoRepository historicoRepository;

	public RelatorioInscricaoService(
			RelatorioInscricaoRepository inscricaoRepository,
			HistoricoExportacaoRepository historicoRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.historicoRepository = historicoRepository;
	}

	@Transactional(readOnly = true)
	public List<Inscricao> filtrar(String nivel, String certificado) {
		String nivelFiltro = normalizarNivel(nivel);
		Boolean certificadoFiltro = converterCertificado(certificado);

		if (nivelFiltro == null && certificadoFiltro == null) {
			return inscricaoRepository.findAllByOrderByIdAsc();
		}
		if (certificadoFiltro == null) {
			return inscricaoRepository.findByNivelOrderByIdAsc(nivelFiltro);
		}
		if (nivelFiltro == null) {
			return inscricaoRepository.findByAceitaCertificadoOrderByIdAsc(certificadoFiltro);
		}
		return inscricaoRepository.findByNivelAndAceitaCertificadoOrderByIdAsc(nivelFiltro, certificadoFiltro);
	}

	@Transactional(readOnly = true)
	public List<HistoricoExportacao> ultimasExportacoes() {
		return historicoRepository.findTop10ByOrderByDataExportacaoDescIdDesc();
	}

	@Transactional
	public byte[] exportar(String nivel, String certificado) {
		List<Inscricao> inscricoes = filtrar(nivel, certificado);

		Boolean certificadoFiltro = converterCertificado(certificado);
		String certificadoTexto = certificadoFiltro == null ? null : (certificadoFiltro ? "sim" : "nao");
		historicoRepository.save(
				new HistoricoExportacao(normalizarNivel(nivel), certificadoTexto, inscricoes.size()));

		return gerarCsv(inscricoes).getBytes(StandardCharsets.UTF_8);
	}

	String gerarCsv(List<Inscricao> inscricoes) {
		StringBuilder csv = new StringBuilder(BOM_UTF8);
		csv.append(CABECALHO).append(QUEBRA_LINHA);

		for (Inscricao i : inscricoes) {
			csv.append(i.getId()).append(SEPARADOR)
				.append(escapar(i.getNome())).append(SEPARADOR)
				.append(escapar(i.getEmail())).append(SEPARADOR)
				.append(escapar(i.getTelefone())).append(SEPARADOR)
				.append(escapar(i.getNivel())).append(SEPARADOR)
				.append(i.isAceitaCertificado() ? "Sim" : "Não")
				.append(QUEBRA_LINHA);
		}
		return csv.toString();
	}

	static String escapar(String valor) {
		if (valor == null) {
			return "";
		}
		boolean precisaAspas = valor.contains(";") || valor.contains(",") || valor.contains("\"")
				|| valor.contains("\n") || valor.contains("\r");
		if (!precisaAspas) {
			return valor;
		}
		return "\"" + valor.replace("\"", "\"\"") + "\"";
	}

	private String normalizarNivel(String nivel) {
		if (nivel == null || nivel.isBlank()) {
			return null;
		}
		String limpo = nivel.trim();
		return limpo.length() > TAMANHO_MAXIMO_NIVEL ? limpo.substring(0, TAMANHO_MAXIMO_NIVEL) : limpo;
	}

	private Boolean converterCertificado(String certificado) {
		if (certificado == null) {
			return null;
		}
		return switch (certificado.trim().toLowerCase()) {
			case "sim" -> Boolean.TRUE;
			case "nao" -> Boolean.FALSE;
			default -> null;
		};
	}
}