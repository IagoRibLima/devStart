package br.edu.fatec.devstart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import jakarta.validation.Valid;

@Controller
public class HomeController {
	
	private final InscricaoRepository repository;
	
	public HomeController(InscricaoRepository repository) {
		this.repository = repository;
	}
	
	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("inscricao", new Inscricao());
		return "index";
	}	

	@PostMapping("/inscricoes")
	public String salvar(
			@Valid @ModelAttribute("inscricao") Inscricao inscricao,
			BindingResult resultado,
			RedirectAttributes redirectAttributes) {
		/*
		if(resultado.hasErrors()) {
			return "index";
		}
		*/
		 if (resultado.hasErrors()) {
		        // Guarda os erros na sessão temporária (Flash Attributes) para sobreviverem ao redirect
		        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.inscricao", resultado);
		        redirectAttributes.addFlashAttribute("inscricao", inscricao);
		        return "redirect:/"; // Redireciona de volta para a rota correta da sua página inicial
		    }
		
		repository.save(inscricao);
		redirectAttributes.addFlashAttribute(
				"mensagem",
				"Inscrição realizada com sucesso");
		
		return "redirect:/inscricoes";	
	}

	@GetMapping("/inscricoes")
	public String listar(Model model) {
		model.addAttribute(
				"inscricoes",
				repository.findAll() );
		
		return "inscricoes";
	}
}
