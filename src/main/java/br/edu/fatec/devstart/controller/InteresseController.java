package br.edu.fatec.devstart.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.InteresseForm;
import br.edu.fatec.devstart.model.TotalTrilha;
import br.edu.fatec.devstart.model.TrilhaInteresse;
import br.edu.fatec.devstart.service.InteresseService;
import br.edu.fatec.devstart.service.InteresseService.InscricaoNaoEncontradaException;
import br.edu.fatec.devstart.service.InteresseService.Resultado;
import br.edu.fatec.devstart.service.InteresseService.TrilhaDesconhecidaException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/modulos/interesses")
public class InteresseController {

	private static final String VIEW_LISTA = "modulos/interesses/lista";
	private static final String REDIRECT_LISTA = "redirect:/modulos/interesses";
	private static final String ATTR_FORM = "form";
	private static final String ATTR_MENSAGEM_ERRO = "mensagemErro";

	private final InteresseService interesseService;

	public InteresseController(InteresseService interesseService) {
		this.interesseService = interesseService;
	}

	@GetMapping({"", "/"})
	public String exibir(Model model) {
		if (!model.containsAttribute(ATTR_FORM)) {
			model.addAttribute(ATTR_FORM, new InteresseForm());
		}
		carregarDadosDaPagina(model);
		return VIEW_LISTA;
	}

	@PostMapping({"", "/"})
	public String registrar(
			@Valid @ModelAttribute(ATTR_FORM) InteresseForm form,
			BindingResult bindingResult,
			Model model,
			HttpServletResponse response,
			RedirectAttributes redirectAttributes) {

		if (bindingResult.hasErrors()) {
			return reexibirComErro(model, response, HttpStatus.BAD_REQUEST,
					"Não foi possível registrar o interesse. Verifique os campos destacados.");
		}

		try {
			Long inscricaoId = Long.valueOf(form.getInscricaoId());
			Resultado resultado = interesseService.registrar(inscricaoId, form.getTrilha());
			redirectAttributes.addFlashAttribute("mensagemSucesso", mensagemDeSucesso(resultado, inscricaoId, form.getTrilha()));
			return REDIRECT_LISTA;
		} catch (TrilhaDesconhecidaException ex) {
			bindingResult.rejectValue("trilha", "trilha.desconhecida", ex.getMessage());
			return reexibirComErro(model, response, HttpStatus.BAD_REQUEST, ex.getMessage());
		} catch (InscricaoNaoEncontradaException ex) {
			bindingResult.rejectValue("inscricaoId", "inscricao.inexistente", "Inscrição não encontrada");
			return reexibirComErro(model, response, HttpStatus.NOT_FOUND, ex.getMessage());
		} catch (DataIntegrityViolationException ex) {
			return reexibirComErro(model, response, HttpStatus.CONFLICT,
					"Esta inscrição acabou de receber um interesse. Atualize a página e tente novamente.");
		}
	}

	private String reexibirComErro(Model model, HttpServletResponse response, HttpStatus status, String mensagem) {
		response.setStatus(status.value());
		model.addAttribute(ATTR_MENSAGEM_ERRO, mensagem);
		carregarDadosDaPagina(model);
		return VIEW_LISTA;
	}

	private void carregarDadosDaPagina(Model model) {
		var totais = interesseService.totaisPorTrilha();
		model.addAttribute("trilhas", TrilhaInteresse.values());
		model.addAttribute("inscricoes", interesseService.listarInscricoes());
		model.addAttribute("interesses", interesseService.listarInteresses());
		model.addAttribute("totais", totais);
		model.addAttribute("totalGeral", totais.stream().mapToLong(TotalTrilha::total).sum());
	}

	private String mensagemDeSucesso(Resultado resultado, Long inscricaoId, String trilhaInformada) {
		String trilha = TrilhaInteresse.deTexto(trilhaInformada).map(TrilhaInteresse::getDescricao).orElse(trilhaInformada);
		return switch (resultado) {
			case CRIADO -> "Interesse em " + trilha + " registrado para a inscrição #" + inscricaoId + ".";
			case ATUALIZADO -> "Trilha da inscrição #" + inscricaoId + " alterada para " + trilha + ".";
			case SEM_ALTERACAO -> "A inscrição #" + inscricaoId + " já estava registrada em " + trilha + ".";
		};
	}
}
