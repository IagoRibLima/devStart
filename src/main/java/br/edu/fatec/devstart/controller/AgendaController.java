package br.edu.fatec.devstart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.AtividadeAgenda;
import br.edu.fatec.devstart.repository.AtividadeAgendaRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/modulos/agenda")
public class AgendaController {

    private final AtividadeAgendaRepository repository;

    public AgendaController(AtividadeAgendaRepository repository) {
        this.repository = repository;
    }

    @InitBinder("atividade")
    public void configurarCampos(WebDataBinder binder) {
        binder.setAllowedFields(
            "titulo", "inicio", "duracaoMinutos", "responsavel"
        );
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
            "atividades",
            repository.findAllByOrderByInicioAscIdAsc()
        );

        model.addAttribute("mostrarFormulario", false);

        return "modulos/agenda/agenda";
    }

    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("atividade", new AtividadeAgenda());

        model.addAttribute(
            "atividades",
            repository.findAllByOrderByInicioAscIdAsc()
        );

        model.addAttribute("mostrarFormulario", true);

        return "modulos/agenda/agenda";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("atividade") AtividadeAgenda atividade,
            BindingResult resultado,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (resultado.hasErrors()) {

            model.addAttribute(
                "atividades",
                repository.findAllByOrderByInicioAscIdAsc()
            );

            model.addAttribute("mostrarFormulario", true);

            return "modulos/agenda/agenda";
        }

        repository.save(atividade);

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Atividade cadastrada com sucesso!"
        );

        return "redirect:/modulos/agenda";
    }
}