package br.edu.fatec.devstart.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.InscricaoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class PesquisaControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@BeforeEach
	void setUp() {
		inscricaoRepository.deleteAll();
		Inscricao maria = new Inscricao();
		maria.setNome("Maria Oliveira");
		maria.setEmail("maria.oliveira@email.com");
		maria.setNivel("basico");
		maria.setAceitaCertificado(true);
		inscricaoRepository.save(maria);
	}

	// Teste funcional: buscar "Maria" e exibir inscrições correspondentes
	@Test
	void devePesquisarPorNome() throws Exception {
		mockMvc.perform(get("/modulos/pesquisa/resultados").param("termo", "Maria"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/resultados"))
				.andExpect(model().attribute("semResultados", false));
	}

	// Teste de validação/exceção: busca sem resultado e termo vazio não causam erro
	@Test
	void buscaSemResultadoApresentaMensagemClara() throws Exception {
		mockMvc.perform(get("/modulos/pesquisa/resultados").param("termo", "Inexistente"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("semResultados", true));
	}

	@Test
	void termoVazioNaoCausaErro() throws Exception {
		mockMvc.perform(get("/modulos/pesquisa/resultados").param("termo", ""))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/pesquisa"))
				.andExpect(flash().attributeExists("mensagemErro"));
	}
}
