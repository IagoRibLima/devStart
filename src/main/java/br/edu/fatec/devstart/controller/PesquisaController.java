package br.edu.fatec.devstart.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.HistoricoPesquisa;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.HistoricoPesquisaRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

@Controller
public class PesquisaController {

	static final int TAMANHO_MAXIMO_TERMO = 150;
	static final String MENSAGEM_TERMO_VAZIO = "Informe um nome ou e-mail para pesquisar.";
	static final String MENSAGEM_TERMO_LONGO = "O termo de pesquisa deve ter no máximo "
			+ TAMANHO_MAXIMO_TERMO + " caracteres.";

	private static final String VIEW_PESQUISA = "modulos/pesquisa";
	private static final String REDIRECT_PESQUISA = "redirect:/" + VIEW_PESQUISA;
	private static final String ATRIBUTO_MENSAGEM_ERRO = "mensagemErro";

	private final InscricaoRepository inscricaoRepository;
	private final HistoricoPesquisaRepository historicoPesquisaRepository;

	public PesquisaController(InscricaoRepository inscricaoRepository,
			HistoricoPesquisaRepository historicoPesquisaRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.historicoPesquisaRepository = historicoPesquisaRepository;
	}

	@GetMapping("/modulos/pesquisa")
	public String formularioPesquisa(Model model) {
		model.addAttribute("historico",
				historicoPesquisaRepository.findAllByOrderByDataHoraDesc(PageRequest.of(0, 10)));
		return VIEW_PESQUISA;
	}

	@GetMapping("/modulos/pesquisa/resultados")
	public String resultadosPesquisa(
			@RequestParam(name = "termo", required = false) String termo,
			Model model,
			RedirectAttributes redirectAttributes) {

		String termoTratado = termo == null ? "" : termo.trim();

		if (termoTratado.isEmpty()) {
			redirectAttributes.addFlashAttribute(ATRIBUTO_MENSAGEM_ERRO, MENSAGEM_TERMO_VAZIO);
			return REDIRECT_PESQUISA;
		}

		if (termoTratado.length() > TAMANHO_MAXIMO_TERMO) {
			redirectAttributes.addFlashAttribute(ATRIBUTO_MENSAGEM_ERRO, MENSAGEM_TERMO_LONGO);
			return REDIRECT_PESQUISA;
		}

		List<Inscricao> resultados = inscricaoRepository
				.findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(termoTratado, termoTratado);

		historicoPesquisaRepository.save(new HistoricoPesquisa(termoTratado, resultados.size(), LocalDateTime.now()));

		model.addAttribute("termo", termoTratado);
		model.addAttribute("resultados", resultados);
		model.addAttribute("semResultados", resultados.isEmpty());
		return "modulos/resultados";
	}
}
