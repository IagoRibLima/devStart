package br.edu.fatec.devstart.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.IndicadorSalvo;
import br.edu.fatec.devstart.service.IndicadoresService;

// GET mostra o painel, POST guarda um retrato dos números
@Controller
@RequestMapping("/modulos/indicadores")
public class IndicadoresController {

	private static final String VIEW_LISTA = "modulos/indicadores/lista";
	private static final String REDIRECT_LISTA = "redirect:/modulos/indicadores";

	private final IndicadoresService indicadoresService;

	public IndicadoresController(IndicadoresService indicadoresService) {
		this.indicadoresService = indicadoresService;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("indicadores", indicadoresService.calcular());
		model.addAttribute("historico", indicadoresService.listarHistorico());
		return VIEW_LISTA;
	}

	@PostMapping("/salvar")
	public String salvar(RedirectAttributes redirectAttributes) {
		Optional<IndicadorSalvo> salvo = indicadoresService.salvar();

		if (salvo.isEmpty()) {
			redirectAttributes.addFlashAttribute(
					"mensagemErro",
					"Não tem inscrição cadastrada. Nada foi salvo.");
		} else {
			redirectAttributes.addFlashAttribute(
					"mensagemSucesso",
					"Indicadores salvos com sucesso.");
		}

		return REDIRECT_LISTA;
	}
}
