package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Avaliacao;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.AvaliacaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes da Dupla 06 — Pesquisa de satisfação.
 * Usa H2 em memória e deixa o Flyway aplicar as migrações (inclusive a V8),
 * sem depender do banco em arquivo usado no dia a dia.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_avaliacao_test;DB_CLOSE_DELAY=-1"
})
class AvaliacaoTests {

	private static final String ROTA = "/modulos/avaliacoes";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private AvaliacaoRepository avaliacaoRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		avaliacaoRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	private Inscricao criarInscricao(String nome) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome(nome);
		inscricao.setEmail(nome.toLowerCase().replace(" ", ".") + "@exemplo.com");
		inscricao.setNivel("iniciante");
		inscricao.setAceitaCertificado(true);
		return inscricaoRepository.save(inscricao);
	}

	// GET funciona e, sem avaliações, mostra média 0 sem erro
	@Test
	void deveAbrirPaginaSemAvaliacoesComMediaZero() throws Exception {
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/avaliacoes/avaliacoes"))
				.andExpect(model().attribute("mediaGeral", 0.0))
				.andExpect(model().attribute("totalAvaliacoes", 0L))
				.andExpect(content().string(containsString("Pesquisa de satisfação")))
				.andExpect(content().string(containsString("0,0")));
	}

	// Teste funcional: avaliação válida grava e a média aparece no GET seguinte
	@Test
	void deveRegistrarAvaliacaoValidaECalcularMedia() throws Exception {
		Inscricao inscricao = criarInscricao("Maria Souza");

		mockMvc.perform(post(ROTA)
						.param("inscricaoId", inscricao.getId().toString())
						.param("nota", "5")
						.param("comentario", "Masterclass excelente!"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		assertEquals(1, avaliacaoRepository.count());
		Avaliacao salva = avaliacaoRepository.listarRecentes().get(0);
		assertEquals(5, salva.getNota());
		assertEquals(inscricao.getId(), salva.getInscricao().getId());
		assertEquals("Masterclass excelente!", salva.getComentario());

		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("mediaGeral", 5.0))
				.andExpect(model().attribute("totalAvaliacoes", 1L))
				.andExpect(content().string(containsString("5,0")))
				.andExpect(content().string(containsString("Maria Souza")));
	}

	// Média com mais de uma avaliação, arredondada para 1 casa decimal
	@Test
	void deveCalcularMediaDeVariasAvaliacoes() throws Exception {
		Inscricao primeira = criarInscricao("Ana Lima");
		Inscricao segunda = criarInscricao("Bruno Costa");

		mockMvc.perform(post(ROTA)
				.param("inscricaoId", primeira.getId().toString())
				.param("nota", "5"));
		mockMvc.perform(post(ROTA)
				.param("inscricaoId", segunda.getId().toString())
				.param("nota", "4"));

		// (5 + 4) / 2 = 4,5
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("mediaGeral", 4.5))
				.andExpect(model().attribute("totalAvaliacoes", 2L))
				.andExpect(content().string(containsString("4,5")));
	}

	// Notas 0 e 6 são rejeitadas sem gravar nada
	@Test
	void deveRejeitarNotasForaDaFaixaUmACinco() throws Exception {
		Inscricao inscricao = criarInscricao("Carlos Pereira");

		mockMvc.perform(post(ROTA)
						.param("inscricaoId", inscricao.getId().toString())
						.param("nota", "0"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		mockMvc.perform(post(ROTA)
						.param("inscricaoId", inscricao.getId().toString())
						.param("nota", "6"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, avaliacaoRepository.count());
	}

	// Inscrição nula também é rejeitada de forma amigável
	@Test
	void deveRejeitarAvaliacaoSemInscricao() throws Exception {
		mockMvc.perform(post(ROTA).param("nota", "5"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, avaliacaoRepository.count());
	}

	// Avaliação repetida da mesma inscrição é rejeitada (sem erro 500)
	@Test
	void deveRejeitarAvaliacaoRepetidaDaMesmaInscricao() throws Exception {
		Inscricao inscricao = criarInscricao("Daniela Rocha");

		mockMvc.perform(post(ROTA)
				.param("inscricaoId", inscricao.getId().toString())
				.param("nota", "5"))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		mockMvc.perform(post(ROTA)
						.param("inscricaoId", inscricao.getId().toString())
						.param("nota", "4"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(1, avaliacaoRepository.count());
	}

	// Inscrição inexistente é tratada sem gravar e sem erro 500
	@Test
	void deveTratarInscricaoInexistente() throws Exception {
		mockMvc.perform(post(ROTA)
						.param("inscricaoId", "99999")
						.param("nota", "5"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, avaliacaoRepository.count());
	}
}
