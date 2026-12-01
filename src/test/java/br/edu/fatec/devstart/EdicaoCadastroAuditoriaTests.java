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

import br.edu.fatec.devstart.model.AuditoriaInscricao;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.AuditoriaInscricaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Testes automatizados (funcionais e de validação/exceção) do módulo da Dupla 02.
 * Usa banco H2 em memória para rodar de forma isolada sem mexer nos arquivos locais.
 */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_edicao_test;DB_CLOSE_DELAY=-1"
})
class EdicaoCadastroAuditoriaTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private InscricaoRepository inscricaoRepository;

	@Autowired
	private AuditoriaInscricaoRepository auditoriaRepository;

	private MockMvc mockMvc;

	// Limpa o banco em memória antes de cada teste
	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		auditoriaRepository.deleteAll();
		inscricaoRepository.deleteAll();
	}

	// Cria uma inscrição fictícia para os cenários de teste
	private Inscricao criarInscricaoFicticia() {
		Inscricao inscricao = new Inscricao();
		inscricao.setNome("Lucas Almeida");
		inscricao.setEmail("lucas.almeida@exemplo.com");
		inscricao.setTelefone("(12) 99111-2222");
		inscricao.setNivel("iniciante");
		inscricao.setAceitaCertificado(true);
		return inscricaoRepository.save(inscricao);
	}

	// Confere se o GET carrega corretamente os dados do participante no formulário
	@Test
	void deveCarregarFormularioDeEdicaoParaParticipanteExistente() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(get("/modulos/cadastros/{id}/editar", salva.getId()))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/cadastros/editar"))
				.andExpect(model().attributeExists("inscricao", "form", "auditorias"))
				.andExpect(content().string(containsString("Lucas Almeida")))
				.andExpect(content().string(containsString("lucas.almeida@exemplo.com")))
				.andExpect(content().string(containsString("(12) 99111-2222")));
	}

	// Teste funcional: edita o telefone e confere cadastro atualizado + registro de auditoria
	@Test
	void deveEditarTelefoneERegistrarAuditoriaComVersaoAnteriorEResumo() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", salva.getId())
				.param("nome", "Lucas Almeida")
				.param("email", "lucas.almeida@exemplo.com")
				.param("telefone", "(12) 98888-7777"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros/" + salva.getId() + "/editar"))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		Inscricao atualizada = inscricaoRepository.findById(salva.getId()).orElseThrow();
		assertEquals("Lucas Almeida", atualizada.getNome());
		assertEquals("lucas.almeida@exemplo.com", atualizada.getEmail());
		assertEquals("(12) 98888-7777", atualizada.getTelefone());
		assertEquals("iniciante", atualizada.getNivel());
		assertTrue(atualizada.isAceitaCertificado());

		List<AuditoriaInscricao> auditorias = auditoriaRepository
				.findByInscricaoIdOrderByDataAlteracaoDescIdDesc(salva.getId());
		assertEquals(1, auditorias.size());

		AuditoriaInscricao auditoria = auditorias.get(0);
		assertEquals("Lucas Almeida", auditoria.getNomeAnterior());
		assertEquals("lucas.almeida@exemplo.com", auditoria.getEmailAnterior());
		assertEquals("(12) 99111-2222", auditoria.getTelefoneAnterior());
		assertEquals("(12) 98888-7777", auditoria.getTelefoneNovo());
		assertNotNull(auditoria.getDataAlteracao());
		assertTrue(auditoria.getResumoAlteracao().contains("Telefone"));
		assertTrue(auditoria.getResumoAlteracao().contains("(12) 99111-2222"));
		assertTrue(auditoria.getResumoAlteracao().contains("(12) 98888-7777"));

		mockMvc.perform(get("/modulos/cadastros/{id}/editar", salva.getId()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("(12) 98888-7777")))
				.andExpect(content().string(containsString("(12) 99111-2222")))
				.andExpect(content().string(containsString("1 alteração")));
	}

	// Confere edição simultânea de nome, e-mail e telefone no resumo da auditoria
	@Test
	void deveEditarNomeEmailETelefoneRegistrandoResumoCompleto() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", salva.getId())
				.param("nome", "Lucas Almeida Souza")
				.param("email", "lucas.souza@exemplo.com")
				.param("telefone", "(11) 97777-6666"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros/" + salva.getId() + "/editar"));

		Inscricao atualizada = inscricaoRepository.findById(salva.getId()).orElseThrow();
		assertEquals("Lucas Almeida Souza", atualizada.getNome());
		assertEquals("lucas.souza@exemplo.com", atualizada.getEmail());
		assertEquals("(11) 97777-6666", atualizada.getTelefone());

		List<AuditoriaInscricao> auditorias = auditoriaRepository
				.findByInscricaoIdOrderByDataAlteracaoDescIdDesc(salva.getId());
		assertEquals(1, auditorias.size());
		String resumo = auditorias.get(0).getResumoAlteracao();
		assertTrue(resumo.contains("Nome:"));
		assertTrue(resumo.contains("E-mail:"));
		assertTrue(resumo.contains("Telefone:"));
	}

	// Garante que enviar os mesmos dados sem alterações não gera auditoria duplicada
	@Test
	void naoDeveCriarAuditoriaQuandoNaoHouverAlteracoes() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", salva.getId())
				.param("nome", "Lucas Almeida")
				.param("email", "lucas.almeida@exemplo.com")
				.param("telefone", "(12) 99111-2222"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attributeExists("mensagemInfo"));

		assertEquals(0, auditoriaRepository.count());
	}

	// Teste de validação: e-mail inválido retorna erro amigável sem alterar o banco
	@Test
	void deveRetornarRespostaAmigavelSemAlterarRegistroQuandoEmailInvalido() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", salva.getId())
				.param("nome", "Lucas Almeida")
				.param("email", "email-invalido")
				.param("telefone", "(12) 98888-7777"))
				.andExpect(status().isBadRequest())
				.andExpect(view().name("modulos/cadastros/editar"))
				.andExpect(model().attributeHasFieldErrors("form", "email"))
				.andExpect(content().string(containsString("Informe um e-mail válido")));

		Inscricao persistida = inscricaoRepository.findById(salva.getId()).orElseThrow();
		assertEquals("lucas.almeida@exemplo.com", persistida.getEmail());
		assertEquals("(12) 99111-2222", persistida.getTelefone());
		assertEquals(0, auditoriaRepository.count());
	}

	// Confere validação de nome em branco e telefone em formato inválido
	@Test
	void deveRejeitarNomeEmBrancoETelefoneInvalidoSemAlterarRegistro() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", salva.getId())
				.param("nome", "   ")
				.param("email", "lucas.almeida@exemplo.com")
				.param("telefone", "abc"))
				.andExpect(status().isBadRequest())
				.andExpect(view().name("modulos/cadastros/editar"))
				.andExpect(model().attributeHasFieldErrors("form", "nome", "telefone"));

		Inscricao persistida = inscricaoRepository.findById(salva.getId()).orElseThrow();
		assertEquals("Lucas Almeida", persistida.getNome());
		assertEquals("(12) 99111-2222", persistida.getTelefone());
		assertEquals(0, auditoriaRepository.count());
	}

	// Teste de exceção: ID inexistente retorna 404 amigável sem alterar o banco
	@Test
	void deveRetornarRespostaAmigavelQuandoIdInexistenteNoGetENoPost() throws Exception {
		criarInscricaoFicticia();

		mockMvc.perform(get("/modulos/cadastros/{id}/editar", 99999L))
				.andExpect(status().isNotFound())
				.andExpect(view().name("modulos/cadastros/nao-encontrado"))
				.andExpect(content().string(containsString("Participante não encontrado")))
				.andExpect(content().string(containsString("99999")));

		mockMvc.perform(post("/modulos/cadastros/{id}/editar", 99999L)
				.param("nome", "Outro Nome")
				.param("email", "outro@exemplo.com")
				.param("telefone", "(12) 99999-0000"))
				.andExpect(status().isNotFound())
				.andExpect(view().name("modulos/cadastros/nao-encontrado"))
				.andExpect(content().string(containsString("Nenhuma alteração foi realizada")));

		assertEquals(1, inscricaoRepository.count());
		assertEquals(0, auditoriaRepository.count());
	}

	// Confere resposta amigável (400) quando o ID na URL não é um número
	@Test
	void deveRetornarRespostaAmigavelQuandoIdNaoForNumerico() throws Exception {
		mockMvc.perform(get("/modulos/cadastros/abc/editar"))
				.andExpect(status().isBadRequest())
				.andExpect(view().name("modulos/cadastros/nao-encontrado"))
				.andExpect(content().string(containsString("Identificador inválido")));
	}

	// Confere a rota intermediária /modulos/cadastros listando os participantes cadastrados
	@Test
	void deveExibirCentralDeCadastrosNaRotaIntermediaria() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(get("/modulos/cadastros"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/cadastros/lista"))
				.andExpect(model().attributeExists("inscricoes"))
				.andExpect(content().string(containsString("Lucas Almeida")))
				.andExpect(content().string(containsString("/modulos/cadastros/" + salva.getId() + "/editar")));
	}

	// Confere redirecionamento automático de /modulos/cadastros/{id} para /modulos/cadastros/{id}/editar
	@Test
	void deveRedirecionarRotaIntermediariaComIdParaTelaDeEdicao() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(get("/modulos/cadastros/{id}", salva.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros/" + salva.getId() + "/editar"));
	}

	// Confere a busca por ID via /modulos/cadastros/buscar para ID válido e inválido
	@Test
	void deveProcessarBuscaPorIdValidoETratarIdInvalido() throws Exception {
		Inscricao salva = criarInscricaoFicticia();

		mockMvc.perform(get("/modulos/cadastros/buscar").param("id", String.valueOf(salva.getId())))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros/" + salva.getId() + "/editar"));

		mockMvc.perform(get("/modulos/cadastros/buscar").param("id", "abc"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros"))
				.andExpect(flash().attributeExists("mensagemErro"));

		mockMvc.perform(get("/modulos/cadastros/buscar").param("id", ""))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/cadastros"))
				.andExpect(flash().attributeExists("mensagemErro"));
	}
}
