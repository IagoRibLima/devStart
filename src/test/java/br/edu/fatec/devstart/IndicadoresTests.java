package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.IndicadorSalvo;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.IndicadorSalvoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_indicadores_test;DB_CLOSE_DELAY=-1"
})
class IndicadoresTests {

	private static final String ROTA = "/modulos/indicadores";
	private static final String VIEW = "modulos/indicadores/lista";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private IndicadorSalvoRepository indicadorSalvoRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		indicadorSalvoRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	private void criarInscricao(String nome, String nivel, boolean aceitaCertificado) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome(nome);
		inscricao.setEmail(nome.toLowerCase().replace(" ", ".") + "@exemplo.com");
		inscricao.setNivel(nivel);
		inscricao.setAceitaCertificado(aceitaCertificado);
		inscricaoRepository.save(inscricao);
	}

	@Test
	void deveMostrarIndicadoresCalculados() throws Exception {
		criarInscricao("Ana Souza", "iniciante", true);
		criarInscricao("Bruno Lima", "basico", false);
		criarInscricao("Carla Diaz", "intermediario", true);

		MvcResult resultado = mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(view().name(VIEW))
				.andExpect(content().string(containsString("Painel de indicadores")))
				.andReturn();

		IndicadorSalvo indicadores = (IndicadorSalvo) resultado.getModelAndView()
				.getModel().get("indicadores");

		assertEquals(3L, indicadores.getTotalInscricoes());
		assertEquals(1L, indicadores.getTotalIniciante());
		assertEquals(1L, indicadores.getTotalBasico());
		assertEquals(1L, indicadores.getTotalIntermediario());
		assertEquals(2L, indicadores.getTotalAceitaCertificado());
		assertEquals(67, indicadores.getPercentualCertificado());
	}

	@Test
	void deveSalvarRetratoDosIndicadores() throws Exception {
		criarInscricao("Ana Souza", "iniciante", true);

		mockMvc.perform(post(ROTA + "/salvar"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		assertEquals(1, indicadorSalvoRepository.count());
		IndicadorSalvo salvo = indicadorSalvoRepository.findAll().get(0);
		assertEquals(1L, salvo.getTotalInscricoes());
		assertEquals(1L, salvo.getTotalIniciante());
		assertEquals(100, salvo.getPercentualCertificado());
		assertNotNull(salvo.getDataSalvamento());
	}

	@Test
	void naoDeveSalvarQuandoNaoHaInscricoes() throws Exception {
		mockMvc.perform(post(ROTA + "/salvar"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, indicadorSalvoRepository.count());
	}
}
