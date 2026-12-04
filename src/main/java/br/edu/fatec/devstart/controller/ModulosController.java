package br.edu.fatec.devstart.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Página intermediária (painel de funcionalidades) com o link de entrada de cada módulo.
 */
@Controller
public class ModulosController {

	static final String VIEW = "modulos/index";

	// Cada item vira um card na página: número, nome, descrição curta, rota de entrada e se já está disponível
	public record Modulo(String numero, String nome, String descricao, String rota, boolean disponivel) {
	}

	static final List<Modulo> MODULOS = List.of(
			new Modulo("01", "Localizador de inscrições",
					"Pesquise inscrições por nome ou e-mail.", "/modulos/pesquisa", true),
			new Modulo("02", "Edição cadastral com auditoria",
					"Edite os dados de um participante e consulte o histórico de alterações.", "/modulos/cadastros", true),
			new Modulo("03", "Agenda da masterclass",
					"Consulte e cadastre os tópicos da programação do evento.", "/modulos/agenda", true),
			new Modulo("04", "Controle de presença",
					"Registre a presença dos inscritos na masterclass.", "/modulos/presencas", true),
			new Modulo("05", "Emissão de certificado",
					"Emita e imprima os certificados de participação.", "/modulos/certificados", true),
			new Modulo("06", "Pesquisa de satisfação",
					"Avalie a masterclass e deixe sua opinião.", "/modulos/avaliacoes", false),
			new Modulo("07", "Central de comunicados",
					"Publique e acompanhe os avisos aos participantes.", "/modulos/comunicados", true),
			new Modulo("08", "Solicitações de suporte",
					"Abra pedidos de ajuda e acompanhe o atendimento.", "/modulos/suporte", true),
			new Modulo("09", "Lista de interesses",
					"Registre interesse em próximos eventos e temas.", "/modulos/interesses", true),
			new Modulo("10", "Painel de indicadores",
					"Veja os números consolidados das inscrições.", "/modulos/indicadores", true),
			new Modulo("11", "Relatório CSV de inscrições",
					"Exporte a lista de inscrições em formato CSV.", "/modulos/relatorios", true),
			new Modulo("12", "Registro de dúvidas",
					"Envie perguntas sobre a masterclass e veja as já registradas.", "/modulos/duvidas", true));

	@GetMapping("/modulos")
	public String exibirModulos(Model model) {
		model.addAttribute("modulos", MODULOS);
		return VIEW;
	}
}
