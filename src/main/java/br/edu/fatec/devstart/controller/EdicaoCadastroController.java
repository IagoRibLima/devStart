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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.AuditoriaInscricao;
import br.edu.fatec.devstart.model.EdicaoCadastroForm;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.service.EdicaoCadastroService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Controller responsável pelas rotas de edição cadastral e exibição da auditoria.
 * Rotas obrigatórias: GET e POST /modulos/cadastros/{id}/editar
 * Rotas intermediárias de apoio: /modulos/cadastros, /modulos/cadastros/buscar e /modulos/cadastros/{id}
 */
@Controller
@RequestMapping("/modulos/cadastros")
public class EdicaoCadastroController {

	private static final String VIEW_LISTA = "modulos/cadastros/lista";
	private static final String VIEW_EDITAR = "modulos/cadastros/editar";
	private static final String VIEW_NAO_ENCONTRADO = "modulos/cadastros/nao-encontrado";
	private static final String ATTR_TITULO_ERRO = "tituloErro";
	private static final String ATTR_MENSAGEM_ERRO = "mensagemErro";

	private final EdicaoCadastroService edicaoCadastroService;

	public EdicaoCadastroController(EdicaoCadastroService edicaoCadastroService) {
		this.edicaoCadastroService = edicaoCadastroService;
	}

	// Rota intermediária: exibe a central do módulo com busca por ID e lista de participantes
	@GetMapping({"", "/"})
	public String exibirCentralCadastros(Model model) {
		model.addAttribute("inscricoes", edicaoCadastroService.listarInscricoes());
		return VIEW_LISTA;
	}

	// Rota auxiliar de busca: recebe o ID digitado no formulário e redireciona para a tela de edição
	@GetMapping("/buscar")
	public String buscarPorId(
			@RequestParam(name = "id", required = false) String idInformado,
			RedirectAttributes redirectAttributes) {
		if (idInformado == null || idInformado.isBlank()) {
			redirectAttributes.addFlashAttribute(
					ATTR_MENSAGEM_ERRO,
					"Informe o ID do participante para abrir a edição.");
			return "redirect:/modulos/cadastros";
		}

		try {
			long id = Long.parseLong(idInformado.trim());
			if (id <= 0) {
				redirectAttributes.addFlashAttribute(
						ATTR_MENSAGEM_ERRO,
						"Informe um número de ID válido (maior que zero).");
				return "redirect:/modulos/cadastros";
			}
			return "redirect:/modulos/cadastros/" + id + "/editar";
		} catch (NumberFormatException ex) {
			redirectAttributes.addFlashAttribute(
					ATTR_MENSAGEM_ERRO,
					"O ID informado não é válido. Digite apenas números inteiros.");
			return "redirect:/modulos/cadastros";
		}
	}

	// Rota intermediária: redireciona /modulos/cadastros/{id} diretamente para /modulos/cadastros/{id}/editar
	@GetMapping({"/{id}", "/{id}/"})
	public String redirecionarParaEdicao(@PathVariable Long id) {
		return "redirect:/modulos/cadastros/" + id + "/editar";
	}

	// Rota obrigatória: carrega o formulário preenchido e o histórico de auditoria do participante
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

	// Rota obrigatória: valida os dados enviados, atualiza o cadastro e registra a auditoria
	@PostMapping("/{id}/editar")
	public String processarEdicao(
			@PathVariable Long id,
			@Valid @ModelAttribute("form") EdicaoCadastroForm form,
			BindingResult bindingResult,
			Model model,
			HttpServletResponse response,
			RedirectAttributes redirectAttributes) {
		// Se o ID não existir, retorna 404 amigável sem mexer no banco
		Optional<Inscricao> inscricaoOpt = edicaoCadastroService.buscarInscricaoPorId(id);
		if (inscricaoOpt.isEmpty()) {
			response.setStatus(HttpStatus.NOT_FOUND.value());
			model.addAttribute(ATTR_TITULO_ERRO, "Participante não encontrado");
			model.addAttribute(ATTR_MENSAGEM_ERRO,
					"Não encontramos nenhuma inscrição cadastrada com o ID " + id
							+ ". Nenhuma alteração foi realizada.");
			return VIEW_NAO_ENCONTRADO;
		}

		// Se houver erro de validação (ex.: e-mail inválido), reexibe o formulário sem alterar o registro
		Inscricao inscricao = inscricaoOpt.get();
		if (bindingResult.hasErrors()) {
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			model.addAttribute("inscricao", inscricao);
			model.addAttribute("auditorias", edicaoCadastroService.listarHistoricoAuditoria(id));
			model.addAttribute(ATTR_MENSAGEM_ERRO,
					"Não foi possível salvar as alterações. Verifique os campos destacados abaixo.");
			return VIEW_EDITAR;
		}

		// Salva a alteração + auditoria e redireciona (padrão Post-Redirect-Get)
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

	// Trata o caso em que o usuário digita um ID não numérico na URL (ex.: /abc ou /abc/editar)
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String tratarIdInvalido(Model model, HttpServletResponse response) {
		response.setStatus(HttpStatus.BAD_REQUEST.value());
		model.addAttribute(ATTR_TITULO_ERRO, "Identificador inválido");
		model.addAttribute(ATTR_MENSAGEM_ERRO,
				"O ID informado não é válido. Utilize um número inteiro para localizar o participante.");
		return VIEW_NAO_ENCONTRADO;
	}
}
