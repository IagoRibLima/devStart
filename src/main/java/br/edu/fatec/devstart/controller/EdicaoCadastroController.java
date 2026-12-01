package br.edu.fatec.devstart.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.AuditoriaInscricao;
import br.edu.fatec.devstart.model.EdicaoCadastroForm;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.service.EdicaoCadastroService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/modulos/cadastros")
public class EdicaoCadastroController {

	private static final String VIEW_EDITAR = "modulos/cadastros/editar";
	private static final String VIEW_NAO_ENCONTRADO = "modulos/cadastros/nao-encontrado";
	private static final String ATTR_TITULO_ERRO = "tituloErro";
	private static final String ATTR_MENSAGEM_ERRO = "mensagemErro";

	private final EdicaoCadastroService edicaoCadastroService;

	public EdicaoCadastroController(EdicaoCadastroService edicaoCadastroService) {
		this.edicaoCadastroService = edicaoCadastroService;
	}

	@GetMapping("/{id}/editar")
	public String exibirFormularioEdicao(
			@PathVariable Long id,
			Model model,
			HttpServletResponse response) {
		Optional<Inscricao> inscricaoOpt = edicaoCadastroService.buscarInscricaoPorId(id);
		if (inscricaoOpt.isEmpty()) {
			response.setStatus(HttpStatus.NOT_FOUND.value());
			model.addAttribute(ATTR_TITULO_ERRO, "Participante não encontrado");
			model.addAttribute(ATTR_MENSAGEM_ERRO,
					"Não encontramos nenhuma inscrição cadastrada com o ID " + id + ".");
			return VIEW_NAO_ENCONTRADO;
		}

		Inscricao inscricao = inscricaoOpt.get();
		model.addAttribute("inscricao", inscricao);
		model.addAttribute("form", EdicaoCadastroForm.fromInscricao(inscricao));
		model.addAttribute("auditorias", edicaoCadastroService.listarHistoricoAuditoria(id));
		return VIEW_EDITAR;
	}

	@PostMapping("/{id}/editar")
	public String processarEdicao(
			@PathVariable Long id,
			@Valid @ModelAttribute("form") EdicaoCadastroForm form,
			BindingResult bindingResult,
			Model model,
			HttpServletResponse response,
			RedirectAttributes redirectAttributes) {
		Optional<Inscricao> inscricaoOpt = edicaoCadastroService.buscarInscricaoPorId(id);
		if (inscricaoOpt.isEmpty()) {
			response.setStatus(HttpStatus.NOT_FOUND.value());
			model.addAttribute(ATTR_TITULO_ERRO, "Participante não encontrado");
			model.addAttribute(ATTR_MENSAGEM_ERRO,
					"Não encontramos nenhuma inscrição cadastrada com o ID " + id
							+ ". Nenhuma alteração foi realizada.");
			return VIEW_NAO_ENCONTRADO;
		}

		Inscricao inscricao = inscricaoOpt.get();
		if (bindingResult.hasErrors()) {
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			model.addAttribute("inscricao", inscricao);
			model.addAttribute("auditorias", edicaoCadastroService.listarHistoricoAuditoria(id));
			model.addAttribute(ATTR_MENSAGEM_ERRO,
					"Não foi possível salvar as alterações. Verifique os campos destacados abaixo.");
			return VIEW_EDITAR;
		}

		Optional<AuditoriaInscricao> auditoria = edicaoCadastroService.atualizarCadastro(inscricao, form);
		if (auditoria.isPresent()) {
			redirectAttributes.addFlashAttribute(
					"mensagemSucesso",
					"Cadastro atualizado com sucesso e alteração registrada na auditoria.");
		} else {
			redirectAttributes.addFlashAttribute(
					"mensagemInfo",
					"Nenhuma alteração foi detectada nos dados informados.");
		}

		return "redirect:/modulos/cadastros/" + id + "/editar";
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String tratarIdInvalido(Model model, HttpServletResponse response) {
		response.setStatus(HttpStatus.BAD_REQUEST.value());
		model.addAttribute(ATTR_TITULO_ERRO, "Identificador inválido");
		model.addAttribute(ATTR_MENSAGEM_ERRO,
				"O ID informado não é válido. Utilize um número inteiro para localizar o participante.");
		return VIEW_NAO_ENCONTRADO;
	}
}
