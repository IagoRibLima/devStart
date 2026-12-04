package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Presenca;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import br.edu.fatec.devstart.repository.PresencaRepository;

/**
 * Testes automatizados (funcionais e de validação/exceção) do módulo da Dupla 04.
 * Usa banco H2 em memória para rodar de forma isolada sem mexer nos arquivos locais.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_presenca_test;DB_CLOSE_DELAY=-1"
})
class PresencaControleTests {

	private static final String ROTA = "/modulos/presencas";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private PresencaRepository presencaRepository;

	private MockMvc mockMvc;

	// Limpa o banco em memória antes de cada teste (presença primeiro, por causa da FK)
	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		presencaRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	// Cria uma inscrição fictícia para os cenários de teste
	private Inscricao criarInscricao(String nome, String email) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome(nome);
		inscricao.setEmail(email);
		inscricao.setTelefone("(12) 99111-2222");
		inscricao.setNivel("iniciante");
		inscricao.setAceitaCertificado(true);
		return inscricaoRepository.save(inscricao);
	}

	// Teste funcional: marca como presente e confere a atualização na listagem
	@Test
	void deveMarcarInscricaoComoPresenteEAtualizarListagem() throws Exception {
		Inscricao lucas = criarInscricao("Lucas Almeida", "lucas.almeida@exemplo.com");
		criarInscricao("Maria Souza", "maria.souza@exemplo.com");

		// Antes: os dois estão ausentes
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/presencas/lista"))
				.andExpect(model().attribute("totalPresentes", 0L))
				.andExpect(model().attribute("totalAusentes", 2L));

		// Registra a presença do Lucas
		mockMvc.perform(post(ROTA + "/{id}", lucas.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		// O banco recebeu exatamente uma presença, ligada à inscrição certa
		assertEquals(1, presencaRepository.count());
		assertTrue(presencaRepository.existsByInscricaoId(lucas.getId()));
		List<Presenca> presentes = presencaRepository.findPresentes();
		assertEquals(lucas.getId(), presentes.get(0).getInscricao().getId());
		assertNotNull(presentes.get(0).getDataPresenca());

		// Depois: Lucas saiu dos ausentes e entrou nos presentes
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("totalPresentes", 1L))
				.andExpect(model().attribute("totalAusentes", 1L))
				.andExpect(model().attribute("totalInscritos", 2L))
				.andExpect(content().string(containsString("Lucas Almeida")))
				.andExpect(content().string(containsString("Maria Souza")));

		assertEquals(1, presencaRepository.findAusentes().size());
		assertEquals("Maria Souza", presencaRepository.findAusentes().get(0).getNome());
	}

	// Teste de validação: registro duplicado é barrado e não cria nova linha
	@Test
	void naoDevePermitirRegistroDuplicadoDePresenca() throws Exception {
		Inscricao lucas = criarInscricao("Lucas Almeida", "lucas.almeida@exemplo.com");

		mockMvc.perform(post(ROTA + "/{id}", lucas.getId()))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		mockMvc.perform(post(ROTA + "/{id}", lucas.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"))
				.andExpect(flash().attributeCount(1));

		assertEquals(1, presencaRepository.count());
	}

	// Teste de exceção: inscrição inexistente retorna 404 amigável sem gravar nada
	@Test
	void deveRetornarRespostaAmigavelQuandoInscricaoNaoExistir() throws Exception {
		criarInscricao("Lucas Almeida", "lucas.almeida@exemplo.com");

		mockMvc.perform(post(ROTA + "/{id}", 99999L))
				.andExpect(status().isNotFound())
				.andExpect(view().name("modulos/presencas/nao-encontrado"))
				.andExpect(content().string(containsString("Inscrição não encontrada")))
				.andExpect(content().string(containsString("99999")));

		assertEquals(0, presencaRepository.count());
	}

	// Teste de exceção: ID não numérico retorna 400 amigável
	@Test
	void deveRetornarRespostaAmigavelQuandoIdNaoForNumerico() throws Exception {
		mockMvc.perform(post(ROTA + "/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(view().name("modulos/presencas/nao-encontrado"))
				.andExpect(content().string(containsString("Identificador inválido")));

		assertEquals(0, presencaRepository.count());
	}

	// Confere a listagem sem nenhuma inscrição cadastrada
	@Test
	void deveExibirListagemVaziaSemInscricoes() throws Exception {
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("totalInscritos", 0L))
				.andExpect(content().string(containsString("Nenhuma presença registrada")));
	}
}
