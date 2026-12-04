package br.edu.fatec.devstart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.SolicitacaoSuporte;
import br.edu.fatec.devstart.repository.SolicitacaoSuporteRepository;

@Controller
public class SuporteController {

	private static final String VIEW = "modulos/suporte/lista";
	private static final int LIMITE_ASSUNTO = 100;
	private static final int LIMITE_DESCRICAO = 1000;

	private final SolicitacaoSuporteRepository solicitacaoRepository;

	public SuporteController(SolicitacaoSuporteRepository solicitacaoRepository) {
		this.solicitacaoRepository = solicitacaoRepository;
	}

	@GetMapping("/modulos/suporte")
	public String listarSolicitacoes(Model model) {
		preencherFormulario(model, "", "", "");
		return VIEW;
	}

	@PostMapping("/modulos/suporte")
	public String registrarSolicitacao(@RequestParam(defaultValue = "") String email,
			@RequestParam(defaultValue = "") String assunto,
			@RequestParam(defaultValue = "") String descricao,
			Model model,
			RedirectAttributes ra) {

		String emailLimpo = email.trim();
		String assuntoLimpo = assunto.trim();
		String descricaoLimpa = descricao.trim();

		String erro = null;
		Inscricao participante = null;

		if (emailLimpo.isEmpty()) {
			erro = "Informe o e-mail do participante.";
		} else if (assuntoLimpo.isEmpty()) {
			erro = "Informe o assunto da solicitação.";
		} else if (assuntoLimpo.length() > LIMITE_ASSUNTO) {
			erro = "O assunto deve ter no máximo " + LIMITE_ASSUNTO + " caracteres.";
		} else if (descricaoLimpa.isEmpty()) {
			erro = "Informe a descrição da solicitação.";
		} else if (descricaoLimpa.length() > LIMITE_DESCRICAO) {
			erro = "A descrição deve ter no máximo " + LIMITE_DESCRICAO + " caracteres.";
		} else {
			participante = solicitacaoRepository.buscarParticipantesPorEmail(emailLimpo)
					.stream().findFirst().orElse(null);
			if (participante == null) {
				erro = "Participante não encontrado. Confira o e-mail informado.";
			}
		}

		if (erro != null) {
			model.addAttribute("erro", erro);
			preencherFormulario(model, email, assunto, descricao);
			return VIEW;
		}

		solicitacaoRepository.save(new SolicitacaoSuporte(assuntoLimpo, descricaoLimpa, participante));
		ra.addFlashAttribute("mensagem", "Solicitação de suporte registrada com sucesso.");
		return "redirect:/modulos/suporte";
	}

	@PostMapping("/modulos/suporte/{id}/resolver")
	public String resolverSolicitacao(@PathVariable Long id, RedirectAttributes ra) {

		SolicitacaoSuporte solicitacao = solicitacaoRepository.findById(id).orElse(null);

		if (solicitacao == null) {
			ra.addFlashAttribute("erro", "Solicitação não encontrada.");
		} else if (solicitacao.isResolvida()) {
			ra.addFlashAttribute("erro", "Esta solicitação já foi resolvida.");
		} else {
			solicitacao.resolver();
			solicitacaoRepository.save(solicitacao);
			ra.addFlashAttribute("mensagem", "Solicitação marcada como resolvida.");
		}

		return "redirect:/modulos/suporte";
	}

	private void preencherFormulario(Model model, String email, String assunto, String descricao) {
		model.addAttribute("solicitacoes", solicitacaoRepository.findAllByOrderByResolvidaAscDataAberturaDesc());
		model.addAttribute("totalAbertas", solicitacaoRepository.countByResolvidaFalse());
		model.addAttribute("email", email);
		model.addAttribute("assunto", assunto);
		model.addAttribute("descricao", descricao);
	}
}
