// dupla 7 - comunicados - Murilo e Sarah

package br.edu.fatec.devstart;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.model.Comunicado;
import br.edu.fatec.devstart.repository.ComunicadoRepository;

// testes da dupla 07
// usa um banco H2 em memoria so pros testes, entao nao mexe no banco da pasta data
// o MockMvc simula o navegador acessando as rotas
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:devstart_comunicado_test;DB_CLOSE_DELAY=-1"
})
class ComunicadoTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private ComunicadoRepository comunicadoRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		// limpa a tabela antes de cada teste pra um nao atrapalhar o outro
		comunicadoRepository.deleteAll();
	}

	// cria um comunicado direto no banco pra montar os testes
	private Comunicado criarComunicado(String titulo, boolean ativo) {
		Comunicado comunicado = new Comunicado();
		comunicado.setTitulo(titulo);
		comunicado.setMensagem("Mensagem de teste.");
		comunicado.setAtivo(ativo);
		return comunicadoRepository.save(comunicado);
	}

	// teste da ficha: cria, publica e aparece na lista
	@Test
	void deveCriarPublicarEExibirNaLista() throws Exception {
		mockMvc.perform(post("/modulos/comunicados")
				.param("titulo", "Aula começa às 20h")
				.param("mensagem", "O link da sala será liberado 10 minutos antes.")
				.param("ativo", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/comunicados"))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		// confere que salvou um so e que ta ativo
		assertEquals(1, comunicadoRepository.count());
		assertTrue(comunicadoRepository.findAll().get(0).isAtivo());

		// abre a lista e procura o texto do aviso no html
		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/comunicados/lista"))
				.andExpect(content().string(containsString("Aula começa às 20h")))
				.andExpect(content().string(containsString("O link da sala será liberado 10 minutos antes.")));
	}

	// teste da ficha: titulo vazio nao pode salvar
	@Test
	void deveRejeitarTituloVazio() throws Exception {
		mockMvc.perform(post("/modulos/comunicados")
				.param("titulo", "   ")
				.param("mensagem", "Mensagem qualquer.")
				.param("ativo", "true"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/comunicados/novo"))
				.andExpect(model().attributeHasFieldErrors("comunicado", "titulo"))
				.andExpect(content().string(containsString("Informe o título do comunicado")));

		// nada pode ter sido salvo
		assertEquals(0, comunicadoRepository.count());
	}

	// teste da ficha: desativado nao aparece na lista publica
	@Test
	void naoDeveExibirComunicadoDesativadoNaListaPublica() throws Exception {
		criarComunicado("Aviso visível", true);
		criarComunicado("Aviso escondido", false);

		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Aviso visível")))
				.andExpect(content().string(not(containsString("Aviso escondido"))));

		// no gerenciar aparecem os dois
		mockMvc.perform(get("/modulos/comunicados/gerenciar"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/comunicados/gerenciar"))
				.andExpect(content().string(containsString("Aviso visível")))
				.andExpect(content().string(containsString("Aviso escondido")));
	}

	// desativa, some da lista, ativa de novo e volta
	@Test
	void deveDesativarEAtivarComunicado() throws Exception {
		Comunicado comunicado = criarComunicado("Mudança de horário", true);

		mockMvc.perform(post("/modulos/comunicados/{id}/alternar", comunicado.getId()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/comunicados/gerenciar"))
				.andExpect(flash().attributeExists("mensagemSucesso"));

		assertFalse(comunicadoRepository.findById(comunicado.getId()).orElseThrow().isAtivo());
		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(content().string(not(containsString("Mudança de horário"))));

		mockMvc.perform(post("/modulos/comunicados/{id}/alternar", comunicado.getId()))
				.andExpect(status().is3xxRedirection());

		assertTrue(comunicadoRepository.findById(comunicado.getId()).orElseThrow().isAtivo());
		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(content().string(containsString("Mudança de horário")));
	}

	// sem marcar "publicar agora" salva desativado
	@Test
	void deveSalvarDesativadoQuandoNaoMarcarPublicar() throws Exception {
		// _ativo e o que o thymeleaf manda quando o checkbox ta desmarcado
		mockMvc.perform(post("/modulos/comunicados")
				.param("titulo", "Rascunho de aviso")
				.param("mensagem", "Ainda não deve aparecer.")
				.param("_ativo", "on"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/comunicados/gerenciar"));

		assertEquals(1, comunicadoRepository.count());
		assertFalse(comunicadoRepository.findAll().get(0).isAtivo());

		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(content().string(not(containsString("Rascunho de aviso"))));
	}

	// mais novo tem que vir primeiro
	@Test
	void deveListarDoMaisRecenteParaOMaisAntigo() throws Exception {
		Comunicado antigo = new Comunicado();
		antigo.setTitulo("Aviso antigo");
		antigo.setMensagem("Primeiro aviso.");
		antigo.setAtivo(true);
		antigo.setDataCriacao(LocalDateTime.now().minusDays(1));
		comunicadoRepository.save(antigo);

		criarComunicado("Aviso novo", true);

		String html = mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertTrue(html.indexOf("Aviso novo") < html.indexOf("Aviso antigo"));
	}

	// id que nao existe
	@Test
	void deveTratarComunicadoInexistente() throws Exception {
		mockMvc.perform(post("/modulos/comunicados/{id}/alternar", 9999L))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/comunicados/gerenciar"))
				.andExpect(flash().attributeExists("mensagemErro"));
	}

	// id com letra
	@Test
	void deveTratarIdNaoNumerico() throws Exception {
		mockMvc.perform(post("/modulos/comunicados/abc/alternar"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/modulos/comunicados/gerenciar"))
				.andExpect(flash().attributeExists("mensagemErro"));
	}

	// lista vazia
	@Test
	void deveMostrarMensagemQuandoNaoHaComunicados() throws Exception {
		mockMvc.perform(get("/modulos/comunicados"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Nenhum comunicado publicado no momento.")));
	}

	@Test
	void deveAbrirFormularioDeNovoComunicado() throws Exception {
		mockMvc.perform(get("/modulos/comunicados/novo"))
				.andExpect(status().isOk())
				.andExpect(view().name("modulos/comunicados/novo"))
				.andExpect(model().attributeExists("comunicado"))
				.andExpect(content().string(containsString("Novo comunicado")));
	}
}