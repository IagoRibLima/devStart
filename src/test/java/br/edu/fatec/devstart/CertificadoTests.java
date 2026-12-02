package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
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

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.CertificadoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes do módulo da Dupla 05 (emissão de certificado).
 * Usa banco H2 em memória, sem mexer nos arquivos locais.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_certificado_test;DB_CLOSE_DELAY=-1"
})
class CertificadoTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private CertificadoRepository certificadoRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		certificadoRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	// Inscrição fictícia; "participou" controla se a participação é confirmada
	private Inscricao criarInscricao(boolean participou) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome("Maria Souza");
		inscricao.setEmail("maria.souza@exemplo.com");
		inscricao.setNivel("iniciante");
		inscricao.setAceitaCertificado(participou);
		return inscricaoRepository.save(inscricao);
	}

	// TESTE FUNCIONAL: emite e abre o certificado imprimível
	@Test
	void deveEmitirEAbrirCertificadoImprimivel() throws Exception {
		Inscricao inscricao = criarInscricao(true);

		mockMvc.perform(post("/modulos/certificados/emitir/{id}", inscricao.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/modulos/certificados/*/imprimir"));

		assertEquals(1, certificadoRepository.count());
		Long certificadoId = certificadoRepository.findAll().get(0).getId();

		mockMvc.perform(get("/modulos/certificados/{id}/imprimir", certificadoId))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/certificados/imprimir"))
				.andExpect(content().string(containsString("Maria Souza")))
				.andExpect(content().string(containsString("CERTIFICADO")));
	}

	// TESTE DE EXCEÇÃO: participação não confirmada não gera certificado
	@Test
	void naoDeveEmitirSeParticipacaoNaoConfirmada() throws Exception {
		Inscricao inscricao = criarInscricao(false);

		mockMvc.perform(post("/modulos/certificados/emitir/{id}", inscricao.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/certificados"))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, certificadoRepository.count());
	}

	// TESTE DE EXCEÇÃO: não permite emissão duplicada
	@Test
	void naoDeveEmitirCertificadoDuplicado() throws Exception {
		Inscricao inscricao = criarInscricao(true);

		mockMvc.perform(post("/modulos/certificados/emitir/{id}", inscricao.getId()))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/modulos/certificados/emitir/{id}", inscricao.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/certificados"))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(1, certificadoRepository.count());
	}

	// TESTE DE EXCEÇÃO: inscrição inexistente é tratada sem erro
	@Test
	void deveTratarInscricaoInexistente() throws Exception {
		mockMvc.perform(post("/modulos/certificados/emitir/{id}", 9999L))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/certificados"))
				.andExpect(flash().attributeExists("mensagemErro"));

		assertEquals(0, certificadoRepository.count());
	}

	// A lista abre e mostra as inscrições
	@Test
	void deveListarInscricoesNaPaginaDeCertificados() throws Exception {
		criarInscricao(true);

		mockMvc.perform(get("/modulos/certificados"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/certificados/lista"))
				.andExpect(content().string(containsString("Maria Souza")))
				.andExpect(content().string(containsString("Emitir")));
	}

	// Certificado inexistente volta para a lista com mensagem
	@Test
	void deveTratarCertificadoInexistenteAoImprimir() throws Exception {
		mockMvc.perform(get("/modulos/certificados/{id}/imprimir", 9999L))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/certificados"))
				.andExpect(flash().attributeExists("mensagemErro"));
	}
}
