// dupla 7 - comunicados - Murilo e Sarah

package br.edu.fatec.devstart.controller;

import java.util.Optional;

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

import br.edu.fatec.devstart.model.Comunicado;
import br.edu.fatec.devstart.model.ComunicadoForm;
import br.edu.fatec.devstart.repository.ComunicadoRepository;
import jakarta.validation.Valid;

// Dupla 07 - Central de comunicados
// rotas da ficha: GET /modulos/comunicados, GET /modulos/comunicados/novo e POST /modulos/comunicados
// o /gerenciar e o /{id}/alternar a gente criou pra dar pra ativar e desativar
//
// o @RequestMapping faz todas as rotas daqui comecarem com /modulos/comunicados
@Controller
@RequestMapping("/modulos/comunicados")
public class ComunicadoController {

	// nomes das paginas (ficam em templates/modulos/comunicados)
	private static final String VIEW_LISTA = "modulos/comunicados/lista";
	private static final String VIEW_NOVO = "modulos/comunicados/novo";
	private static final String VIEW_GERENCIAR = "modulos/comunicados/gerenciar";

	// redirect manda o navegador abrir outra rota depois de salvar
	private static final String REDIRECT_LISTA = "redirect:/modulos/comunicados";
	private static final String REDIRECT_GERENCIAR = "redirect:/modulos/comunicados/gerenciar";

	// nome das mensagens verde (sucesso) e vermelha (erro) que aparecem nas paginas
	private static final String ATTR_SUCESSO = "mensagemSucesso";
	private static final String ATTR_ERRO = "mensagemErro";

	private final ComunicadoRepository comunicadoRepository;

	// o spring passa o repository sozinho aqui (injecao de dependencia)
	public ComunicadoController(ComunicadoRepository comunicadoRepository) {
		this.comunicadoRepository = comunicadoRepository;
	}

	// GET /modulos/comunicados
	// lista publica, so aparecem os ativos (o filtro ta no repository)
	@GetMapping
	public String listar(Model model) {
		model.addAttribute("comunicados",
				comunicadoRepository.findByAtivoTrueOrderByDataCriacaoDescIdDesc());
		return VIEW_LISTA;
	}

	// GET /modulos/comunicados/novo
	// manda um form vazio pro formulario preencher
	@GetMapping("/novo")
	public String novo(Model model) {
		model.addAttribute("comunicado", new ComunicadoForm());
		return VIEW_NOVO;
	}

	// POST /modulos/comunicados
	// recebe o que foi digitado no formulario
	// o @Valid confere as regras do ComunicadoForm (@NotBlank, @Size)
	// e o resultado da conferencia fica no BindingResult
	@PostMapping
	public String salvar(
			@Valid @ModelAttribute("comunicado") ComunicadoForm form,
			BindingResult resultado,
			RedirectAttributes redirectAttributes) {

		// deu erro (titulo vazio por exemplo), volta pro form sem salvar
		// o proprio form mostra a mensagem de erro embaixo do campo
		if (resultado.hasErrors()) {
			return VIEW_NOVO;
		}

		// passa os dados do form pra entidade e salva
		// como e sempre um objeto novo, nunca altera um comunicado que ja existe
		Comunicado comunicado = new Comunicado();
		comunicado.setTitulo(form.getTitulo());
		comunicado.setMensagem(form.getMensagem());
		comunicado.setAtivo(form.isAtivo());
		comunicadoRepository.save(comunicado);

		// marcou "publicar agora": vai pra lista publica, onde ele ja aparece
		if (comunicado.isAtivo()) {
			redirectAttributes.addFlashAttribute(ATTR_SUCESSO, "Comunicado publicado com sucesso.");
			return REDIRECT_LISTA;
		}

		// nao marcou: salva desativado e vai pro gerenciar, que e onde da pra ativar depois
		redirectAttributes.addFlashAttribute(ATTR_SUCESSO,
				"Comunicado salvo como desativado. Ele só aparece na lista pública depois de ativado.");
		return REDIRECT_GERENCIAR;
	}

	// GET /modulos/comunicados/gerenciar
	// aqui aparece tudo, ate os desativados, com o botao de ativar/desativar
	@GetMapping("/gerenciar")
	public String gerenciar(Model model) {
		model.addAttribute("comunicados",
				comunicadoRepository.findAllByOrderByDataCriacaoDescIdDesc());
		return VIEW_GERENCIAR;
	}

	// POST /modulos/comunicados/{id}/alternar
	// se ta ativo desativa, se ta desativado ativa
	@PostMapping("/{id}/alternar")
	public String alternar(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		// procura o comunicado pelo id (Optional porque pode nao achar)
		Optional<Comunicado> comunicadoOpt = comunicadoRepository.findById(id);
		if (comunicadoOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute(ATTR_ERRO,
					"Comunicado não encontrado. Nenhuma alteração foi feita.");
			return REDIRECT_GERENCIAR;
		}

		// o ! inverte: true vira false e false vira true
		Comunicado comunicado = comunicadoOpt.get();
		comunicado.setAtivo(!comunicado.isAtivo());
		comunicadoRepository.save(comunicado);

		if (comunicado.isAtivo()) {
			redirectAttributes.addFlashAttribute(ATTR_SUCESSO,
					"Comunicado ativado: agora ele aparece na lista pública.");
		} else {
			redirectAttributes.addFlashAttribute(ATTR_SUCESSO,
					"Comunicado desativado: ele não aparece mais na lista pública.");
		}
		return REDIRECT_GERENCIAR;
	}

	// cai aqui quando passam letra no lugar do id (ex: /abc/alternar)
	// sem isso a pagina dava erro, assim so mostra uma mensagem
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String tratarIdInvalido(RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute(ATTR_ERRO, "Identificador inválido.");
		return REDIRECT_GERENCIAR;
	}
}