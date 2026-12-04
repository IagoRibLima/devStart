package br.edu.fatec.devstart;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.model.Interesse;
import br.edu.fatec.devstart.model.TotalTrilha;
import br.edu.fatec.devstart.model.TrilhaInteresse;
import br.edu.fatec.devstart.repository.InscricaoRepository;
import br.edu.fatec.devstart.repository.InteresseRepository;
import br.edu.fatec.devstart.service.InteresseService;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_interesses_test;DB_CLOSE_DELAY=-1"
})
class ListaInteressesTests {

	private static final String ROTA = "/modulos/interesses";
	private static final String VIEW = "modulos/interesses/lista";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@MockitoSpyBean
	private InteresseRepository interesseRepository;

	@Autowired
	private InteresseService interesseService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		interesseRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	private Inscricao criarInscricao(String nome, String email) {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome(nome);
		inscricao.setEmail(email);
		inscricao.setNivel("basico");
		inscricao.setAceitaCertificado(true);
		return inscricaoRepository.save(inscricao);
	}

	private long totalDa(TrilhaInteresse trilha) {
		return interesseService.totaisPorTrilha().stream()
				.filter(t -> t.trilha() == trilha)
				.mapToLong(TotalTrilha::total)
				.findFirst()
				.orElseThrow();
	}

	@Test
	void paginaSemRegistrosMostraAsQuatroTrilhasZeradas() throws Exception {
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(view().name(VIEW))
				.andExpect(model().attribute("totalGeral", 0L))
				.andExpect(content().string(containsString("Frontend")))
				.andExpect(content().string(containsString("Backend")))
				.andExpect(content().string(containsString("Dados")))
				.andExpect(content().string(containsString("Outras")))
				.andExpect(content().string(containsString("Nenhum interesse registrado")));

		List<TotalTrilha> totais = interesseService.totaisPorTrilha();
		assertEquals(4, totais.size());
		totais.forEach(t -> {
			assertEquals(0, t.total());
			assertEquals(0, t.percentual());
		});
	}

	@Test
	void registraTrilhaEAtualizaContagens() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA)
				.param("inscricaoId", String.valueOf(maria.getId()))
				.param("trilha", "BACKEND"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(ROTA))
				.andExpect(flash().attribute("mensagemSucesso",
						"Interesse em Backend registrado para a inscrição #" + maria.getId() + "."));

		Interesse salvo = interesseRepository.findByInscricaoId(maria.getId()).orElseThrow();
		assertEquals(TrilhaInteresse.BACKEND, salvo.getTrilha());
		assertEquals(1, totalDa(TrilhaInteresse.BACKEND));
		assertEquals(0, totalDa(TrilhaInteresse.FRONTEND));

		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("totalGeral", 1L))
				.andExpect(content().string(containsString("Maria Ficticia")))
				.andExpect(content().string(containsString("(100%)")));
	}

	@Test
	void contaVariasInscricoesPorTrilha() throws Exception {
		Inscricao a = criarInscricao("Ana Ficticia", "ana@exemplo.com");
		Inscricao b = criarInscricao("Bruno Ficticio", "bruno@exemplo.com");
		Inscricao c = criarInscricao("Carla Ficticia", "carla@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", a.getId().toString()).param("trilha", "DADOS"))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post(ROTA).param("inscricaoId", b.getId().toString()).param("trilha", "dados"))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post(ROTA).param("inscricaoId", c.getId().toString()).param("trilha", "FRONTEND"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(model().attribute("totalGeral", 3L))
				.andExpect(model().attribute("totais", List.of(
						new TotalTrilha(TrilhaInteresse.FRONTEND, 1, 33),
						new TotalTrilha(TrilhaInteresse.BACKEND, 0, 0),
						new TotalTrilha(TrilhaInteresse.DADOS, 2, 67),
						new TotalTrilha(TrilhaInteresse.OUTRAS, 0, 0))));
	}

	@Test
	void repetirAMesmaTrilhaNaoAlteraNada() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", maria.getId().toString()).param("trilha", "FRONTEND"));
		mockMvc.perform(post(ROTA).param("inscricaoId", maria.getId().toString()).param("trilha", "FRONTEND"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("mensagemSucesso",
						"A inscrição #" + maria.getId() + " já estava registrada em Frontend."));

		assertEquals(1, interesseRepository.count());
		assertEquals(1, totalDa(TrilhaInteresse.FRONTEND));
	}

	@Test
	void registrarDeNovoTrocaATrilhaSemDuplicar() throws Exception {
		Inscricao joao = criarInscricao("Joao Ficticio", "joao@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", joao.getId().toString()).param("trilha", "FRONTEND"));
		mockMvc.perform(post(ROTA).param("inscricaoId", joao.getId().toString()).param("trilha", "OUTRAS"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("mensagemSucesso",
						"Trilha da inscrição #" + joao.getId() + " alterada para Outras."));

		assertEquals(1, interesseRepository.count());
		assertEquals(0, totalDa(TrilhaInteresse.FRONTEND));
		assertEquals(1, totalDa(TrilhaInteresse.OUTRAS));
	}

	@Test
	void rejeitaTrilhaDesconhecida() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA)
				.param("inscricaoId", maria.getId().toString())
				.param("trilha", "MOBILE"))
				.andExpect(status().isBadRequest())
				.andExpect(view().name(VIEW))
				.andExpect(model().attributeHasFieldErrors("form", "trilha"))
				.andExpect(content().string(containsString("Trilha desconhecida")));

		assertEquals(0, interesseRepository.count());
	}

	@Test
	void rejeitaInscricaoInexistente() throws Exception {
		criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA)
				.param("inscricaoId", "99999")
				.param("trilha", "BACKEND"))
				.andExpect(status().isNotFound())
				.andExpect(view().name(VIEW))
				.andExpect(model().attributeHasFieldErrors("form", "inscricaoId"))
				.andExpect(content().string(containsString("Não existe inscrição com o ID 99999")));

		assertEquals(0, interesseRepository.count());
	}

	@Test
	void rejeitaCamposVaziosOuIdNaoNumerico() throws Exception {
		criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", "").param("trilha", ""))
				.andExpect(status().isBadRequest())
				.andExpect(model().attributeHasFieldErrors("form", "inscricaoId", "trilha"));

		mockMvc.perform(post(ROTA).param("inscricaoId", "abc").param("trilha", "BACKEND"))
				.andExpect(status().isBadRequest())
				.andExpect(model().attributeHasFieldErrors("form", "inscricaoId"))
				.andExpect(content().string(containsString("Inscrição inválida")));

		mockMvc.perform(post(ROTA))
				.andExpect(status().isBadRequest())
				.andExpect(view().name(VIEW));

		assertEquals(0, interesseRepository.count());
	}

	@Test
	void rejeitaTrilhaMuitoLongaSemRepetirOTextoNaResposta() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		String trilhaGigante = "x".repeat(20_000);

		String html = mockMvc.perform(post(ROTA)
				.param("inscricaoId", maria.getId().toString())
				.param("trilha", trilhaGigante))
				.andExpect(status().isBadRequest())
				.andExpect(model().attributeHasFieldErrors("form", "trilha"))
				.andExpect(content().string(containsString("Trilha desconhecida")))
				.andExpect(content().string(not(containsString("xxxxxxxxxx"))))
				.andReturn().getResponse().getContentAsString();

		assertTrue(html.length() < trilhaGigante.length(), "a resposta não deve crescer com a entrada");
		assertEquals(0, interesseRepository.count());
	}

	@Test
	void rejeitaIdComMaisDe18Digitos() throws Exception {
		criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", "1234567890123456789").param("trilha", "BACKEND"))
				.andExpect(status().isBadRequest())
				.andExpect(model().attributeHasFieldErrors("form", "inscricaoId"))
				.andExpect(content().string(containsString("Inscrição inválida")));

		assertEquals(0, interesseRepository.count());
	}

	@Test
	void aceitaTrilhaComEspacosEMinusculas() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");

		mockMvc.perform(post(ROTA).param("inscricaoId", " " + maria.getId() + " ").param("trilha", "  outras "))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("mensagemSucesso",
						"Interesse em Outras registrado para a inscrição #" + maria.getId() + "."));

		assertEquals(1, totalDa(TrilhaInteresse.OUTRAS));
	}

	@Test
	void enviosSimultaneosNaMesmaInscricaoRespondemConflito() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		interesseService.registrar(maria.getId(), "FRONTEND");

		doReturn(Optional.empty()).when(interesseRepository).findByInscricaoId(anyLong());

		mockMvc.perform(post(ROTA).param("inscricaoId", maria.getId().toString()).param("trilha", "BACKEND"))
				.andExpect(status().isConflict())
				.andExpect(view().name(VIEW))
				.andExpect(content().string(containsString("acabou de receber um interesse")))
				.andExpect(content().string(containsString("Maria Ficticia")));

		assertEquals(1, interesseRepository.count());
		assertEquals(1, totalDa(TrilhaInteresse.FRONTEND));
		assertEquals(0, totalDa(TrilhaInteresse.BACKEND));
	}

	@Test
	void paginaSemInscricoesOfereceLinkParaInscrever() throws Exception {
		mockMvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Nenhuma inscrição cadastrada ainda.")))
				.andExpect(content().string(containsString("Fazer uma inscrição")))
				.andExpect(content().string(not(containsString("Registrar interesse</button>"))));
	}

	@Test
	void rotaComBarraFinalTambemResponde() throws Exception {
		mockMvc.perform(get(ROTA + "/"))
				.andExpect(status().isOk())
				.andExpect(view().name(VIEW));
	}

	@Test
	void mensagemDeSucessoApareceDepoisDoRedirect() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");

		var flash = mockMvc.perform(post(ROTA).param("inscricaoId", maria.getId().toString()).param("trilha", "DADOS"))
				.andExpect(status().is3xxRedirection())
				.andReturn().getFlashMap();

		mockMvc.perform(get(ROTA).flashAttrs(flash))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Interesse em Dados registrado para a inscrição #" + maria.getId())));
	}

	@Test
	void erroDeValidacaoMantemTotaisELista() throws Exception {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		interesseService.registrar(maria.getId(), "BACKEND");

		mockMvc.perform(post(ROTA).param("inscricaoId", maria.getId().toString()).param("trilha", "MOBILE"))
				.andExpect(status().isBadRequest())
				.andExpect(model().attribute("totalGeral", 1L))
				.andExpect(model().attributeExists("totais", "interesses", "inscricoes", "trilhas"))
				.andExpect(content().string(containsString("(100%)")));
	}

	@Test
	void trocarDeTrilhaAtualizaADataDoRegistro() {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		interesseService.registrar(maria.getId(), "FRONTEND");

		Interesse interesse = interesseRepository.findByInscricaoId(maria.getId()).orElseThrow();
		LocalDateTime antiga = LocalDateTime.of(2026, 1, 1, 10, 0);
		interesse.setDataRegistro(antiga);
		interesseRepository.save(interesse);

		assertEquals(InteresseService.Resultado.ATUALIZADO, interesseService.registrar(maria.getId(), "DADOS"));

		Interesse atualizado = interesseRepository.findByInscricaoId(maria.getId()).orElseThrow();
		assertEquals(TrilhaInteresse.DADOS, atualizado.getTrilha());
		assertTrue(atualizado.getDataRegistro().isAfter(antiga));
	}

	@Test
	void listaMostraOsRegistrosMaisRecentesPrimeiro() {
		Inscricao ana = criarInscricao("Ana Ficticia", "ana@exemplo.com");
		Inscricao bruno = criarInscricao("Bruno Ficticio", "bruno@exemplo.com");
		interesseService.registrar(ana.getId(), "FRONTEND");
		interesseService.registrar(bruno.getId(), "BACKEND");

		List<Interesse> lista = interesseService.listarInteresses();
		assertEquals(2, lista.size());
		assertEquals("Bruno Ficticio", lista.get(0).getInscricao().getNome());
		assertEquals("Ana Ficticia", lista.get(1).getInscricao().getNome());
	}

	@Test
	void excluirInscricaoRemoveOInteresse() {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		interesseService.registrar(maria.getId(), "BACKEND");

		jdbcTemplate.update("DELETE FROM inscricao WHERE id = ?", maria.getId());

		assertEquals(0, interesseRepository.count());
	}

	@Test
	void bancoRecusaTrilhaForaDaListaESegundoInteresseNaMesmaInscricao() {
		Inscricao maria = criarInscricao("Maria Ficticia", "maria@exemplo.com");
		String insert = "INSERT INTO interesse (inscricao_id, trilha) VALUES (?, ?)";

		assertThrows(DataIntegrityViolationException.class,
				() -> jdbcTemplate.update(insert, maria.getId(), "MOBILE"));

		jdbcTemplate.update(insert, maria.getId(), "DADOS");
		assertThrows(DataIntegrityViolationException.class,
				() -> jdbcTemplate.update(insert, maria.getId(), "BACKEND"));

		assertEquals(1, interesseRepository.count());
	}

	@Test
	void conversaoDeTextoParaTrilha() {
		assertEquals(Optional.of(TrilhaInteresse.FRONTEND), TrilhaInteresse.deTexto("frontend"));
		assertEquals(Optional.of(TrilhaInteresse.DADOS), TrilhaInteresse.deTexto("  Dados "));
		assertEquals(Optional.empty(), TrilhaInteresse.deTexto(null));
		assertEquals(Optional.empty(), TrilhaInteresse.deTexto("   "));
		assertEquals(Optional.empty(), TrilhaInteresse.deTexto("MOBILE"));
	}
}
