package br.edu.fatec.devstart;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Duvida;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.DuvidaRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes automatizados (funcionais e de validação/exceção) do módulo de Dúvidas (Equipe 12).
 * Usa banco H2 em memória para rodar de forma isolada sem mexer nos arquivos locais.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_duvidas_test;DB_CLOSE_DELAY=-1"
})
class DuvidaTests {

	private static final String EMAIL = "lucas.almeida@exemplo.com";
	private static final String TEXTO = "A masterclass sera gravada?";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private DuvidaRepository duvidaRepository;

	private MockMvc mockMvc;

	// Limpa o banco antes de cada teste: primeiro as dúvidas, por causa da chave estrangeira
	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		duvidaRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	// Cria uma inscrição fictícia para os cenários de teste
	private Inscricao criarInscricaoFicticia() {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome("Lucas Almeida");
		inscricao.setEmail(EMAIL);
		inscricao.setTelefone("(12) 99111-2222");
		inscricao.setNivel("iniciante");
		inscricao.setAceitaCertificado(true);
		return inscricaoRepository.save(inscricao);
	}

	// Cria uma dúvida pendente já gravada no banco
	private Duvida criarDuvidaPendente(Inscricao participante) {
		return duvidaRepository.save(new Duvida(TEXTO, participante));
	}

	// O formulário abre sem erro
	@Test
	void deveAbrirFormularioDeNovaDuvida() throws Exception {
		mockMvc.perform(get("/modulos/duvidas/nova"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/nova-duvida"));
	}

	// Teste funcional: participante existente registra dúvida e ela aparece na listagem
	@Test
	void deveRegistrarDuvidaDeParticipanteExistenteEExibirNaListagem() throws Exception {
		Inscricao participante = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/duvidas")
				.param("email", EMAIL)
				.param("texto", TEXTO))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/duvidas"))
				.andExpect(flash().attributeExists("mensagem"));

		List<Duvida> duvidas = duvidaRepository.findAll();
		assertEquals(1, duvidas.size());
		assertEquals(TEXTO, duvidas.get(0).getTexto());
		assertFalse(duvidas.get(0).isRespondida());
		assertEquals(participante.getId(), duvidas.get(0).getParticipante().getId());

		mockMvc.perform(get("/modulos/duvidas"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/duvida"))
				.andExpect(content().string(containsString("Lucas Almeida")))
				.andExpect(content().string(containsString(TEXTO)))
				.andExpect(content().string(containsString("Pendente")));
	}

	// O e-mail é encontrado mesmo com maiúsculas e espaços ao redor
	@Test
	void deveEncontrarParticipanteIgnorandoMaiusculasEEspacos() throws Exception {
		criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/duvidas")
				.param("email", "  LUCAS.Almeida@Exemplo.COM  ")
				.param("texto", TEXTO))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/duvidas"));

		assertEquals(1, duvidaRepository.count());
	}

	// Teste funcional: marcar a dúvida como respondida e conferir a atualização
	@Test
	void deveMarcarDuvidaComoRespondidaEAtualizarListagem() throws Exception {
		Duvida duvida = criarDuvidaPendente(criarInscricaoFicticia());

		mockMvc.perform(post("/modulos/duvidas/{id}/responder", duvida.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/duvidas"))
				.andExpect(flash().attributeExists("mensagem"));

		assertTrue(duvidaRepository.findById(duvida.getId()).orElseThrow().isRespondida());

		mockMvc.perform(get("/modulos/duvidas"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Respondida")))
				.andExpect(content().string(not(containsString("Marcar como respondida"))));
	}

	// Testes de validação / exceção

	// Texto vazio: não grava, volta ao formulário com erro e preserva o e-mail digitado
	@Test
	void naoDevePermitirDuvidaComTextoVazio() throws Exception {
		criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/duvidas")
				.param("email", EMAIL)
				.param("texto", "   "))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/nova-duvida"))
				.andExpect(model().attribute("erro", "Informe o texto da dúvida."))
				.andExpect(model().attribute("email", EMAIL));

		assertEquals(0, duvidaRepository.count());
	}

	// Texto acima do limite de 500 caracteres: não grava
	@Test
	void naoDevePermitirDuvidaComTextoMaiorQueLimite() throws Exception {
		criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/duvidas")
				.param("email", EMAIL)
				.param("texto", "a".repeat(501)))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/nova-duvida"))
				.andExpect(model().attribute("erro", "O texto deve ter no máximo 500 caracteres."));

		assertEquals(0, duvidaRepository.count());
	}

	// E-mail em branco: não grava
	@Test
	void naoDevePermitirDuvidaSemEmail() throws Exception {
		mockMvc.perform(post("/modulos/duvidas")
				.param("email", "  ")
				.param("texto", TEXTO))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/nova-duvida"))
				.andExpect(model().attribute("erro", "Informe o e-mail do participante."));

		assertEquals(0, duvidaRepository.count());
	}

	// Participante inexistente: tratamento amigável e nada gravado
	@Test
	void naoDeveRegistrarDuvidaParaParticipanteInexistente() throws Exception {
		criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/duvidas")
				.param("email", "ninguem@exemplo.com")
				.param("texto", TEXTO))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/duvidas/nova-duvida"))
				.andExpect(model().attribute("erro", "Participante não encontrado. Confira o e-mail informado."))
				.andExpect(model().attribute("email", "ninguem@exemplo.com"));

		assertEquals(0, duvidaRepository.count());
	}

	// Marcar novamente uma dúvida já respondida: avisa e não altera
	@Test
	void naoDeveResponderNovamenteDuvidaJaRespondida() throws Exception {
		Duvida duvida = criarDuvidaPendente(criarInscricaoFicticia());
		duvida.setRespondida(true);
		duvidaRepository.save(duvida);

		mockMvc.perform(post("/modulos/duvidas/{id}/responder", duvida.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/duvidas"))
				.andExpect(flash().attribute("erro", "Esta dúvida já foi respondida."));

		assertTrue(duvidaRepository.findById(duvida.getId()).orElseThrow().isRespondida());
	}

	// Responder uma dúvida que não existe: mensagem amigável, sem erro 500
	@Test
	void deveTratarRespostaDeDuvidaInexistente() throws Exception {
		mockMvc.perform(post("/modulos/duvidas/{id}/responder", 99999L))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/duvidas"))
				.andExpect(flash().attribute("erro", "Dúvida não encontrada."));
	}
}