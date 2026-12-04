package br.edu.fatec.devstart.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Testes da página intermediária de módulos (painel de funcionalidades).
 * Usa banco H2 em memória para rodar de forma isolada sem mexer nos arquivos locais.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_modulos_test;DB_CLOSE_DELAY=-1"
})
class ModulosControllerTest {

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void deveExibirPaginaDeModulos() throws Exception {
		mockMvc.perform(get("/modulos"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/index"))
				.andExpect(model().attribute("modulos", ModulosController.MODULOS))
				.andExpect(content().string(containsString("Módulos")))
				.andExpect(content().string(containsString("Em desenvolvimento")))
				.andExpect(content().string(containsString("href=\"/\"")));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"/modulos/pesquisa", "/modulos/cadastros", "/modulos/agenda", "/modulos/presencas",
			"/modulos/certificados", "/modulos/avaliacoes", "/modulos/comunicados", "/modulos/suporte",
			"/modulos/interesses", "/modulos/indicadores", "/modulos/relatorios", "/modulos/duvidas"
	})
	void deveConterLinkParaCadaModulo(String rota) throws Exception {
		mockMvc.perform(get("/modulos"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"" + rota + "\"")));
	}

	@Test
	void paginaInicialDeveTerLinkParaModulos() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/modulos\"")));
	}

	@Test
	void listaDeInscricoesDeveTerLinkParaModulos() throws Exception {
		mockMvc.perform(get("/inscricoes"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/modulos\"")));
	}
}
