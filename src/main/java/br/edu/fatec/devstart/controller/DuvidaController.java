package br.edu.fatec.devstart.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Duvida;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.DuvidaRepository;

@Controller
public class DuvidaController {

	private static final int LIMITE_TEXTO = 500;

	private final DuvidaRepository duvidaRepository;

	public DuvidaController(DuvidaRepository duvidaRepository) {
		this.duvidaRepository = duvidaRepository;
	}

	@GetMapping("/modulos/duvidas")
	public String listarDuvidas(Model model) {
		List<Duvida> duvidas = duvidaRepository.findAll();
		model.addAttribute("duvidas", duvidas);
		return "modulos/duvidas/duvida";
	}

	@GetMapping("/modulos/duvidas/nova")
	public String novaDuvida() {
		return "modulos/duvidas/nova-duvida";
	}

	@PostMapping("/modulos/duvidas")
	public String criarDuvida(@RequestParam String email,
			@RequestParam String texto,
			Model model,
			RedirectAttributes ra) {

		String erro = null;
		Inscricao participante = null;

		if (email == null || email.isBlank()) {
			erro = "Informe o e-mail do participante.";
		} else if (texto == null || texto.isBlank()) {
			erro = "Informe o texto da dúvida.";
		} else if (texto.length() > LIMITE_TEXTO) {
			erro = "O texto deve ter no máximo " + LIMITE_TEXTO + " caracteres.";
		} else {
			participante = duvidaRepository.buscarParticipantesPorEmail(email.trim())
					.stream().findFirst().orElse(null);
			if (participante == null) {
				erro = "Participante não encontrado. Confira o e-mail informado.";
			}
		}

		if (erro != null) {
			model.addAttribute("erro", erro);
			model.addAttribute("email", email);
			model.addAttribute("texto", texto);
			return "modulos/duvidas/nova-duvida";
		}

		duvidaRepository.save(new Duvida(texto.trim(), participante));
		ra.addFlashAttribute("mensagem", "Dúvida registrada com sucesso.");
		return "redirect:/modulos/duvidas";
	}

	@PostMapping("/modulos/duvidas/{id}/responder")
	public String responderDuvida(@PathVariable Long id, RedirectAttributes ra) {

		Duvida duvida = duvidaRepository.findById(id).orElse(null);

		if (duvida == null) {
			ra.addFlashAttribute("erro", "Dúvida não encontrada.");
		} else if (duvida.isRespondida()) {
			ra.addFlashAttribute("erro", "Esta dúvida já foi respondida.");
		} else {
			duvida.setRespondida(true);
			duvidaRepository.save(duvida);
			ra.addFlashAttribute("mensagem", "Dúvida marcada como respondida.");
		}

		return "redirect:/modulos/duvidas";
	}
}