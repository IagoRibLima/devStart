package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.HistoricoExportacao;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.HistoricoExportacaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes do Relatório CSV de inscrições (Dupla 11): funcional e de validação/exceção.
 * Usa H2 em memória, com as migrações Flyway aplicadas.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_relatorio_test;DB_CLOSE_DELAY=-1"
})
class RelatorioCsvTests {

	private static final String CABECALHO = "ID;Nome;E-mail;Telefone;Nível;Certificado";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private HistoricoExportacaoRepository historicoRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		historicoRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	private Inscricao criar(String nome, String email, String nivel, boolean certificado) {
		Inscricao i = new Inscricao();
		i.setNome(nome);
		i.setEmail(email);
		i.setNivel(nivel);
		i.setAceitaCertificado(certificado);
		return inscricaoRepository.save(i);
	}

	private String baixarCsv(String nivel, String certificado) throws Exception {
		return mockMvc.perform(get("/modulos/relatorios/csv")
				.param("nivel", nivel)
				.param("certificado", certificado))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/csv")))
				.andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("charset=UTF-8")))
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
	}

	// Teste funcional: filtra por nível + certificado e confere cabeçalho, UTF-8 e resultados
	@Test
	void deveBaixarCsvFiltradoComCabecalhoEAcentosEmUtf8() throws Exception {
		criar("José Ávila", "jose@exemplo.com", "iniciante", true);
		criar("Maria Souza", "maria@exemplo.com", "iniciante", false);
		criar("Carlos Lima", "carlos@exemplo.com", "basico", true);

		String csv = baixarCsv("iniciante", "sim");

		assertTrue(csv.startsWith("\uFEFF" + CABECALHO));
		assertTrue(csv.contains("José Ávila"));
		assertFalse(csv.contains("Maria Souza"));
		assertFalse(csv.contains("Carlos Lima"));

		// o histórico registrou a exportação com os filtros e o total de linhas
		assertEquals(1, historicoRepository.count());
		HistoricoExportacao h = historicoRepository.findAll().get(0);
		assertEquals("iniciante", h.getFiltroNivel());
		assertEquals("sim", h.getFiltroCertificado());
		assertEquals(1, h.getTotalRegistros());
	}

	// Teste de validação/exceção: filtro sem resultado gera CSV consistente (só cabeçalho)
	@Test
	void deveGerarCsvSoComCabecalhoQuandoFiltroNaoTemResultados() throws Exception {
		criar("José Ávila", "jose@exemplo.com", "iniciante", true);

		String csv = baixarCsv("intermediario", "");

		String[] linhas = csv.replace("\uFEFF", "").split("\r\n");
		assertEquals(1, linhas.length);
		assertEquals(CABECALHO, linhas[0]);
		assertEquals(0, historicoRepository.findAll().get(0).getTotalRegistros());
	}

	// Teste de validação: dados com separador, aspas e quebra de linha devem ser escapados
	@Test
	void deveEscaparSeparadorAspasEQuebraDeLinha() throws Exception {
		criar("Silva; Ana \"Nana\"", "ana@exemplo.com", "basico", true);

		String csv = baixarCsv("", "");

		assertTrue(csv.contains("\"Silva; Ana \"\"Nana\"\"\""));
	}

	// A tela mostra mensagem clara quando o filtro não retorna nada
	@Test
	void deveExibirMensagemClaraNaTelaQuandoSemResultados() throws Exception {
		mockMvc.perform(get("/modulos/relatorios").param("nivel", "intermediario"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/relatorios/index"))
				.andExpect(content().string(containsString("Nenhuma inscrição encontrada")));
	}
}