package br.edu.fatec.devstart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.fatec.devstart.model.AtividadeAgendaForm;
import br.edu.fatec.devstart.repository.AtividadeAgendaRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/modulos/agenda")
public class AgendaController {

    private final AtividadeAgendaRepository repository;

    public AgendaController(AtividadeAgendaRepository repository) {
        this.repository = repository;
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

        model.addAttribute("atividade", new AtividadeAgendaForm());

        model.addAttribute(
            "atividades",
            repository.findAllByOrderByInicioAscIdAsc()
        );

        model.addAttribute("mostrarFormulario", true);

        return "modulos/agenda/agenda";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("atividade") AtividadeAgendaForm atividade,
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

        repository.save(atividade.paraEntidade());

        redirectAttributes.addFlashAttribute(
            "mensagem",
            "Atividade cadastrada com sucesso!"
        );

        return "redirect:/modulos/agenda";
    }
}