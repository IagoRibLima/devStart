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
		return "modulos/pesquisa";
	}

	@GetMapping("/modulos/pesquisa/resultados")
	public String resultadosPesquisa(
			@RequestParam(name = "termo", required = false) String termo,
			Model model,
			RedirectAttributes redirectAttributes) {

		String termoTratado = termo == null ? "" : termo.trim();

		if (termoTratado.isEmpty()) {
			redirectAttributes.addFlashAttribute("mensagemErro", "Informe um nome ou e-mail para pesquisar.");
			return "redirect:/modulos/pesquisa";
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
