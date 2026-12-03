package br.edu.fatec.devstart.controller;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Certificado;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.CertificadoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Módulo da Dupla 05 — Emissão de certificado.
 * Rotas obrigatórias:
 *   GET  /modulos/certificados
 *   POST /modulos/certificados/emitir/{inscricaoId}
 *   GET  /modulos/certificados/{id}/imprimir
 */
@Controller
@RequestMapping("/modulos/certificados")
public class CertificadoController {

	private static final String VIEW_LISTA = "modulos/certificados/lista";
	private static final String VIEW_IMPRIMIR = "modulos/certificados/imprimir";
	private static final String REDIRECT_LISTA = "redirect:/modulos/certificados";
	private static final String ATTR_ERRO = "mensagemErro";

	private final InscricaoRepository inscricaoRepository;
	private final CertificadoRepository certificadoRepository;

	public CertificadoController(
			InscricaoRepository inscricaoRepository,
			CertificadoRepository certificadoRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.certificadoRepository = certificadoRepository;
	}

	// Lista as inscrições e mostra se cada uma já tem certificado emitido
	@GetMapping
	public String listar(Model model) {
		// Mapa: id da inscrição -> id do certificado já emitido
		Map<Long, Long> emitidos = certificadoRepository.findAll().stream()
				.collect(Collectors.toMap(
						c -> c.getInscricao().getId(),
						Certificado::getId,
						(a, b) -> a));

		model.addAttribute("inscricoes",
				inscricaoRepository.findAll(Sort.by(Sort.Direction.ASC, "id")));
		model.addAttribute("emitidos", emitidos);
		return VIEW_LISTA;
	}

	// Confere a participação, emite o certificado e abre a página de impressão
	@PostMapping("/emitir/{inscricaoId}")
	public String emitir(
			@PathVariable Long inscricaoId,
			RedirectAttributes redirectAttributes) {

		Optional<Inscricao> inscricaoOpt = inscricaoRepository.findById(inscricaoId);
		if (inscricaoOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"Inscrição não encontrada. Nenhum certificado foi emitido.");
			return REDIRECT_LISTA;
		}

		Inscricao inscricao = inscricaoOpt.get();

		if (!participacaoConfirmada(inscricao)) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"Participação não confirmada para " + inscricao.getNome()
							+ ". O certificado não foi emitido.");
			return REDIRECT_LISTA;
		}

		if (certificadoRepository.findByInscricaoId(inscricaoId).isPresent()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"O certificado de " + inscricao.getNome() + " já foi emitido.");
			return REDIRECT_LISTA;
		}

		Certificado certificado = new Certificado();
		certificado.setInscricao(inscricao);
		certificado.setCodigo(UUID.randomUUID().toString());
		certificadoRepository.save(certificado);

		return "redirect:/modulos/certificados/" + certificado.getId() + "/imprimir";
	}

	// Mostra o certificado em formato imprimível
	@GetMapping("/{id}/imprimir")
	public String imprimir(
			@PathVariable Long id,
			Model model,
			RedirectAttributes redirectAttributes) {

		Optional<Certificado> certificadoOpt = certificadoRepository.findById(id);
		if (certificadoOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"Certificado não encontrado.");
			return REDIRECT_LISTA;
		}

		model.addAttribute("certificado", certificadoOpt.get());
		return VIEW_IMPRIMIR;
	}

	// ID não numérico na URL (ex.: /modulos/certificados/abc/imprimir)
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String tratarIdInvalido(RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute(ATTR_ERRO, "Identificador inválido.");
		return REDIRECT_LISTA;
	}

	/*
	 * ÚNICO ponto que decide se a pessoa participou.
	 * Por enquanto usa o campo "aceita certificado" da inscrição, porque o
	 * controle de presença (Dupla 04, V6) ainda não foi integrado.
	 * Quando a Dupla 04 estiver na main, só este método precisa mudar
	 * (ex.: consultar o repositório de presenças). As rotas não mudam.
	 */
	private boolean participacaoConfirmada(Inscricao inscricao) {
		return inscricao.isAceitaCertificado();
	}
}
