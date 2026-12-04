package br.edu.fatec.devstart.controller;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Avaliacao;
import br.edu.fatec.devstart.model.AvaliacaoForm;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.AvaliacaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import jakarta.validation.Valid;

/**
 * Módulo da Dupla 06 — Pesquisa de satisfação.
 * Rotas obrigatórias:
 *   GET  /modulos/avaliacoes  -> formulário, média geral e total
 *   POST /modulos/avaliacoes  -> registra a avaliação (Post/Redirect/Get)
 */
@Controller
@RequestMapping("/modulos/avaliacoes")
public class AvaliacaoController {

	private static final String VIEW = "modulos/avaliacoes/avaliacoes";
	private static final String REDIRECT = "redirect:/modulos/avaliacoes";
	private static final String ATTR_ERRO = "mensagemErro";
	private static final String ATTR_SUCESSO = "mensagemSucesso";
	private static final String MSG_JA_AVALIADA =
			"Esta inscrição já enviou uma avaliação. Cada inscrição pode avaliar uma única vez.";

	private final InscricaoRepository inscricaoRepository;
	private final AvaliacaoRepository avaliacaoRepository;

	public AvaliacaoController(
			InscricaoRepository inscricaoRepository,
			AvaliacaoRepository avaliacaoRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.avaliacaoRepository = avaliacaoRepository;
	}

	// Rota obrigatória: mostra o formulário e o resumo das avaliações
	@GetMapping
	public String exibir(Model model) {
		List<Inscricao> inscricoes = inscricaoRepository.findAll(
				Sort.by(Sort.Direction.ASC, "id"));

		double media = Optional.ofNullable(avaliacaoRepository.calcularMediaGeral()).orElse(0.0);
		double mediaArredondada = Math.round(media * 10.0) / 10.0;

		model.addAttribute("inscricoes", inscricoes);
		model.addAttribute("ultimasAvaliacoes", avaliacaoRepository.listarRecentes());
		model.addAttribute("totalAvaliacoes", avaliacaoRepository.count());
		model.addAttribute("mediaGeral", mediaArredondada);
		model.addAttribute("mediaGeralFormatada", String.format(
				Locale.forLanguageTag("pt-BR"), "%.1f", mediaArredondada));
		return VIEW;
	}

	// Rota obrigatória: valida de novo no servidor e grava (PRG)
	@PostMapping
	public String registrar(
			@Valid @ModelAttribute("avaliacaoForm") AvaliacaoForm form,
			BindingResult resultado,
			RedirectAttributes redirectAttributes) {

		if (resultado.hasErrors()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO, mensagemDeValidacao(resultado));
			return REDIRECT;
		}

		Optional<Inscricao> inscricaoOpt = inscricaoRepository.findById(form.getInscricaoId());
		if (inscricaoOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"Inscrição não encontrada. A avaliação não foi registrada.");
			return REDIRECT;
		}

		Inscricao inscricao = inscricaoOpt.get();

		if (avaliacaoRepository.existsByInscricaoId(inscricao.getId())) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO, MSG_JA_AVALIADA);
			return REDIRECT;
		}

		Avaliacao avaliacao = new Avaliacao();
		avaliacao.setInscricao(inscricao);
		avaliacao.setNota(form.getNota());
		avaliacao.setComentario(normalizarComentario(form.getComentario()));

		try {
			// O flush força o banco a validar o UNIQUE antes de responder ao usuário
			avaliacaoRepository.saveAndFlush(avaliacao);
		} catch (DataIntegrityViolationException ex) {
			// Proteção extra: duas requisições simultâneas podem passar pelo exists
			redirectAttributes.addFlashAttribute(ATTR_ERRO, MSG_JA_AVALIADA);
			return REDIRECT;
		}

		redirectAttributes.addFlashAttribute(ATTR_SUCESSO,
				"Avaliação de " + inscricao.getNome() + " registrada com sucesso. Obrigado!");
		return REDIRECT;
	}

	private String normalizarComentario(String comentario) {
		if (comentario == null) {
			return null;
		}
		String limpo = comentario.trim();
		return limpo.isEmpty() ? null : limpo;
	}

	private String mensagemDeValidacao(BindingResult resultado) {
		if (resultado.hasFieldErrors("nota")) {
			return "A nota deve ser um número inteiro de 1 a 5.";
		}
		if (resultado.hasFieldErrors("inscricaoId")) {
			return "Selecione uma inscrição válida.";
		}
		if (resultado.hasFieldErrors("comentario")) {
			return "O comentário deve ter no máximo 500 caracteres.";
		}
		return "Revise os dados informados e tente novamente.";
	}
}
