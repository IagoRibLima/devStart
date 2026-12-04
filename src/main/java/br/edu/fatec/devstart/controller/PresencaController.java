package br.edu.fatec.devstart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Presenca;
import br.edu.fatec.devstart.service.PresencaService;
import br.edu.fatec.devstart.service.PresencaService.InscricaoNaoEncontradaException;
import br.edu.fatec.devstart.service.PresencaService.PresencaDuplicadaException;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller do controle de presença.
 * Rotas obrigatórias: GET /modulos/presencas e POST /modulos/presencas/{inscricaoId}
 */
@Controller
@RequestMapping("/modulos/presencas")
public class PresencaController {

	private static final String VIEW_LISTA = "modulos/presencas/lista";
	private static final String VIEW_NAO_ENCONTRADO = "modulos/presencas/nao-encontrado";
	private static final String REDIRECT_LISTA = "redirect:/modulos/presencas";
	private static final String ATTR_TITULO_ERRO = "tituloErro";
	private static final String ATTR_MENSAGEM_ERRO = "mensagemErro";

	private final PresencaService presencaService;

	public PresencaController(PresencaService presencaService) {
		this.presencaService = presencaService;
	}

	// Rota obrigatória: lista presentes e ausentes com os totais
	@GetMapping({"", "/"})
	public String listar(Model model) {
		List<Presenca> presentes = presencaService.listarPresentes();
		List<Inscricao> ausentes = presencaService.listarAusentes();

		model.addAttribute("presentes", presentes);
		model.addAttribute("ausentes", ausentes);
		model.addAttribute("totalPresentes", (long) presentes.size());
		model.addAttribute("totalAusentes", (long) ausentes.size());
		model.addAttribute("totalInscritos", (long) presentes.size() + ausentes.size());
		return VIEW_LISTA;
	}

	// Rota obrigatória: registra a presença e redireciona (padrão Post-Redirect-Get)
	@PostMapping("/{inscricaoId}")
	public String registrar(
			@PathVariable Long inscricaoId,
			Model model,
			HttpServletResponse response,
			RedirectAttributes redirectAttributes) {
		try {
			Presenca presenca = presencaService.registrarPresenca(inscricaoId);
			redirectAttributes.addFlashAttribute(
					"mensagemSucesso",
					"Presença de " + presenca.getInscricao().getNome() + " registrada com sucesso.");
		} catch (InscricaoNaoEncontradaException ex) {
			// Inscrição inexistente: 404 amigável, sem gravar nada
			response.setStatus(HttpStatus.NOT_FOUND.value());
			model.addAttribute(ATTR_TITULO_ERRO, "Inscrição não encontrada");
			model.addAttribute(ATTR_MENSAGEM_ERRO, ex.getMessage() + " Nenhuma presença foi registrada.");
			return VIEW_NAO_ENCONTRADO;
		} catch (PresencaDuplicadaException ex) {
			// Registro duplicado: volta para a lista com aviso, sem gravar nada
			redirectAttributes.addFlashAttribute(ATTR_MENSAGEM_ERRO, ex.getMessage());
		}
		return REDIRECT_LISTA;
	}

	// Trata o caso em que o ID na URL não é um número (ex.: /modulos/presencas/abc)
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String tratarIdInvalido(Model model, HttpServletResponse response) {
		response.setStatus(HttpStatus.BAD_REQUEST.value());
		model.addAttribute(ATTR_TITULO_ERRO, "Identificador inválido");
		model.addAttribute(ATTR_MENSAGEM_ERRO,
				"O ID informado não é válido. Utilize um número inteiro para identificar a inscrição.");
		return VIEW_NAO_ENCONTRADO;
	}
}
