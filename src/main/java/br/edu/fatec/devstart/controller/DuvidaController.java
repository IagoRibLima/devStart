package br.edu.fatec.devstart.controller;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.fatec.devstart.model.Duvida;
import br.edu.fatec.devstart.repository.DuvidaRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;






@Controller 
public class DuvidaController {
    
    private final DuvidaRepository duvidaRepository;
    private final InscricaoRepository inscricaoRepository;





//============================ CONSTRUTOR ===================================
    public DuvidaController(DuvidaRepository duvidaRepository, InscricaoRepository inscricaoRepository) {
        this.duvidaRepository = duvidaRepository;
        this.inscricaoRepository = inscricaoRepository;
    }







    


//============================ MÉTODOS ===================================
//============================ MÉTODO PARA LISTAR DUVIDAS ================
@GetMapping("/duvidas")
public String listarduvidas(Model model) {

    List<Duvida> duvidas = duvidaRepository.findAll();

    model.addAttribute("duvidas", duvidas);

    return "duvidas";

}






//============================ MÉTODO PARA ABRIR FORMULÁRIO DE NOVA DUVIDA =============
@GetMapping("/duvidas/nova")
public String novaDuvida(Model model) {

    model.addAttribute("duvida", new Duvida());

    return "nova-duvida";

}





//============================ MÉTODO PARA CRIAR NOVA DUVIDA ==============
@PostMapping("/duvidas")public String criarDuvida(@RequestBody Duvida duvida) {

    duvidaRepository.save(duvida);

    return "redirect:/duvidas";

}





//============================ MÉTODO PARA RESPONDER DUVIDA ==============
@PostMapping("/duvida/responder")
public String responderDuvida(@RequestParam("id") Long id, Model model) {

    Duvida duvida = duvidaRepository.findById(id).orElse(null);

    if (duvida == null) {
        return "redirect:/duvidas";
    }

    model.addAttribute("duvida", duvida);

    return "responder-duvida";

}



















//se der tempo eu finalizo

//============================ MÉTODO PARA LISTAR DUVIDAS RESPONDIDAS ================
@GetMapping("/duvidas/respondidas")
public String listarDuvidasRespondidas(Model model) {
    
    List<Duvida> duvidasRespondidas = duvidaRepository.findAll().stream()
            .filter(Duvida::isRespondida)
            .toList();

    model.addAttribute("duvidas", duvidasRespondidas);

    return "duvidas-respondidas";

}







//============================ MÉTODO PARA LISTAR DUVIDAS NÃO RESPONDIDAS ================
@GetMapping("/duvidas/nao-respondidas")
public String listarDuvidasNaoRespondidas(Model model) {
    
    List<Duvida> duvidasNaoRespondidas = duvidaRepository.findAll().stream()
            .filter(duvida -> !duvida.isRespondida())
            .toList();

    model.addAttribute("duvidas", duvidasNaoRespondidas);

    return "duvidas-nao-respondidas";

}






//============================= MÉTODO PARA LISTAR DUVIDAS POR ID ================
@GetMapping("/duvida")
public String listarDuvidaPorId(@RequestParam("id") Long id, Model model) {
    
    Duvida duvida = duvidaRepository.findById(id).orElse(null);

    if (duvida == null) {
        return "redirect:/duvidas";
    }

    model.addAttribute("duvida", duvida);

    return "duvida";

}


















    
}
