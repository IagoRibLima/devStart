package br.edu.fatec.devstart;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.SolicitacaoSuporte;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import br.edu.fatec.devstart.repository.SolicitacaoSuporteRepository;

/**
 * Testes automatizados (funcionais e de validação/exceção) do módulo de Solicitações de suporte (Dupla 08).
 * Usa banco H2 em memória próprio e apaga apenas os registros criados pelos testes.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_suporte_test;DB_CLOSE_DELAY=-1"
})
class SuporteTests {

	private static final String VIEW = "modulos/suporte/lista";
	private static final String URL = "/modulos/suporte";
	private static final String EMAIL = "marina.duarte@exemplo.com";
	private static final String ASSUNTO = "Link da masterclass não abre";
	private static final String DESCRICAO = "Ao clicar no link recebido por e-mail aparece uma página em branco.";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private SolicitacaoSuporteRepository solicitacaoRepository;

	private MockMvc mockMvc;

	private final List<Long> inscricoesCriadas = new ArrayList<>();

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		solicitacaoRepository.deleteAll();
	}

	// Remove primeiro as solicitações (chave estrangeira) e depois só as inscrições criadas aqui
	@AfterEach
	void limparDados() {
		solicitacaoRepository.deleteAll();
		inscricaoRepository.deleteAllById(inscricoesCriadas);
		inscricoesCriadas.clear();
	}

	private Inscricao criarInscricaoFicticia() {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome("Marina Duarte");
		inscricao.setEmail(EMAIL);
		inscricao.setTelefone("(12) 98222-3333");
		inscricao.setNivel("intermediario");
		inscricao.setAceitaCertificado(true);
		Inscricao salva = inscricaoRepository.save(inscricao);
		inscricoesCriadas.add(salva.getId());
		return salva;
	}

	private SolicitacaoSuporte criarSolicitacao(String assunto, Inscricao participante, LocalDateTime abertura) {
		SolicitacaoSuporte solicitacao = new SolicitacaoSuporte(assunto, DESCRICAO, participante);
		solicitacao.setDataAbertura(abertura);
		return solicitacaoRepository.save(solicitacao);
	}

	private ResultActions enviar(String email, String assunto, String descricao) throws Exception {
		return mockMvc.perform(post(URL)
				.param("email", email)
				.param("assunto", assunto)
				.param("descricao", descricao));
	}

	// Confere que a validação devolveu a tela com o erro, os valores digitados e nada gravado
	private void esperarErro(ResultActions resultado, String erro) throws Exception {
		resultado.andExpect(status().isOk())
				.andExpect(view().name(VIEW))
				.andExpect(model().attribute("erro", erro))
				.andExpect(model().attributeExists("solicitacoes", "totalAbertas"));
		assertEquals(0, solicitacaoRepository.count());
	}

	// Listagem

	@Test
	void deveAbrirListagemVazia() throws Exception {
		mockMvc.perform(get(URL))
				.andExpect(status().isOk())
				.andExpect(view().name(VIEW))
				.andExpect(model().attribute("solicitacoes", empty()))
				.andExpect(model().attribute("totalAbertas", 0L))
				.andExpect(model().attribute("email", ""))
				.andExpect(model().attribute("assunto", ""))
				.andExpect(model().attribute("descricao", ""));
	}

	@Test
	void deveListarSolicitacoesEContarAbertas() throws Exception {
		Inscricao participante = criarInscricaoFicticia();
		criarSolicitacao("Certificado", participante, LocalDateTime.now().minusHours(2));
		SolicitacaoSuporte resolvida = criarSolicitacao("Acesso", participante, LocalDateTime.now().minusHours(1));
		resolvida.resolver();
		solicitacaoRepository.save(resolvida);

		mockMvc.perform(get(URL))
				.andExpect(status().isOk())
				.andExpect(view().name(VIEW))
				.andExpect(model().attribute("solicitacoes", hasSize(2)))
				.andExpect(model().attribute("totalAbertas", 1L));
	}

	// Abertas primeiro (mais recentes primeiro), resolvidas no fim, mesmo sendo mais recentes
	@Test
	void deveOrdenarAbertasAntesDasResolvidas() throws Exception {
		Inscricao participante = criarInscricaoFicticia();
		LocalDateTime agora = LocalDateTime.now();
		SolicitacaoSuporte abertaAntiga = criarSolicitacao("Aberta antiga", participante, agora.minusDays(2));
		SolicitacaoSuporte resolvidaRecente = criarSolicitacao("Resolvida recente", participante, agora);
		resolvidaRecente.resolver();
		solicitacaoRepository.save(resolvidaRecente);
		SolicitacaoSuporte abertaRecente = criarSolicitacao("Aberta recente", participante, agora.minusDays(1));

		List<Long> ids = solicitacaoRepository.findAllByOrderByResolvidaAscDataAberturaDesc()
				.stream().map(SolicitacaoSuporte::getId).toList();
		assertEquals(List.of(abertaRecente.getId(), abertaAntiga.getId(), resolvidaRecente.getId()), ids);

		mockMvc.perform(get(URL))
				.andExpect(status().isOk())
				.andExpect(model().attribute("solicitacoes", contains(
						hasProperty("assunto", is("Aberta recente")),
						hasProperty("assunto", is("Aberta antiga")),
						hasProperty("assunto", is("Resolvida recente")))));
	}

	// Registro (teste funcional)

	@Test
	void deveRegistrarSolicitacaoValidaComTrim() throws Exception {
		Inscricao participante = criarInscricaoFicticia();
		LocalDateTime antes = LocalDateTime.now().minusSeconds(1);

		enviar(EMAIL, "  " + ASSUNTO + "  ", "  " + DESCRICAO + "  ")
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL))
				.andExpect(flash().attribute("mensagem", "Solicitação de suporte registrada com sucesso."));

		List<SolicitacaoSuporte> solicitacoes = solicitacaoRepository.findAll();
		assertEquals(1, solicitacoes.size());
		SolicitacaoSuporte salva = solicitacoes.get(0);
		assertEquals(ASSUNTO, salva.getAssunto());
		assertEquals(DESCRICAO, salva.getDescricao());
		assertFalse(salva.isResolvida());
		assertNotNull(salva.getDataAbertura());
		assertTrue(salva.getDataAbertura().isAfter(antes));
		assertNull(salva.getDataResolucao());
		assertEquals(participante.getId(), salva.getParticipante().getId());
	}

	@Test
	void deveEncontrarParticipanteIgnorandoMaiusculasEEspacos() throws Exception {
		Inscricao participante = criarInscricaoFicticia();

		enviar("  MARINA.Duarte@Exemplo.COM  ", ASSUNTO, DESCRICAO)
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL));

		List<SolicitacaoSuporte> solicitacoes = solicitacaoRepository.findAll();
		assertEquals(1, solicitacoes.size());
		assertEquals(participante.getId(), solicitacoes.get(0).getParticipante().getId());
	}

	@Test
	void deveAceitarAssuntoEDescricaoNosLimitesExatos() throws Exception {
		criarInscricaoFicticia();

		enviar(EMAIL, "a".repeat(100), "d".repeat(1000))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL));

		SolicitacaoSuporte salva = solicitacaoRepository.findAll().get(0);
		assertEquals(100, salva.getAssunto().length());
		assertEquals(1000, salva.getDescricao().length());
	}

	// Validação / exceção

	@Test
	void naoDevePermitirEmailVazio() throws Exception {
		criarInscricaoFicticia();
		ResultActions resultado = enviar("   ", ASSUNTO, DESCRICAO);
		esperarErro(resultado, "Informe o e-mail do participante.");
		resultado.andExpect(model().attribute("email", "   "))
				.andExpect(model().attribute("assunto", ASSUNTO))
				.andExpect(model().attribute("descricao", DESCRICAO));
	}

	@Test
	void naoDevePermitirAssuntoVazio() throws Exception {
		criarInscricaoFicticia();
		ResultActions resultado = enviar(EMAIL, "  ", DESCRICAO);
		esperarErro(resultado, "Informe o assunto da solicitação.");
		resultado.andExpect(model().attribute("email", EMAIL))
				.andExpect(model().attribute("assunto", "  "))
				.andExpect(model().attribute("descricao", DESCRICAO));
	}

	@Test
	void naoDevePermitirAssuntoMaiorQueLimite() throws Exception {
		criarInscricaoFicticia();
		String assunto = "a".repeat(101);
		ResultActions resultado = enviar(EMAIL, assunto, DESCRICAO);
		esperarErro(resultado, "O assunto deve ter no máximo 100 caracteres.");
		resultado.andExpect(model().attribute("assunto", assunto))
				.andExpect(model().attribute("descricao", DESCRICAO));
	}

	@Test
	void naoDevePermitirDescricaoVazia() throws Exception {
		criarInscricaoFicticia();
		ResultActions resultado = enviar(EMAIL, ASSUNTO, "   ");
		esperarErro(resultado, "Informe a descrição da solicitação.");
		resultado.andExpect(model().attribute("email", EMAIL))
				.andExpect(model().attribute("assunto", ASSUNTO))
				.andExpect(model().attribute("descricao", "   "));
	}

	@Test
	void naoDevePermitirDescricaoMaiorQueLimite() throws Exception {
		criarInscricaoFicticia();
		String descricao = "d".repeat(1001);
		ResultActions resultado = enviar(EMAIL, ASSUNTO, descricao);
		esperarErro(resultado, "A descrição deve ter no máximo 1000 caracteres.");
		resultado.andExpect(model().attribute("assunto", ASSUNTO))
				.andExpect(model().attribute("descricao", descricao));
	}

	@Test
	void naoDeveRegistrarParaEmailNaoCadastrado() throws Exception {
		criarInscricaoFicticia();
		ResultActions resultado = enviar("ninguem@exemplo.com", ASSUNTO, DESCRICAO);
		esperarErro(resultado, "Participante não encontrado. Confira o e-mail informado.");
		resultado.andExpect(model().attribute("email", "ninguem@exemplo.com"))
				.andExpect(model().attribute("assunto", ASSUNTO))
				.andExpect(model().attribute("descricao", DESCRICAO));
	}

	// Parâmetro ausente vira erro de validação amigável (não 400)
	@Test
	void deveTratarParametroAusenteComoCampoVazio() throws Exception {
		criarInscricaoFicticia();
		ResultActions resultado = mockMvc.perform(post(URL)
				.param("email", EMAIL)
				.param("descricao", DESCRICAO));
		esperarErro(resultado, "Informe o assunto da solicitação.");
		resultado.andExpect(model().attribute("email", EMAIL))
				.andExpect(model().attribute("assunto", ""))
				.andExpect(model().attribute("descricao", DESCRICAO));
	}

	// Resolver

	@Test
	void deveMarcarSolicitacaoComoResolvida() throws Exception {
		SolicitacaoSuporte solicitacao = criarSolicitacao(ASSUNTO, criarInscricaoFicticia(), LocalDateTime.now());

		mockMvc.perform(post(URL + "/{id}/resolver", solicitacao.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL))
				.andExpect(flash().attribute("mensagem", "Solicitação marcada como resolvida."));

		SolicitacaoSuporte atualizada = solicitacaoRepository.findById(solicitacao.getId()).orElseThrow();
		assertTrue(atualizada.isResolvida());
		assertNotNull(atualizada.getDataResolucao());
		assertEquals(0, solicitacaoRepository.countByResolvidaFalse());
	}

	@Test
	void deveTratarResolucaoDeSolicitacaoInexistente() throws Exception {
		mockMvc.perform(post(URL + "/{id}/resolver", 99999L))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL))
				.andExpect(flash().attribute("erro", "Solicitação não encontrada."));
	}

	@Test
	void naoDeveResolverNovamenteSolicitacaoJaResolvida() throws Exception {
		SolicitacaoSuporte solicitacao = criarSolicitacao(ASSUNTO, criarInscricaoFicticia(), LocalDateTime.now());
		LocalDateTime resolucao = LocalDateTime.of(2026, 1, 10, 9, 30);
		solicitacao.setResolvida(true);
		solicitacao.setDataResolucao(resolucao);
		solicitacaoRepository.save(solicitacao);

		mockMvc.perform(post(URL + "/{id}/resolver", solicitacao.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(URL))
				.andExpect(flash().attribute("erro", "Esta solicitação já foi resolvida."));

		SolicitacaoSuporte atual = solicitacaoRepository.findById(solicitacao.getId()).orElseThrow();
		assertTrue(atual.isResolvida());
		assertEquals(resolucao, atual.getDataResolucao());
	}
}
