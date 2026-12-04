package br.edu.fatec.devstart.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.edu.fatec.devstart.model.HistoricoPesquisa;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.HistoricoPesquisaRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes automatizados (funcionais e de validação/exceção) do Localizador de Inscrições (Dupla 01).
 * Usa banco H2 em memória próprio para rodar de forma isolada sem mexer nos arquivos locais.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_pesquisa_test;DB_CLOSE_DELAY=-1"
})
class PesquisaControllerTest {

	private static final String URL_PESQUISA = "/modulos/pesquisa";
	private static final String URL_RESULTADOS = "/modulos/pesquisa/resultados";
	private static final String PARAM_TERMO = "termo";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private HistoricoPesquisaRepository historicoPesquisaRepository;

	// Limpa o banco antes de cada teste e cadastra duas inscrições fictícias
	@BeforeEach
	void setUp() {
		historicoPesquisaRepository.deleteAll();
		inscricaoRepository.deleteAll();
		criarInscricao("Maria Oliveira", "maria.oliveira@email.com");
		criarInscricao("João Souza", "joao.souza@fatec.sp.gov.br");
	}

	private void criarInscricao(String nome, String email) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome(nome);
		inscricao.setEmail(email);
		inscricao.setNivel("basico");
		inscricao.setAceitaCertificado(true);
		inscricaoRepository.save(inscricao);
	}

	private ResultActions pesquisar(String termo) throws Exception {
		return mockMvc.perform(get(URL_RESULTADOS).param(PARAM_TERMO, termo));
	}

	// Pesquisa com sucesso: confere a view, o termo tratado e a quantidade de resultados
	private ResultActions pesquisarComResultados(String termo, String termoEsperado, int quantidade)
			throws Exception {
		return pesquisar(termo)
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/resultados"))
				.andExpect(model().attribute(PARAM_TERMO, termoEsperado))
				.andExpect(model().attribute("resultados", hasSize(quantidade)))
				.andExpect(model().attribute("semResultados", quantidade == 0));
	}

	// Pesquisa rejeitada: volta para o formulário com mensagem e não grava histórico
	private void esperarRedirecionamentoComMensagem(ResultActions resultado, String mensagem) throws Exception {
		resultado.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL_PESQUISA))
				.andExpect(flash().attribute("mensagemErro", mensagem));
		assertEquals(0, historicoPesquisaRepository.count());
	}

	@Test
	void devePesquisarPorNome() throws Exception {
		pesquisarComResultados("Maria", "Maria", 1)
				.andExpect(content().string(containsString("maria.oliveira@email.com")));
	}

	@Test
	void devePesquisarPorParteDoEmail() throws Exception {
		pesquisarComResultados("fatec.sp", "fatec.sp", 1)
				.andExpect(content().string(containsString("João Souza")));
	}

	@Test
	void pesquisaIgnoraMaiusculasEMinusculas() throws Exception {
		pesquisarComResultados("MARIA OLIVEIRA", "MARIA OLIVEIRA", 1);
	}

	@Test
	void termoComEspacosEhTratadoAntesDaPesquisa() throws Exception {
		pesquisarComResultados("   joao   ", "joao", 1);
	}

	@Test
	void buscaSemResultadoApresentaMensagemClara() throws Exception {
		pesquisarComResultados("Inexistente", "Inexistente", 0)
				.andExpect(content().string(containsString("Nenhuma inscrição encontrada")));
	}

	@Test
	void termoVazioNaoCausaErro() throws Exception {
		esperarRedirecionamentoComMensagem(pesquisar(""), PesquisaController.MENSAGEM_TERMO_VAZIO);
	}

	@Test
	void termoSomenteComEspacosNaoCausaErro() throws Exception {
		esperarRedirecionamentoComMensagem(pesquisar("     "), PesquisaController.MENSAGEM_TERMO_VAZIO);
	}

	@Test
	void parametroAusenteNaoCausaErro() throws Exception {
		esperarRedirecionamentoComMensagem(mockMvc.perform(get(URL_RESULTADOS)),
				PesquisaController.MENSAGEM_TERMO_VAZIO);
	}

	@Test
	void termoMaiorQueOLimiteNaoCausaErro() throws Exception {
		String termoLongo = "a".repeat(PesquisaController.TAMANHO_MAXIMO_TERMO + 1);
		esperarRedirecionamentoComMensagem(pesquisar(termoLongo), PesquisaController.MENSAGEM_TERMO_LONGO);
	}

	@Test
	void termoNoLimiteEhAceito() throws Exception {
		String termoNoLimite = "a".repeat(PesquisaController.TAMANHO_MAXIMO_TERMO);
		pesquisarComResultados(termoNoLimite, termoNoLimite, 0);
		assertEquals(1, historicoPesquisaRepository.count());
	}

	@Test
	void pesquisaGravaHistoricoComQuantidadeDeResultados() throws Exception {
		pesquisarComResultados("  OLIVEIRA ", "OLIVEIRA", 1);

		List<HistoricoPesquisa> historico = historicoPesquisaRepository.findAll();
		assertEquals(1, historico.size());
		HistoricoPesquisa item = historico.get(0);
		assertEquals("OLIVEIRA", item.getTermoBusca());
		assertEquals(1, item.getQuantidadeResultados());
		assertTrue(item.getId() != null && item.getDataHora() != null);
	}

	@Test
	void formularioSemHistoricoMostraMensagem() throws Exception {
		mockMvc.perform(get(URL_PESQUISA))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/pesquisa"))
				.andExpect(model().attribute("historico", hasSize(0)))
				.andExpect(content().string(containsString("Nenhuma pesquisa realizada ainda.")))
				.andExpect(content().string(containsString("maxlength=\"150\"")));
	}

	@Test
	void formularioMostraPesquisasRecentes() throws Exception {
		historicoPesquisaRepository.save(new HistoricoPesquisa("Maria", 1, LocalDateTime.now().minusMinutes(1)));
		historicoPesquisaRepository.save(new HistoricoPesquisa("Ninguem", 0, LocalDateTime.now()));

		mockMvc.perform(get(URL_PESQUISA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("historico", hasSize(2)))
				.andExpect(content().string(containsString("Maria (1 resultado(s))")))
				.andExpect(content().string(containsString("Ninguem (0 resultado(s))")));
	}

	@Test
	void formularioMostraMensagemDeErroRecebida() throws Exception {
		mockMvc.perform(get(URL_PESQUISA).flashAttr("mensagemErro", PesquisaController.MENSAGEM_TERMO_LONGO))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(PesquisaController.MENSAGEM_TERMO_LONGO)));
	}
}
